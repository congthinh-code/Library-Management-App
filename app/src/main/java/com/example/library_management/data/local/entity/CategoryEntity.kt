package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho bảng "categories" trong Room Database.
 * Quản lý danh mục sách của thư viện trường đại học.
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)] // Đảm bảo tên danh mục là duy nhất, không trùng lặp
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val categoryId: Int = 0,        // Mã danh mục tự tăng - Khóa chính (Primary Key)
    val name: String,               // Tên danh mục (ví dụ: Lập trình, Java, Thuật toán...)
    val description: String?        // Mô tả chi tiết về danh mục (có thể null)
)