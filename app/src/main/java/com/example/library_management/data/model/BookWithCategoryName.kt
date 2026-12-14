package com.example.library_management.data.model

/**
 * Projection data class nhận kết quả truy vấn SQL INNER JOIN giữa bảng `books` và `categories`.
 * Không dùng @Entity vì đây là model kết quả truy vấn, không phải bảng riêng biệt.
 */
data class BookWithCategoryName(
    val bookId: Int,
    val categoryId: Int,
    val title: String,
    val author: String,
    val categoryName: String,
    val availableQuantity: Int,
    val description: String,
    val coverImage: String? = null
)

/**
 * Ánh xạ kết quả truy vấn JOIN sang model `Book` dùng cho tầng UI/domain.
 * `quantity` lấy từ `availableQuantity` (không phải `totalQuantity`).
 */
fun BookWithCategoryName.toBook(): Book {
    return Book(
        id = bookId,
        title = title,
        author = author,
        category = categoryName,
        quantity = availableQuantity,
        description = description,
        coverImage = coverImage
    )
}