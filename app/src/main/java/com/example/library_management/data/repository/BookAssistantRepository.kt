package com.example.library_management.data.repository

import com.example.library_management.data.remote.BookContextBuilder
import com.example.library_management.data.remote.GroqService

class BookAssistantRepository(
    private val bookRepository: BookRepository,
    private val groqService: GroqService
) {

    suspend fun ask(question: String): String {
        val trimmedQuestion = question.trim()

        if (trimmedQuestion.isBlank()) {
            return "Bạn hãy nhập câu hỏi trước nhé."
        }

        // 1. Truy xuất sách phù hợp từ Room
        val relevantBooks = bookRepository.getBooksForAI(trimmedQuestion)

        // 2. Xây dựng ngữ cảnh cho Gemini
        val bookContext = BookContextBuilder.build(relevantBooks)

        // 3. Gửi câu hỏi cùng dữ liệu truy xuất đến Gemini
        return groqService.generateAnswer(
            question = trimmedQuestion,
            bookContext = bookContext
        )
    }
}
