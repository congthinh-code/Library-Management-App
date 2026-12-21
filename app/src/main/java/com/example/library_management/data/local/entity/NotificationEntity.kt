
package com.example.library_management.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["studentId"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["studentId", "isRead"]),
        Index(value = ["studentId", "relatedRecordId"])
    ]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val notificationId: Int = 0,

    val studentId: String,

    // BORROW, RETURN, DUE_SOON, OVERDUE
    val type: String,

    val title: String,

    val message: String,

    // Thời điểm tạo thông báo
    val createdAt: Long = System.currentTimeMillis(),

    // Trạng thái đã đọc
    val isRead: Boolean = false,

    // Mã phiếu mượn liên quan, có thể null
    val relatedRecordId: Int? = null
)
