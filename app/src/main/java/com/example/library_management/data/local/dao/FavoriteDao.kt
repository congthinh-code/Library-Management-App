package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.library_management.data.local.entity.FavoriteEntity

/**
 * Data Access Object (DAO) cho bảng "favorites".
 * Cung cấp các thao tác truy vấn và quản lý danh sách sách yêu thích của sinh viên trong Room Database.
 */
@Dao
interface FavoriteDao {

    /**
     * Thêm mới một mục yêu thích vào cơ sở dữ liệu.
     * Sử dụng OnConflictStrategy.IGNORE để tránh lỗi hoặc trùng lặp bản ghi
     * khi cặp khóa chính kép (studentId, bookId) đã tồn tại.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: FavoriteEntity): Long

    /**
     * Lấy danh sách toàn bộ sách yêu thích của một sinh viên cụ thể dựa trên studentId,
     * sắp xếp theo thời điểm thêm (addedAt) giảm dần (mới nhất lên đầu).
     */
    @Query("SELECT * FROM favorites WHERE studentId = :studentId ORDER BY addedAt DESC")
    suspend fun getFavoritesByStudent(studentId: String): List<FavoriteEntity>

    /**
     * Kiểm tra xem một đầu sách có đang nằm trong danh sách yêu thích của sinh viên hay không.
     * Sử dụng câu lệnh SELECT EXISTS(...) trả về giá trị Boolean.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE studentId = :studentId AND bookId = :bookId)")
    suspend fun isFavorite(studentId: String, bookId: Int): Boolean

    /**
     * Xóa một mục sách yêu thích cụ thể dựa trên cặp khóa chính (studentId, bookId).
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Query("DELETE FROM favorites WHERE studentId = :studentId AND bookId = :bookId")
    suspend fun deleteFavorite(studentId: String, bookId: Int): Int

    /**
     * Xóa toàn bộ danh sách sách yêu thích của một sinh viên dựa trên studentId.
     * Trả về số lượng dòng dữ liệu đã bị xóa (Int).
     */
    @Query("DELETE FROM favorites WHERE studentId = :studentId")
    suspend fun deleteAllFavoritesByStudent(studentId: String): Int
}