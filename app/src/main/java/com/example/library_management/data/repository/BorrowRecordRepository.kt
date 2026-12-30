package com.example.library_management.data.repository

import androidx.room.withTransaction
import com.example.library_management.data.local.dao.BorrowRecordDao
import com.example.library_management.data.local.entity.BorrowRecordEntity
import com.example.library_management.data.model.BorrowStatus
import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.local.database.LibraryDatabase
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Repository trung gian cho dữ liệu lịch sử mượn/trả sách,
 * kết nối BorrowRecordDao với tầng ViewModel / UI.
 */
class BorrowRecordRepository(
    private val borrowRecordDao: BorrowRecordDao,
    private val bookDao: BookDao,
    private val database: LibraryDatabase
) {

    /**
     * Thêm mới một bản ghi mượn sách sau khi kiểm tra hợp lệ dữ liệu và chuẩn hóa studentId.
     * Giữ nguyên OnConflictStrategy.ABORT từ DAO và trả về ID bản ghi mới.
     */
    suspend fun insertBorrowRecord(record: BorrowRecordEntity): Long {
        val normalizedRecord = validateAndNormalizeRecord(record)
        return borrowRecordDao.insertBorrowRecord(normalizedRecord)
    }

    /**
     * Lấy thông tin bản ghi mượn sách theo recordId.
     * Trả về null nếu recordId <= 0 hoặc không tìm thấy bản ghi.
     */
    suspend fun getBorrowRecordById(recordId: Int): BorrowRecordEntity? {
        if (recordId <= 0) {
            return null
        }
        return borrowRecordDao.getBorrowRecordById(recordId)
    }

    /**
     * Lấy toàn bộ danh sách lịch sử mượn sách, giữ nguyên thứ tự borrowDate giảm dần.
     */
    suspend fun getAllBorrowRecords(): List<BorrowRecordEntity> {
        updateOverdueRecords()
        return borrowRecordDao.getAllBorrowRecords()
    }

    /**
     * Lấy danh sách lịch sử mượn sách của một sinh viên theo studentId (đã trim).
     * Trả về danh sách rỗng nếu studentId rỗng hoặc chỉ toàn khoảng trắng.
     */
    suspend fun getBorrowRecordsByStudent(studentId: String): List<BorrowRecordEntity> {
        val trimmedStudentId = studentId.trim()

        if (trimmedStudentId.isEmpty()) {
            return emptyList()
        }

        updateOverdueRecords()

        return borrowRecordDao.getBorrowRecordsByStudent(trimmedStudentId)
    }

    /**
     * Lọc danh sách lịch sử mượn sách theo trạng thái BorrowStatus,
     * giữ nguyên thứ tự borrowDate giảm dần.
     */
    suspend fun getBorrowRecordsByStatus(status: BorrowStatus): List<BorrowRecordEntity> {
        updateOverdueRecords()

        return borrowRecordDao.getBorrowRecordsByStatus(status)
    }


    /**
     * Tự động cập nhật trạng thái các phiếu mượn đã quá hạn.
     *
     * Quy tắc: chỉ quá hạn từ ngày tiếp theo sau hạn trả.
     */
    suspend fun updateOverdueRecords(): Int {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val todayStartMillis = calendar.timeInMillis

        return borrowRecordDao.updateOverdueRecords(todayStartMillis)
    }


    /**
     * Cập nhật bản ghi mượn sách sau khi kiểm tra recordId > 0 và các ràng buộc dữ liệu.
     * Trả về số dòng dữ liệu được cập nhật.
     */
    suspend fun updateBorrowRecord(record: BorrowRecordEntity): Int {
        require(record.recordId > 0) { "Mã bản ghi (recordId) phải lớn hơn 0 khi cập nhật." }
        val normalizedRecord = validateAndNormalizeRecord(record)
        return borrowRecordDao.updateBorrowRecord(normalizedRecord)
    }

    /**
     * Xóa bản ghi mượn sách thông qua DAO.
     * Không bắt/nuốt ngoại lệ để tầng gọi xử lý trực tiếp nếu phát sinh lỗi Database.
     */
    suspend fun deleteBorrowRecord(record: BorrowRecordEntity): Int {
        return borrowRecordDao.deleteBorrowRecord(record)
    }

    /**
     * Hàm dùng chung để kiểm tra tính hợp lệ của dữ liệu và chuẩn hóa studentId.
     * Không tự động thay đổi status, returnDate hay chuyển đổi kiểu dữ liệu.
     */
    private fun validateAndNormalizeRecord(record: BorrowRecordEntity): BorrowRecordEntity {
        val trimmedStudentId = record.studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên (studentId) không được để trống."
        }
        require(record.bookId > 0) {
            "Mã sách (bookId) phải lớn hơn 0."
        }
        require(record.borrowDate <= record.dueDate) {
            "Ngày mượn (borrowDate) phải nhỏ hơn hoặc bằng hạn trả (dueDate)."
        }

        if (record.returnDate != null) {
            require(record.returnDate >= record.borrowDate) {
                "Ngày trả thực tế (returnDate) phải lớn hơn hoặc bằng ngày mượn (borrowDate)."
            }
            require(record.status != BorrowStatus.BORROWING) {
                "Khi đã có ngày trả thực tế (returnDate != null), trạng thái không được là BORROWING."
            }
        }

        return record.copy(studentId = trimmedStudentId)
    }

    /**
     * Thực hiện mượn sách.
     *
     * Hai thao tác giảm số lượng sách và thêm lịch sử mượn
     * được thực hiện trong cùng một transaction.
     */
    suspend fun borrowBook(record: BorrowRecordEntity): Long {
        val normalizedRecord = validateAndNormalizeRecord(record)

        require(normalizedRecord.status == BorrowStatus.BORROWING) {
            "Trạng thái của bản ghi mượn phải là BORROWING."
        }

        require(normalizedRecord.returnDate == null) {
            "Bản ghi mượn mới không được có ngày trả thực tế."
        }

        return database.withTransaction {
            check(
                borrowRecordDao.countActiveBorrows(
                    normalizedRecord.studentId,
                    normalizedRecord.bookId
                ) == 0
            ) {
                "Bạn đang mượn cuốn sách này và chưa trả."
            }

            val updatedRows = bookDao.decreaseAvailableQuantity(
                normalizedRecord.bookId
            )

            check(updatedRows > 0) {
                "Sách không tồn tại hoặc đã hết số lượng khả dụng."
            }

            borrowRecordDao.insertBorrowRecord(normalizedRecord)
        }
    }

    /**
     * Thực hiện trả sách.
     *
     * Cập nhật trạng thái và ngày trả,
     * đồng thời tăng số lượng sách khả dụng trong cùng transaction.
     */
    suspend fun returnBook(
        recordId: Int,
        studentId: String
    ): Boolean {
        require(recordId > 0) {
            "Mã bản ghi mượn không hợp lệ."
        }

        val trimmedStudentId = studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên không được để trống."
        }

        return database.withTransaction {
            val record = borrowRecordDao.getBorrowRecordById(recordId)
                ?: return@withTransaction false

            // Kiểm tra quyền sở hữu phiếu mượn.
            if (record.studentId != trimmedStudentId) {
                return@withTransaction false
            }

            // Không cho phép trả lại sách đã trả.
            if (
                record.returnDate != null ||
                record.status == BorrowStatus.RETURNED
            ) {
                return@withTransaction false
            }

            // Ghi nhận thời điểm trả sách.
            val returnedAt = System.currentTimeMillis()

            // Tính tiền phạt dựa trên số ngày quá hạn.
            val fineAmount = calculateFine(
                dueDate = record.dueDate,
                returnDate = returnedAt
            )

            // Cập nhật thông tin bản ghi mượn.
            val returnedRecord = record.copy(
                returnDate = returnedAt,
                status = BorrowStatus.RETURNED,
                fineAmount = fineAmount,
                finePaid = false,
                finePaidAt = null
            )

            val updatedRows =
                borrowRecordDao.updateBorrowRecord(returnedRecord)

            if (updatedRows == 0) {
                return@withTransaction false
            }

            // Tăng số lượng sách khả dụng.
            val increasedRows =
                bookDao.increaseAvailableQuantity(record.bookId)

            check(increasedRows > 0) {
                "Không thể cập nhật số lượng sách khả dụng."
            }

            true
        }
    }

    /**
     * Xác nhận sinh viên đã thanh toán tiền phạt.
     *
     * Chỉ cho phép thanh toán khi:
     * - Phiếu mượn thuộc về sinh viên đang đăng nhập.
     * - Sách đã được trả.
     * - Phiếu có tiền phạt lớn hơn 0.
     * - Tiền phạt chưa được thanh toán.
     */
    suspend fun confirmFinePayment(
        recordId: Int,
        studentId: String
    ): Boolean {
        require(recordId > 0) {
            "Mã bản ghi mượn không hợp lệ."
        }

        val trimmedStudentId = studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên không được để trống."
        }

        return database.withTransaction {
            val record = borrowRecordDao.getBorrowRecordById(recordId)
                ?: return@withTransaction false

            // Kiểm tra quyền sở hữu phiếu mượn.
            if (record.studentId != trimmedStudentId) {
                return@withTransaction false
            }

            // Chỉ thanh toán sau khi đã trả sách.
            if (
                record.returnDate == null ||
                record.status != BorrowStatus.RETURNED
            ) {
                return@withTransaction false
            }

            // Không yêu cầu thanh toán nếu không có tiền phạt.
            if (record.fineAmount <= 0L) {
                return@withTransaction false
            }

            // Không cho phép thanh toán trùng lặp.
            if (record.finePaid) {
                return@withTransaction false
            }

            val paidRecord = record.copy(
                finePaid = true,
                finePaidAt = System.currentTimeMillis()
            )

            borrowRecordDao.updateBorrowRecord(paidRecord) > 0
        }
    }

    /**
     * Theo dõi liên tục lịch sử mượn sách của một sinh viên.
     */
    suspend fun observeBorrowRecordsByStudent(
        studentId: String
    ): Flow<List<BorrowRecordEntity>> {

        val trimmedStudentId = studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên không được để trống."
        }

        // Cập nhật phiếu quá hạn trước khi bắt đầu theo dõi.
        updateOverdueRecords()

        return borrowRecordDao.observeBorrowRecordsByStudent(
            trimmedStudentId
        )
    }

    private fun calculateFine(
        dueDate: Long,
        returnDate: Long
    ): Long {
        val zoneId = ZoneId.systemDefault()

        val dueLocalDate = Instant.ofEpochMilli(dueDate)
            .atZone(zoneId)
            .toLocalDate()

        val returnLocalDate = Instant.ofEpochMilli(returnDate)
            .atZone(zoneId)
            .toLocalDate()

        val overdueDays = ChronoUnit.DAYS.between(
            dueLocalDate,
            returnLocalDate
        ).coerceAtLeast(0)

        return overdueDays * 2_000L
    }
}