package com.example.library_management.data.remote

import com.example.library_management.data.model.Book

object BookContextBuilder {

    fun build(books: List<Book>): String {
        if (books.isEmpty()) {
            return "Không tìm thấy sách phù hợp trong thư viện."
        }

        return books.mapIndexed { index, book ->
            """
            Sách ${index + 1}:
            - Tên sách: ${book.title}
            - Tác giả: ${book.author}
            - Thể loại: ${book.category}
            - Số lượng còn lại: ${book.quantity}
            - Mô tả: ${book.description}
            """.trimIndent()
        }.joinToString(separator = "\n\n")
    }
}
