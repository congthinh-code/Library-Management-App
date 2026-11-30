package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.library_management.data.model.BorrowStatus

/**
 * Entity đại diện cho bảng "borrow_records" trong Room Database.
 * Quản lý lịch sử giao dịch mượn và trả sách của sinh viên.
 */
@Entity(
    tableName = "borrow_records",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.RESTRICT // Bảo vệ dữ liệu, không cho phép xóa sinh viên khi còn lịch sử mượn
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.RESTRICT // Bảo vệ dữ liệu, không cho phép xóa sách đang có phiếu mượn
        )
    ],
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["bookId"])
    ]
)
data class BorrowRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,          // Mã phiếu mượn tự tăng - Khóa chính
    val studentId: String,          // Khóa ngoại liên kết UserEntity.studentId
    val bookId: Int,                // Khóa ngoại liên kết BookEntity.bookId
    val borrowDate: Long,           // Ngày mượn (Lưu dưới dạng Timestamp Long)
    val dueDate: Long,              // Hạn trả (Lưu dưới dạng Timestamp Long)
    val returnDate: Long?,          // Ngày trả thực tế (Timestamp Long, cho phép null nếu chưa trả)
    val status: BorrowStatus        // Trạng thái mượn (Sử dụng enum BorrowStatus sẵn có)
)