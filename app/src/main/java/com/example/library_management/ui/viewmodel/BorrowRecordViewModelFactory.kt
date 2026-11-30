package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.library_management.data.repository.BorrowRecordRepository

/**
 * Factory khởi tạo BorrowRecordViewModel có truyền BorrowRecordRepository qua constructor.
 */
class BorrowRecordViewModelFactory(
    private val borrowRecordRepository: BorrowRecordRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BorrowRecordViewModel::class.java)) {
            return BorrowRecordViewModel(borrowRecordRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}