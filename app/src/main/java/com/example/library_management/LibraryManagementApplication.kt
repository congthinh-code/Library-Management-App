package com.example.library_management

import android.app.Application
import com.example.library_management.di.AppContainer

/**
 * Lớp Application tùy chỉnh của ứng dụng "Thư Viện Số".
 * Khởi tạo AppContainer một lần khi ứng dụng bắt đầu chạy.
 */
class LibraryManagementApplication : Application() {

    // Khởi tạo muộn an toàn trong onCreate(), đảm bảo context đã sẵn sàng
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Truyền chính Application (cũng là một Context an toàn) vào AppContainer
        appContainer = AppContainer(this)
    }
}