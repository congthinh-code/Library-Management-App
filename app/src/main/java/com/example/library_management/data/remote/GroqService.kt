package com.example.library_management.data.remote

import com.example.library_management.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GroqService {

    private val apiKey = BuildConfig.GROQ_API_KEY

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val MODEL = "openai/gpt-oss-120b"
        private const val BASE_URL =
            "https://api.groq.com/openai/v1/chat/completions"
    }

    suspend fun generateAnswer(
        question: String,
        bookContext: String
    ): String = withContext(Dispatchers.IO) {

        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "Groq API Key chưa được cấu hình."
            )
        }

        val prompt = """
            
Bạn là trợ lý tư vấn sách của ứng dụng Thư Viện Số.

Quy tắc trả lời:
- Luôn trả lời bằng tiếng Việt, thân thiện và dễ hiểu.
- Chỉ sử dụng thông tin sách được cung cấp.
- Không tự bịa tên sách, tác giả, thể loại hoặc số lượng.
- Chỉ giới thiệu sách thực sự phù hợp với câu hỏi.
- Nếu không có sách phù hợp, hãy nói rõ và không liệt kê sách không liên quan.
- Nếu câu hỏi ngoài phạm vi thư viện, lịch sự hướng người dùng về chức năng tư vấn sách.
- Trình bày bằng văn bản thuần.
- Không sử dụng bảng Markdown, ký hiệu |, dấu ** hoặc tiêu đề Markdown.
- Khi liệt kê sách, sử dụng danh sách đánh số.
- Mỗi sách trình bày tên sách, tác giả, thể loại, số lượng còn lại và mô tả ngắn.


            DỮ LIỆU SÁCH TRUY XUẤT TỪ THƯ VIỆN:
            $bookContext

            CÂU HỎI NGƯỜI DÙNG:
            $question
        """.trimIndent()

        val messages = JSONArray().apply {
            put(
                JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }
            )
        }

        val requestJson = JSONObject().apply {
            put("model", MODEL)
            put("messages", messages)
            put("temperature", 0.4)
            put("max_tokens", 800)
        }

        val body = requestJson.toString()
            .toRequestBody(
                "application/json; charset=utf-8".toMediaType()
            )

        val request = Request.Builder()
            .url(BASE_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->

            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                throw IOException(
                    "Groq API lỗi (${response.code}): $responseBody"
                )
            }

            val jsonResponse = JSONObject(responseBody)

            val answer = jsonResponse
                .optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                .orEmpty()

            if (answer.isBlank()) {
                throw IOException(
                    "Groq không trả về nội dung."
                )
            }

            answer
        }
    }
}
