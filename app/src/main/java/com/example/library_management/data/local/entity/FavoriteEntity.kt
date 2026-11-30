package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity đại diện cho bảng "favorites" trong Room Database.
 * Quản lý danh sách sách yêu thích của sinh viên thông qua bảng trung gian (quan hệ nhiều - nhiều).
 */
@Entity(
    tableName = "favorites",
    primaryKeys = ["studentId", "bookId"], // Khóa chính kép (Composite Primary Key)
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE // Xóa sinh viên sẽ tự động xóa các mục yêu thích tương ứng
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE // Xóa sách sẽ tự động xóa các mục yêu thích tương ứng
        )
    ],
    indices = [
        Index(value = ["bookId"]) // Tạo chỉ mục cho bookId để tối ưu hiệu năng truy vấn theo sách
    ]
)
data class FavoriteEntity(
    val studentId: String,          // Khóa ngoại liên kết UserEntity.studentId (Đồng thời là một phần của khóa chính kép)
    val bookId: Int,                // Khóa ngoại liên kết BookEntity.bookId (Đồng thời là một phần của khóa chính kép)
    val addedAt: Long               // Thời điểm thêm sách vào danh sách yêu thích (Lưu dưới dạng Timestamp Long)
)