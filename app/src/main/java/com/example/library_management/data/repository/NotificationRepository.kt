
package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.NotificationDao
import com.example.library_management.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

class NotificationRepository(
    private val notificationDao: NotificationDao
) {

    // Lấy danh sách thông báo của sinh viên
    fun getNotificationsByStudent(
        studentId: String
    ): Flow<List<NotificationEntity>> {
        return notificationDao.getNotificationsByStudent(studentId)
    }

    // Lấy số lượng thông báo chưa đọc
    fun getUnreadCount(
        studentId: String
    ): Flow<Int> {
        return notificationDao.getUnreadCount(studentId)
    }

    // Thêm thông báo mới
    suspend fun insertNotification(
        notification: NotificationEntity
    ): Long {
        return notificationDao.insertNotification(notification)
    }

    // Đánh dấu một thông báo đã đọc
    suspend fun markAsRead(
        notificationId: Int,
        studentId: String
    ) {
        notificationDao.markAsRead(notificationId, studentId)
    }

    // Đánh dấu tất cả thông báo đã đọc
    suspend fun markAllAsRead(
        studentId: String
    ) {
        notificationDao.markAllAsRead(studentId)
    }

    // Xóa một thông báo
    suspend fun deleteNotification(
        notificationId: Int,
        studentId: String
    ) {
        notificationDao.deleteNotification(notificationId, studentId)
    }
}
