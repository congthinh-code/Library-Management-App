package com.example.library_management

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.library_management.data.model.sampleBooks
import com.example.library_management.ui.components.*
import com.example.library_management.ui.screen.HistoryScreen
import com.example.library_management.ui.screen.PersonalScreen
import com.example.library_management.ui.screen.SearchScreen
import com.example.library_management.ui.screen.FavoriteScreen
import com.example.library_management.ui.theme.LibraryManagementTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.ui.screen.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LibraryManagementTheme {
                // Quản lý trạng thái tab hiện tại của BottomNavigation
                var selectedTab by remember { mutableStateOf(0) }

                var showFavoriteScreen by remember {
                    mutableStateOf(false)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (!showFavoriteScreen) {
                            Column {
                                if (selectedTab == 0) {
                                    ReadingBar(
                                        bookTitle = "Clean Code",
                                        progress = "68%",
                                        onClick = { /* Xử lý tiếp tục đọc */ }
                                    )
                                }

                                AppBottomNavigation(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    // Điều hướng nội dung màn hình dựa trên tab đang chọn
                    when (selectedTab) {
                        0 -> HomeScreen(modifier = Modifier.padding(innerPadding))
                        1 -> SearchScreen(modifier = Modifier.padding(innerPadding))
                        2 -> HistoryScreen(modifier = Modifier.padding(innerPadding))
                        3 -> {
                            if (showFavoriteScreen) {
                                FavoriteScreen(
                                    onBackClick = {
                                        showFavoriteScreen = false
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            } else {
                                PersonalScreen(
                                    onHistoryClick = {
                                        selectedTab = 2
                                    },
                                    onFavoriteClick = {
                                        showFavoriteScreen = true
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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
            .clickable { onClick() },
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
                    Text(text = "Đang đọc dở", fontSize = 10.sp, color = Color.Gray)
                    Text(text = bookTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF006C45))
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = progress, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C19))
                Box(
                    modifier = Modifier.size(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF006C45)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}