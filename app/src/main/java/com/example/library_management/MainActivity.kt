
package com.example.library_management

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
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
import com.example.library_management.ui.viewmodel.BookAssistantViewModel
import com.example.library_management.ui.viewmodel.NotificationViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer =
            (application as LibraryManagementApplication).appContainer

        setContent {
            // Lưu và đọc chế độ giao diện
            val preferences = remember {
                getSharedPreferences("app_settings", MODE_PRIVATE)
            }

            var themeMode by remember {
                mutableStateOf(
                    preferences.getString("theme_mode", "system") ?: "system"
                )
            }

            // Xác định giao diện sáng hoặc tối
            val isDarkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            // Màu biểu tượng thanh hệ thống theo giao diện đang chọn trong ứng dụng
            LaunchedEffect(isDarkTheme) {
                val barStyle = SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ) { isDarkTheme }

                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            LibraryManagementTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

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
                    var selectedTab by rememberSaveable {
                        mutableIntStateOf(0)
                    }

                    // Trạng thái điều hướng của Admin
                    var selectedAdminTab by rememberSaveable {
                        mutableIntStateOf(0)
                    }

                    var showFavoriteScreen by rememberSaveable {
                        mutableStateOf(false)
                    }

                    var showAssistantScreen by rememberSaveable {
                        mutableStateOf(false)
                    }

                    var showNotificationScreen by rememberSaveable {
                        mutableStateOf(false)
                    }

                    var showRegisterScreen by rememberSaveable {
                        mutableStateOf(false)
                    }

                    // Tab cần quay lại khi chuyển tab bằng nút bên trong màn hình
                    var returnTab by rememberSaveable {
                        mutableStateOf<Int?>(null)
                    }

                    // Tài khoản đang sở hữu trạng thái điều hướng
                    var navigationOwner by rememberSaveable {
                        mutableStateOf<String?>(null)
                    }

                    // Reset điều hướng khi tài khoản thay đổi hoặc đăng xuất
                    LaunchedEffect(currentAccount?.username) {
                        if (navigationOwner != currentAccount?.username) {
                            navigationOwner = currentAccount?.username
                            selectedTab = 0
                            selectedAdminTab = 0
                            returnTab = null
                            showFavoriteScreen = false
                            showAssistantScreen = false
                            showNotificationScreen = false
                        }
                    }

                    // Nút Back của hệ thống đóng màn hình phụ hoặc quay lại tab trước
                    BackHandler(
                        enabled = showNotificationScreen ||
                                showAssistantScreen ||
                                showFavoriteScreen ||
                                returnTab != null
                    ) {
                        when {
                            showNotificationScreen -> showNotificationScreen = false
                            showAssistantScreen -> showAssistantScreen = false
                            showFavoriteScreen -> showFavoriteScreen = false
                            else -> {
                                selectedTab = returnTab ?: 0
                                returnTab = null
                            }
                        }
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
                            if (showRegisterScreen) {
                                RegisterScreen(
                                    authViewModel = authViewModel,
                                    onBackToLogin = {
                                        showRegisterScreen = false
                                    }
                                )
                            } else {
                                LoginScreen(
                                    authViewModel = authViewModel,
                                    onRegisterClick = {
                                        authViewModel.clearRegistration()
                                        showRegisterScreen = true
                                    }
                                )
                            }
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
                                        Tab(
                                            selected = selectedAdminTab == 3,
                                            onClick = {
                                                selectedAdminTab = 3
                                            },
                                            text = {
                                                Text("Thống kê")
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

                                        3 -> AdminFineStatisticsScreen(
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // 5. Tài khoản Student
                        currentAccount.role == AuthRepository.ROLE_STUDENT -> {

                            val studentId = currentAccount.studentId

                            val notificationViewModel: NotificationViewModel = viewModel(
                                key = "notifications_$studentId",
                                factory = appContainer.notificationViewModelFactory
                            )

                            val notificationUiState by notificationViewModel.uiState
                                .collectAsStateWithLifecycle()

                            LaunchedEffect(studentId) {
                                studentId?.takeIf { it.isNotBlank() }?.let { validStudentId ->
                                    notificationViewModel.loadNotifications(validStudentId)
                                }
                            }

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
                                        if (!showFavoriteScreen &&
                                            !showAssistantScreen &&
                                            !showNotificationScreen
                                        ) {
                                            AppBottomNavigation(
                                                selectedTab = selectedTab,
                                                onTabSelected = {
                                                    selectedTab = it
                                                    returnTab = null
                                                    showFavoriteScreen = false
                                                }
                                            )
                                        }
                                    }

                                ) { innerPadding ->

                                    when (selectedTab) {

                                        // Trang chủ
                                        0 -> {
                                            when {
                                                showNotificationScreen -> {
                                                    NotificationScreen(
                                                        studentId = studentId,
                                                        viewModel = notificationViewModel,
                                                        onBackClick = {
                                                            showNotificationScreen = false
                                                        },
                                                        modifier = Modifier.padding(innerPadding)
                                                    )
                                                }

                                                showAssistantScreen -> {
                                                    val assistantViewModel: BookAssistantViewModel = viewModel(
                                                        key = "book_assistant_$studentId",
                                                        factory = appContainer.bookAssistantViewModelFactory
                                                    )

                                                    BookAssistantScreen(
                                                        viewModel = assistantViewModel,
                                                        onBackClick = {
                                                            showAssistantScreen = false
                                                        },
                                                        modifier = Modifier.padding(innerPadding)
                                                    )
                                                }

                                                else -> {
                                                    HomeScreen(
                                                        studentId = studentId,
                                                        modifier = Modifier.padding(innerPadding),
                                                        unreadCount = notificationUiState.unreadCount,
                                                        onAssistantClick = {
                                                            showAssistantScreen = true
                                                        },
                                                        onNotificationClick = {
                                                            showNotificationScreen = true
                                                        },
                                                        onViewAllBooksClick = {
                                                            selectedTab = 1
                                                            returnTab = 0
                                                            showFavoriteScreen = false
                                                            showAssistantScreen = false
                                                            showNotificationScreen = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        // Tìm kiếm
                                        1 -> {
                                            if (showNotificationScreen) {
                                                NotificationScreen(
                                                    studentId = studentId,
                                                    viewModel = notificationViewModel,
                                                    onBackClick = {
                                                        showNotificationScreen = false
                                                    },
                                                    modifier = Modifier.padding(innerPadding)
                                                )
                                            } else {
                                                SearchScreen(
                                                    studentId = studentId,
                                                    unreadCount = notificationUiState.unreadCount,
                                                    modifier = Modifier.padding(innerPadding),
                                                    onNotificationClick = {
                                                        showNotificationScreen = true
                                                    }
                                                )
                                            }
                                        }


// Lịch sử mượn sách
                                        2 -> {
                                            if (showNotificationScreen) {
                                                NotificationScreen(
                                                    studentId = studentId,
                                                    viewModel = notificationViewModel,
                                                    onBackClick = {
                                                        showNotificationScreen = false
                                                    },
                                                    modifier = Modifier.padding(innerPadding)
                                                )
                                            } else {
                                                HistoryScreen(
                                                    studentId = studentId,
                                                    unreadCount = notificationUiState.unreadCount,
                                                    modifier = Modifier.padding(innerPadding),
                                                    onNotificationClick = {
                                                        showNotificationScreen = true
                                                    }
                                                )
                                            }
                                        }

// Cá nhân và yêu thích
                                        3 -> {
                                            if (showNotificationScreen) {
                                                NotificationScreen(
                                                    studentId = studentId,
                                                    viewModel = notificationViewModel,
                                                    onBackClick = {
                                                        showNotificationScreen = false
                                                    },
                                                    modifier = Modifier.padding(innerPadding)
                                                )
                                            } else if (showFavoriteScreen) {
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
                                                    unreadCount = notificationUiState.unreadCount,
                                                    themeMode = themeMode,
                                                    onThemeModeChange = { newMode ->
                                                        themeMode = newMode
                                                        preferences.edit()
                                                            .putString("theme_mode", newMode)
                                                            .apply()
                                                    },
                                                    onHistoryClick = {
                                                        selectedTab = 2
                                                        returnTab = 3
                                                    },
                                                    onFavoriteClick = {
                                                        showFavoriteScreen = true
                                                    },
                                                    onLogoutClick = {
                                                        authViewModel.logout()
                                                    },
                                                    onNotificationClick = {
                                                        showNotificationScreen = true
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
}

