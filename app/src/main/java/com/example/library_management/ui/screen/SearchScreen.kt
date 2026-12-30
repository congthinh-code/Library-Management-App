package com.example.library_management.ui.screen

import com.example.library_management.ui.components.BorrowResultEffect
import com.example.library_management.ui.viewmodel.BorrowRecordViewModel
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.library_management.data.local.entity.FavoriteEntity
import com.example.library_management.ui.viewmodel.FavoriteViewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.model.Book
import com.example.library_management.data.model.sampleBooks
import com.example.library_management.ui.components.HomeHeader
import com.example.library_management.ui.components.BookCard
import com.example.library_management.ui.components.BookDetailDialog
import com.example.library_management.ui.components.CategorySection
import com.example.library_management.ui.components.RecentSearchSection
import com.example.library_management.ui.components.SearchBarComponent
import com.example.library_management.ui.components.BookFilterDialog
import com.example.library_management.ui.components.BookSortOrder
import com.example.library_management.ui.viewmodel.CategoryViewModel
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.UserViewModel
import com.example.library_management.ui.viewmodel.BookSearchCriteria

@Composable
fun SearchScreen(
    studentId: String,
    modifier: Modifier = Modifier,
    unreadCount: Int = 0,
    onNotificationClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val appContainer = (context.applicationContext as LibraryManagementApplication).appContainer

    val categoryViewModel: CategoryViewModel = remember(activity, appContainer) {
        ViewModelProvider(
            activity,
            appContainer.categoryViewModelFactory
        )[CategoryViewModel::class.java]
    }
    val categoryUiState by categoryViewModel.uiState.collectAsState()

    val bookViewModel: BookViewModel = remember(activity, appContainer) {
        ViewModelProvider(
            activity,
            appContainer.bookViewModelFactory
        )[BookViewModel::class.java]
    }

    val userViewModel: UserViewModel = remember(activity, appContainer) {
        ViewModelProvider(
            activity,
            appContainer.userViewModelFactory
        )[UserViewModel::class.java]
    }

    LaunchedEffect(studentId) {
        userViewModel.getUserById(studentId)
    }

    val userUiState by userViewModel.uiState.collectAsState()

    val bookUiState by bookViewModel.uiState.collectAsState()

    val favoriteViewModel: FavoriteViewModel = remember(activity, appContainer) {
        ViewModelProvider(
            activity,
            appContainer.favoriteViewModelFactory
        )[FavoriteViewModel::class.java]
    }

    val favoriteUiState by favoriteViewModel.uiState.collectAsState()

    // Đồng bộ bộ lọc của ViewModel dùng chung với ô tìm kiếm đang trống.
    LaunchedEffect(Unit) {
        bookViewModel.onSearchQueryChanged("")
        bookViewModel.onCategorySelected(null)
        bookViewModel.onSearchCriteriaChanged(BookSearchCriteria.TITLE)
        bookViewModel.refreshBooks()
    }

    LaunchedEffect(studentId) {
        favoriteViewModel.loadFavorites(studentId)
    }

    val borrowRecordViewModel: BorrowRecordViewModel = remember(activity, appContainer) {
        ViewModelProvider(
            activity,
            appContainer.borrowRecordViewModelFactory
        )[BorrowRecordViewModel::class.java]
    }

    val borrowUiState by borrowRecordViewModel.uiState.collectAsState()

    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }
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

    var onlyAvailable by remember { mutableStateOf(false) }

    var sortOrder by remember {
        mutableStateOf(BookSortOrder.NAME_ASC)
    }

    var showFilterDialog by remember {
        mutableStateOf(false)
    }

    val recentSearches = remember {
        listOf("Clean Code", "Kotlin", "Thuật toán", "Effective Java")
    }

    val categories: List<String> = remember(categoryUiState.categories) {
        val dbNames = categoryUiState.categories
            .map { it.name.trim() }
            .filter { it.isNotEmpty() && !it.equals("Tất cả", ignoreCase = true) }
            .distinct()
        listOf("Tất cả") + dbNames
    }

    LaunchedEffect(categories) {
        if (selectedCategory !in categories) {
            selectedCategory = "Tất cả"
            bookViewModel.onCategorySelected(null)
        }
    }

    val filteredBooks = bookUiState.books
        .filter { book ->
            !onlyAvailable || book.quantity > 0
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
        // Header ứng dụng
        item {
            HomeHeader(
                subtitle = "Tìm Kiếm",
                avatarUrl = userUiState.selectedUser
                    ?.takeIf { it.studentId == studentId }
                    ?.avatarUrl,
                unreadCount = unreadCount,
                onNotificationClick = onNotificationClick
            )
        }

        // Tiêu đề và mô tả trang
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Tìm kiếm sách",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tìm theo tên sách, tác giả hoặc danh mục",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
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

        if (searchText.isBlank()) {
            item {
                RecentSearchSection(
                    recentSearches = recentSearches,
                    onTagClicked = { query ->
                        searchText = query
                        bookViewModel.onSearchQueryChanged(query)
                    }
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CategorySection(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { category ->
                        selectedCategory = category

                        bookViewModel.onCategorySelected(
                            category = category.takeIf { it != "Tất cả" }
                        )
                    }
                )

                if (categoryUiState.isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Đang tải danh mục...",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                categoryUiState.errorMessage?.let { error ->
                    if (error.isNotBlank()) {
                        Text(
                            text = error,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                if (bookUiState.isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Đang tải sách...",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                bookUiState.errorMessage?.let { error ->
                    if (error.isNotBlank()) {
                        Text(
                            text = error,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kết quả (${filteredBooks.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (selectedCategory != "Tất cả" || searchText.isNotBlank()) {
                    Text(
                        text = selectedCategory,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (filteredBooks.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Không tìm thấy sách phù hợp",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Thử từ khóa khác hoặc chọn danh mục \"Tất cả\"",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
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
                                        onClick = {
                                            selectedBook = book
                                        },
                                        isFavorite = favoriteUiState.favorites.any {
                                            it.bookId == book.id
                                        },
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
            onApply = { category, available, order ->
                selectedCategory = category
                onlyAvailable = available
                sortOrder = order

                bookViewModel.onCategorySelected(
                    category = category.takeIf { it != "Tất cả" }
                )

                showFilterDialog = false
            }
        )
    }

    BookDetailDialog(
        book = selectedBook,
        onDismiss = { selectedBook = null },
        isFavorite = favoriteUiState.favorites.any {
            it.bookId == selectedBook?.id
        },
        isFavoriteLoading = favoriteUiState.isLoading,
        favoriteMessage = favoriteUiState.successMessage
            ?: favoriteUiState.errorMessage,
        onToggleFavorite = {
            selectedBook?.let { book ->
                if (favoriteUiState.favorites.any { it.bookId == book.id }) {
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
                borrowRecordViewModel.borrowBook(studentId, book.id)
            }
        }
    )
}
