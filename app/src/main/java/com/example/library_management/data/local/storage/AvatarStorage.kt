
package com.example.library_management.data.local.storage

import java.io.OutputStream
import java.io.InputStream
import android.graphics.BitmapFactory
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.util.UUID

object AvatarStorage {

    // Giới hạn dung lượng ảnh để không chiếm quá nhiều bộ nhớ của máy.
    private const val MAX_AVATAR_BYTES = 20L * 1024 * 1024

    /**
     * Sao chép ảnh được chọn vào bộ nhớ riêng của ứng dụng.
     * Trả về đường dẫn tương đối, ví dụ: avatars/abc123.jpg
     */
    fun saveAvatar(
        context: Context,
        imageUri: Uri
    ): String {
        val avatarDirectory = File(
            context.filesDir,
            "avatars"
        )

        if (!avatarDirectory.exists()) {
            check(avatarDirectory.mkdirs()) {
                "Không thể tạo thư mục lưu avatar."
            }
        }

        val mimeType = context.contentResolver
            .getType(imageUri)

        val extension = mimeType
            ?.let {
                MimeTypeMap.getSingleton()
                    .getExtensionFromMimeType(it)
            }
            ?.takeIf { it.isNotBlank() }
            ?: "jpg"

        val fileName = "${UUID.randomUUID()}.$extension"

        val avatarFile = File(
            avatarDirectory,
            fileName
        )

        try {
            val inputStream = context.contentResolver
                .openInputStream(imageUri)
                ?: error("Không thể đọc ảnh đã chọn.")

            inputStream.use { input ->
                avatarFile.outputStream().use { output ->
                    copyWithLimit(input, output)
                }
            }

            // Chỉ đọc kích thước ảnh, không nạp toàn bộ ảnh vào bộ nhớ.
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            BitmapFactory.decodeFile(avatarFile.path, bounds)

            require(bounds.outWidth > 0 && bounds.outHeight > 0) {
                "Tệp đã chọn không phải là ảnh hợp lệ."
            }

            return "avatars/$fileName"

        } catch (e: Exception) {
            avatarFile.delete()
            throw e
        }
    }

    private fun copyWithLimit(
        input: InputStream,
        output: OutputStream
    ) {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L

        while (true) {
            val count = input.read(buffer)
            if (count < 0) break

            total += count

            require(total <= MAX_AVATAR_BYTES) {
                "Ảnh quá lớn. Vui lòng chọn ảnh dưới 20 MB."
            }

            output.write(buffer, 0, count)
        }
    }
}
