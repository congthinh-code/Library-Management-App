package com.example.library_management.ui.screen

import com.example.library_management.ui.theme.danger
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.example.library_management.ui.components.HomeHeader
import com.example.library_management.data.model.BorrowStatus
import com.example.library_management.data.model.BorrowHistory
import com.example.library_management.ui.components.HistoryItemCard
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import com.example.library_management.ui.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    studentId: String,
    modifier: Modifier = Modifier,
    unreadCount: Int = 0,
    onNotificationClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val borrowRecordViewModel: BorrowRecordViewModel = viewModel(
        factory = appContainer.borrowRecordViewModelFactory
    )

    val bookViewModel: BookViewModel = viewModel(
        factory = appContainer.bookViewModelFactory
    )

    val userViewModel: UserViewModel = viewModel(
        factory = appContainer.userViewModelFactory
    )

    LaunchedEffect(studentId) {
        userViewModel.getUserById(studentId)
        borrowRecordViewModel.observeStudentStats(studentId)
    }

    val userUiState by userViewModel.uiState.collectAsState()

    val borrowRecordUiState by borrowRecordViewModel.uiState.collectAsState()
    val bookUiState by bookViewModel.uiState.collectAsState()

    LaunchedEffect(borrowRecordUiState.studentBorrowRecords) {
        bookViewModel.refreshBooks()
    }

    // Báo kết quả trả sách và thanh toán tiền phạt.
    LaunchedEffect(
        borrowRecordUiState.successMessage,
        borrowRecordUiState.errorMessage
    ) {
        val message = borrowRecordUiState.successMessage
            ?: borrowRecordUiState.errorMessage

        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            borrowRecordViewModel.clearMessage()
            borrowRecordViewModel.clearError()
        }
    }

    var selectedFilter by remember {
        mutableStateOf("Tất cả")
    }

    val filters = listOf("Tất cả", "Đang mượn", "Đã trả", "Quá hạn")

    // Chỉ lấy lịch sử của sinh viên đang đăng nhập
    val studentBorrowRecords = borrowRecordUiState.studentBorrowRecords.filter {
        it.studentId == studentId
    }

    // Chuyển đổi timestamp thành ngày/tháng/năm
    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    }

    // Chuyển dữ liệu Room thành BorrowHistory để tái sử dụng giao diện
    val histories = studentBorrowRecords.map { record ->
        BorrowHistory(
            id = record.recordId,
            bookId = record.bookId,
            borrowDate = dateFormatter.format(Date(record.borrowDate)),
            dueDate = dateFormatter.format(Date(record.dueDate)),
            returnDate = record.returnDate?.let {
                dateFormatter.format(Date(it))
            },
            status = record.status
        )
    }

    // Lọc lịch sử theo trạng thái
    val filteredHistories = histories.filter { history ->
        when (selectedFilter) {
            "Đang mượn" -> history.status == BorrowStatus.BORROWING
            "Đã trả" -> history.status == BorrowStatus.RETURNED
            "Quá hạn" -> history.status == BorrowStatus.OVERDUE
            else -> true
        }
    }

    var recordToReturn by remember {
        mutableStateOf<Int?>(null)
    }

    var recordToPay by remember {
        mutableStateOf<Int?>(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // Nền sáng xám rất nhạt theo thiết kế Stitch
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Header ứng dụng
            item {
                HomeHeader(
                    subtitle = "Lịch Sử Mượn Sách",
                    avatarUrl = userUiState.selectedUser
                        ?.takeIf { it.studentId == studentId }
                        ?.avatarUrl,
                    unreadCount = unreadCount,
                    onNotificationClick = onNotificationClick
                )
            }

            // Tiêu đề & Subtitle
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Lịch sử mượn sách",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Theo dõi các sách bạn đã và đang mượn",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            // Bộ lọc trạng thái dạng chip (Hỗ trợ cuộn ngang nếu màn hình hẹp)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        val isSelected = filter == selectedFilter
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(text = filter, fontSize = 13.sp)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF006C45),
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) Color.Transparent else Color.LightGray
                            )
                        )
                    }
                }
            }

            // Danh sách lịch sử mượn sách
            items(filteredHistories) { history ->
                val book = bookUiState.allBooks.firstOrNull {
                    it.id == history.bookId
                }

                HistoryItemCard(
                    history = history,
                    bookTitle = book?.title ?: "Sách không xác định",
                    bookAuthor = book?.author ?: "Tác giả không rõ",
                    onReturnBook = if (
                        history.status == BorrowStatus.BORROWING ||
                        history.status == BorrowStatus.OVERDUE
                    ) {
                        { recordToReturn = history.id }
                    } else null
                )

// Thông tin tiền phạt của phiếu đã trả.
                val borrowRecord = studentBorrowRecords.find {
                    it.recordId == history.id
                }

                if (
                    borrowRecord != null &&
                    borrowRecord.status == BorrowStatus.RETURNED
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 1.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Thông tin tiền phạt",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Số tiền:",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = currencyFormatter.format(
                                        borrowRecord.fineAmount
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (borrowRecord.fineAmount > 0L) {
                                        MaterialTheme.colorScheme.danger
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    fontSize = 14.sp
                                )
                            }

                            if (borrowRecord.fineAmount <= 0L) {
                                Text(
                                    text = "Không phát sinh tiền phạt.",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 13.sp
                                )
                            } else if (borrowRecord.finePaid) {
                                Text(
                                    text = "Đã thanh toán",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )

                                borrowRecord.finePaidAt?.let { paidAt ->
                                    Text(
                                        text = "Thời gian: ${
                                            dateFormatter.format(Date(paidAt))
                                        }",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = "Chưa thanh toán",
                                    color = MaterialTheme.colorScheme.danger,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )

                                Button(
                                    onClick = {
                                        recordToPay = borrowRecord.recordId
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Xác nhận thanh toán")
                                }
                            }
                        }
                    }
                }
            }

            // Trạng thái nếu không có kết quả lọc
            if (filteredHistories.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Không có lịch sử mượn sách nào phù hợp",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
    recordToReturn?.let { recordId ->
        AlertDialog(
            onDismissRequest = {
                recordToReturn = null
            },
            title = {
                Text("Xác nhận trả sách")
            },
            text = {
                Text("Bạn có chắc chắn muốn trả cuốn sách này không?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        borrowRecordViewModel.returnBook(recordId, studentId)
                        recordToReturn = null
                    }
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        recordToReturn = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    recordToPay?.let { recordId ->
        AlertDialog(
            onDismissRequest = {
                recordToPay = null
            },
            title = {
                Text("Xác nhận thanh toán")
            },
            text = {
                Text("Bạn xác nhận đã thanh toán tiền phạt của phiếu mượn này?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        borrowRecordViewModel.confirmFinePayment(
                            recordId = recordId,
                            studentId = studentId
                        )
                        recordToPay = null
                    }
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        recordToPay = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}