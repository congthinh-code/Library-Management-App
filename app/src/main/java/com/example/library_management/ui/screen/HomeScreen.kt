package com.example.library_management.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.draw.clip
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.Book
import com.example.library_management.data.local.entity.FavoriteEntity
import com.example.library_management.ui.components.*
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.UserViewModel
import com.example.library_management.ui.viewmodel.FavoriteViewModel
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import com.example.library_management.data.local.entity.BorrowRecordEntity
import com.example.library_management.ui.viewmodel.NotificationViewModel
import com.example.library_management.ui.viewmodel.BookSearchCriteria
import com.example.library_management.data.model.BorrowStatus
import java.util.Calendar
import java.text.Normalizer
import java.util.Locale

private fun normalizeSearchText(value: String): String {
    val normalized = Normalizer.normalize(
        value.lowercase(Locale.ROOT).replace('đ', 'd'),
        Normalizer.Form.NFD
    )

    return normalized
        .replace(Regex("\\p{Mn}+"), "")
        .trim()
}

@Composable
fun HomeScreen(
    studentId: String,
    modifier: Modifier = Modifier,
    onAssistantClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onViewAllBooksClick: () -> Unit = {},
    unreadCount: Int = 0,
) {

    val context = LocalContext.current

    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val bookViewModel: BookViewModel = viewModel(
        factory = appContainer.bookViewModelFactory
    )

    val bookUiState by bookViewModel.uiState.collectAsState()

    val favoriteViewModel: FavoriteViewModel = viewModel(
        factory = appContainer.favoriteViewModelFactory
    )

    val favoriteUiState by favoriteViewModel.uiState.collectAsState()

    val borrowRecordViewModel: BorrowRecordViewModel = viewModel(
        factory = appContainer.borrowRecordViewModelFactory
    )

    val userViewModel: UserViewModel = viewModel(
        factory = appContainer.userViewModelFactory
    )

    val notificationViewModel: NotificationViewModel = viewModel(
        factory = appContainer.notificationViewModelFactory
    )

    val notificationUiState by notificationViewModel.uiState.collectAsState()

    val userUiState by userViewModel.uiState.collectAsState()

    val borrowUiState by borrowRecordViewModel.uiState.collectAsState()

    LaunchedEffect(studentId) {
        favoriteViewModel.loadFavorites(studentId)
    }

    LaunchedEffect(studentId) {
        userViewModel.getUserById(studentId)
    }

    LaunchedEffect(studentId) {
        notificationViewModel.loadNotifications(studentId)
    }

    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    var selectedBook by remember { mutableStateOf<Book?>(null) }

    var showFilterDialog by remember { mutableStateOf(false) }

    var onlyAvailable by remember {
        mutableStateOf(false)
    }

    var sortOrder by remember {
        mutableStateOf(BookSortOrder.NAME_ASC)
    }

    LaunchedEffect(borrowUiState.borrowActionResult) {
        when (borrowUiState.borrowActionResult) {
            true -> {
                Toast.makeText(
                    context,
                    "Mượn sách thành công!",
                    Toast.LENGTH_SHORT
                ).show()

                bookViewModel.refreshBooks()
                selectedBook = null
                borrowRecordViewModel.clearBorrowActionResult()
            }

            false -> {
                Toast.makeText(
                    context,
                    "Mượn sách thất bại!",
                    Toast.LENGTH_SHORT
                ).show()

                borrowRecordViewModel.clearBorrowActionResult()
            }

            null -> Unit
        }
    }

    val categories = listOf("Tất cả") +
            bookUiState.allBooks
                .map { it.category }
                .distinct()
                .sorted()

    LaunchedEffect(categories) {
        if (selectedCategory !in categories) {
            selectedCategory = "Tất cả"
        }
    }

    val filteredBooks = bookUiState.allBooks
        .filter { book ->
            val normalizedQuery = normalizeSearchText(searchText)

            val matchesSearch = when (bookUiState.searchCriteria) {
                BookSearchCriteria.TITLE ->
                    normalizedQuery.isEmpty() ||
                            normalizeSearchText(book.title).contains(normalizedQuery)

                BookSearchCriteria.AUTHOR ->
                    normalizedQuery.isEmpty() ||
                            normalizeSearchText(book.author).contains(normalizedQuery)

                BookSearchCriteria.CATEGORY ->
                    normalizedQuery.isEmpty() ||
                            normalizeSearchText(book.category).contains(normalizedQuery)
            }

            val matchesCategory =
                selectedCategory == "Tất cả" ||
                        book.category.equals(selectedCategory, ignoreCase = true)

            val matchesAvailability =
                !onlyAvailable || book.quantity > 0

            matchesSearch && matchesCategory && matchesAvailability
        }
        .let { books ->
            when (sortOrder) {
                BookSortOrder.NAME_ASC ->
                    books.sortedBy { it.title.lowercase() }

                BookSortOrder.NAME_DESC ->
                    books.sortedByDescending { it.title.lowercase() }
            }
        }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            HomeHeader(
                avatarUrl = userUiState.selectedUser?.avatarUrl,
                unreadCount = unreadCount,
                onNotificationClick = onNotificationClick
            )
        }

        item {
            SearchBarComponent(
                searchText = searchText,
                onSearchTextChanged = { query ->
                    searchText = query
                    bookViewModel.onSearchQueryChanged(query)
                },
                onFilterClick = { showFilterDialog = true },
                searchCriteria = bookUiState.searchCriteria,
                onSearchCriteriaChanged = { criteria ->
                    bookViewModel.onSearchCriteriaChanged(criteria)
                }
            )
        }

        item { HomeBanner() }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAssistantClick() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Trợ lý tư vấn sách AI",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Tìm sách phù hợp với nhu cầu của bạn",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = "›",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (bookUiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF006C45)
                    )
                }
            }
        }

        bookUiState.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        item {
            CategorySection(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Khám phá sách",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = "${filteredBooks.size}",
                                modifier = Modifier.padding(
                                    horizontal = 8.dp,
                                    vertical = 3.dp
                                ),
                                color = Color(0xFF006C45),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Tìm cuốn sách phù hợp với bạn",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onViewAllBooksClick()
                        }
                        .padding(
                            horizontal = 6.dp,
                            vertical = 8.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Xem tất cả",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF006C45),
                        fontWeight = FontWeight.SemiBold
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Xem tất cả sách",
                        tint = Color(0xFF006C45),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        item {
            val chunkedBooks = filteredBooks.chunked(2)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                chunkedBooks.forEach { rowBooks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowBooks.forEach { book ->
                            Box(modifier = Modifier.weight(1f)) {
                                BookCard(
                                    book = book,
                                    onClick = { selectedBook = book },

                                    // Kiểm tra sách đã được yêu thích chưa
                                    isFavorite = favoriteUiState.favorites.any {
                                        it.bookId == book.id
                                    },

                                    // Xử lý thêm hoặc xóa sách yêu thích
                                    onFavoriteClick = {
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
                                                FavoriteEntity(
                                                    studentId = studentId,
                                                    bookId = book.id,
                                                    addedAt = System.currentTimeMillis()
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        if (rowBooks.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showFilterDialog) {
        BookFilterDialog(
            categories = categories,
            selectedCategory = selectedCategory,
            onlyAvailable = onlyAvailable,
            sortOrder = sortOrder,
            onDismiss = {
                showFilterDialog = false
            },
            onApply = { category, available, sort ->
                selectedCategory = category
                onlyAvailable = available
                sortOrder = sort
                showFilterDialog = false
            }
        )
    }

    BookDetailDialog(
        book = selectedBook,
        onDismiss = { selectedBook = null },
        isFavorite = selectedBook?.let { book ->
            favoriteUiState.favorites.any { it.bookId == book.id }
        } ?: false,
        isFavoriteLoading = favoriteUiState.isLoading,
        favoriteMessage = favoriteUiState.successMessage
            ?: favoriteUiState.errorMessage,
        onToggleFavorite = {
            selectedBook?.let { book ->
                val isCurrentlyFavorite =
                    favoriteUiState.favorites.any { it.bookId == book.id }

                if (isCurrentlyFavorite) {
                    favoriteViewModel.removeFavorite(
                        studentId = studentId,
                        bookId = book.id
                    )
                } else {
                    favoriteViewModel.addFavorite(
                        FavoriteEntity(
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
                val borrowDate = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val dueDate = borrowDate.clone() as Calendar
                dueDate.add(Calendar.DAY_OF_YEAR, 14)

                val record = BorrowRecordEntity(
                    studentId = studentId,
                    bookId = book.id,
                    borrowDate = borrowDate.timeInMillis,
                    dueDate = dueDate.timeInMillis,
                    returnDate = null,
                    status = BorrowStatus.BORROWING
                )

                borrowRecordViewModel.borrowBook(record)
            }
        },
    )
}
