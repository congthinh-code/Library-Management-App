package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.model.Book
import com.example.library_management.data.model.toBook

/**
 * Repository trung gian cho dữ liệu sách, kết nối BookDao với tầng ViewModel / UI.
 * Nhận BookDao qua constructor để dễ kiểm thử và tái sử dụng.
 */
class BookRepository(
    private val bookDao: BookDao
) {

    /**
     * Lấy toàn bộ danh sách sách kèm tên thể loại và ánh xạ sang model Book.
     */
    suspend fun getAllBooks(): List<Book> {
        return bookDao.getAllBooksWithCategoryName().map { it.toBook() }
    }

    /**
     * Lấy thông tin một cuốn sách theo bookId kèm tên thể loại.
     * Trả về null nếu không tìm thấy sách.
     */
    suspend fun getBookById(bookId: Int): Book? {
        return bookDao.getBookWithCategoryNameById(bookId)?.toBook()
    }

    /**
     * Lọc danh sách sách theo categoryId kèm tên thể loại và ánh xạ sang model Book.
     */
    suspend fun getBooksByCategory(categoryId: Int): List<Book> {
        return bookDao.getBooksWithCategoryNameByCategory(categoryId).map { it.toBook() }
    }

    /**
     * Tìm kiếm sách theo từ khóa (title hoặc author).
     * Nếu từ khóa sau khi trim() rỗng hoặc chỉ toàn khoảng trắng, trả về toàn bộ sách.
     */
    suspend fun searchBooks(keyword: String): List<Book> {
        val trimmedKeyword = keyword.trim()
        if (trimmedKeyword.isEmpty()) {
            return getAllBooks()
        }
        return bookDao.searchBooksWithCategoryName(trimmedKeyword).map { it.toBook() }
    }
}