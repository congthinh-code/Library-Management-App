package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho bảng "books" trong Room Database.
 * Quản lý thông tin đầu sách và số lượng tồn kho của thư viện.
 */
@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT // Không cho phép xóa danh mục nếu vẫn còn sách thuộc danh mục đó
        )
    ],
    indices = [Index(value = ["categoryId"])] // Tạo chỉ mục cho khóa ngoại categoryId để tối ưu hiệu năng truy vấn
)
data class BookEntity(
    @PrimaryKey
    val bookId: Int,                // Khóa chính, giữ kiểu Int khớp với Book.id hiện tại[cite: 1]
    val categoryId: Int,            // Khóa ngoại liên kết với CategoryEntity.categoryId
    val title: String,              // Tên sách
    val author: String,             // Tác giả
    val publisher: String?,         // Nhà xuất bản (nullable)
    val publishYear: Int?,          // Năm xuất bản (nullable)
    val description: String,        // Mô tả chi tiết / tóm tắt nội dung sách
    val coverImage: String?,        // Đường dẫn ảnh bìa (nullable)
    val totalQuantity: Int,         // Tổng số lượng bản sách thư viện sở hữu
    val availableQuantity: Int      // Số lượng bản sách hiện còn có thể cho mượn
)