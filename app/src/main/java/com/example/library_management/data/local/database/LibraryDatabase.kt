
package com.example.library_management.data.local.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.withTransaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.library_management.data.local.database.Converters
import com.example.library_management.data.local.dao.BookDao
import com.example.library_management.data.local.dao.BorrowRecordDao
import com.example.library_management.data.local.dao.CategoryDao
import com.example.library_management.data.local.dao.FavoriteDao
import com.example.library_management.data.local.dao.UserDao
import com.example.library_management.data.local.dao.AccountDao
import com.example.library_management.data.local.dao.NotificationDao
import com.example.library_management.data.local.entity.AccountEntity
import com.example.library_management.data.local.entity.BookEntity
import com.example.library_management.data.local.entity.BorrowRecordEntity
import com.example.library_management.data.local.entity.CategoryEntity
import com.example.library_management.data.local.entity.FavoriteEntity
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.data.local.entity.NotificationEntity
import com.example.library_management.data.model.BorrowStatus
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `accounts` (
                `username` TEXT NOT NULL,
                `passwordHash` TEXT NOT NULL,
                `salt` TEXT NOT NULL,
                `role` TEXT NOT NULL,
                `studentId` TEXT,
                `isActive` INTEGER NOT NULL,
                PRIMARY KEY(`username`),
                FOREIGN KEY(`studentId`)
                    REFERENCES `users`(`studentId`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
            `index_accounts_studentId`
            ON `accounts` (`studentId`)
            """.trimIndent()
        )
    }
}


val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notifications` (
                `notificationId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `studentId` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `message` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `isRead` INTEGER NOT NULL,
                `relatedRecordId` INTEGER,
                FOREIGN KEY(`studentId`)
                    REFERENCES `users`(`studentId`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_notifications_studentId`
            ON `notifications` (`studentId`)
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_notifications_studentId_isRead`
            ON `notifications` (`studentId`, `isRead`)
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_notifications_studentId_relatedRecordId`
            ON `notifications` (`studentId`, `relatedRecordId`)
            """.trimIndent()
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            ALTER TABLE borrow_records
            ADD COLUMN fineAmount INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE borrow_records
            ADD COLUMN finePaid INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE borrow_records
            ADD COLUMN finePaidAt INTEGER
            """.trimIndent()
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL("""
            ALTER TABLE borrow_records
            ADD COLUMN reminder2DaysSent INTEGER NOT NULL DEFAULT 0
        """.trimIndent())

        db.execSQL("""
            ALTER TABLE borrow_records
            ADD COLUMN reminder1DaySent INTEGER NOT NULL DEFAULT 0
        """.trimIndent())

        db.execSQL("""
            ALTER TABLE borrow_records
            ADD COLUMN overdueReminderSent INTEGER NOT NULL DEFAULT 0
        """.trimIndent())
    }
}

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        BookEntity::class,
        BorrowRecordEntity::class,
        FavoriteEntity::class,
        AccountEntity::class,
        NotificationEntity::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LibraryDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun bookDao(): BookDao
    abstract fun borrowRecordDao(): BorrowRecordDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun accountDao(): AccountDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        private const val TAG = "LibraryDatabaseSeed"
        private const val DATABASE_NAME = "library_management.db"

        @Volatile
        private var INSTANCE: LibraryDatabase? = null

        fun getDatabase(context: Context): LibraryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LibraryDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .addCallback(DatabaseSeedCallback())
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseSeedCallback : Callback() {

        private val applicationScope =
            CoroutineScope(SupervisorJob() + Dispatchers.IO)

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)

            applicationScope.launch {
                val database = INSTANCE

                if (database == null) {
                    Log.e(
                        TAG,
                        "Không thể Seed Data vì INSTANCE của LibraryDatabase chưa sẵn sàng."
                    )
                    return@launch
                }

                try {
                    database.withTransaction {
                        // Chỉ nạp dữ liệu mẫu cho database mới, không thêm lại
                        // sách hoặc phiếu mượn mẫu mà người dùng đã xóa.
                        if (
                            database.bookDao().getAllBooks().isEmpty() &&
                            database.borrowRecordDao().getAllBorrowRecords().isEmpty()
                        ) {
                            seedMissingCategoriesAndBooks(database)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(
                        TAG,
                        "Lỗi khi Seed Data, transaction đã được rollback.",
                        e
                    )
                }
            }
        }

        private suspend fun seedMissingCategoriesAndBooks(
            database: LibraryDatabase
        ) {
            val categoryDao = database.categoryDao()
            val bookDao = database.bookDao()
            val userDao = database.userDao()

            // 0. Tạo sinh viên thử nghiệm nếu chưa tồn tại
            val testStudent = UserEntity(
                studentId = "SV001",
                fullName = "Sinh viên thử nghiệm",
                email = "sv001@example.com",
                faculty = "Công nghệ thông tin",
                className = "CNTT",
                avatarUrl = null
            )

            if (userDao.getUserById(testStudent.studentId) == null) {
                userDao.insertUser(testStudent)
            }

            val seedCategories = listOf(
                CategoryEntity(
                    name = "Lập trình",
                    description = "Tài liệu về tư duy lập trình, kỹ thuật phần mềm và thực hành viết mã"
                ),
                CategoryEntity(
                    name = "Java",
                    description = "Sách và giáo trình lập trình ngôn ngữ Java và hệ sinh thái JVM"
                ),
                CategoryEntity(
                    name = "Kotlin",
                    description = "Tài liệu lập trình Kotlin cho ứng dụng Android và phát triển phần mềm hiện đại"
                ),
                CategoryEntity(
                    name = "Thuật toán",
                    description = "Cấu trúc dữ liệu, thiết kế và phân tích độ phức tạp thuật toán"
                ),
                CategoryEntity(
                    name = "Cơ sở dữ liệu",
                    description = "Mô hình dữ liệu, thiết kế CSDL quan hệ, SQL và quản trị dữ liệu"
                ),
                CategoryEntity(
                    name = "Công nghệ thông tin",
                    description = "Kiến thức tổng quan về khoa học máy tính, hệ thống và công nghệ thông tin"
                ),
                CategoryEntity(
                    name = "Tiểu thuyết",
                    description = "Các tác phẩm văn học có cốt truyện, nhân vật và nội dung phản ánh đời sống, xã hội."
                ),
                CategoryEntity(
                    name = "Truyện ngắn – Tản văn",
                    description = "Các tác phẩm truyện ngắn, tản văn và văn xuôi ngắn với nội dung đa dạng."
                ),
                CategoryEntity(
                    name = "Light Novel",
                    description = "Các tác phẩm tiểu thuyết nhẹ, thường có phong cách kể chuyện hiện đại và hình minh họa."
                ),
                CategoryEntity(
                    name = "Câu chuyện cuộc đời",
                    description = "Sách về tiểu sử, tự truyện, hồi ký và những câu chuyện truyền cảm hứng từ cuộc đời con người."
                ),
                CategoryEntity(
                    name = "Chính trị",
                    description = "Sách về chính trị, tư tưởng, quan hệ quốc tế và các vấn đề chính trị - xã hội."
                ),
                CategoryEntity(
                    name = "Tâm lý",
                    description = "Sách về tâm lý học, cảm xúc, hành vi, tư duy và phát triển bản thân."
                ),
                CategoryEntity(
                    name = "Tiếng Anh",
                    description = "Giáo trình và tài liệu học tiếng Anh, bao gồm từ vựng, ngữ pháp, giao tiếp và luyện thi."
                ),
                CategoryEntity(
                    name = "Tiếng Nhật",
                    description = "Giáo trình và tài liệu học tiếng Nhật, bao gồm từ vựng, ngữ pháp, giao tiếp và luyện thi."
                )
            )

            // 1. Kiểm tra từng danh mục và chỉ chèn nếu chưa tồn tại
            for (category in seedCategories) {
                if (categoryDao.getCategoryByName(category.name) == null) {
                    categoryDao.insertCategory(category)
                }
            }

            // 2. Lấy categoryId thực tế từ database
            val categoryIdMap = mutableMapOf<String, Int>()

            for (category in seedCategories) {
                val existingCategory =
                    categoryDao.getCategoryByName(category.name)

                if (existingCategory != null) {
                    categoryIdMap[category.name] = existingCategory.categoryId
                } else {
                    Log.w(
                        TAG,
                        "Không tìm thấy categoryId cho danh mục '${category.name}'."
                    )
                }
            }

            fun resolveCategoryId(
                categoryName: String,
                bookTitle: String
            ): Int? {
                val id = categoryIdMap[categoryName]

                if (id == null) {
                    Log.w(
                        TAG,
                        "Bỏ qua sách '$bookTitle' vì không tìm thấy categoryId cho '$categoryName'."
                    )
                }

                return id
            }

            data class SeedBookSpec(
                val bookId: Int,
                val categoryName: String,
                val title: String,
                val author: String,
                val publisher: String,
                val publishYear: Int,
                val description: String,
                val coverImage: String?,
                val totalQuantity: Int,
                val availableQuantity: Int
            )

            val seedBooks = listOf(
                SeedBookSpec(
                    bookId = 101,
                    categoryName = "Lập trình",
                    title = "Clean Code",
                    author = "Robert C. Martin",
                    publisher = "Prentice Hall",
                    publishYear = 2008,
                    description = "Hướng dẫn viết mã sạch, dễ đọc, dễ bảo trì và tái cấu trúc trong phát triển phần mềm.",
                    coverImage = null,
                    totalQuantity = 10,
                    availableQuantity = 9
                ),
                SeedBookSpec(
                    bookId = 102,
                    categoryName = "Lập trình",
                    title = "The Pragmatic Programmer",
                    author = "Andrew Hunt, David Thomas",
                    publisher = "Addison-Wesley",
                    publishYear = 2019,
                    description = "Cẩm nang tư duy, thực hành và kỹ năng nghề nghiệp dành cho lập trình viên chuyên nghiệp.",
                    coverImage = null,
                    totalQuantity = 8,
                    availableQuantity = 8
                ),
                SeedBookSpec(
                    bookId = 103,
                    categoryName = "Java",
                    title = "Effective Java",
                    author = "Joshua Bloch",
                    publisher = "Addison-Wesley",
                    publishYear = 2018,
                    description = "Tập hợp các thực hành tốt nhất và chuẩn mực khi lập trình ngôn ngữ Java.",
                    coverImage = null,
                    totalQuantity = 9,
                    availableQuantity = 9
                ),
                SeedBookSpec(
                    bookId = 104,
                    categoryName = "Java",
                    title = "Head First Java",
                    author = "Kathy Sierra, Bert Bates",
                    publisher = "O'Reilly Media",
                    publishYear = 2022,
                    description = "Giáo trình nhập môn lập trình Java trực quan, dễ tiếp cận cho người mới bắt đầu.",
                    coverImage = null,
                    totalQuantity = 7,
                    availableQuantity = 7
                ),
                SeedBookSpec(
                    bookId = 105,
                    categoryName = "Java",
                    title = "Java: The Complete Reference",
                    author = "Herbert Schildt",
                    publisher = "McGraw Hill",
                    publishYear = 2021,
                    description = "Tài liệu tham khảo toàn diện về cú pháp, thư viện chuẩn và các tính năng của Java.",
                    coverImage = null,
                    totalQuantity = 6,
                    availableQuantity = 6
                ),
                SeedBookSpec(
                    bookId = 106,
                    categoryName = "Kotlin",
                    title = "Kotlin in Action",
                    author = "Dmitry Jemerov, Svetlana Isakova",
                    publisher = "Manning Publications",
                    publishYear = 2017,
                    description = "Hướng dẫn chuyên sâu về ngôn ngữ Kotlin, coroutines, DSL và khả năng tương tác với Java.",
                    coverImage = null,
                    totalQuantity = 8,
                    availableQuantity = 7
                ),
                SeedBookSpec(
                    bookId = 107,
                    categoryName = "Kotlin",
                    title = "Programming Kotlin",
                    author = "Venkat Subramaniam",
                    publisher = "Pragmatic Bookshelf",
                    publishYear = 2019,
                    description = "Khám phá lập trình hàm, bất đồng bộ và thiết kế mã nguồn hiệu quả với Kotlin.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 108,
                    categoryName = "Thuật toán",
                    title = "Introduction to Algorithms",
                    author = "Thomas H. Cormen và cộng sự",
                    publisher = "MIT Press",
                    publishYear = 2022,
                    description = "Giáo trình nền tảng về cấu trúc dữ liệu, thiết kế và phân tích độ phức tạp thuật toán.",
                    coverImage = null,
                    totalQuantity = 10,
                    availableQuantity = 10
                ),
                SeedBookSpec(
                    bookId = 109,
                    categoryName = "Thuật toán",
                    title = "Grokking Algorithms",
                    author = "Aditya Bhargava",
                    publisher = "Manning Publications",
                    publishYear = 2016,
                    description = "Giải thích các thuật toán phổ biến bằng minh họa trực quan và ví dụ dễ hiểu.",
                    coverImage = null,
                    totalQuantity = 7,
                    availableQuantity = 7
                ),
                SeedBookSpec(
                    bookId = 110,
                    categoryName = "Cơ sở dữ liệu",
                    title = "Database System Concepts",
                    author = "Abraham Silberschatz và cộng sự",
                    publisher = "McGraw Hill",
                    publishYear = 2019,
                    description = "Kiến thức cốt lõi về mô hình dữ liệu quan hệ, SQL, giao dịch, chỉ mục và quản trị CSDL.",
                    coverImage = null,
                    totalQuantity = 9,
                    availableQuantity = 9
                ),
                SeedBookSpec(
                    bookId = 111,
                    categoryName = "Cơ sở dữ liệu",
                    title = "Learning SQL",
                    author = "Alan Beaulieu",
                    publisher = "O'Reilly Media",
                    publishYear = 2020,
                    description = "Hướng dẫn thực hành truy vấn, tạo bảng, tối ưu câu lệnh và làm việc với cơ sở dữ liệu quan hệ.",
                    coverImage = null,
                    totalQuantity = 6,
                    availableQuantity = 6
                ),
                SeedBookSpec(
                    bookId = 112,
                    categoryName = "Công nghệ thông tin",
                    title = "Computer Science: An Overview",
                    author = "J. Glenn Brookshear",
                    publisher = "Pearson",
                    publishYear = 2019,
                    description = "Tổng quan khoa học máy tính từ kiến trúc hệ thống, mạng máy tính đến kỹ nghệ phần mềm.",
                    coverImage = null,
                    totalQuantity = 8,
                    availableQuantity = 8
                ),

                SeedBookSpec(
                    bookId = 125,
                    categoryName = "Tiểu thuyết",
                    title = "Mắt biếc",
                    author = "Nguyễn Nhật Ánh",
                    publisher = "NXB Trẻ",
                    publishYear = 2026,
                    description = "Tiểu thuyết kể về tình cảm trong sáng, đơn phương và những ký ức tuổi học trò của Ngạn dành cho Hà Lan. Tác phẩm khai thác tình yêu, tuổi thơ và sự trưởng thành.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 126,
                    categoryName = "Tiểu thuyết",
                    title = "Mưa đỏ",
                    author = "Chu Lai",
                    publisher = "NXB Quân đội nhân dân",
                    publishYear = 2025,
                    description = "Tiểu thuyết viết về chiến tranh, người lính và sự hy sinh trong cuộc chiến bảo vệ Thành cổ Quảng Trị. Tác phẩm khắc họa tinh thần chiến đấu, tình đồng đội và khát vọng hòa bình.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 115,
                    categoryName = "Tiểu thuyết",
                    title = "Cảm ơn người lớn",
                    author = "Nguyễn Nhật Ánh",
                    publisher = "NXB Trẻ",
                    publishYear = 2018,
                    description = "Tác phẩm kể về thế giới tuổi thơ với những tình bạn, kỷ niệm và góc nhìn hồn nhiên về cuộc sống. Cuốn sách gợi nhắc người đọc trân trọng những điều giản dị.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 116,
                    categoryName = "Truyện ngắn – Tản văn",
                    title = "Chí Phèo",
                    author = "Nam Cao",
                    publisher = "NXB Văn học",
                    publishYear = 2017,
                    description = "Tác phẩm văn học hiện thực nổi tiếng của Nam Cao, phản ánh bi kịch của người nông dân bị tha hóa trong xã hội cũ và khát vọng được sống lương thiện.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 117,
                    categoryName = "Truyện ngắn – Tản văn",
                    title = "Giao thừa",
                    author = "Nguyễn Ngọc Tư",
                    publisher = "NXB Trẻ",
                    publishYear = 2019,
                    description = "Tập truyện mang phong cách văn chương Nguyễn Ngọc Tư, khai thác những phận người bình dị, tình cảm gia đình, nỗi niềm và những góc khuất trong đời sống.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 118,
                    categoryName = "Truyện ngắn – Tản văn",
                    title = "Yên",
                    author = "Lê Đỗ Quỳnh Hương",
                    publisher = "NXB Trẻ",
                    publishYear = 2018,
                    description = "Cuốn sách chia sẻ những suy ngẫm về sự bình an, cách nhìn nhận cuộc sống và hành trình tìm kiếm sự cân bằng trong tâm hồn.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 119,
                    categoryName = "Light Novel",
                    title = "Đứa con của thời tiết",
                    author = "Makoto Shinkai",
                    publisher = "NXB Hà Nội",
                    publishYear = 2021,
                    description = "Câu chuyện xoay quanh Hodaka và Hina, một cô gái có khả năng điều khiển thời tiết. Tác phẩm kết hợp tình yêu tuổi trẻ, yếu tố kỳ ảo và những lựa chọn giữa con người với thiên nhiên.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 120,
                    categoryName = "Light Novel",
                    title = "Nàng thợ may tinh linh",
                    author = "Zeroki, minh họa Takeoka Miho",
                    publisher = "NXB Hà Nội",
                    publishYear = 2023,
                    description = "Tác phẩm thuộc thể loại giả tưởng, xoay quanh thế giới tinh linh và nghề may, kết hợp các yếu tố phiêu lưu, phép thuật và những mối quan hệ giữa các nhân vật.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 121,
                    categoryName = "Light Novel",
                    title = "5 centimet trên giây",
                    author = "Makoto Shinkai",
                    publisher = "NXB Hồng Đức",
                    publishYear = 2026,
                    description = "Câu chuyện về tình cảm, khoảng cách và sự trưởng thành của hai con người qua thời gian. Tác phẩm gợi lên nỗi nhớ, những ký ức tuổi trẻ và sự thay đổi trong cuộc sống.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 122,
                    categoryName = "Câu chuyện cuộc đời",
                    title = "Người thầy",
                    author = "Nguyễn Chí Vịnh",
                    publisher = "NXB Quân đội nhân dân",
                    publishYear = 2023,
                    description = "Tác phẩm thuộc nhóm sách về con người và cuộc đời, gợi mở những suy ngẫm về vai trò người thầy, sự dìu dắt, tri thức và những giá trị trong hành trình trưởng thành.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 123,
                    categoryName = "Câu chuyện cuộc đời",
                    title = "Hành trình vì hòa bình",
                    author = "Nguyễn Chí Vịnh",
                    publisher = "NXB Quân đội nhân dân",
                    publishYear = 2025,
                    description = "Tác phẩm đề cập đến hành trình đóng góp cho hòa bình, tinh thần trách nhiệm, hoạt động đối ngoại và khát vọng xây dựng một thế giới ổn định, hợp tác.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                ),
                SeedBookSpec(
                    bookId = 124,
                    categoryName = "Câu chuyện cuộc đời",
                    title = "Lời từ biệt bầu trời",
                    author = "Đinh Lê Hương",
                    publisher = "NXB Phụ nữ Việt Nam",
                    publishYear = 2025,
                    description = "Cuốn sách mang chủ đề về con người, cuộc đời và những suy ngẫm trước các biến cố, sự chia xa và giá trị của những điều bình dị trong cuộc sống.",
                    coverImage = null,
                    totalQuantity = 5,
                    availableQuantity = 5
                )

            )

            // 3. Kiểm tra từng bookId và chỉ thêm sách chưa tồn tại
            for (spec in seedBooks) {
                if (bookDao.getBookById(spec.bookId) != null) {
                    continue
                }

                val resolvedCategoryId =
                    resolveCategoryId(spec.categoryName, spec.title) ?: continue

                val safeTotalQuantity = spec.totalQuantity.coerceAtLeast(1)
                val safeAvailableQuantity =
                    spec.availableQuantity.coerceIn(0, safeTotalQuantity)

                bookDao.insertBook(
                    BookEntity(
                        bookId = spec.bookId,
                        categoryId = resolvedCategoryId,
                        title = spec.title,
                        author = spec.author,
                        publisher = spec.publisher,
                        publishYear = spec.publishYear,
                        description = spec.description,
                        coverImage = spec.coverImage,
                        totalQuantity = safeTotalQuantity,
                        availableQuantity = safeAvailableQuantity
                    )
                )
            }

            // 3.1. Cập nhật ảnh bìa cho 12 sách mẫu
            // Chỉ cập nhật nếu coverImage đang NULL hoặc rỗng.

            val seedBookCovers = mapOf(
                // 12 sách CNTT hiện có
                101 to "book_clean_code",
                102 to "book_pragmatic_programmer",
                103 to "book_effective_java",
                104 to "book_head_first_java",
                105 to "book_java_reference",
                106 to "book_kotlin_in_action",
                107 to "book_programming_kotlin",
                108 to "book_algorithms",
                109 to "book_grokking_algorithms",
                110 to "book_database_system",
                111 to "book_learning_sql",
                112 to "book_computer_science",

                // Tiểu thuyết
                125 to "book_mat_biec",
                126 to "book_mua_do",
                115 to "book_cam_on_nguoi_lon",

                // Truyện ngắn – Tản văn
                116 to "book_chi_pheo",
                117 to "book_giao_thua",
                118 to "book_yen",

                // Light Novel
                119 to "book_dua_con_cua_thoi_tiet",
                120 to "book_nang_tho_may_tinh_linh",
                121 to "book_5_centimet_tren_giay",

                // Câu chuyện cuộc đời
                122 to "book_nguoi_thay",
                123 to "book_hanh_trinh_vi_hoa_binh",
                124 to "book_loi_tu_biet_bau_troi"
            )


            for ((bookId, coverImage) in seedBookCovers) {
                val updatedRows = bookDao.updateBookCover(
                    bookId = bookId,
                    coverImage = coverImage
                )

                Log.d(
                    TAG,
                    "Book ID=$bookId, cập nhật ảnh bìa: $updatedRows"
                )
            }

            // 4. Seed lịch sử mượn thử nghiệm nếu SV001 chưa có lịch sử
            val borrowRecordDao = database.borrowRecordDao()
            val existingRecords =
                borrowRecordDao.getBorrowRecordsByStudent("SV001")

            if (existingRecords.isEmpty()) {

                val dateFormatter =
                    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                        isLenient = false
                    }

                fun toTimestamp(date: String): Long {
                    return requireNotNull(dateFormatter.parse(date)).time
                }

                val testBorrowRecords = listOf(
                    // Đang mượn: Clean Code
                    BorrowRecordEntity(
                        studentId = "SV001",
                        bookId = 101,
                        borrowDate = toTimestamp("2026-11-25"),
                        dueDate = toTimestamp("2026-12-09"),
                        returnDate = null,
                        status = BorrowStatus.BORROWING
                    ),

                    // Đã trả: Effective Java
                    BorrowRecordEntity(
                        studentId = "SV001",
                        bookId = 103,
                        borrowDate = toTimestamp("2026-11-01"),
                        dueDate = toTimestamp("2026-11-15"),
                        returnDate = toTimestamp("2026-11-12"),
                        status = BorrowStatus.RETURNED
                    ),

                    // Quá hạn: Kotlin in Action
                    BorrowRecordEntity(
                        studentId = "SV001",
                        bookId = 106,
                        borrowDate = toTimestamp("2026-10-01"),
                        dueDate = toTimestamp("2026-10-15"),
                        returnDate = null,
                        status = BorrowStatus.OVERDUE
                    )
                )

                testBorrowRecords.forEach { record ->
                    borrowRecordDao.insertBorrowRecord(record)
                }

                Log.d(
                    TAG,
                    "Đã tạo ${testBorrowRecords.size} bản ghi mượn thử nghiệm cho SV001."
                )
            } else {
                Log.d(
                    TAG,
                    "SV001 đã có lịch sử mượn, bỏ qua seed dữ liệu thử nghiệm."
                )
            }
        }
    }
}
