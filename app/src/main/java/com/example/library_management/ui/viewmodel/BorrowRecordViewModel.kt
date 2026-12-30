package com.example.library_management.ui.viewmodel

import kotlinx.coroutines.Job
import java.util.Calendar
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library_management.data.local.entity.BorrowRecordEntity
import com.example.library_management.data.model.BorrowStatus
import com.example.library_management.data.repository.BorrowRecordRepository
import com.example.library_management.data.local.entity.NotificationEntity
import com.example.library_management.data.repository.NotificationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Trạng thái giao diện cho quản lý phiếu mượn sách.
 */
data class BorrowRecordUiState(
    val borrowRecords: List<BorrowRecordEntity> = emptyList(),
    val selectedRecord: BorrowRecordEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val borrowActionResult: Boolean? = null,

    // Phiếu mượn của riêng sinh viên đang đăng nhập
    val observedStudentId: String? = null,
    val studentBorrowRecords: List<BorrowRecordEntity> = emptyList(),

    // Thống kê mượn sách của sinh viên
    val borrowedCount: Int = 0,
    val borrowingCount: Int = 0,
    val readCount: Int = 0
)

class BorrowRecordViewModel(
    private val borrowRecordRepository: BorrowRecordRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    // StateFlow nội bộ có thể chỉnh sửa, chỉ expose StateFlow bất biến ra ngoài
    private val _uiState = MutableStateFlow(BorrowRecordUiState())
    val uiState: StateFlow<BorrowRecordUiState> = _uiState.asStateFlow()

    private var studentStatsJob: Job? = null

    init {
        // Tự động tải danh sách phiếu mượn ngay khi ViewModel được khởi tạo
        loadBorrowRecords()
    }

    /**
     * Tải toàn bộ danh sách phiếu mượn từ BorrowRecordRepository.
     */
    fun loadBorrowRecords() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val loadedRecords = borrowRecordRepository.getAllBorrowRecords()
                _uiState.update { currentState ->
                    // Đồng bộ lại selectedRecord nếu vẫn tồn tại trong danh sách mới
                    val syncedSelectedRecord = currentState.selectedRecord?.let { currentSelected ->
                        loadedRecords.find { it.recordId == currentSelected.recordId }
                    }
                    currentState.copy(
                        borrowRecords = loadedRecords,
                        selectedRecord = syncedSelectedRecord,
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
                        errorMessage = e.localizedMessage ?: "Không thể tải danh sách phiếu mượn."
                    )
                }
            }
        }
    }

    /**
     * Tải lại danh sách phiếu mượn.
     */
    fun refreshBorrowRecords() {
        loadBorrowRecords()
    }

    /**
     * Tìm phiếu mượn theo recordId. Nếu tìm thấy thì cập nhật selectedRecord,
     * nếu không có kết quả thì cập nhật errorMessage phù hợp.
     */
    fun getBorrowRecordById(recordId: Int) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val foundRecord = borrowRecordRepository.getBorrowRecordById(recordId)
                _uiState.update { currentState ->
                    if (foundRecord != null) {
                        currentState.copy(
                            selectedRecord = foundRecord,
                            isLoading = false,
                            errorMessage = null
                        )
                    } else {
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Không tìm thấy phiếu mượn với mã #$recordId."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể tìm phiếu mượn theo ID."
                    )
                }
            }
        }
    }

    /**
     * Lấy lịch sử mượn của sinh viên và trả về cho bên gọi,
     * không tự ý ghi đè danh sách borrowRecords chính.
     */
    suspend fun getBorrowRecordsByStudent(studentId: String): List<BorrowRecordEntity> {
        return try {
            borrowRecordRepository.getBorrowRecordsByStudent(studentId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = e.localizedMessage ?: "Không thể lấy lịch sử mượn của sinh viên."
                )
            }
            emptyList()
        }
    }

    /**
     * Lọc phiếu mượn theo trạng thái BorrowStatus và trả về cho bên gọi,
     * không tự ý ghi đè danh sách borrowRecords chính.
     */
    suspend fun getBorrowRecordsByStatus(status: BorrowStatus): List<BorrowRecordEntity> {
        return try {
            borrowRecordRepository.getBorrowRecordsByStatus(status)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage = e.localizedMessage ?: "Không thể lọc phiếu mượn theo trạng thái."
                )
            }
            emptyList()
        }
    }

    /**
     * Cập nhật phiếu mượn đang được chọn.
     */
    fun selectRecord(record: BorrowRecordEntity?) {
        _uiState.update { currentState ->
            currentState.copy(selectedRecord = record)
        }
    }

    /**
     * Thêm phiếu mượn mới qua Repository và tải lại danh sách khi thành công.
     */
    fun insertBorrowRecord(record: BorrowRecordEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val insertedId = borrowRecordRepository.insertBorrowRecord(record)
                if (insertedId == -1L) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Không thể thêm phiếu mượn (bản ghi bị trùng hoặc không hợp lệ)."
                        )
                    }
                } else {
                    val updatedRecords = borrowRecordRepository.getAllBorrowRecords()
                    _uiState.update { currentState ->
                        currentState.copy(
                            borrowRecords = updatedRecords,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Thêm phiếu mượn thành công."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể thêm phiếu mượn."
                    )
                }
            }
        }
    }

    /**
     * Tạo phiếu mượn 14 ngày tính từ hôm nay rồi mượn sách.
     */
    fun borrowBook(studentId: String, bookId: Int) {
        val borrowDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val dueDate = borrowDate.clone() as Calendar
        dueDate.add(Calendar.DAY_OF_YEAR, 14)

        borrowBook(
            BorrowRecordEntity(
                studentId = studentId,
                bookId = bookId,
                borrowDate = borrowDate.timeInMillis,
                dueDate = dueDate.timeInMillis,
                returnDate = null,
                status = BorrowStatus.BORROWING
            )
        )
    }

    /**
     * Thực hiện mượn sách thông qua Repository.
     * Tải lại danh sách phiếu mượn sau khi thành công.
     */
    fun borrowBook(record: BorrowRecordEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    borrowActionResult = null
                )
            }

            try {
                val insertedId = borrowRecordRepository.borrowBook(record)

                // Tạo thông báo sau khi mượn sách thành công.
                notificationRepository.insertNotification(
                    NotificationEntity(
                        studentId = record.studentId.trim(),
                        type = "BORROW",
                        title = "Mượn sách thành công",
                        message = "Bạn đã mượn sách thành công. Hãy chú ý hạn trả sách nhé!",
                        relatedRecordId = insertedId.toInt()
                    )
                )

                val updatedRecords =
                    borrowRecordRepository.getAllBorrowRecords()

                _uiState.update { currentState ->
                    currentState.copy(
                        borrowRecords = updatedRecords,
                        isLoading = false,
                        successMessage = "Mượn sách thành công.",
                        errorMessage = null,
                        borrowActionResult = true
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể thực hiện mượn sách.",
                        successMessage = null,
                        borrowActionResult = false
                    )
                }
            }
        }
    }

    /**
     * Thực hiện trả sách thông qua Repository.
     * Tải lại danh sách phiếu mượn sau khi trả thành công.
     */

    fun returnBook(recordId: Int, studentId: String) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                // Thực hiện trả sách.
                val isReturned =
                    borrowRecordRepository.returnBook(recordId, studentId)

                if (isReturned) {
                    // Lấy thông tin phiếu mượn vừa trả.
                    val returnedRecord =
                        borrowRecordRepository.getBorrowRecordById(recordId)

                    if (returnedRecord != null) {
                        notificationRepository.insertNotification(
                            NotificationEntity(
                                studentId = returnedRecord.studentId,
                                type = "RETURN",
                                title = "Trả sách thành công",
                                message = "Bạn đã trả sách thành công. Cảm ơn bạn đã sử dụng thư viện!",
                                relatedRecordId = recordId
                            )
                        )
                    }

                    val updatedRecords =
                        borrowRecordRepository.getAllBorrowRecords()

                    _uiState.update { currentState ->
                        currentState.copy(
                            borrowRecords = updatedRecords,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Trả sách thành công."
                        )
                    }
                } else {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Không tìm thấy phiếu mượn hoặc sách đã được trả."
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể thực hiện trả sách."
                    )
                }
            }
        }
    }

    /**
     * Xác nhận thanh toán tiền phạt của sinh viên.
     * Tải lại danh sách phiếu mượn sau khi thanh toán thành công.
     */
    fun confirmFinePayment(
        recordId: Int,
        studentId: String
    ) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val isPaid = borrowRecordRepository.confirmFinePayment(
                    recordId = recordId,
                    studentId = studentId
                )

                if (isPaid) {
                    val updatedRecords =
                        borrowRecordRepository.getAllBorrowRecords()

                    val updatedSelectedRecord =
                        _uiState.value.selectedRecord?.let { selected ->
                            updatedRecords.find {
                                it.recordId == selected.recordId
                            }
                        }

                    _uiState.update { currentState ->
                        currentState.copy(
                            borrowRecords = updatedRecords,
                            selectedRecord = updatedSelectedRecord,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Thanh toán tiền phạt thành công."
                        )
                    }
                } else {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Không thể thanh toán. Phiếu mượn không hợp lệ, chưa có tiền phạt hoặc đã được thanh toán."
                        )
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: "Không thể xác nhận thanh toán tiền phạt."
                    )
                }
            }
        }
    }

    /**
     * Cập nhật phiếu mượn qua Repository, tải lại danh sách và cập nhật selectedRecord
     * nếu phiếu đang được chỉnh sửa chính là selectedRecord.
     */
    fun updateBorrowRecord(record: BorrowRecordEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                borrowRecordRepository.updateBorrowRecord(record)
                val updatedRecords = borrowRecordRepository.getAllBorrowRecords()
                _uiState.update { currentState ->
                    val nextSelectedRecord = if (currentState.selectedRecord?.recordId == record.recordId) {
                        updatedRecords.find { it.recordId == record.recordId } ?: record
                    } else {
                        currentState.selectedRecord
                    }
                    currentState.copy(
                        borrowRecords = updatedRecords,
                        selectedRecord = nextSelectedRecord,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Cập nhật phiếu mượn thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể cập nhật phiếu mượn."
                    )
                }
            }
        }
    }

    /**
     * Xóa phiếu mượn qua Repository, tải lại danh sách và đặt selectedRecord về null
     * nếu phiếu bị xóa chính là selectedRecord.
     */
    fun deleteBorrowRecord(record: BorrowRecordEntity) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                borrowRecordRepository.deleteBorrowRecord(record)
                val updatedRecords = borrowRecordRepository.getAllBorrowRecords()
                _uiState.update { currentState ->
                    val nextSelectedRecord = if (currentState.selectedRecord?.recordId == record.recordId) {
                        null
                    } else {
                        currentState.selectedRecord
                    }
                    currentState.copy(
                        borrowRecords = updatedRecords,
                        selectedRecord = nextSelectedRecord,
                        isLoading = false,
                        errorMessage = null,
                        successMessage = "Xóa phiếu mượn thành công."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Không thể xóa phiếu mượn."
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

    fun clearBorrowActionResult() {
        _uiState.update { currentState ->
            currentState.copy(
                borrowActionResult = null,
                successMessage = null,
                errorMessage = null
            )
        }
    }

    /**
     * Theo dõi phiếu mượn của sinh viên và cập nhật thống kê mượn sách.
     */
    fun observeStudentStats(studentId: String) {
        // Dừng theo dõi sinh viên trước để số liệu không bị ghi lẫn.
        studentStatsJob?.cancel()

        _uiState.update { currentState ->
            if (currentState.observedStudentId == studentId) {
                currentState
            } else {
                currentState.copy(
                    observedStudentId = studentId,
                    studentBorrowRecords = emptyList(),
                    borrowedCount = 0,
                    borrowingCount = 0,
                    readCount = 0
                )
            }
        }

        studentStatsJob = viewModelScope.launch {
            try {
                borrowRecordRepository
                    .observeBorrowRecordsByStudent(studentId)
                    .collect { records ->

                        val borrowedCount = records.size

                        val borrowingCount = records.count {
                            it.status == BorrowStatus.BORROWING ||
                                    it.status == BorrowStatus.OVERDUE
                        }

                        val readCount = records.count {
                            it.status == BorrowStatus.RETURNED
                        }

                        _uiState.update { currentState ->
                            currentState.copy(
                                studentBorrowRecords = records,
                                borrowedCount = borrowedCount,
                                borrowingCount = borrowingCount,
                                readCount = readCount
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = e.localizedMessage
                            ?: "Không thể tải thống kê mượn sách."
                    )
                }
            }
        }
    }
}