
package com.example.library_management.ui.viewmodel

import kotlinx.coroutines.Job
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.NotificationEntity
import com.example.library_management.data.repository.NotificationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationUiState(
    val notifications: List<NotificationEntity> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadNotifications(studentId: String) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            launch {
                notificationRepository
                    .getNotificationsByStudent(studentId)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = e.message
                                    ?: "Không thể tải thông báo."
                            )
                        }
                    }
                    .collect { notifications ->
                        _uiState.update {
                            it.copy(
                                notifications = notifications,
                                isLoading = false
                            )
                        }
                    }
            }

            launch {
                notificationRepository
                    .getUnreadCount(studentId)
                    .catch { e ->
                        _uiState.update {
                            it.copy(
                                errorMessage = e.message
                                    ?: "Không thể tải số thông báo chưa đọc."
                            )
                        }
                    }
                    .collect { count ->
                        _uiState.update {
                            it.copy(unreadCount = count)
                        }
                    }
            }
        }
    }

    fun addNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            try {
                notificationRepository.insertNotification(notification)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Không thể tạo thông báo."
                    )
                }
            }
        }
    }

    fun markAsRead(
        notificationId: Int,
        studentId: String
    ) {
        viewModelScope.launch {
            try {
                notificationRepository.markAsRead(
                    notificationId,
                    studentId
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Không thể cập nhật thông báo."
                    )
                }
            }
        }
    }

    fun markAllAsRead(studentId: String) {
        viewModelScope.launch {
            try {
                notificationRepository.markAllAsRead(studentId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Không thể cập nhật thông báo."
                    )
                }
            }
        }
    }

    fun deleteNotification(
        notificationId: Int,
        studentId: String
    ) {
        viewModelScope.launch {
            try {
                notificationRepository.deleteNotification(
                    notificationId,
                    studentId
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Không thể xóa thông báo."
                    )
                }
            }
        }
    }
}
