package com.example.library_management.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.CategoryEntity
import com.example.library_management.data.repository.CategoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Trạng thái giao diện cho quản lý thể loại sách.
 */
data class CategoryUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa, chỉ expose bản bất biến (StateFlow) ra bên ngoài
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        // Tự động tải danh sách thể loại ngay khi ViewModel được tạo
        loadCategories()
    }

    /**
     * Tải danh sách thể loại từ CategoryRepository.
     */
    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val loadedCategories = categoryRepository.getAllCategories()
                _uiState.update { currentState ->
                    currentState.copy(
                        categories = loadedCategories,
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
                        errorMessage = e.localizedMessage ?: "Không thể tải danh sách thể loại."
                    )
                }
            }
        }
    }

    /**
     * Tải lại danh sách thể loại.
     */
    fun refreshCategories() {
        loadCategories()
    }

    /**
     * Lấy thể loại theo ID thông qua suspend callback (không làm đổi danh sách UI chính).
     */
    suspend fun getCategoryById(categoryId: Int): CategoryEntity? {
        return try {
            categoryRepository.getCategoryById(categoryId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = e.localizedMessage ?: "Không thể tìm thể loại theo ID."
                )
            }
            null
        }
    }

    /**
     * Lấy thể loại theo tên thông qua suspend callback (không làm đổi danh sách UI chính).
     */
    suspend fun getCategoryByName(name: String): CategoryEntity? {
        return try {
            categoryRepository.getCategoryByName(name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = e.localizedMessage ?: "Không thể tìm thể loại theo tên."
                )
            }
            null
        }
    }

    /**
     * Thêm thể loại mới. Nếu trùng tên (-1L) thì báo lỗi và không cập nhật danh sách.
     */
    fun insertCategory(category: CategoryEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val insertedId = categoryRepository.insertCategory(category)
                if (insertedId == -1L) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Tên thể loại đã tồn tại, vui lòng chọn tên khác."
                        )
                    }
                } else {
                    // Tải lại danh sách sau khi thêm thành công
                    val updatedCategories = categoryRepository.getAllCategories()
                    _uiState.update { currentState ->
                        currentState.copy(
                            categories = updatedCategories,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Thêm thể loại thành công."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể thêm thể loại."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật thông tin thể loại. Chỉ cập nhật danh sách khi thao tác thành công.
     */
    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                categoryRepository.updateCategory(category)
                val updatedCategories = categoryRepository.getAllCategories()
                _uiState.update { currentState ->
                    currentState.copy(
                        categories = updatedCategories,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Cập nhật thể loại thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể cập nhật thể loại."
                    )
                }
            }
        }
    }

    /**
     * Xóa thể loại. Nếu bị ràng buộc Foreign Key RESTRICT do còn sách tham chiếu,
     * bắt exception và thông báo rõ ràng mà không làm crash app.
     */
    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                categoryRepository.deleteCategory(category)
                val updatedCategories = categoryRepository.getAllCategories()
                _uiState.update { currentState ->
                    currentState.copy(
                        categories = updatedCategories,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Xóa thể loại thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = if (isForeignKeyConstraintError(e)) {
                    "Không thể xóa thể loại vì vẫn còn sách thuộc thể loại đó."
                } else {
                    e.localizedMessage ?: "Không thể xóa thể loại."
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
     * Kiểm tra chuỗi lỗi từ exception hoặc nguyên nhân lồng bên trong (cause)
     * xem có liên quan đến ràng buộc khóa ngoại (FOREIGN KEY constraint failed) hay không.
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