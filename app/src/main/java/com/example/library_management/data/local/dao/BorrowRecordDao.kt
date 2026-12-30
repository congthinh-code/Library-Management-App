package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.library_management.data.local.entity.BorrowRecordEntity
import com.example.library_management.data.model.BorrowStatus
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) cho bảng "borrow_records".
 * Cung cấp các thao tác truy vấn và quản lý lịch sử giao dịch mượn/trả sách trong Room Database.
 */
@Dao
interface BorrowRecordDao {

    /**
     * Thêm mới một bản ghi lịch sử mượn sách vào cơ sở dữ liệu.
     * Sử dụng OnConflictStrategy.ABORT để không tự động ghi đè hoặc bỏ qua lỗi khi xảy ra xung đột.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBorrowRecord(record: BorrowRecordEntity): Long

    /**
     * Truy vấn thông tin bản ghi lịch sử mượn dựa trên khóa chính (recordId).
     * Trả về BorrowRecordEntity hoặc null nếu không tìm thấy.
     */
    @Query("SELECT * FROM borrow_records WHERE recordId = :recordId LIMIT 1")
    suspend fun getBorrowRecordById(recordId: Int): BorrowRecordEntity?

    /**
     * Lấy toàn bộ danh sách lịch sử mượn sách có trong cơ sở dữ liệu,
     * sắp xếp theo ngày mượn (borrowDate) giảm dần (mới nhất lên đầu).
     */
    @Query("SELECT * FROM borrow_records ORDER BY borrowDate DESC")
    suspend fun getAllBorrowRecords(): List<BorrowRecordEntity>

    /**
     * Lấy danh sách lịch sử mượn sách của một sinh viên cụ thể dựa trên studentId,
     * sắp xếp theo ngày mượn (borrowDate) giảm dần.
     */
    @Query("SELECT * FROM borrow_records WHERE studentId = :studentId ORDER BY borrowDate DESC")
    suspend fun getBorrowRecordsByStudent(studentId: String): List<BorrowRecordEntity>

    /**
     * Lọc danh sách lịch sử mượn sách theo trạng thái (BorrowStatus).
     */
    @Query("SELECT * FROM borrow_records WHERE status = :status ORDER BY borrowDate DESC")
    suspend fun getBorrowRecordsByStatus(status: BorrowStatus): List<BorrowRecordEntity>

    /**
     * Cập nhật thông tin chi tiết của bản ghi lịch sử mượn sách.
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Update
    suspend fun updateBorrowRecord(record: BorrowRecordEntity): Int

    /**
     * Xóa bản ghi lịch sử mượn sách khỏi cơ sở dữ liệu.
     * Trả về số lượng dòng dữ liệu đã bị xóa (Int).
     */
    @Delete
    suspend fun deleteBorrowRecord(record: BorrowRecordEntity): Int


    /**
     * Tự động chuyển các phiếu đang mượn sang trạng thái quá hạn.
     *
     * Chỉ cập nhật phiếu chưa trả và có hạn trả trước ngày hiện tại.
     *
     * @param todayStartMillis Thời điểm bắt đầu ngày hôm nay (00:00:00).
     */
    @Query("""
        UPDATE borrow_records
        SET status = 'OVERDUE'
        WHERE status = 'BORROWING'
        AND returnDate IS NULL
        AND dueDate < :todayStartMillis
    """)
    suspend fun updateOverdueRecords(todayStartMillis: Long): Int

    /**
     * Theo dõi liên tục danh sách phiếu mượn của một sinh viên.
     * Tự động phát dữ liệu mới khi bảng borrow_records thay đổi.
     */
    @Query("""
    SELECT * FROM borrow_records
    WHERE studentId = :studentId
    ORDER BY borrowDate DESC
""")
    fun observeBorrowRecordsByStudent(
        studentId: String
    ): Flow<List<BorrowRecordEntity>>

    // Đếm phiếu chưa trả của một sinh viên với một đầu sách
    @Query("""
    SELECT COUNT(*) FROM borrow_records
    WHERE studentId = :studentId
    AND bookId = :bookId
    AND returnDate IS NULL
""")
    suspend fun countActiveBorrows(studentId: String, bookId: Int): Int

    // Lấy các lượt mượn chưa trả
    @Query("""
    SELECT * FROM borrow_records
    WHERE returnDate IS NULL
    AND status IN ('BORROWING', 'OVERDUE')
""")
    suspend fun getUnreturnedBorrowRecords(): List<BorrowRecordEntity>

    // Đánh dấu đã gửi nhắc trước hạn 2 ngày
    @Query("""
    UPDATE borrow_records
    SET reminder2DaysSent = 1
    WHERE recordId = :recordId
    AND reminder2DaysSent = 0
""")
    suspend fun markReminder2DaysSent(recordId: Int): Int

    // Đánh dấu đã gửi nhắc trước hạn 1 ngày
    @Query("""
    UPDATE borrow_records
    SET reminder1DaySent = 1
    WHERE recordId = :recordId
    AND reminder1DaySent = 0
""")
    suspend fun markReminder1DaySent(recordId: Int): Int

    // Đánh dấu đã gửi thông báo quá hạn
    @Query("""
    UPDATE borrow_records
    SET overdueReminderSent = 1
    WHERE recordId = :recordId
    AND overdueReminderSent = 0
""")
    suspend fun markOverdueReminderSent(recordId: Int): Int
}