
package com.example.library_management.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.library_management.LibraryManagementApplication
import kotlinx.coroutines.CancellationException

class BorrowReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val application =
                applicationContext as LibraryManagementApplication

            application.appContainer.borrowReminderRepository
                .checkAndCreateReminders()

            Result.success()

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            exception.printStackTrace()
            Result.retry()
        }
    }
}
