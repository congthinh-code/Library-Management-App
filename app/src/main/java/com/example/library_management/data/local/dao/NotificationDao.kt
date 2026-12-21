
package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.library_management.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    // Lấy danh sách thông báo của một sinh viên
    @Query("""
        SELECT * FROM notifications
        WHERE studentId = :studentId
        ORDER BY createdAt DESC
    """)
    fun getNotificationsByStudent(
        studentId: String
    ): Flow<List<NotificationEntity>>

    // Đếm số thông báo chưa đọc
    @Query("""
        SELECT COUNT(*) FROM notifications
        WHERE studentId = :studentId
        AND isRead = 0
    """)
    fun getUnreadCount(
        studentId: String
    ): Flow<Int>

    // Thêm thông báo mới
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(
        notification: NotificationEntity
    ): Long

    // Đánh dấu một thông báo đã đọc
    @Query("""
        UPDATE notifications
        SET isRead = 1
        WHERE notificationId = :notificationId
        AND studentId = :studentId
    """)
    suspend fun markAsRead(
        notificationId: Int,
        studentId: String
    )

    // Đánh dấu tất cả thông báo đã đọc
    @Query("""
        UPDATE notifications
        SET isRead = 1
        WHERE studentId = :studentId
        AND isRead = 0
    """)
    suspend fun markAllAsRead(
        studentId: String
    )

    // Xóa một thông báo
    @Query("""
        DELETE FROM notifications
        WHERE notificationId = :notificationId
        AND studentId = :studentId
    """)
    suspend fun deleteNotification(
        notificationId: Int,
        studentId: String
    )
}
