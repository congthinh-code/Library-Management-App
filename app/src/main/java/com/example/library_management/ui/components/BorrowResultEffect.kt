package com.example.library_management.ui.components

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.library_management.ui.viewmodel.BorrowRecordUiState

/**
 * Báo kết quả mượn sách, dùng chung cho Trang chủ, Tìm kiếm và Yêu thích.
 */
@Composable
fun BorrowResultEffect(
    uiState: BorrowRecordUiState,
    onSuccess: () -> Unit,
    onHandled: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(uiState.borrowActionResult) {
        val isSuccess = uiState.borrowActionResult ?: return@LaunchedEffect

        val message = if (isSuccess) {
            "Mượn sách thành công!"
        } else {
            uiState.errorMessage ?: "Mượn sách thất bại!"
        }

        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

        if (isSuccess) {
            onSuccess()
        }

        onHandled()
    }
}
