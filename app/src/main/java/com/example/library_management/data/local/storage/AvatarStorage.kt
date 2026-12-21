
package com.example.library_management.data.local.storage

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.util.UUID

object AvatarStorage {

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
                    input.copyTo(output)
                }
            }

            return "avatars/$fileName"

        } catch (e: Exception) {
            avatarFile.delete()
            throw e
        }
    }
}
