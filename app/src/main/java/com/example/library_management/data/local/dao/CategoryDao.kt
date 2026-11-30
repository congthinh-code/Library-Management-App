package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.library_management.data.local.entity.CategoryEntity

/**
 * Data Access Object (DAO) cho bảng "categories".
 * Cung cấp các thao tác truy vấn và quản lý danh mục sách trong Room Database.
 */
@Dao
interface CategoryDao {

    /**
     * Thêm mới một danh mục vào cơ sở dữ liệu.
     * Sử dụng OnConflictStrategy.IGNORE để tránh ghi đè hoặc xóa ngầm dữ liệu
     * khi trùng lặp UNIQUE index trên trường name.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    /**
     * Truy vấn thông tin danh mục dựa trên mã danh mục (categoryId).
     * Trả về CategoryEntity hoặc null nếu không tìm thấy.
     */
    @Query("SELECT * FROM categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Int): CategoryEntity?

    /**
     * Truy vấn thông tin danh mục dựa trên tên danh mục (name).
     * Trả về CategoryEntity hoặc null nếu không tìm thấy.
     */
    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun getCategoryByName(name: String): CategoryEntity?

    /**
     * Lấy toàn bộ danh sách danh mục có trong cơ sở dữ liệu,
     * sắp xếp theo tên danh mục (name) tăng dần (A-Z).
     */
    @Query("SELECT * FROM categories ORDER BY name ASC")
    suspend fun getAllCategories(): List<CategoryEntity>

    /**
     * Cập nhật thông tin chi tiết của danh mục.
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Update
    suspend fun updateCategory(category: CategoryEntity): Int

    /**
     * Xóa danh mục khỏi cơ sở dữ liệu.
     * Lưu ý: Do bảng books thiết lập ForeignKey.RESTRICT đối với categoryId,
     * hệ thống sẽ chặn thao tác xóa nếu vẫn còn sách thuộc danh mục này.
     * Trả về số lượng dòng dữ liệu đã bị xóa (Int).
     */
    @Delete
    suspend fun deleteCategory(category: CategoryEntity): Int
}