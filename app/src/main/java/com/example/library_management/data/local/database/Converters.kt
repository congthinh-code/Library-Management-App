package com.example.library_management.data.local.database

import androidx.room.TypeConverter
import com.example.library_management.data.model.BorrowStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/**
 * Lớp chứa các bộ chuyển đổi kiểu dữ liệu (TypeConverters) cho Room Database.
 * Xử lý chuyển đổi enum BorrowStatus và hỗ trợ phân tích định dạng ngày tháng "dd/MM/uuuu"
 * với chế độ STRICT để đảm bảo tính hợp lệ của lịch.
 */
class Converters {

    // Sử dụng pattern "dd/MM/uuuu" kết hợp ResolverStyle.STRICT để kiểm tra ngày tháng nghiêm ngặt
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    // --- Các hàm TypeConverter dành riêng cho Room Database ---

    @TypeConverter
    fun fromBorrowStatus(status: BorrowStatus): String {
        return status.name
    }

    @TypeConverter
    fun toBorrowStatus(value: String): BorrowStatus {
        return BorrowStatus.valueOf(value)
    }

    // --- Các hàm chuyển đổi thủ công cho ngày tháng (Seed data / Mapping) ---

    /**
     * Dùng cho ngày bắt buộc (như borrowDate, dueDate).
     * Nhận String không nullable. Nếu chuỗi rỗng, blank hoặc sai định dạng/ngày không tồn tại,
     * sẽ ném lỗi IllegalArgumentException / DateTimeParseException rõ ràng, tuyệt đối không trả về null hay 0L.
     */
    fun parseRequiredDateToEpochDay(dateStr: String): Long {
        require(dateStr.isNotBlank()) { "Ngày bắt buộc không được để trống." }
        val localDate = LocalDate.parse(dateStr.trim(), dateFormatter)
        return localDate.toEpochDay()
    }

    /**
     * Dùng cho ngày tùy chọn (như returnDate).
     * Nhận String?. Nếu null hoặc rỗng thì trả về null.
     * Nếu có dữ liệu nhưng sai định dạng hoặc không hợp lệ lịch, sẽ ném lỗi rõ ràng.
     */
    fun parseOptionalDateToEpochDay(dateStr: String?): Long? {
        if (dateStr.isNullOrBlank()) return null
        val localDate = LocalDate.parse(dateStr.trim(), dateFormatter)
        return localDate.toEpochDay()
    }

    /**
     * Chuyển đổi từ Long (Epoch Day) trong cơ sở dữ liệu về lại chuỗi định dạng "dd/MM/yyyy".
     * Cho phép nhận Long? và trả về String? (cho phép null).
     */
    fun epochDayToDateString(epochDay: Long?): String? {
        if (epochDay == null) return null
        val localDate = LocalDate.ofEpochDay(epochDay)
        return localDate.format(dateFormatter)
    }
}