package com.example.library_management.data.repository

import com.example.library_management.data.local.dao.FavoriteDao
import com.example.library_management.data.local.entity.FavoriteEntity

/**
 * Repository trung gian cho dữ liệu sách yêu thích của sinh viên,
 * kết nối FavoriteDao với tầng ViewModel / UI.
 */
class FavoriteRepository(
    private val favoriteDao: FavoriteDao
) {

    /**
     * Thêm một cuốn sách vào danh sách yêu thích của sinh viên.
     * Kiểm tra studentId không rỗng sau trim(), bookId > 0 và addedAt >= 0.
     * Trả về rowId nếu thêm thành công hoặc -1L nếu cặp khóa chính đã tồn tại.
     */
    suspend fun insertFavorite(favorite: FavoriteEntity): Long {
        val trimmedStudentId = favorite.studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên (studentId) không được để trống."
        }
        require(favorite.bookId > 0) {
            "Mã sách (bookId) phải lớn hơn 0."
        }
        require(favorite.addedAt >= 0L) {
            "Thời điểm thêm (addedAt) không được âm."
        }

        val normalizedFavorite = favorite.copy(studentId = trimmedStudentId)
        return favoriteDao.insertFavorite(normalizedFavorite)
    }

    /**
     * Lấy danh sách bản ghi yêu thích của một sinh viên theo studentId (đã trim).
     * Trả về danh sách rỗng nếu studentId rỗng hoặc chỉ toàn khoảng trắng.
     */
    suspend fun getFavoritesByStudent(studentId: String): List<FavoriteEntity> {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            return emptyList()
        }
        return favoriteDao.getFavoritesByStudent(trimmedStudentId)
    }

    /**
     * Kiểm tra một cuốn sách có nằm trong danh sách yêu thích của sinh viên hay không.
     * Trả về false nếu studentId rỗng sau trim() hoặc bookId <= 0.
     */
    suspend fun isFavorite(studentId: String, bookId: Int): Boolean {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty() || bookId <= 0) {
            return false
        }
        return favoriteDao.isFavorite(trimmedStudentId, bookId)
    }

    /**
     * Xóa một cuốn sách khỏi danh sách yêu thích của sinh viên.
     * Kiểm tra studentId không rỗng sau trim() và bookId > 0, sau đó trả về số dòng bị xóa.
     */
    suspend fun deleteFavorite(studentId: String, bookId: Int): Int {
        val trimmedStudentId = studentId.trim()

        require(trimmedStudentId.isNotEmpty()) {
            "Mã sinh viên (studentId) không được để trống."
        }
        require(bookId > 0) {
            "Mã sách (bookId) phải lớn hơn 0."
        }

        return favoriteDao.deleteFavorite(trimmedStudentId, bookId)
    }

    /**
     * Xóa toàn bộ danh sách yêu thích của một sinh viên.
     * Trả về 0 nếu studentId rỗng sau trim(), ngược lại trả về số dòng bị xóa.
     */
    suspend fun deleteAllFavoritesByStudent(studentId: String): Int {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            return 0
        }
        return favoriteDao.deleteAllFavoritesByStudent(trimmedStudentId)
    }
}