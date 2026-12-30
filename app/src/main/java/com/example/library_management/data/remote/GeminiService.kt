package com.example.library_management.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiService(
    // Không đọc key từ BuildConfig để key không bị đóng gói vào APK.
    private val apiKey: String
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val MODEL = "gemini-4-hydrogen"
        private const val BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
    }

    suspend fun generateAnswer(
        question: String,
        bookContext: String
    ): String = withContext(Dispatchers.IO) {

        if (apiKey.isBlank()) {
            throw IllegalStateException("Gemini API key chưa được cấu hình.")
        }

        val prompt = """
            Bạn là trợ lý tư vấn sách của ứng dụng Thư Viện Số.

            Nhiệm vụ:
            - Trả lời bằng tiếng Việt, thân thiện và dễ hiểu.
            - Sử dụng dữ liệu sách được cung cấp để tư vấn.
            - Chỉ giới thiệu sách có trong dữ liệu.
            - Không tự bịa tên sách, tác giả hoặc số lượng sách.
            - Nếu dữ liệu không có sách phù hợp, hãy nói rõ.
            - Nếu người dùng hỏi ngoài phạm vi thư viện,
              hãy lịch sự hướng họ về chức năng tư vấn sách.

            DỮ LIỆU SÁCH TRUY XUẤT TỪ THƯ VIỆN:
            $bookContext

            CÂU HỎI NGƯỜI DÙNG:
            $question
        """.trimIndent()

        val requestJson = JSONObject().apply {
            put(
                "contents",
                org.json.JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            org.json.JSONArray().put(
                                JSONObject().put("text", prompt)
                            )
                        )
                    }
                )
            )

            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.4)
                    put("maxOutputTokens", 800)
                }
            )
        }

        val body = requestJson.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("${BASE_URL}${MODEL}:generateContent?key=$apiKey")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->

            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                throw IOException(
                    "Gemini API lỗi (${response.code}): $responseBody"
                )
            }

            val jsonResponse = JSONObject(responseBody)

            val answer = jsonResponse
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                .orEmpty()

            if (answer.isBlank()) {
                throw IOException("Gemini không trả về nội dung.")
            }

            answer
        }
    }
}
