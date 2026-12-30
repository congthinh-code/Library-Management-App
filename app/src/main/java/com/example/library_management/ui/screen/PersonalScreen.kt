package com.example.library_management.ui.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.foundation.clickable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.ui.components.*
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.ui.viewmodel.UserViewModel
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel

@Composable
fun PersonalScreen(
    studentId: String,
    themeMode: String = "system",
    onThemeModeChange: (String) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    unreadCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val userViewModel: UserViewModel = viewModel(
        factory = appContainer.userViewModelFactory
    )

    val borrowRecordViewModel: BorrowRecordViewModel = viewModel(
        factory = appContainer.borrowRecordViewModelFactory
    )

    val borrowRecordUiState by borrowRecordViewModel.uiState.collectAsState()

    val userUiState by userViewModel.uiState.collectAsState()

    var showSettingsDialog by remember {
        mutableStateOf(false)
    }

    var showEditProfileDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(studentId) {
        userViewModel.getUserById(studentId)
        borrowRecordViewModel.observeStudentStats(studentId)
    }

    // Không dùng hồ sơ của tài khoản đăng nhập trước.
    val currentUser = userUiState.selectedUser
        ?.takeIf { it.studentId == studentId }

    var isSavingProfile by remember {
        mutableStateOf(false)
    }

    // Báo kết quả lưu hồ sơ vì hộp thoại đã đóng trước khi database cập nhật xong.
    LaunchedEffect(
        isSavingProfile,
        userUiState.successMessage,
        userUiState.errorMessage
    ) {
        val message = userUiState.successMessage ?: userUiState.errorMessage

        if (isSavingProfile && message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            userViewModel.clearMessage()
            userViewModel.clearError()
            isSavingProfile = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
        ) {
            // 1. Header ứng dụng
            item {
                HomeHeader(
                    subtitle = "Cá Nhân",
                    avatarUrl = currentUser?.avatarUrl,
                    unreadCount = unreadCount,
                    onNotificationClick = onNotificationClick
                )
            }

            // 2. Tiêu đề & Subtitle
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Cá nhân",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Quản lý thông tin tài khoản của bạn",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            // 3. Thẻ thông tin cá nhân
            item {
                ProfileHeaderCard(
                    name = currentUser?.fullName ?: "Đang tải thông tin...",
                    email = currentUser?.email ?: "",
                    memberId = currentUser?.studentId ?: studentId,
                    avatarUrl = currentUser?.avatarUrl,
                    onEditProfileClick = {
                        if (currentUser != null) {
                            showEditProfileDialog = true
                        }
                    }
                )
            }

            // 4. Thống kê thư viện
            item {
                LibraryStatsCard(
                    borrowedCount = borrowRecordUiState.borrowedCount,
                    borrowingCount = borrowRecordUiState.borrowingCount,
                    readCount = borrowRecordUiState.readCount
                )
            }

            // 5. Danh sách 5 chức năng
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 16.dp)
                    ) {
                        SettingMenuItem(
                            icon = Icons.Default.PersonOutline,
                            title = "Thông tin cá nhân",
                            subtitle = "Cập nhật chi tiết tài khoản",
                            onClick = {}
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )
                        SettingMenuItem(
                            icon = Icons.Default.History,
                            title = "Lịch sử mượn sách",
                            subtitle = "Xem lại sách đã và đang mượn",
                            onClick = onHistoryClick // Kích hoạt callback chuyển tab sang Lịch sử
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )
                        SettingMenuItem(
                            icon = Icons.Default.FavoriteBorder,
                            title = "Sách yêu thích",
                            subtitle = "Danh sách sách đã lưu",
                            onClick = onFavoriteClick
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )
                        SettingMenuItem(
                            icon = Icons.Default.Settings,
                            title = "Cài đặt",
                            subtitle = "Tùy chỉnh giao diện ứng dụng",
                            onClick = {
                                showSettingsDialog = true
                            }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )
                        SettingMenuItem(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "Trợ giúp và hỗ trợ",
                            subtitle = "Câu hỏi thường gặp và liên hệ",
                            onClick = {}
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 1.dp
                        )

//                        SettingMenuItem(
//                            icon = Icons.Default.AdminPanelSettings,
//                            title = "Quản trị thư viện",
//                            subtitle = "Quản lý sách và dữ liệu thư viện",
//                            onClick = onAdminClick
//                        )
                    }
                }
            }

            // 7. Nút Đăng xuất tài khoản
            item {
                OutlinedButton(
                    onClick = onLogoutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đăng xuất tài khoản",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // 8. Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Thư Viện Số Quốc Gia",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Phiên bản ứng dụng 2.4.0",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
        // Hộp thoại cài đặt giao diện
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSettingsDialog = false
                },
                title = {
                    Text(
                        text = "Cài đặt giao diện",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Chọn chế độ hiển thị",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val themeOptions = listOf(
                            "system" to "Theo hệ thống",
                            "light" to "Giao diện sáng",
                            "dark" to "Giao diện tối"
                        )

                        themeOptions.forEach { (value, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onThemeModeChange(value)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = themeMode == value,
                                    onClick = {
                                        onThemeModeChange(value)
                                    }
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSettingsDialog = false
                        }
                    ) {
                        Text("Hoàn tất")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showSettingsDialog = false
                        }
                    ) {
                        Text("Đóng")
                    }
                }
            )
        }
    }


    if (showEditProfileDialog && currentUser != null) {
        EditProfileDialog(
            user = currentUser,
            isLoading = userUiState.isLoading,
            onDismiss = {
                showEditProfileDialog = false
            },
            onSave = { updatedUser ->
                userViewModel.updateUser(updatedUser)
                isSavingProfile = true
            }
        )
    }

}