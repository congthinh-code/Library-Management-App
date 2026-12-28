
package com.example.library_management

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.library_management.di.AppContainer
import com.example.library_management.worker.BorrowReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class LibraryManagementApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    private val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        appContainer = AppContainer(this)

        // Kiểm tra ngay khi ứng dụng khởi chạy.
        applicationScope.launch {
            try {
                appContainer.borrowReminderRepository
                    .checkAndCreateReminders()
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }

        // Đăng ký kiểm tra nhắc hạn định kỳ.
        scheduleBorrowReminderWork()
    }

    private fun scheduleBorrowReminderWork() {

        val reminderRequest =
            PeriodicWorkRequestBuilder<BorrowReminderWorker>(
                1,
                TimeUnit.DAYS
            ).build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniquePeriodicWork(
                "borrow_reminder_work",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderRequest
            )
    }
}
