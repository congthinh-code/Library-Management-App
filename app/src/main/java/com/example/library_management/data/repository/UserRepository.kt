package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.UserDao
import com.example.library_management.data.local.entity.UserEntity

/**
 * Repository trung gian cho dữ liệu sinh viên, kết nối UserDao với ViewModel / UI.
 * Nhận UserDao qua constructor để tách biệt tầng dữ liệu và dễ kiểm thử.
 */
class UserRepository(
    private val userDao: UserDao
) {

    /**
     * Thêm mới sinh viên sau khi kiểm tra các trường bắt buộc và chuẩn hóa khoảng trắng.
     * Trả về rowId mới hoặc -1L nếu bị bỏ qua do trùng khóa chính studentId.
     */
    suspend fun insertUser(user: UserEntity): Long {
        val normalizedUser = normalizeAndValidateUser(user)
        return userDao.insertUser(normalizedUser)
    }

    /**
     * Lấy thông tin sinh viên theo mã số sinh viên sau khi trim().
     * Trả về null nếu studentId rỗng/chỉ có khoảng trắng hoặc không tìm thấy.
     */
    suspend fun getUserById(studentId: String): UserEntity? {
        val trimmedId = studentId.trim()
        if (trimmedId.isEmpty()) {
            return null
        }
        return userDao.getUserById(trimmedId)
    }

    /**
     * Lấy toàn bộ danh sách sinh viên từ cơ sở dữ liệu.
     */
    suspend fun getAllUsers(): List<UserEntity> {
        return userDao.getAllUsers()
    }

    /**
     * Cập nhật thông tin sinh viên sau khi kiểm tra các trường bắt buộc và chuẩn hóa khoảng trắng.
     * Trả về số dòng dữ liệu được cập nhật.
     */
    suspend fun updateUser(user: UserEntity): Int {
        val normalizedUser = normalizeAndValidateUser(user)
        return userDao.updateUser(normalizedUser)
    }

    /**
     * Xóa sinh viên thông qua DAO.
     * Không bắt/nuốt ngoại lệ để giữ nguyên ràng buộc ForeignKey.RESTRICT từ bảng mượn sách.
     */
    suspend fun deleteUser(user: UserEntity): Int {
        return userDao.deleteUser(user)
    }

    /**
     * Chuẩn hóa và kiểm tra hợp lệ các trường của UserEntity trước khi ghi/cập nhật.
     */
    private fun normalizeAndValidateUser(user: UserEntity): UserEntity {
        val trimmedStudentId = user.studentId.trim()
        val trimmedFullName = user.fullName.trim()
        val trimmedEmail = user.email.trim()
        val trimmedFaculty = user.faculty.trim()
        val trimmedClassName = user.className.trim()
        val trimmedAvatarUrl = user.avatarUrl?.trim()?.ifEmpty { null }

        require(trimmedStudentId.isNotEmpty()) { "Mã sinh viên không được để trống." }
        require(trimmedFullName.isNotEmpty()) { "Họ và tên không được để trống." }
        require(trimmedEmail.isNotEmpty()) { "Email không được để trống." }
        require(trimmedFaculty.isNotEmpty()) { "Khoa không được để trống." }
        require(trimmedClassName.isNotEmpty()) { "Lớp hành chính không được để trống." }

        return user.copy(
            studentId = trimmedStudentId,
            fullName = trimmedFullName,
            email = trimmedEmail,
            faculty = trimmedFaculty,
            className = trimmedClassName,
            avatarUrl = trimmedAvatarUrl
        )
    }
}