
package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.model.Book
import com.example.library_management.data.repository.BookRepository
import com.example.library_management.data.local.entity.BookEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale

/**
 * Các tiêu chí tìm kiếm sách.
 */
enum class BookSearchCriteria {
    TITLE,
    AUTHOR,
    CATEGORY
}

/**
 * Trạng thái giao diện cho màn hình danh sách / tìm kiếm sách.
 */
data class BookUiState(
    val allBooks: List<Book> = emptyList(),
    val books: List<Book> = emptyList(),
    val bookEntities: List<BookEntity> = emptyList(),
    val borrowedCounts: Map<Int, Int> = emptyMap(),
    val searchQuery: String = "",
    val searchCriteria: BookSearchCriteria = BookSearchCriteria.TITLE,
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BookViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa,
    // chỉ expose bản read-only ra bên ngoài.
    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        // Tự động tải danh sách sách khi ViewModel được khởi tạo.
        loadBooks()
    }

    /**
     * Tải toàn bộ danh sách sách từ BookRepository
     * và áp dụng bộ lọc hiện tại.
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
                val loadedBookEntities = bookRepository.getAllBookEntities()
                val loadedBorrowedCounts = bookRepository.getBorrowedCounts()

                _uiState.update { currentState ->
                    val filteredBooks = filterBooks(
                        sourceBooks = loadedBooks,
                        query = currentState.searchQuery,
                        category = currentState.selectedCategory,
                        criteria = currentState.searchCriteria
                    )

                    currentState.copy(
                        allBooks = loadedBooks,
                        books = filteredBooks,
                        bookEntities = loadedBookEntities,
                        borrowedCounts = loadedBorrowedCounts,
                        isLoading = false,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                // Luôn ném lại CancellationException
                // để coroutine hủy đúng vòng đời ViewModel.
                throw e

            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể tải danh sách sách."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật từ khóa tìm kiếm và lọc lại danh sách.
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            val filteredBooks = filterBooks(
                sourceBooks = currentState.allBooks,
                query = query,
                category = currentState.selectedCategory,
                criteria = currentState.searchCriteria
            )

            currentState.copy(
                searchQuery = query,
                books = filteredBooks
            )
        }
    }

    /**
     * Cập nhật tiêu chí tìm kiếm và lọc lại danh sách.
     */
    fun onSearchCriteriaChanged(criteria: BookSearchCriteria) {
        _uiState.update { currentState ->
            val filteredBooks = filterBooks(
                sourceBooks = currentState.allBooks,
                query = currentState.searchQuery,
                category = currentState.selectedCategory,
                criteria = criteria
            )

            currentState.copy(
                searchCriteria = criteria,
                books = filteredBooks
            )
        }
    }

    /**
     * Cập nhật thể loại đang chọn (null = tất cả thể loại)
     * và lọc lại danh sách.
     */
    fun onCategorySelected(category: String?) {
        _uiState.update { currentState ->
            val normalizedCategory = category
                ?.takeIf { it.isNotBlank() }

            val filteredBooks = filterBooks(
                sourceBooks = currentState.allBooks,
                query = currentState.searchQuery,
                category = normalizedCategory,
                criteria = currentState.searchCriteria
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
     * Thêm sách mới.
     */
    fun insertBook(book: BookEntity) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val result = bookRepository.insertBook(book)

                if (result == -1L) {
                    throw IllegalStateException(
                        "Không thể thêm sách. ID sách đã tồn tại."
                    )
                }

                _uiState.update {
                    it.copy(successMessage = "Thêm sách thành công.")
                }

                loadBooks()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể thêm sách."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật thông tin sách.
     */
    fun updateBook(book: BookEntity) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val result = bookRepository.updateBook(book)

                if (result == 0) {
                    throw IllegalStateException(
                        "Không tìm thấy sách cần cập nhật."
                    )
                }

                _uiState.update {
                    it.copy(successMessage = "Cập nhật sách thành công.")
                }

                loadBooks()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể cập nhật sách."
                    )
                }
            }
        }
    }

    /**
     * Xóa sách theo ID.
     */
    fun deleteBook(bookId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val result = bookRepository.deleteBook(bookId)

                if (result == 0) {
                    throw IllegalStateException(
                        "Không tìm thấy sách cần xóa."
                    )
                }

                _uiState.update {
                    it.copy(successMessage = "Xóa sách thành công.")
                }

                loadBooks()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể xóa sách."
                    )
                }
            }
        }
    }

    /**
     * Xóa thông báo thành công.
     */
    fun clearSuccessMessage() {
        _uiState.update {
            it.copy(successMessage = null)
        }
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
     * Lọc sách theo tiêu chí tìm kiếm và thể loại.
     * Không làm thay đổi danh sách gốc.
     */
    private fun filterBooks(
        sourceBooks: List<Book>,
        query: String,
        category: String?,
        criteria: BookSearchCriteria
    ): List<Book> {

        val trimmedQuery = query.trim()

        return sourceBooks.filter { book ->

            val matchesCategory =
                category == null ||
                        book.category.equals(category, ignoreCase = true)

            // Chuẩn hóa từ khóa và dữ liệu sách để tìm kiếm không phân biệt dấu.
            val normalizedQuery = normalizeSearchText(trimmedQuery)

            val matchesQuery = when (criteria) {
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

            matchesCategory && matchesQuery
        }
    }

    private fun normalizeSearchText(value: String): String {
        val normalized = Normalizer.normalize(
            value.lowercase(Locale.ROOT).replace('đ', 'd'),
            Normalizer.Form.NFD
        )

        return normalized
            .replace(Regex("\\p{Mn}+"), "")
            .trim()
    }
}
