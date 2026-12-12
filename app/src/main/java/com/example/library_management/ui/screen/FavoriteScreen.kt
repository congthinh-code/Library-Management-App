
package com.example.library_management.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.Book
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

    val favoriteUiState by favoriteViewModel.uiState.collectAsState()
    val bookUiState by bookViewModel.uiState.collectAsState()

    var selectedBook by remember { mutableStateOf<Book?>(null) }

    LaunchedEffect(studentId) {
        favoriteViewModel.loadFavorites(studentId)
    }

    val favoriteBooks = favoriteUiState.favorites.mapNotNull { favorite ->
        bookUiState.allBooks.firstOrNull { book ->
            book.id == favorite.bookId
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = { Text("Sách yêu thích") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
            }
        )

        when {
            favoriteUiState.isLoading || bookUiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            favoriteUiState.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(favoriteUiState.errorMessage!!)
                }
            }

            favoriteBooks.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Bạn chưa có sách yêu thích.")

                        Text(
                            text = "Hãy thêm sách yêu thích từ danh sách sách.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = favoriteBooks,
                        key = { it.id }
                    ) { book ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { selectedBook = book }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Tác giả: ${book.author}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Text(
                                    text = "Thể loại: ${book.category}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                TextButton(
                                    onClick = {
                                        favoriteViewModel.removeFavorite(
                                            studentId = studentId,
                                            bookId = book.id
                                        )
                                    },
                                    enabled = !favoriteUiState.isLoading
                                ) {
                                    Text("Bỏ yêu thích")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    BookDetailDialog(
        book = selectedBook,
        onDismiss = { selectedBook = null },
        isFavorite = true,
        isFavoriteLoading = favoriteUiState.isLoading,
        favoriteMessage = favoriteUiState.successMessage
            ?: favoriteUiState.errorMessage,
        onToggleFavorite = {
            selectedBook?.let { book ->
                favoriteViewModel.removeFavorite(
                    studentId = studentId,
                    bookId = book.id
                )

                selectedBook = null
            }
        }
    )
}
