package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho bảng "users" trong Room Database.
 * Quản lý thông tin sinh viên sử dụng ứng dụng thư viện.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val studentId: String,          // Mã số sinh viên - Khóa chính (Primary Key)
    val fullName: String,           // Họ và tên đầy đủ của sinh viên
    val email: String,              // Email trường cấp
    val faculty: String,            // Khoa / Viện trực thuộc
    val className: String,          // Lớp hành chính của sinh viên
    val avatarUrl: String?          // Đường dẫn/URL ảnh đại diện (có thể null)
)