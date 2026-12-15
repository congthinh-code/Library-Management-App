package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.repository.BookAssistantRepository
import kotlinx.coroutines.launch

class BookAssistantViewModel(
    private val repository: BookAssistantRepository
) : ViewModel() {

    var question = androidx.compose.runtime.mutableStateOf("")
        private set

    var answer = androidx.compose.runtime.mutableStateOf("")
        private set

    var isLoading = androidx.compose.runtime.mutableStateOf(false)
        private set

    var errorMessage = androidx.compose.runtime.mutableStateOf<String?>(null)
        private set

    fun onQuestionChange(value: String) {
        question.value = value
    }

    fun askQuestion() {
        val currentQuestion = question.value.trim()

        if (currentQuestion.isBlank() || isLoading.value) return

        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            answer.value = ""

            try {
                answer.value = repository.ask(currentQuestion)
            } catch (e: Exception) {
                errorMessage.value =
                    e.message ?: "Đã xảy ra lỗi khi kết nối trợ lý AI."
            } finally {
                isLoading.value = false
            }
        }
    }
}
