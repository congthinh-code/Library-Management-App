
package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity đại diện cho bảng accounts.
 *
 * Lưu thông tin đăng nhập và vai trò của người dùng.
 * Không lưu mật khẩu dạng văn bản thuần.
 */
@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["studentId"], unique = true)
    ]
)
data class AccountEntity(

    // Tên đăng nhập, đồng thời là khóa chính
    @PrimaryKey
    val username: String,

    // Mật khẩu đã được băm
    val passwordHash: String,

    // Salt dùng để băm mật khẩu
    val salt: String,

    // Vai trò: ADMIN hoặc STUDENT
    val role: String,

    // Mã sinh viên, null nếu là tài khoản Admin
    val studentId: String? = null,

    // Trạng thái hoạt động của tài khoản
    val isActive: Boolean = true
)
