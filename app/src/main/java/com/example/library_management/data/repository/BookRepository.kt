package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.model.Book
import com.example.library_management.data.model.toBook
import java.io.File
import java.text.Normalizer
import java.util.Locale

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
     * Số bản đang được mượn và chưa trả, theo bookId.
     */
    suspend fun getBorrowedCounts(): Map<Int, Int> {
        return bookDao.getBorrowedBookIds().groupingBy { it }.eachCount()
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

        // Số còn lại luôn tính theo số phiếu mượn chưa trả
        val borrowedQuantity = bookDao.countBorrowedCopies(book.bookId)

        require(book.totalQuantity >= borrowedQuantity) {
            "Tổng số lượng mới không được nhỏ hơn số sách đang được mượn ($borrowedQuantity)."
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


    suspend fun getBooksForAI(question: String): List<Book> {
        val books = bookDao.getAllBooksForAI().map { it.toBook() }

        val keywords = tokenizeText(question)
            .filter { it !in AI_STOP_WORDS }
            .distinct()

        if (keywords.isEmpty()) return emptyList()

        return books.mapNotNull { book ->
            val titleWords = tokenizeText(book.title).toSet()
            val authorWords = tokenizeText(book.author).toSet()
            val categoryWords = tokenizeText(book.category).toSet()
            val descriptionWords = tokenizeText(book.description).toSet()

            var score = 0
            var matchedKeywords = 0

            keywords.forEach { keyword ->
                var keywordMatched = false

                if (keyword in titleWords) {
                    score += 5
                    keywordMatched = true
                }

                if (keyword in categoryWords) {
                    score += 4
                    keywordMatched = true
                }

                if (keyword in authorWords) {
                    score += 3
                    keywordMatched = true
                }

                if (keyword in descriptionWords) {
                    score += 1
                    keywordMatched = true
                }

                if (keywordMatched) {
                    matchedKeywords++
                }
            }

            val isRelevant = if (keywords.size == 1) {
                score >= 3
            } else {
                score >= 4
            }

            if (isRelevant) {
                Triple(book, score, matchedKeywords)
            } else {
                null
            }
        }
            .sortedWith(
                compareByDescending<Triple<Book, Int, Int>> { it.second }
                    .thenByDescending { it.third }
            )
            .take(5)
            .map { it.first }
    }



    private fun normalizeText(text: String): String {
        return Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        )
            .replace(Regex("\\p{M}+"), "")
            .replace('đ', 'd')
    }

    private fun tokenizeText(text: String): List<String> {
        return normalizeText(text)
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length >= 2 }
    }



    private val AI_STOP_WORDS = setOf(
        "toi", "minh", "ban",
        "muon", "tim", "cho",
        "mot", "cuon", "sach",
        "nao", "hay", "ve", "la",
        "co", "khong", "gi",
        "voi", "va", "cac", "nhung",
        "thu", "vien", "hien", "tai",
        "danh", "muc", "lien", "quan",
        "den", "duoc", "khong",
        "hoc", "doc", "goi", "can", "cua",
        "con", "the", "an"
    )

}
