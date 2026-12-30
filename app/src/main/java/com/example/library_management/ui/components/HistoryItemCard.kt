package com.example.library_management.ui.components

import com.example.library_management.ui.theme.danger
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.library_management.data.model.BorrowHistory
import com.example.library_management.data.model.BorrowStatus

@Composable
fun HistoryItemCard(
    history: BorrowHistory,
    bookTitle: String = "Sách không xác định",
    bookAuthor: String = "Tác giả không rõ",
    modifier: Modifier = Modifier,
    onReturnBook: (() -> Unit)? = null
) {

    val (statusText, statusBgColor, statusTextColor, statusIcon) = when (history.status) {
        BorrowStatus.BORROWING -> Quad(
            "Đang mượn",
            Color(0xFFE8F5E9),
            Color(0xFF006C45),
            Icons.Default.Schedule
        )
        BorrowStatus.RETURNED -> Quad(
            "Đã trả",
            Color(0xFFE8F5E9),
            Color(0xFF006C45),
            Icons.Default.CheckCircle
        )
        BorrowStatus.OVERDUE -> Quad(
            "Quá hạn",
            Color(0xFFFFEBEE),
            Color(0xFFD32F2F),
            Icons.Default.Error
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tiêu đề sách và Badge trạng thái
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bookTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = statusBgColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusTextColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusTextColor
                        )
                    }
                }
            }

            // Tác giả kèm icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Create,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = bookAuthor,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            // Khung chứa thông tin ngày tháng
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ngày mượn
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Column {
                            Text(
                                text = if (history.status == BorrowStatus.RETURNED) "Mượn" else "Ngày mượn",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = history.borrowDate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Hạn trả
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (history.status == BorrowStatus.OVERDUE) MaterialTheme.colorScheme.danger else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Column {
                            Text(
                                text = if (history.status == BorrowStatus.OVERDUE) "Hạn trả (Trễ)" else if (history.status == BorrowStatus.RETURNED) "Hạn" else "Hạn trả",
                                fontSize = 10.sp,
                                color = if (history.status == BorrowStatus.OVERDUE) MaterialTheme.colorScheme.danger else Color.Gray
                            )
                            Text(
                                text = history.dueDate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (history.status == BorrowStatus.OVERDUE) MaterialTheme.colorScheme.danger else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Ngày trả thực tế (nếu có)
                    if (!history.returnDate.isNullOrEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Column {
                                Text(
                                    text = "Đã trả",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = history.returnDate,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            if (
                onReturnBook != null &&
                (history.status == BorrowStatus.BORROWING ||
                        history.status == BorrowStatus.OVERDUE)
            ) {
                Button(
                    onClick = onReturnBook,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("Trả sách")
                }
            }
        }
    }
}

data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)