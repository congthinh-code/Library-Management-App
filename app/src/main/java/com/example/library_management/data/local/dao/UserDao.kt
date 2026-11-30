package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.library_management.data.local.entity.UserEntity

/**
 * Data Access Object (DAO) cho bảng "users".
 * Cung cấp các thao tác truy vấn và quản lý thông tin sinh viên trong Room Database.
 */
@Dao
interface UserDao {

    /**
     * Thêm mới một sinh viên vào cơ sở dữ liệu.
     * Sử dụng OnConflictStrategy.IGNORE để tránh hành vi xóa ngầm (DELETE + INSERT) của REPLACE,
     * bảo vệ an toàn cho các bảng có khóa ngoại trỏ tới studentId (như borrow_records).
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity): Long

    /**
     * Truy vấn thông tin sinh viên dựa trên mã số sinh viên (studentId).
     * Trả về UserEntity hoặc null nếu không tìm thấy.
     */
    @Query("SELECT * FROM users WHERE studentId = :studentId LIMIT 1")
    suspend fun getUserById(studentId: String): UserEntity?

    /**
     * Lấy danh sách toàn bộ sinh viên có trong cơ sở dữ liệu.
     */
    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>

    /**
     * Cập nhật thông tin chi tiết của sinh viên.
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Update
    suspend fun updateUser(user: UserEntity): Int

    /**
     * Xóa thông tin sinh viên khỏi cơ sở dữ liệu.
     * Trả về số lượng dòng dữ liệu bị ảnh hưởng (Int).
     */
    @Delete
    suspend fun deleteUser(user: UserEntity): Int
}