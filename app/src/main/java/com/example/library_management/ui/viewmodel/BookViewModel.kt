package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.model.Book
import com.example.library_management.data.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Trạng thái giao diện cho màn hình danh sách / tìm kiếm sách.
 */
data class BookUiState(
    val allBooks: List<Book> = emptyList(),
    val books: List<Book> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BookViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa, chỉ expose bản read-only ra bên ngoài
    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        // Tự động tải danh sách sách khi ViewModel được khởi tạo
        loadBooks()
    }

    /**
     * Tải toàn bộ danh sách sách từ BookRepository và áp dụng bộ lọc hiện tại.
     */
    fun loadBooks() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val loadedBooks = bookRepository.getAllBooks()
                _uiState.update { currentState ->
                    val filteredBooks = filterBooks(
                        sourceBooks = loadedBooks,
                        query = currentState.searchQuery,
                        category = currentState.selectedCategory
                    )
                    currentState.copy(
                        allBooks = loadedBooks,
                        books = filteredBooks,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                // Luôn ném lại CancellationException để coroutine hủy đúng vòng đời ViewModel
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể tải danh sách sách."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật từ khóa tìm kiếm và lọc lại danh sách hiển thị trong bộ nhớ.
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            val filteredBooks = filterBooks(
                sourceBooks = currentState.allBooks,
                query = query,
                category = currentState.selectedCategory
            )
            currentState.copy(
                searchQuery = query,
                books = filteredBooks
            )
        }
    }

    /**
     * Cập nhật thể loại đang chọn (null = tất cả thể loại) và lọc lại danh sách.
     */
    fun onCategorySelected(category: String?) {
        _uiState.update { currentState ->
            val normalizedCategory = category?.takeIf { it.isNotBlank() }
            val filteredBooks = filterBooks(
                sourceBooks = currentState.allBooks,
                query = currentState.searchQuery,
                category = normalizedCategory
            )
            currentState.copy(
                selectedCategory = normalizedCategory,
                books = filteredBooks
            )
        }
    }

    /**
     * Tải lại toàn bộ danh sách sách từ Repository.
     */
    fun refreshBooks() {
        loadBooks()
    }

    /**
     * Xóa thông báo lỗi hiện tại trên giao diện.
     */
    fun clearError() {
        _uiState.update { currentState ->
            currentState.copy(errorMessage = null)
        }
    }

    /**
     * Lọc danh sách sách theo từ khóa (title hoặc author, không phân biệt hoa thường)
     * và thể loại (nếu có). Không làm thay đổi danh sách gốc.
     */
    private fun filterBooks(
        sourceBooks: List<Book>,
        query: String,
        category: String?
    ): List<Book> {
        val trimmedQuery = query.trim()

        return sourceBooks.filter { book ->
            val matchesCategory = category == null ||
                    book.category.equals(category, ignoreCase = true)

            val matchesQuery = trimmedQuery.isEmpty() ||
                    book.title.contains(trimmedQuery, ignoreCase = true) ||
                    book.author.contains(trimmedQuery, ignoreCase = true)

            matchesCategory && matchesQuery
        }
    }
}