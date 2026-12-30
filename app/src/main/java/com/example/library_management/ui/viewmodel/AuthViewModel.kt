
package com.example.library_management.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.AccountEntity
import com.example.library_management.data.local.entity.UserEntity
import com.example.library_management.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentAccount: AccountEntity? = null,
    val isLoading: Boolean = false,
    val isSetupChecked: Boolean = false,
    val isSetupRequired: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val studentAccountIds: Set<String> = emptySet(),
    // Tên đăng nhập vừa đăng ký thành công, dùng để điền sẵn ở màn hình đăng nhập.
    val registeredUsername: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Đăng nhập.
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                val account = authRepository.login(
                    username = username,
                    password = password
                )

                _uiState.value = AuthUiState(
                    currentAccount = account,
                    isSetupChecked = true,
                    successMessage = "Đăng nhập thành công."
                )

            } catch (e: IllegalArgumentException) {
                _uiState.value = AuthUiState(
                    isSetupChecked = true,
                    errorMessage = e.message
                        ?: "Thông tin đăng nhập không hợp lệ."
                )

            } catch (e: IllegalStateException) {
                _uiState.value = AuthUiState(
                    isSetupChecked = true,
                    errorMessage = e.message
                        ?: "Tài khoản không thể đăng nhập."
                )

            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    isSetupChecked = true,
                    errorMessage = "Đã xảy ra lỗi. Vui lòng thử lại."
                )
            }
        }
    }

    // Đăng xuất.
    fun logout() {
        _uiState.value = AuthUiState(
            isSetupChecked = true,
            isSetupRequired = false
        )
    }

    // Xóa thông báo lỗi.
    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    // Xóa thông báo thành công.
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(
            successMessage = null
        )
    }

    // Kiểm tra có cần thiết lập Admin lần đầu hay không.
    fun checkInitialSetup() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val setupRequired = !authRepository.hasAnyAccounts()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSetupChecked = true,
                    isSetupRequired = setupRequired
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSetupChecked = true,
                    errorMessage = "Không thể kiểm tra trạng thái tài khoản."
                )
            }
        }
    }

    // Tạo tài khoản Admin đầu tiên.
    fun createInitialAdmin(
        username: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                require(password == confirmPassword) {
                    "Mật khẩu xác nhận không khớp."
                }

                require(password.length >= 8) {
                    "Mật khẩu phải có ít nhất 8 ký tự."
                }

                if (authRepository.hasAnyAccounts()) {
                    throw IllegalStateException(
                        "Hệ thống đã được thiết lập tài khoản."
                    )
                }

                authRepository.createAccount(
                    username = username,
                    password = password,
                    role = AuthRepository.ROLE_ADMIN
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSetupChecked = true,
                    isSetupRequired = false,
                    successMessage = "Tạo tài khoản Admin thành công."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSetupChecked = true,
                    errorMessage = e.message
                        ?: "Không thể tạo tài khoản Admin."
                )
            }
        }
    }

    // Tạo tài khoản đăng nhập cho sinh viên.
    fun createStudentAccount(
        studentId: String,
        username: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                require(password == confirmPassword) {
                    "Mật khẩu xác nhận không khớp."
                }

                require(password.length >= 8) {
                    "Mật khẩu phải có ít nhất 8 ký tự."
                }

                authRepository.createStudentAccount(
                    username = username,
                    password = password,
                    studentId = studentId
                )

                val updatedStudentIds = authRepository.getStudentAccountIds()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    studentAccountIds = updatedStudentIds,
                    successMessage = "Tạo tài khoản cho sinh viên thành công."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                        ?: "Không thể tạo tài khoản sinh viên."
                )
            }
        }
    }

    // Sinh viên tự đăng ký tài khoản.
    fun registerStudent(
        user: UserEntity,
        username: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                registeredUsername = null
            )

            try {
                require(
                    listOf(
                        user.studentId,
                        user.fullName,
                        user.email,
                        user.faculty,
                        user.className,
                        username
                    ).all { it.isNotBlank() }
                ) {
                    "Vui lòng nhập đầy đủ thông tin."
                }

                require(user.studentId.trim().none { it.isWhitespace() }) {
                    "Mã sinh viên không được chứa khoảng trắng."
                }

                require(Patterns.EMAIL_ADDRESS.matcher(user.email.trim()).matches()) {
                    "Email không hợp lệ."
                }

                require(password.length >= 8) {
                    "Mật khẩu phải có ít nhất 8 ký tự."
                }

                require(password == confirmPassword) {
                    "Mật khẩu xác nhận không khớp."
                }

                authRepository.registerStudent(
                    user = user,
                    username = username,
                    password = password
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    registeredUsername = username.trim(),
                    successMessage = "Đăng ký thành công. Vui lòng đăng nhập."
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: IllegalArgumentException) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                        ?: "Thông tin đăng ký không hợp lệ."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể đăng ký. Vui lòng thử lại."
                )
            }
        }
    }

    // Xóa thông báo cũ trước khi mở màn hình đăng ký.
    fun clearRegistration() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null,
            registeredUsername = null
        )
    }

    // Tải danh sách sinh viên đã có tài khoản.
    fun loadStudentAccounts() {
        viewModelScope.launch {
            try {
                val studentIds = authRepository.getStudentAccountIds()

                _uiState.value = _uiState.value.copy(
                    studentAccountIds = studentIds
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Không thể tải danh sách tài khoản sinh viên."
                )
            }
        }
    }
}
