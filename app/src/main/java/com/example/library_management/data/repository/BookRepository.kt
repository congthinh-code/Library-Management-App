
package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.model.Book
import com.example.library_management.data.model.toBook

/**
 * Repository trung gian cho dữ liệu sách.
 */
class BookRepository(
    private val bookDao: BookDao
) {

    suspend fun getAllBooks(): List<Book> {
        return bookDao.getAllBooksWithCategoryName().map { it.toBook() }
    }

    suspend fun getAllBookEntities(): List<BookEntity> {
        return bookDao.getAllBooks()
    }

    suspend fun getBookById(bookId: Int): Book? {
        return bookDao.getBookWithCategoryNameById(bookId)?.toBook()
    }

    suspend fun getBooksByCategory(categoryId: Int): List<Book> {
        return bookDao.getBooksWithCategoryNameByCategory(categoryId).map { it.toBook() }
    }

    suspend fun searchBooks(keyword: String): List<Book> {
        val trimmedKeyword = keyword.trim()
        if (trimmedKeyword.isEmpty()) {
            return getAllBooks()
        }
        return bookDao.searchBooksWithCategoryName(trimmedKeyword).map { it.toBook() }
    }

    /**
     * Thêm sách mới.
     * Tự tạo bookId tiếp theo và mặc định toàn bộ sách mới đều có thể cho mượn.
     */
    suspend fun insertBook(book: BookEntity): Long {
        validateBook(book)

        val nextBookId = (bookDao.getAllBooks().maxOfOrNull { it.bookId } ?: 0) + 1

        val newBook = normalizeBook(
            book.copy(
                bookId = nextBookId,
                availableQuantity = book.totalQuantity
            )
        )

        return bookDao.insertBook(newBook)
    }

    /**
     * Cập nhật thông tin sách.
     * Bảo toàn số lượng sách đang được mượn.
     */
    suspend fun updateBook(book: BookEntity): Int {
        val existingBook = bookDao.getBookById(book.bookId)
            ?: return 0

        validateBook(book)

        val borrowedQuantity =
            existingBook.totalQuantity - existingBook.availableQuantity

        require(book.totalQuantity >= borrowedQuantity) {
            "Tổng số lượng mới không được nhỏ hơn số sách đang được mượn."
        }

        val updatedBook = normalizeBook(
            book.copy(
                availableQuantity = book.totalQuantity - borrowedQuantity
            )
        )

        return bookDao.updateBook(updatedBook)
    }

    /**
     * Xóa sách.
     * Các ràng buộc khóa ngoại sẽ được Room/SQLite kiểm tra.
     */
    suspend fun deleteBook(bookId: Int): Int {
        val existingBook = bookDao.getBookById(bookId)
            ?: return 0

        return bookDao.deleteBook(existingBook)
    }

    /**
     * Kiểm tra dữ liệu sách trước khi thêm hoặc cập nhật.
     */
    private fun validateBook(book: BookEntity) {
        require(book.title.isNotBlank()) {
            "Tên sách không được để trống."
        }

        require(book.author.isNotBlank()) {
            "Tên tác giả không được để trống."
        }

        require(book.categoryId > 0) {
            "Vui lòng chọn thể loại sách hợp lệ."
        }

        require(book.totalQuantity > 0) {
            "Tổng số lượng sách phải lớn hơn 0."
        }

        require(book.publishYear == null || book.publishYear > 0) {
            "Năm xuất bản không hợp lệ."
        }
    }

    /**
     * Chuẩn hóa dữ liệu văn bản trước khi lưu.
     */
    private fun normalizeBook(book: BookEntity): BookEntity {
        return book.copy(
            title = book.title.trim(),
            author = book.author.trim(),
            publisher = book.publisher?.trim()?.takeIf { it.isNotEmpty() },
            description = book.description.trim(),
            coverImage = book.coverImage?.trim()?.takeIf { it.isNotEmpty() }
        )
    }
}
