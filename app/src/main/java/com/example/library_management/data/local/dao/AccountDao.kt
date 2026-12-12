
package com.example.library_management.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.library_management.data.local.entity.AccountEntity

@Dao
interface AccountDao {

    // Thêm tài khoản mới, không ghi đè nếu username đã tồn tại.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccount(account: AccountEntity): Long

    // Lấy tài khoản theo username.
    @Query("SELECT * FROM accounts WHERE username = :username LIMIT 1")
    suspend fun getAccountByUsername(username: String): AccountEntity?

    // Lấy tài khoản của một sinh viên.
    @Query("SELECT * FROM accounts WHERE studentId = :studentId LIMIT 1")
    suspend fun getAccountByStudentId(studentId: String): AccountEntity?

    // Lấy tất cả tài khoản.
    @Query("SELECT * FROM accounts")
    suspend fun getAllAccounts(): List<AccountEntity>

    // Cập nhật tài khoản.
    @Update
    suspend fun updateAccount(account: AccountEntity): Int

    // Xóa tài khoản.
    @Delete
    suspend fun deleteAccount(account: AccountEntity): Int

    // Kiểm tra username đã tồn tại hay chưa.
    @Query("SELECT EXISTS(SELECT 1 FROM accounts WHERE username = :username)")
    suspend fun isUsernameExists(username: String): Boolean

    // Đếm tổng số tài khoản hiện có.
    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun getAccountCount(): Int
}
