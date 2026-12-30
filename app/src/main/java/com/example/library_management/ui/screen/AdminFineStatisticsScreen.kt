
package com.example.library_management.ui.screen

import com.example.library_management.ui.theme.info
import com.example.library_management.ui.theme.danger
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.BorrowStatus
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import com.example.library_management.ui.viewmodel.UserViewModel
import java.text.NumberFormat
import java.util.Locale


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

    val unpaidFine = records
        .filter { !it.finePaid }
        .sumOf { it.fineAmount }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp)
        ) {

            // Tiêu đề và nút làm mới
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thống kê thư viện",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))


                IconButton(
                    onClick = {
                        bookViewModel.refreshBooks()
                        userViewModel.loadUsers()
                        borrowRecordViewModel.refreshBorrowRecords()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Làm mới",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Nội dung thống kê
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {

                item {
                    Text(
                        text = "Quy mô thư viện",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    StatisticsCard(
                        title = "Tổng số sách",
                        value = totalBooks.toString(),
                        color = MaterialTheme.colorScheme.info
                    )
                }

                item {
                    StatisticsCard(
                        title = "Tổng số sinh viên",
                        value = totalStudents.toString(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    Text(
                        text = "Tình trạng mượn sách",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    StatisticsCard(
                        title = "Số lượt đang mượn",
                        value = borrowingCount.toString(),
                        color = MaterialTheme.colorScheme.info
                    )
                }

                item {
                    StatisticsCard(
                        title = "Số lượt đã trả",
                        value = returnedCount.toString(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    StatisticsCard(
                        title = "Số lượt quá hạn",
                        value = overdueCount.toString(),
                        color = MaterialTheme.colorScheme.danger
                    )
                }

                item {
                    Text(
                        text = "Biểu đồ tình trạng mượn sách",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    BorrowStatusPieChart(
                        borrowingCount = borrowingCount,
                        returnedCount = returnedCount,
                        overdueCount = overdueCount
                    )
                }

                item {
                    Text(
                        text = "Thống kê tiền phạt",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    StatisticsCard(
                        title = "Tổng tiền phạt",
                        value = currencyFormatter.format(totalFine),
                        color = MaterialTheme.colorScheme.danger
                    )
                }

                item {
                    StatisticsCard(
                        title = "Tiền phạt đã thanh toán",
                        value = currencyFormatter.format(paidFine),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    Text(
                        text = "Biểu đồ thanh toán tiền phạt",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    FinePaymentBarChart(
                        paidFine = paidFine,
                        unpaidFine = unpaidFine,
                        paidLabel = currencyFormatter.format(paidFine),
                        unpaidLabel = currencyFormatter.format(unpaidFine)
                    )
                }

                if (borrowUiState.errorMessage != null) {
                    item {
                        Text(
                            text = borrowUiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.danger,
                            fontSize = 13.sp
                        )
                    }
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
            containerColor = MaterialTheme.colorScheme.surface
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


@Composable
private fun BorrowStatusPieChart(
    borrowingCount: Int,
    returnedCount: Int,
    overdueCount: Int
) {
    val configuration = LocalConfiguration.current
    val currentLocale = remember(configuration) {
        Locale.getDefault()
    }
    val chartData = listOf(
        Triple("Đang mượn", borrowingCount, MaterialTheme.colorScheme.info),
        Triple("Đã trả", returnedCount, MaterialTheme.colorScheme.primary),
        Triple("Quá hạn", overdueCount, MaterialTheme.colorScheme.danger)
    )

    val totalCount = chartData.sumOf { it.second }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (totalCount == 0) {
                Text(
                    text = "Chưa có dữ liệu mượn sách để hiển thị biểu đồ.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            } else {
                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        var startAngle = -90f

                        chartData.forEach { (_, count, color) ->
                            if (count > 0) {
                                val sweepAngle =
                                    count.toFloat() / totalCount * 360f

                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height)
                                )

                                startAngle += sweepAngle
                            }
                        }
                    }
                }

                Text(
                    text = "Tổng $totalCount lượt",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                chartData.forEach { (label, count, color) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Canvas(
                                modifier = Modifier.size(12.dp)
                            ) {
                                drawCircle(color = color)
                            }

                            Text(
                                text = label,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "$count lượt (${String.format(
                                currentLocale,
                                "%.1f",
                                count.toFloat() / totalCount * 100
                            )}%)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinePaymentBarChart(
    paidFine: Long,
    unpaidFine: Long,
    paidLabel: String,
    unpaidLabel: String
) {
    val paidColor = MaterialTheme.colorScheme.primary
    val unpaidColor = MaterialTheme.colorScheme.danger

    val safePaidFine = paidFine.coerceAtLeast(0L)
    val safeUnpaidFine = unpaidFine.coerceAtLeast(0L)
    val maxValue = maxOf(safePaidFine, safeUnpaidFine)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (maxValue == 0L) {
                Text(
                    text = "Chưa có dữ liệu tiền phạt để hiển thị biểu đồ.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val chartHeight = size.height - 12.dp.toPx()
                    val barWidth = size.width * 0.22f
                    val baseline = chartHeight

                    // Các đường kẻ ngang
                    for (i in 1..3) {
                        val y = chartHeight * (1f - i / 4f)

                        drawLine(
                            color = Color.LightGray,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Cột tiền đã thanh toán
                    val paidHeight =
                        (safePaidFine.toDouble() / maxValue.toDouble()).toFloat() *
                                chartHeight

                    drawRect(
                        color = paidColor,
                        topLeft = Offset(
                            x = size.width * 0.25f - barWidth / 2,
                            y = baseline - paidHeight
                        ),
                        size = Size(
                            width = barWidth,
                            height = paidHeight
                        )
                    )

                    // Cột tiền chưa thanh toán
                    val unpaidHeight =
                        (safeUnpaidFine.toDouble() / maxValue.toDouble()).toFloat() *
                                chartHeight

                    drawRect(
                        color = unpaidColor,
                        topLeft = Offset(
                            x = size.width * 0.75f - barWidth / 2,
                            y = baseline - unpaidHeight
                        ),
                        size = Size(
                            width = barWidth,
                            height = unpaidHeight
                        )
                    )
                }

                // Chú thích và giá trị
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Canvas(
                                modifier = Modifier.size(10.dp)
                            ) {
                                drawCircle(color = paidColor)
                            }

                            Text(
                                text = "Đã thanh toán",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = paidLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = paidColor
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Canvas(
                                modifier = Modifier.size(10.dp)
                            ) {
                                drawCircle(color = unpaidColor)
                            }

                            Text(
                                text = "Chưa thanh toán",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = unpaidLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = unpaidColor
                        )
                    }
                }
            }
        }
    }
}
