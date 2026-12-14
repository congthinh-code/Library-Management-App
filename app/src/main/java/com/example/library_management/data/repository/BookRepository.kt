
package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.model.Book
import com.example.library_management.data.model.toBook
import java.io.File

/**
 * Repository trung gian cho dữ liệu sách.
 */
class BookRepository(
    private val bookDao: BookDao,
    private val coversDirectory: File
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
        return bookDao.getBooksWithCategoryNameByCategory(categoryId)
            .map { it.toBook() }
    }

    suspend fun searchBooks(keyword: String): List<Book> {
        val trimmedKeyword = keyword.trim()

        if (trimmedKeyword.isEmpty()) {
            return getAllBooks()
        }

        return bookDao.searchBooksWithCategoryName(trimmedKeyword)
            .map { it.toBook() }
    }

    /**
     * Thêm sách mới.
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
     * Chỉ xóa ảnh cũ sau khi cập nhật thành công
     * và không còn sách nào sử dụng ảnh đó.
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

        val result = bookDao.updateBook(updatedBook)

        if (result > 0 && existingBook.coverImage != updatedBook.coverImage) {
            deleteUnusedCover(existingBook.coverImage)
        }

        return result
    }

    /**
     * Xóa sách.
     * Chỉ xóa ảnh sau khi xóa sách thành công
     * và không còn sách nào sử dụng ảnh đó.
     */
    suspend fun deleteBook(bookId: Int): Int {
        val existingBook = bookDao.getBookById(bookId)
            ?: return 0

        val result = bookDao.deleteBook(existingBook)

        if (result > 0) {
            deleteUnusedCover(existingBook.coverImage)
        }

        return result
    }

    /**
     * Xóa ảnh Gallery nếu không còn sách nào tham chiếu.
     * Không tác động đến ảnh drawable.
     */
    private suspend fun deleteUnusedCover(coverImage: String?) {
        if (coverImage.isNullOrBlank()) return

        // Chỉ xử lý ảnh được lưu trong thư mục covers/
        if (!coverImage.startsWith("covers/")) return

        // Kiểm tra ảnh còn được sách khác sử dụng hay không
        if (bookDao.countBooksUsingCover(coverImage) > 0) return

        // Chỉ lấy tên file, không cho phép đường dẫn thoát khỏi thư mục covers
        val fileName = coverImage.removePrefix("covers/")

        if (fileName.isBlank() || fileName.contains("/") || fileName.contains("\\")) {
            return
        }

        val coverFile = File(coversDirectory, fileName)

        if (coverFile.isFile) {
            coverFile.delete()
        }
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
