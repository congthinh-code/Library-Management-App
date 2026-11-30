package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.CategoryDao
import com.example.library_management.data.local.entity.CategoryEntity

/**
 * Repository trung gian cho dữ liệu thể loại sách, kết nối CategoryDao với ViewModel / UI.
 * Nhận CategoryDao qua constructor để tách biệt tầng dữ liệu và dễ kiểm thử.
 */
class CategoryRepository(
    private val categoryDao: CategoryDao
) {

    /**
     * Lấy toàn bộ danh sách thể loại sách đã được sắp xếp A-Z theo DAO.
     */
    suspend fun getAllCategories(): List<CategoryEntity> {
        return categoryDao.getAllCategories()
    }

    /**
     * Lấy thông tin một thể loại theo categoryId.
     * Trả về null nếu không tìm thấy.
     */
    suspend fun getCategoryById(categoryId: Int): CategoryEntity? {
        return categoryDao.getCategoryById(categoryId)
    }

    /**
     * Tìm thể loại theo tên sau khi chuẩn hóa khoảng trắng đầu/cuối.
     * Trả về null nếu tên rỗng hoặc chỉ toàn khoảng trắng.
     */
    suspend fun getCategoryByName(name: String): CategoryEntity? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return null
        }
        return categoryDao.getCategoryByName(trimmedName)
    }

    /**
     * Thêm thể loại mới sau khi kiểm tra tên không rỗng và chuẩn hóa khoảng trắng.
     * Trả về rowId mới hoặc -1L nếu bị bỏ qua do trùng tên (UNIQUE index + IGNORE).
     */
    suspend fun insertCategory(category: CategoryEntity): Long {
        val trimmedName = category.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên thể loại không được để trống." }

        val normalizedCategory = category.copy(name = trimmedName)
        return categoryDao.insertCategory(normalizedCategory)
    }

    /**
     * Cập nhật thông tin thể loại sau khi kiểm tra tên không rỗng và chuẩn hóa khoảng trắng.
     * Trả về số dòng dữ liệu được cập nhật.
     */
    suspend fun updateCategory(category: CategoryEntity): Int {
        val trimmedName = category.name.trim()
        require(trimmedName.isNotEmpty()) { "Tên thể loại không được để trống." }

        val normalizedCategory = category.copy(name = trimmedName)
        return categoryDao.updateCategory(normalizedCategory)
    }

    /**
     * Xóa thể loại thông qua DAO.
     * Giữ nguyên ràng buộc ForeignKey.RESTRICT (nếu còn sách thuộc thể loại này, SQLite sẽ báo lỗi).
     */
    suspend fun deleteCategory(category: CategoryEntity): Int {
        return categoryDao.deleteCategory(category)
    }
}