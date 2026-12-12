
package com.example.library_management

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.library_management.data.repository.AuthRepository
import com.example.library_management.ui.components.*
import com.example.library_management.ui.screen.*
import com.example.library_management.ui.theme.LibraryManagementTheme
import com.example.library_management.ui.viewmodel.AuthViewModel
import com.example.library_management.ui.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer =
            (application as LibraryManagementApplication).appContainer

        setContent {
            LibraryManagementTheme {

                // ViewModel xác thực tài khoản
                val authViewModel: AuthViewModel = viewModel(
                    factory = appContainer.authViewModelFactory
                )

                val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

                // Lưu tài khoản vào biến cục bộ để tránh lỗi Smart cast
                val currentAccount = authUiState.currentAccount

                // Kiểm tra trạng thái tài khoản khi mở ứng dụng
                LaunchedEffect(Unit) {
                    authViewModel.checkInitialSetup()
                }

                // ViewModel quản lý sinh viên dành cho Admin
                val userViewModel: UserViewModel = viewModel(
                    factory = appContainer.userViewModelFactory
                )

                // Trạng thái điều hướng của Student
                var selectedTab by remember {
                    mutableIntStateOf(0)
                }

                // Trạng thái điều hướng của Admin
                var selectedAdminTab by remember {
                    mutableIntStateOf(0)
                }

                var showFavoriteScreen by remember {
                    mutableStateOf(false)
                }

                // Reset điều hướng khi tài khoản thay đổi hoặc đăng xuất
                LaunchedEffect(currentAccount) {
                    selectedTab = 0
                    selectedAdminTab = 0
                    showFavoriteScreen = false
                }

                when {

                    // 1. Đang kiểm tra cơ sở dữ liệu
                    !authUiState.isSetupChecked -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    // 2. Chưa có tài khoản Admin
                    authUiState.isSetupRequired -> {
                        InitialSetupScreen(
                            authViewModel = authViewModel
                        )
                    }

                    // 3. Chưa đăng nhập
                    currentAccount == null -> {
                        LoginScreen(
                            authViewModel = authViewModel
                        )
                    }

                    // 4. Tài khoản Admin
                    currentAccount.role == AuthRepository.ROLE_ADMIN -> {

                        Scaffold(
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {

                                // Thanh tiêu đề khu vực quản trị
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = 16.dp,
                                            vertical = 8.dp
                                        ),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Column {
                                        Text(
                                            text = "Quản trị thư viện",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = "Tài khoản: ${currentAccount.username}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            authViewModel.logout()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = null
                                        )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Text("Đăng xuất")
                                    }
                                }

                                // Các tab quản lý
                                TabRow(
                                    selectedTabIndex = selectedAdminTab,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ) {

                                    Tab(
                                        selected = selectedAdminTab == 0,
                                        onClick = {
                                            selectedAdminTab = 0
                                        },
                                        text = {
                                            Text("Quản lý sách")
                                        }
                                    )

                                    Tab(
                                        selected = selectedAdminTab == 1,
                                        onClick = {
                                            selectedAdminTab = 1
                                        },
                                        text = {
                                            Text("Quản lý thể loại")
                                        }
                                    )

                                    Tab(
                                        selected = selectedAdminTab == 2,
                                        onClick = {
                                            selectedAdminTab = 2
                                        },
                                        text = {
                                            Text("Quản lý sinh viên")
                                        }
                                    )
                                }

                                // Nội dung từng tab Admin
                                when (selectedAdminTab) {

                                    0 -> AdminBookScreen(
                                        modifier = Modifier.weight(1f)
                                    )

                                    1 -> AdminCategoryScreen(
                                        modifier = Modifier.weight(1f)
                                    )

                                    2 -> AdminUserScreen(
                                        userViewModel = userViewModel
                                    )
                                }
                            }
                        }
                    }

                    // 5. Tài khoản Student
                    currentAccount.role == AuthRepository.ROLE_STUDENT -> {

                        val studentId = currentAccount.studentId

                        if (studentId.isNullOrBlank()) {

                            // Tài khoản chưa liên kết sinh viên
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        "Tài khoản chưa được liên kết với sinh viên."
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            authViewModel.logout()
                                        }
                                    ) {
                                        Text("Đăng xuất")
                                    }
                                }
                            }

                        } else {

                            Scaffold(
                                modifier = Modifier.fillMaxSize(),

                                // Thanh điều hướng phía dưới
                                bottomBar = {
                                    if (!showFavoriteScreen) {

                                        Column {

                                            if (selectedTab == 0) {
                                                ReadingBar(
                                                    bookTitle = "Clean Code",
                                                    progress = "68%",
                                                    onClick = {
                                                        // Xử lý tiếp tục đọc sau
                                                    }
                                                )
                                            }

                                            AppBottomNavigation(
                                                selectedTab = selectedTab,
                                                onTabSelected = {
                                                    selectedTab = it
                                                    showFavoriteScreen = false
                                                }
                                            )
                                        }
                                    }
                                }

                            ) { innerPadding ->

                                when (selectedTab) {

                                    // Trang chủ
                                    0 -> HomeScreen(
                                        studentId = studentId,
                                        modifier = Modifier.padding(innerPadding)
                                    )

                                    // Tìm kiếm
                                    1 -> SearchScreen(
                                        modifier = Modifier.padding(innerPadding)
                                    )

                                    // Lịch sử mượn sách
                                    2 -> HistoryScreen(
                                        studentId = studentId,
                                        modifier = Modifier.padding(innerPadding)
                                    )

                                    // Cá nhân và yêu thích
                                    3 -> {

                                        if (showFavoriteScreen) {

                                            FavoriteScreen(
                                                studentId = studentId,
                                                onBackClick = {
                                                    showFavoriteScreen = false
                                                },
                                                modifier = Modifier.padding(innerPadding)
                                            )

                                        } else {

                                            PersonalScreen(
                                                studentId = studentId,

                                                onHistoryClick = {
                                                    selectedTab = 2
                                                },

                                                onFavoriteClick = {
                                                    showFavoriteScreen = true
                                                },

                                                onLogoutClick = {
                                                    authViewModel.logout()
                                                },

                                                modifier = Modifier.padding(innerPadding)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Vai trò không hợp lệ
                    else -> {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text("Vai trò tài khoản không hợp lệ.")

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        authViewModel.logout()
                                    }
                                ) {
                                    Text("Quay lại đăng nhập")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Thanh hiển thị sách đang đọc
@Composable
fun ReadingBar(
    bookTitle: String,
    progress: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFE8F5E9),
        tonalElevation = 2.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF006C45)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = "Đang đọc dở",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = bookTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF006C45)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = progress,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C19)
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF006C45)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
