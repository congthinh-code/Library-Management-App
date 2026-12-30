package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.model.BookWithCategoryName

/**
 * Data Access Object (DAO) cho bảng "books".
 * Cung cấp các thao tác truy vấn, tìm kiếm và quản lý thông tin đầu sách trong Room Database.
 */
@Dao
interface BookDao {

    /**
     * Thêm mới một đầu sách vào cơ sở dữ liệu.
     * Sử dụng OnConflictStrategy.IGNORE để tránh ghi đè dữ liệu khi trùng khóa chính (bookId).
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBook(book: BookEntity): Long

    /**
     * Truy vấn thông tin đầu sách dựa trên khóa chính (bookId).
     * Trả về BookEntity hoặc null nếu không tìm thấy.
     */
    @Query("SELECT * FROM books WHERE bookId = :bookId LIMIT 1")
    suspend fun getBookById(bookId: Int): BookEntity?

    /**
     * Lấy toàn bộ danh sách sách có trong cơ sở dữ liệu,
     * sắp xếp theo tên sách (title) tăng dần (A-Z).
     */
    @Query("SELECT * FROM books ORDER BY title ASC")
    suspend fun getAllBooks(): List<BookEntity>

    /**
     * Lấy danh sách sách thuộc một danh mục cụ thể dựa trên categoryId.
     */
    @Query("SELECT * FROM books WHERE categoryId = :categoryId ORDER BY title ASC")
    suspend fun getBooksByCategory(categoryId: Int): List<BookEntity>

    /**
     * Tìm kiếm sách theo từ khóa (khớp một phần) trong tên sách (title) hoặc tên tác giả (author).
     * Sử dụng toán tử LIKE kết hợp biểu thức '|| :keyword ||' để bao bọc từ khóa tìm kiếm.
     */
    @Query("SELECT * FROM books WHERE title LIKE '%' || :keyword || '%' OR author LIKE '%' || :keyword || '%' ORDER BY title ASC")
    suspend fun searchBooks(keyword: String): List<BookEntity>

    /**
     * Cập nhật thông tin chi tiết của đầu sách.
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Update
    suspend fun updateBook(book: BookEntity): Int

    /**
     * Xóa đầu sách khỏi cơ sở dữ liệu.
     * Lưu ý quan hệ ràng buộc:
     * - Bảng borrow_records thiết lập ForeignKey.RESTRICT sẽ ngăn chặn việc xóa sách nếu vẫn còn lịch sử mượn.
     * - Bảng favorites thiết lập ForeignKey.CASCADE sẽ tự động xóa các mục yêu thích tương ứng.
     * Trả về số lượng dòng dữ liệu đã bị xóa (Int).
     */
    @Delete
    suspend fun deleteBook(book: BookEntity): Int

    /**
     * Cập nhật số lượng sách khả dụng (availableQuantity) của một đầu sách.
     * Chỉ thực hiện cập nhật khi thỏa mãn điều kiện an toàn: newQuantity >= 0 và newQuantity <= totalQuantity.
     * Trả về số dòng dữ liệu được cập nhật thành công (Int).
     */
    @Query("UPDATE books SET availableQuantity = :newQuantity WHERE bookId = :bookId AND :newQuantity >= 0 AND :newQuantity <= totalQuantity")
    suspend fun updateAvailableQuantity(bookId: Int, newQuantity: Int): Int

    /**
     * Giảm số lượng sách khả dụng đi 1 khi vẫn còn sách.
     * Tránh cho số lượng khả dụng bị âm.
     * Trả về 1 nếu cập nhật thành công, 0 nếu không thể cập nhật.
     */
    @Query("""
    UPDATE books
    SET availableQuantity = availableQuantity - 1
    WHERE bookId = :bookId
    AND availableQuantity > 0
""")
    suspend fun decreaseAvailableQuantity(bookId: Int): Int

    // --- Truy vấn SQL INNER JOIN trả về BookWithCategoryName ---

    /**
     * Lấy toàn bộ sách kèm tên thể loại, sắp xếp theo title tăng dần.
     */
    @Query(
        """
        SELECT
            b.bookId AS bookId,
            b.categoryId AS categoryId,
            b.title AS title,
            b.author AS author,
            c.name AS categoryName,
            b.availableQuantity AS availableQuantity,
            b.description AS description,
            b.coverImage AS coverImage
        FROM books AS b
        INNER JOIN categories AS c ON b.categoryId = c.categoryId
        ORDER BY b.title ASC
        """
    )
    suspend fun getAllBooksWithCategoryName(): List<BookWithCategoryName>

    /**
     * Lấy một sách theo bookId kèm tên thể loại.
     */
    @Query(
        """
        SELECT
            b.bookId AS bookId,
            b.categoryId AS categoryId,
            b.title AS title,
            b.author AS author,
            c.name AS categoryName,
            b.availableQuantity AS availableQuantity,
            b.description AS description,
            b.coverImage AS coverImage
        FROM books AS b
        INNER JOIN categories AS c ON b.categoryId = c.categoryId
        WHERE b.bookId = :bookId
        LIMIT 1
        """
    )
    suspend fun getBookWithCategoryNameById(bookId: Int): BookWithCategoryName?

    /**
     * Lấy danh sách sách theo categoryId kèm tên thể loại, sắp xếp theo title tăng dần.
     */
    @Query(
        """
        SELECT
            b.bookId AS bookId,
            b.categoryId AS categoryId,
            b.title AS title,
            b.author AS author,
            c.name AS categoryName,
            b.availableQuantity AS availableQuantity,
            b.description AS description,
            b.coverImage AS coverImage
        FROM books AS b
        INNER JOIN categories AS c ON b.categoryId = c.categoryId
        WHERE b.categoryId = :categoryId
        ORDER BY b.title ASC
        """
    )
    suspend fun getBooksWithCategoryNameByCategory(categoryId: Int): List<BookWithCategoryName>

    /**
     * Tìm kiếm sách theo title hoặc author kèm tên thể loại, sắp xếp theo title tăng dần.
     */
    @Query(
        """
        SELECT
            b.bookId AS bookId,
            b.categoryId AS categoryId,
            b.title AS title,
            b.author AS author,
            c.name AS categoryName,
            b.availableQuantity AS availableQuantity,
            b.description AS description,
            b.coverImage AS coverImage
        FROM books AS b
        INNER JOIN categories AS c ON b.categoryId = c.categoryId
        WHERE b.title LIKE '%' || :keyword || '%' OR b.author LIKE '%' || :keyword || '%'
        ORDER BY b.title ASC
        """
    )
    suspend fun searchBooksWithCategoryName(keyword: String): List<BookWithCategoryName>

    /**
     * Tăng số lượng sách khả dụng đi 1 khi chưa đạt tổng số lượng.
     * Trả về 1 nếu cập nhật thành công, 0 nếu không thể cập nhật.
     */
    @Query("""
    UPDATE books
    SET availableQuantity = availableQuantity + 1
    WHERE bookId = :bookId
    AND availableQuantity < totalQuantity
""")
    suspend fun increaseAvailableQuantity(bookId: Int): Int

    /**
     * Cập nhật ảnh bìa nếu sách chưa có ảnh.
     * Không ghi đè ảnh bìa đã được thiết lập.
     */
    @Query("""
    UPDATE books
    SET coverImage = :coverImage
    WHERE bookId = :bookId
    AND (coverImage IS NULL OR coverImage = '')
""")
    suspend fun updateBookCover(
        bookId: Int,
        coverImage: String
    ): Int

    /**
     * Đếm số sách đang sử dụng cùng một đường dẫn ảnh bìa.
     */
    @Query("SELECT COUNT(*) FROM books WHERE coverImage = :coverImage")
    suspend fun countBooksUsingCover(coverImage: String): Int

    /**
     * Đếm số bản của một đầu sách đang được mượn và chưa trả.
     */
    @Query("SELECT COUNT(*) FROM borrow_records WHERE bookId = :bookId AND returnDate IS NULL")
    suspend fun countBorrowedCopies(bookId: Int): Int

    /**
     * Lấy bookId của từng phiếu mượn chưa trả (mỗi phiếu một dòng).
     */
    @Query("SELECT bookId FROM borrow_records WHERE returnDate IS NULL")
    suspend fun getBorrowedBookIds(): List<Int>

    @Query("""
    SELECT
        b.bookId AS bookId,
        b.categoryId AS categoryId,
        b.title AS title,
        b.author AS author,
        c.name AS categoryName,
        b.availableQuantity AS availableQuantity,
        b.description AS description,
        b.coverImage AS coverImage
    FROM books AS b
    INNER JOIN categories AS c ON b.categoryId = c.categoryId
    ORDER BY b.title ASC
""")
    suspend fun getAllBooksForAI(): List<BookWithCategoryName>
}