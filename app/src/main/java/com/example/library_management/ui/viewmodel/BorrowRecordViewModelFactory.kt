
package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.library_management.data.repository.BorrowRecordRepository
import com.example.library_management.data.repository.NotificationRepository

/**
 * Factory khởi tạo BorrowRecordViewModel
 * với BorrowRecordRepository và NotificationRepository.
 */
class BorrowRecordViewModelFactory(
    private val borrowRecordRepository: BorrowRecordRepository,
    private val notificationRepository: NotificationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BorrowRecordViewModel::class.java)) {
            return BorrowRecordViewModel(
                borrowRecordRepository,
                notificationRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
