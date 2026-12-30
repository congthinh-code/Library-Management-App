
package com.example.library_management.ui.screen

import com.example.library_management.ui.components.BorrowResultEffect
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext

import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.Book
import com.example.library_management.ui.components.BookCover
import com.example.library_management.ui.components.BookDetailDialog
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.FavoriteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    studentId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val favoriteViewModel: FavoriteViewModel = viewModel(
        factory = appContainer.favoriteViewModelFactory
    )

    val bookViewModel: BookViewModel = viewModel(
        factory = appContainer.bookViewModelFactory
    )

    val borrowRecordViewModel: BorrowRecordViewModel = viewModel(
        factory = appContainer.borrowRecordViewModelFactory
    )

    val borrowUiState by borrowRecordViewModel.uiState.collectAsState()
    val favoriteUiState by favoriteViewModel.uiState.collectAsState()
    val bookUiState by bookViewModel.uiState.collectAsState()

    var selectedBook by remember { mutableStateOf<Book?>(null) }

    BorrowResultEffect(
        uiState = borrowUiState,
        onSuccess = {
            bookViewModel.refreshBooks()
            selectedBook = null
        },
        onHandled = {
            borrowRecordViewModel.clearBorrowActionResult()
        }
    )

    // Không hiện lại thông báo yêu thích của cuốn sách hoặc tài khoản trước đó.
    LaunchedEffect(selectedBook?.id) {
        favoriteViewModel.clearMessage()
        favoriteViewModel.clearError()
    }

    LaunchedEffect(studentId) {
        favoriteViewModel.loadFavorites(studentId)
    }

    val favoriteBooks = favoriteUiState.favorites.mapNotNull { favorite ->
        bookUiState.allBooks.firstOrNull { book ->
            book.id == favorite.bookId
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // Thanh tiêu đề
        TopAppBar(
            title = {
                Text(
                    text = "Sách yêu thích",
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
            },
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        when {
            // Đang tải dữ liệu
            favoriteUiState.isLoading || bookUiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Có lỗi
            favoriteUiState.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = favoriteUiState.errorMessage
                            ?: "Đã xảy ra lỗi.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Chưa có sách yêu thích
            favoriteBooks.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFE5F1EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFF006C45),
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Text(
                            text = "Chưa có sách yêu thích",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Hãy khám phá và lưu lại những cuốn sách bạn yêu thích nhé.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Thẻ giới thiệu tủ sách
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE5F1EB)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Tủ sách của bạn",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF006C45)
                                )

                                Text(
                                    text = "Những cuốn sách bạn muốn đọc và lưu lại.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF527363)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "${favoriteBooks.size} cuốn sách yêu thích",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF006C45)
                                )
                            }
                        }
                    }

                    // Tiêu đề danh sách
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Danh sách yêu thích",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${favoriteBooks.size} sách",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Danh sách sách
                    items(
                        items = favoriteBooks,
                        key = { it.id }
                    ) { book ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selectedBook = book
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                // Ảnh bìa sách
                                BookCover(
                                    coverImage = book.coverImage,
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(116.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )

                                // Thông tin sách
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = "Tác giả: ${book.author}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = book.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Text(
                                        text = "Xem chi tiết sách",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Bỏ yêu thích
                                IconButton(
                                    onClick = {
                                        favoriteViewModel.removeFavorite(
                                            studentId = studentId,
                                            bookId = book.id
                                        )
                                    },
                                    enabled = !favoriteUiState.isLoading
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Bỏ yêu thích",
                                        tint = Color(0xFFE05260)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // Chi tiết sách
    BookDetailDialog(
        book = selectedBook,
        onDismiss = {
            selectedBook = null
        },
        isFavorite = selectedBook?.let { selected ->
            favoriteUiState.favorites.any {
                it.bookId == selected.id
            }
        } ?: false,
        isFavoriteLoading = favoriteUiState.isLoading,
        favoriteMessage = favoriteUiState.successMessage
            ?: favoriteUiState.errorMessage,
        onToggleFavorite = {
            selectedBook?.let { book ->
                val isCurrentlyFavorite =
                    favoriteUiState.favorites.any {
                        it.bookId == book.id
                    }

                if (isCurrentlyFavorite) {
                    favoriteViewModel.removeFavorite(
                        studentId = studentId,
                        bookId = book.id
                    )
                } else {
                    favoriteViewModel.addFavorite(
                        com.example.library_management.data.local.entity.FavoriteEntity(
                            studentId = studentId,
                            bookId = book.id,
                            addedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        },
        isBorrowLoading = borrowUiState.isLoading,
        onBorrow = {
            selectedBook?.let { book ->
                borrowRecordViewModel.borrowBook(studentId, book.id)
            }
        }
    )
}
