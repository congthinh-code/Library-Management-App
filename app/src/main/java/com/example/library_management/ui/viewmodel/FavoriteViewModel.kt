package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.FavoriteEntity
import com.example.library_management.data.repository.FavoriteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Trạng thái giao diện cho danh sách sách yêu thích của sinh viên.
 */
data class FavoriteUiState(
    val favorites: List<FavoriteEntity> = emptyList(),
    val currentStudentId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class FavoriteViewModel(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa, chỉ expose StateFlow bất biến ra ngoài
    private val _uiState = MutableStateFlow(FavoriteUiState())
    val uiState: StateFlow<FavoriteUiState> = _uiState.asStateFlow()

    // Không tự động gọi loadFavorites trong init vì chưa có mã sinh viên hiện tại

    /**
     * Tải danh sách yêu thích của sinh viên và cập nhật currentStudentId.
     */
    fun loadFavorites(studentId: String) {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = "Mã sinh viên không được rỗng."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    currentStudentId = trimmedStudentId,
                    // Không giữ sách yêu thích của tài khoản đăng nhập trước.
                    favorites = currentState.favorites.filter {
                        it.studentId == trimmedStudentId
                    },
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val loadedFavorites = favoriteRepository.getFavoritesByStudent(trimmedStudentId)
                _uiState.update { currentState ->
                    currentState.copy(
                        favorites = if (currentState.currentStudentId == trimmedStudentId) {
                            loadedFavorites
                        } else {
                            currentState.favorites
                        },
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
                        errorMessage = e.localizedMessage ?: "Không thể tải danh sách yêu thích."
                    )
                }
            }
        }
    }

    /**
     * Tải lại danh sách yêu thích theo currentStudentId hiện tại.
     */
    fun refreshFavorites() {
        val studentId = _uiState.value.currentStudentId
        if (studentId.isNullOrBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = "Chưa có mã sinh viên hiện tại để làm mới danh sách."
                )
            }
            return
        }
        loadFavorites(studentId)
    }

    /**
     * Kiểm tra một sách có nằm trong danh sách yêu thích của sinh viên hay không.
     * Nếu kiểm tra thất bại, cập nhật errorMessage và trả về false.
     */
    suspend fun isFavorite(studentId: String, bookId: Int): Boolean {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sinh viên không được rỗng.")
            }
            return false
        }
        if (bookId <= 0) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sách phải lớn hơn 0.")
            }
            return false
        }

        return try {
            favoriteRepository.isFavorite(trimmedStudentId, bookId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = e.localizedMessage ?: "Không thể kiểm tra trạng thái yêu thích."
                )
            }
            false
        }
    }

    /**
     * Thêm sách vào danh sách yêu thích.
     * Chỉ cập nhật favorites nếu currentStudentId bên trong _uiState.update vẫn khớp trimmedStudentId.
     */
    fun addFavorite(favorite: FavoriteEntity) {
        val trimmedStudentId = favorite.studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sinh viên không được rỗng.")
            }
            return
        }
        if (favorite.bookId <= 0) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sách phải lớn hơn 0.")
            }
            return
        }

        val normalizedFavorite = favorite.copy(studentId = trimmedStudentId)

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val insertedId = favoriteRepository.insertFavorite(normalizedFavorite)
                android.util.Log.d(
                    "FavoriteDebug",
                    "INSERT RESULT: insertedId=$insertedId, studentId=$trimmedStudentId, bookId=${normalizedFavorite.bookId}"
                )
                if (insertedId == -1L) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Sách đã có trong danh sách yêu thích."
                        )
                    }
                    return@launch
                }

                // Tải danh sách mới của sinh viên vừa thêm, nhưng quyết định cập nhật favorites
                // ngay bên trong _uiState.update dựa vào currentState.currentStudentId mới nhất
                val latestFavoritesForStudent = favoriteRepository.getFavoritesByStudent(trimmedStudentId)
                android.util.Log.d(
                    "FavoriteDebug",
                    "DATABASE RESULT: $latestFavoritesForStudent"
                )

                _uiState.update { currentState ->
                    val nextFavorites = if (currentState.currentStudentId == trimmedStudentId) {
                        latestFavoritesForStudent
                    } else {
                        currentState.favorites
                    }
                    currentState.copy(
                        favorites = nextFavorites,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Đã thêm sách vào danh sách yêu thích."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể thêm sách vào danh sách yêu thích."
                    )
                }
            }
        }
    }

    /**
     * Xóa một sách khỏi danh sách yêu thích theo studentId và bookId.
     * Chỉ cập nhật favorites nếu currentStudentId bên trong _uiState.update vẫn khớp trimmedStudentId.
     */
    fun removeFavorite(studentId: String, bookId: Int) {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sinh viên không được rỗng.")
            }
            return
        }
        if (bookId <= 0) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sách phải lớn hơn 0.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                favoriteRepository.deleteFavorite(trimmedStudentId, bookId)

                val latestFavoritesForStudent = favoriteRepository.getFavoritesByStudent(trimmedStudentId)

                _uiState.update { currentState ->
                    val nextFavorites = if (currentState.currentStudentId == trimmedStudentId) {
                        latestFavoritesForStudent
                    } else {
                        currentState.favorites
                    }
                    currentState.copy(
                        favorites = nextFavorites,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Đã xóa sách khỏi danh sách yêu thích."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể xóa sách khỏi danh sách yêu thích."
                    )
                }
            }
        }
    }

    /**
     * Xóa toàn bộ danh sách yêu thích của sinh viên.
     * Chỉ làm rỗng favorites nếu currentStudentId bên trong _uiState.update vẫn khớp trimmedStudentId.
     */
    fun removeAllFavorites(studentId: String) {
        val trimmedStudentId = studentId.trim()
        if (trimmedStudentId.isEmpty()) {
            _uiState.update { currentState ->
                currentState.copy(errorMessage = "Mã sinh viên không được rỗng.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                favoriteRepository.deleteAllFavoritesByStudent(trimmedStudentId)

                _uiState.update { currentState ->
                    val nextFavorites = if (currentState.currentStudentId == trimmedStudentId) {
                        emptyList()
                    } else {
                        currentState.favorites
                    }
                    currentState.copy(
                        favorites = nextFavorites,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Đã xóa toàn bộ danh sách yêu thích."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể xóa toàn bộ danh sách yêu thích."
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
}