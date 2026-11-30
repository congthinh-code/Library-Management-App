package com.example.library_management.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.library_management.data.local.dao.*
import com.example.library_management.data.local.entity.*

/**
 * Lớp Room Database chính của ứng dụng quản lý thư viện (Library Management).
 * Quản lý và kết nối toàn bộ 5 thực thể (Entities) và cung cấp các Data Access Objects (DAOs).
 */
@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        BookEntity::class,
        BorrowRecordEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LibraryDatabase : RoomDatabase() {

    // Cung cấp các DAO để thao tác với cơ sở dữ liệu
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun bookDao(): BookDao
    abstract fun borrowRecordDao(): BorrowRecordDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: LibraryDatabase? = null

        /**
         * Lấy thể hiện (instance) Singleton của LibraryDatabase.
         * Sử dụng synchronized để đảm bảo an toàn luồng (thread-safe) trong môi trường đa luồng.
         */
        fun getDatabase(context: Context): LibraryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LibraryDatabase::class.java,
                    "library_management.db"
                ).build().also { database ->
                    INSTANCE = database
                }
            }
        }
    }
}