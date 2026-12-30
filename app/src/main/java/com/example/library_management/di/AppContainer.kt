package com.example.library_management.di

import java.io.File
import android.content.Context
import com.example.library_management.data.local.database.LibraryDatabase
import com.example.library_management.data.remote.GroqService
import com.example.library_management.data.repository.BookAssistantRepository
import com.example.library_management.data.repository.BookRepository
import com.example.library_management.data.repository.BorrowRecordRepository
import com.example.library_management.data.repository.CategoryRepository
import com.example.library_management.data.repository.FavoriteRepository
import com.example.library_management.data.repository.UserRepository
import com.example.library_management.data.repository.AuthRepository
import com.example.library_management.ui.viewmodel.BookViewModelFactory
import com.example.library_management.ui.viewmodel.BorrowRecordViewModelFactory
import com.example.library_management.ui.viewmodel.CategoryViewModelFactory
import com.example.library_management.ui.viewmodel.FavoriteViewModelFactory
import com.example.library_management.ui.viewmodel.UserViewModelFactory
import com.example.library_management.ui.viewmodel.AuthViewModelFactory
import com.example.library_management.ui.viewmodel.BookAssistantViewModelFactory
import com.example.library_management.data.repository.NotificationRepository
import com.example.library_management.ui.viewmodel.NotificationViewModelFactory
import com.example.library_management.data.repository.BorrowReminderRepository

/**
 * Container quản lý khởi tạo thủ công (Manual DI) cho toàn bộ ứng dụng.
 * Mỗi Database, Repository và ViewModelFactory chỉ được khởi tạo một lần
 * trong suốt vòng đời của Application.
 */
class AppContainer(context: Context) {

    // Luôn dùng applicationContext để tránh rò rỉ bộ nhớ (memory leak) do giữ Activity Context
    private val appContext: Context = context.applicationContext

    // Khởi tạo Room Database thông qua Singleton có sẵn của dự án
    private val database: LibraryDatabase by lazy {
        LibraryDatabase.getDatabase(appContext)
    }

    // ==================== 5 REPOSITORY ====================

    val userRepository: UserRepository by lazy {
        UserRepository(database.userDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }

    val bookRepository: BookRepository by lazy {
        BookRepository(
            bookDao = database.bookDao(),
            coversDirectory = File(appContext.filesDir, "covers")
        )
    }

    val borrowRecordRepository: BorrowRecordRepository by lazy {
        BorrowRecordRepository(
            borrowRecordDao = database.borrowRecordDao(),
            bookDao = database.bookDao(),
            database = database
        )
    }

    val favoriteRepository: FavoriteRepository by lazy {
        FavoriteRepository(database.favoriteDao())
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            accountDao = database.accountDao(),
            userRepository = userRepository,
            database = database
        )
    }

    val notificationRepository: NotificationRepository by lazy {
        NotificationRepository(database.notificationDao())
    }

    val borrowReminderRepository: BorrowReminderRepository by lazy {
        BorrowReminderRepository(
            borrowRecordDao = database.borrowRecordDao(),
            notificationDao = database.notificationDao(),
            database = database
        )
    }

    // ==================== BOOK ASSISTANT ====================

    val groqService: GroqService by lazy {
        GroqService()
    }

    val bookAssistantRepository: BookAssistantRepository by lazy {
        BookAssistantRepository(
            bookRepository = bookRepository,
            groqService = groqService
        )
    }

    // ==================== 5 VIEWMODEL FACTORY ====================

    val userViewModelFactory: UserViewModelFactory by lazy {
        UserViewModelFactory(userRepository)
    }

    val categoryViewModelFactory: CategoryViewModelFactory by lazy {
        CategoryViewModelFactory(categoryRepository)
    }

    val bookViewModelFactory: BookViewModelFactory by lazy {
        BookViewModelFactory(bookRepository)
    }

    val borrowRecordViewModelFactory: BorrowRecordViewModelFactory by lazy {
        BorrowRecordViewModelFactory(
            borrowRecordRepository = borrowRecordRepository,
            notificationRepository = notificationRepository
        )
    }

    val favoriteViewModelFactory: FavoriteViewModelFactory by lazy {
        FavoriteViewModelFactory(favoriteRepository)
    }

    val authViewModelFactory: AuthViewModelFactory by lazy {
        AuthViewModelFactory(authRepository)
    }

    val bookAssistantViewModelFactory: BookAssistantViewModelFactory by lazy {
        BookAssistantViewModelFactory(bookAssistantRepository)
    }

    val notificationViewModelFactory: NotificationViewModelFactory by lazy {
        NotificationViewModelFactory(notificationRepository)
    }
}