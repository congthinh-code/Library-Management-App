package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Trạng thái giao diện cho quản lý người dùng (sinh viên).
 */
data class UserUiState(
    val users: List<UserEntity> = emptyList(),
    val selectedUser: UserEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class UserViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa, chỉ expose bản bất biến (StateFlow) ra bên ngoài
    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        // Tự động tải danh sách người dùng ngay khi ViewModel được khởi tạo
        loadUsers()
    }

    /**
     * Tải toàn bộ danh sách người dùng từ UserRepository.
     */
    fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val loadedUsers = userRepository.getAllUsers()
                _uiState.update { currentState ->
                    // Đồng bộ selectedUser nếu người dùng đang chọn vẫn tồn tại trong danh sách mới
                    val syncedSelectedUser = currentState.selectedUser?.let { currentSelected ->
                        loadedUsers.find { it.studentId == currentSelected.studentId }
                    }
                    currentState.copy(
                        users = loadedUsers,
                        selectedUser = syncedSelectedUser,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể tải danh sách người dùng."
                    )
                }
            }
        }
    }

    /**
     * Tải lại danh sách người dùng.
     */
    fun refreshUsers() {
        loadUsers()
    }

    /**
     * Lấy thông tin người dùng theo mã sinh viên và cập nhật selectedUser nếu tìm thấy.
     */
    fun getUserById(studentId: String) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    // Không giữ hồ sơ của tài khoản đăng nhập trước.
                    selectedUser = currentState.selectedUser
                        ?.takeIf { it.studentId == studentId },
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val foundUser = userRepository.getUserById(studentId)
                _uiState.update { currentState ->
                    currentState.copy(
                        selectedUser = foundUser ?: currentState.selectedUser,
                        isLoading = false,
                        errorMessage = if (foundUser == null) {
                            "Không tìm thấy người dùng với mã sinh viên: $studentId"
                        } else {
                            null
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể lấy thông tin người dùng."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật người dùng đang được chọn.
     */
    fun selectUser(user: UserEntity?) {
        _uiState.update { currentState ->
            currentState.copy(selectedUser = user)
        }
    }

    /**
     * Thêm người dùng mới. Nếu mã sinh viên đã tồn tại (-1L), báo lỗi và không đổi danh sách.
     */
    fun insertUser(user: UserEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val insertedRowId = userRepository.insertUser(user)
                if (insertedRowId == -1L) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Mã sinh viên ${user.studentId} đã tồn tại."
                        )
                    }
                } else {
                    val updatedUsers = userRepository.getAllUsers()
                    _uiState.update { currentState ->
                        currentState.copy(
                            users = updatedUsers,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Thêm người dùng thành công."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể thêm người dùng."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật thông tin người dùng. Nếu người dùng đang được chọn bị sửa, cập nhật lại selectedUser.
     */
    fun updateUser(user: UserEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                userRepository.updateUser(user)
                val updatedUsers = userRepository.getAllUsers()
                _uiState.update { currentState ->
                    val nextSelectedUser = if (currentState.selectedUser?.studentId == user.studentId) {
                        updatedUsers.find { it.studentId == user.studentId } ?: user
                    } else {
                        currentState.selectedUser
                    }
                    currentState.copy(
                        users = updatedUsers,
                        selectedUser = nextSelectedUser,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Cập nhật thông tin người dùng thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể cập nhật thông tin người dùng."
                    )
                }
            }
        }
    }

    /**
     * Xóa người dùng. Nếu xóa thành công người dùng đang chọn thì đặt selectedUser về null.
     * Nếu lỗi do Foreign Key RESTRICT, thông báo người dùng vẫn còn lịch sử mượn sách.
     */
    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                userRepository.deleteUser(user)
                val updatedUsers = userRepository.getAllUsers()
                _uiState.update { currentState ->
                    val nextSelectedUser = if (currentState.selectedUser?.studentId == user.studentId) {
                        null
                    } else {
                        currentState.selectedUser
                    }
                    currentState.copy(
                        users = updatedUsers,
                        selectedUser = nextSelectedUser,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Xóa người dùng thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = if (isForeignKeyConstraintError(e)) {
                    "Không thể xóa người dùng vì người dùng vẫn có lịch sử mượn sách."
                } else {
                    e.localizedMessage ?: "Không thể xóa người dùng."
                }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }
            }
        }
    }

    /**
     * Xóa thông báo lỗi hiện tại.
     */
    fun clearError() {
        _uiState.update { currentState ->
            currentState.copy(errorMessage = null)
        }
    }

    /**
     * Xóa thông báo thành công hiện tại.
     */
    fun clearMessage() {
        _uiState.update { currentState ->
            currentState.copy(successMessage = null)
        }
    }

    /**
     * Kiểm tra chính xác lỗi Foreign Key RESTRICT qua chuỗi thông báo đặc trưng
     * để tránh nhận nhầm các ràng buộc khác (như UNIQUE).
     */
    private fun isForeignKeyConstraintError(throwable: Throwable?): Boolean {
        var current = throwable
        while (current != null) {
            val msg = current.message.orEmpty()
            if (
                msg.contains("FOREIGN KEY constraint failed", ignoreCase = true) ||
                msg.contains("SQLITE_CONSTRAINT_FOREIGNKEY", ignoreCase = true)
            ) {
                return true
            }
            current = current.cause
        }
        return false
    }
}