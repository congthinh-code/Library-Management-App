
package com.example.library_management.data.repository

import androidx.room.withTransaction
import com.example.library_management.data.local.dao.AccountDao
import com.example.library_management.data.local.database.LibraryDatabase
import com.example.library_management.data.local.entity.AccountEntity
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.data.security.PasswordHasher

class AuthRepository(
    private val accountDao: AccountDao,
    private val userRepository: UserRepository,
    private val database: LibraryDatabase
) {

    companion object {
        const val ROLE_ADMIN = "ADMIN"
        const val ROLE_STUDENT = "STUDENT"
    }

    // Tạo tài khoản mới.
    suspend fun createAccount(
        username: String,
        password: String,
        role: String,
        studentId: String? = null
    ): Long {

        val normalizedUsername = username.trim()

        require(normalizedUsername.isNotBlank()) {
            "Tên đăng nhập không được để trống."
        }

        require(password.length >= 8) {
            "Mật khẩu phải có ít nhất 8 ký tự."
        }

        require(role == ROLE_ADMIN || role == ROLE_STUDENT) {
            "Vai trò tài khoản không hợp lệ."
        }

        require(
            (role == ROLE_STUDENT && !studentId.isNullOrBlank()) ||
                    (role == ROLE_ADMIN && studentId == null)
        ) {
            "Thông tin liên kết tài khoản không hợp lệ."
        }

        val salt = PasswordHasher.generateSalt()
        val passwordHash = PasswordHasher.hashPassword(
            password,
            salt
        )

        val account = AccountEntity(
            username = normalizedUsername,
            passwordHash = passwordHash,
            salt = salt,
            role = role,
            studentId = studentId
        )

        val result = accountDao.insertAccount(account)

        if (result == -1L) {
            throw IllegalArgumentException(
                "Tên đăng nhập đã tồn tại."
            )
        }

        return result
    }

    // Đăng nhập và xác thực tài khoản.
    suspend fun login(
        username: String,
        password: String
    ): AccountEntity {

        val normalizedUsername = username.trim()

        require(
            normalizedUsername.isNotBlank() && password.isNotBlank()
        ) {
            "Vui lòng nhập đầy đủ thông tin đăng nhập."
        }

        val account = accountDao.getAccountByUsername(
            normalizedUsername
        ) ?: throw IllegalArgumentException(
            "Tên đăng nhập hoặc mật khẩu không chính xác."
        )

        if (!account.isActive) {
            throw IllegalStateException(
                "Tài khoản đã bị khóa."
            )
        }

        val isValid = PasswordHasher.verifyPassword(
            password,
            account.salt,
            account.passwordHash
        )

        if (!isValid) {
            throw IllegalArgumentException(
                "Tên đăng nhập hoặc mật khẩu không chính xác."
            )
        }

        return account
    }

    // Kiểm tra đã có tài khoản nào được tạo hay chưa.
    suspend fun hasAnyAccounts(): Boolean {
        return accountDao.getAccountCount() > 0
    }

    // Kiểm tra sinh viên đã có tài khoản đăng nhập hay chưa.
    suspend fun hasStudentAccount(studentId: String): Boolean {
        return accountDao.getAccountByStudentId(studentId) != null
    }

    // Tạo tài khoản đăng nhập cho sinh viên.
    suspend fun createStudentAccount(
        username: String,
        password: String,
        studentId: String
    ): Long {

        val normalizedStudentId = studentId.trim()

        require(normalizedStudentId.isNotBlank()) {
            "Mã sinh viên không được để trống."
        }

        // Không cho phép một sinh viên có nhiều tài khoản.
        if (hasStudentAccount(normalizedStudentId)) {
            throw IllegalArgumentException(
                "Sinh viên này đã có tài khoản đăng nhập."
            )
        }

        return createAccount(
            username = username,
            password = password,
            role = ROLE_STUDENT,
            studentId = normalizedStudentId
        )
    }

    // Sinh viên tự đăng ký: tạo hồ sơ và tài khoản trong cùng một transaction,
    // nếu một bước lỗi thì không lưu lại gì.
    suspend fun registerStudent(
        user: UserEntity,
        username: String,
        password: String
    ) {
        database.withTransaction {
            val studentId = user.studentId.trim()

            // Không cho tự nhận hồ sơ đã có, vì hồ sơ đó có thể kèm lịch sử mượn
            // và tiền phạt của người khác. So sánh không phân biệt hoa thường.
            val isExistingStudent = userRepository.getAllUsers().any {
                it.studentId.equals(studentId, ignoreCase = true)
            }

            require(!isExistingStudent) {
                "Mã sinh viên đã có trong hệ thống. " +
                        "Nếu bạn chưa có tài khoản, vui lòng liên hệ thủ thư."
            }

            userRepository.insertUser(user)

            createStudentAccount(
                username = username,
                password = password,
                studentId = studentId
            )
        }
    }

    // Lấy danh sách mã sinh viên đã có tài khoản.
    suspend fun getStudentAccountIds(): Set<String> {
        return accountDao.getAllAccounts()
            .filter { it.role == ROLE_STUDENT }
            .mapNotNull { it.studentId }
            .toSet()
    }
}
