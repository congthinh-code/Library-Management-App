
package com.example.library_management.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.BorrowStatus
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import com.example.library_management.ui.viewmodel.UserViewModel
import java.text.NumberFormat
import java.util.Locale

private val LibraryGreen = Color(0xFF006C45)
private val FineRed = Color(0xFFD32F2F)

@Composable
fun AdminFineStatisticsScreen(
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val bookViewModel: BookViewModel = viewModel(
        factory = appContainer.bookViewModelFactory
    )

    val userViewModel: UserViewModel = viewModel(
        factory = appContainer.userViewModelFactory
    )

    val borrowRecordViewModel: BorrowRecordViewModel = viewModel(
        factory = appContainer.borrowRecordViewModelFactory
    )

    val bookUiState by bookViewModel.uiState.collectAsStateWithLifecycle()
    val userUiState by userViewModel.uiState.collectAsStateWithLifecycle()
    val borrowUiState by borrowRecordViewModel.uiState.collectAsStateWithLifecycle()

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    }

    val records = borrowUiState.borrowRecords

    // Quy mô thư viện
    val totalBooks = bookUiState.allBooks.size
    val totalStudents = userUiState.users.size

    // Tình trạng mượn sách
    val borrowingCount = records.count {
        it.status == BorrowStatus.BORROWING
    }

    val returnedCount = records.count {
        it.status == BorrowStatus.RETURNED
    }

    val overdueCount = records.count {
        it.status == BorrowStatus.OVERDUE
    }

    // Thống kê tiền phạt
    val totalFine = records.sumOf {
        it.fineAmount
    }

    val paidFine = records
        .filter { it.finePaid }
        .sumOf { it.fineAmount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Thống kê thư viện",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = {
                    bookViewModel.refreshBooks()
                    userViewModel.loadUsers()
                    borrowRecordViewModel.refreshBorrowRecords()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Làm mới"
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Text(
                    text = "Quy mô thư viện",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                StatisticsCard(
                    title = "Tổng số sách",
                    value = totalBooks.toString(),
                    color = Color(0xFF1565C0)
                )
            }

            item {
                StatisticsCard(
                    title = "Tổng số sinh viên",
                    value = totalStudents.toString(),
                    color = LibraryGreen
                )
            }

            item {
                Text(
                    text = "Tình trạng mượn sách",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                StatisticsCard(
                    title = "Số lượt đang mượn",
                    value = borrowingCount.toString(),
                    color = Color(0xFF1565C0)
                )
            }

            item {
                StatisticsCard(
                    title = "Số lượt đã trả",
                    value = returnedCount.toString(),
                    color = LibraryGreen
                )
            }

            item {
                StatisticsCard(
                    title = "Số lượt quá hạn",
                    value = overdueCount.toString(),
                    color = FineRed
                )
            }

            item {
                Text(
                    text = "Thống kê tiền phạt",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                StatisticsCard(
                    title = "Tổng tiền phạt",
                    value = currencyFormatter.format(totalFine),
                    color = FineRed
                )
            }

            item {
                StatisticsCard(
                    title = "Tiền phạt đã thanh toán",
                    value = currencyFormatter.format(paidFine),
                    color = LibraryGreen
                )
            }

            if (borrowUiState.errorMessage != null) {
                item {
                    Text(
                        text = borrowUiState.errorMessage!!,
                        color = FineRed,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticsCard(
    title: String,
    value: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = Color.Gray,
                fontSize = 14.sp
            )

            Text(
                text = value,
                color = color,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
