package com.example.library_management.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.library_management.LibraryManagementApplication
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.local.entity.CategoryEntity
import com.example.library_management.data.model.Book
import com.example.library_management.ui.viewmodel.BookViewModel
import com.example.library_management.ui.viewmodel.CategoryViewModel

@Composable
fun AdminBookScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer =
        (context.applicationContext as LibraryManagementApplication).appContainer

    val bookViewModel: BookViewModel = viewModel(
        factory = appContainer.bookViewModelFactory
    )

    val categoryViewModel: CategoryViewModel = viewModel(
        factory = appContainer.categoryViewModelFactory
    )

    val categoryUiState by categoryViewModel.uiState.collectAsState()
    val uiState by bookViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        categoryViewModel.loadCategories()
    }

    var searchText by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var showAddBookDialog by remember { mutableStateOf(false) }
    var editingBook by remember {
        mutableStateOf<BookEntity?>(null)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val message = uiState.successMessage ?: uiState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            bookViewModel.clearSuccessMessage()
            bookViewModel.clearError()
        }
    }

    val filteredBooks = remember(uiState.allBooks, searchText) {
        if (searchText.isBlank()) {
            uiState.allBooks
        } else {
            uiState.allBooks.filter { book ->
                book.title.contains(searchText, ignoreCase = true) ||
                        book.author.contains(searchText, ignoreCase = true) ||
                        book.category.contains(searchText, ignoreCase = true)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Quản lý sách",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    showAddBookDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thêm sách")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Tìm tên sách, tác giả hoặc thể loại")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Tìm kiếm"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Danh sách sách (${filteredBooks.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                filteredBooks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Không tìm thấy sách.")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = filteredBooks,
                            key = { it.id }
                        ) { book ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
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
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = book.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("Tác giả: ${book.author}")
                                        Text("Thể loại: ${book.category}")
                                        Text("Số lượng còn: ${book.quantity}")
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                editingBook = uiState.bookEntities.find {
                                                    it.bookId == book.id
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Sửa sách",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                selectedBook = book
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Xóa sách",
                                                tint = MaterialTheme.colorScheme.error
                                            )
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

    if (showAddBookDialog) {
        AdminAddBookDialog(
            categories = categoryUiState.categories,
            onDismiss = { showAddBookDialog = false },
            onSave = { bookEntity ->
                // Kiểm tra lại chữ ký hàm insertBook trong BookViewModel (BookEntity vs Book)
                bookViewModel.insertBook(bookEntity)
                showAddBookDialog = false
            }
        )
    }

    editingBook?.let { bookToEdit ->
        AdminAddBookDialog(
            categories = categoryUiState.categories,
            initialBook = bookToEdit,
            onDismiss = {
                editingBook = null
            },
            onSave = { updatedBook ->
                bookViewModel.updateBook(updatedBook)
                editingBook = null
            }
        )
    }

    selectedBook?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBook = null },
            title = { Text("Xác nhận xóa sách") },
            text = { Text("Bạn có chắc chắn muốn xóa sách \"${book.title}\" không?") },
            confirmButton = {
                Button(
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    onClick = {
                        bookViewModel.deleteBook(book.id)
                        selectedBook = null
                    }
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedBook = null }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminAddBookDialog(
    categories: List<CategoryEntity>,
    initialBook: BookEntity? = null,
    onDismiss: () -> Unit,
    onSave: (BookEntity) -> Unit
) {
    var title by remember(initialBook) {
        mutableStateOf(initialBook?.title ?: "")
    }

    var author by remember(initialBook) {
        mutableStateOf(initialBook?.author ?: "")
    }

    var publisher by remember(initialBook) {
        mutableStateOf(initialBook?.publisher ?: "")
    }

    var publishYear by remember(initialBook) {
        mutableStateOf(initialBook?.publishYear?.toString() ?: "")
    }

    var quantity by remember(initialBook) {
        mutableStateOf(initialBook?.totalQuantity?.toString() ?: "1")
    }

    var description by remember(initialBook) {
        mutableStateOf(initialBook?.description ?: "")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var selectedCategoryId by remember(initialBook, categories) {
        mutableStateOf(
            initialBook?.categoryId
                ?: categories.firstOrNull()?.categoryId
                ?: 0
        )
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    val selectedCategory = categories.find {
        it.categoryId == selectedCategoryId
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        title = {
            Text(
                if (initialBook == null) "Thêm sách mới"
                else "Chỉnh sửa thông tin sách"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sách *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Tác giả *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Chưa có thể loại",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Thể loại *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategoryId = category.categoryId
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = publisher,
                    onValueChange = { publisher = it },
                    label = { Text("Nhà xuất bản") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = publishYear,
                    onValueChange = { publishYear = it },
                    label = { Text("Năm xuất bản") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Tổng số lượng *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mô tả sách") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = fieldColors
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedQuantity = quantity.toIntOrNull()
                    val parsedYear = publishYear.toIntOrNull()

                    errorMessage = when {
                        title.isBlank() -> "Vui lòng nhập tên sách."
                        author.isBlank() -> "Vui lòng nhập tên tác giả."
                        selectedCategory == null -> "Vui lòng chọn thể loại."
                        parsedQuantity == null || parsedQuantity <= 0 ->
                            "Số lượng phải là số nguyên lớn hơn 0."
                        publishYear.isNotBlank() && (parsedYear == null || parsedYear <= 0) ->
                            "Năm xuất bản không hợp lệ."
                        else -> null
                    }

                    if (errorMessage == null) {
                        onSave(
                            BookEntity(
                                bookId = initialBook?.bookId ?: 0,
                                categoryId = selectedCategoryId,
                                title = title.trim(),
                                author = author.trim(),
                                publisher = publisher.trim().takeIf { it.isNotBlank() },
                                publishYear = parsedYear,
                                description = description.trim(),
                                coverImage = initialBook?.coverImage,
                                totalQuantity = parsedQuantity!!,
                                availableQuantity = parsedQuantity
                            )
                        )
                    }
                }
            ) {
                Text("Lưu sách")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}