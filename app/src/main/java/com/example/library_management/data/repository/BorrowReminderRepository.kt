
package com.example.library_management.data.repository

import androidx.room.withTransaction
import com.example.library_management.data.local.database.LibraryDatabase
import com.example.library_management.data.local.dao.BorrowRecordDao
import com.example.library_management.data.local.dao.NotificationDao
import com.example.library_management.data.local.entity.NotificationEntity
import java.time.LocalDate
import java.time.ZoneId

class BorrowReminderRepository(
    private val borrowRecordDao: BorrowRecordDao,
    private val notificationDao: NotificationDao,
    private val database: LibraryDatabase
) {

    /**
     * Kiểm tra hạn trả và tạo thông báo nhắc hạn.
     * Mỗi loại thông báo chỉ được tạo một lần cho mỗi lượt mượn.
     */
    suspend fun checkAndCreateReminders() {
        val zoneId = ZoneId.systemDefault()
        val today = LocalDate.now(zoneId)

        val todayStartMillis = today
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        database.withTransaction {

            // Cập nhật các phiếu đã quá hạn.
            borrowRecordDao.updateOverdueRecords(todayStartMillis)

            // Lấy các phiếu chưa trả.
            val records = borrowRecordDao.getUnreturnedBorrowRecords()

            records.forEach { record ->

                val dueDate = java.time.Instant
                    .ofEpochMilli(record.dueDate)
                    .atZone(zoneId)
                    .toLocalDate()

                val daysUntilDue = java.time.temporal.ChronoUnit
                    .DAYS
                    .between(today, dueDate)

                when {
                    // Nhắc trước hạn 2 ngày.
                    daysUntilDue == 2L && !record.reminder2DaysSent -> {
                        val updated = borrowRecordDao
                            .markReminder2DaysSent(record.recordId)

                        if (updated > 0) {
                            notificationDao.insertNotification(
                                NotificationEntity(
                                    studentId = record.studentId,
                                    type = "DUE_SOON",
                                    title = "Sắp đến hạn trả sách",
                                    message = "Phiếu mượn #${record.recordId} còn 2 ngày nữa đến hạn trả sách.",
                                    relatedRecordId = record.recordId
                                )
                            )
                        }
                    }

                    // Nhắc trước hạn 1 ngày.
                    daysUntilDue == 1L && !record.reminder1DaySent -> {
                        val updated = borrowRecordDao
                            .markReminder1DaySent(record.recordId)

                        if (updated > 0) {
                            notificationDao.insertNotification(
                                NotificationEntity(
                                    studentId = record.studentId,
                                    type = "DUE_SOON",
                                    title = "Ngày mai đến hạn trả sách",
                                    message = "Phiếu mượn #${record.recordId} sẽ đến hạn trả vào ngày mai.",
                                    relatedRecordId = record.recordId
                                )
                            )
                        }
                    }

                    // Thông báo quá hạn một lần.
                    daysUntilDue < 0 && !record.overdueReminderSent -> {
                        val updated = borrowRecordDao
                            .markOverdueReminderSent(record.recordId)

                        if (updated > 0) {
                            notificationDao.insertNotification(
                                NotificationEntity(
                                    studentId = record.studentId,
                                    type = "OVERDUE",
                                    title = "Sách đã quá hạn trả",
                                    message = "Phiếu mượn #${record.recordId} đã quá hạn trả sách. Vui lòng sớm hoàn trả.",
                                    relatedRecordId = record.recordId
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
