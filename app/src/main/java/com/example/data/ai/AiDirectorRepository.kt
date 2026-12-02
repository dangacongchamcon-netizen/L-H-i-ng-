package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiDirectorRepository"

data class AiDirectorSuggestion(
    val headline: String,
    val posingScript: List<String>,
    val recommendedFrameCategory: String,
    val recommendedFilter: String,
    val captionSuggestions: List<String>,
    val thoughtsTokenCount: Int? = null
)

interface AiDirectorRepository {
    suspend fun generateStudioPlan(
        eventName: String,
        eventCategory: String,
        guestQuery: String
    ): Result<AiDirectorSuggestion>
}

class FirebaseAiDirectorRepository : AiDirectorRepository {

    private val studioPlanSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Tiêu đề ngắn gọn cho kịch bản chụp"),
            "posingScript" to Schema.array(
                items = Schema.string(),
                description = "Danh sách 4 bước tạo dáng cụ thể cho phiên chụp photobooth"
            ),
            "recommendedFrameCategory" to Schema.string(description = "Nhóm khung ảnh gợi ý"),
            "recommendedFilter" to Schema.string(description = "Tên bộ lọc màu và cường độ gợi ý"),
            "captionSuggestions" to Schema.array(
                items = Schema.string(),
                description = "3 câu chú thích / lời chúc hay để in hoặc chia sẻ"
            )
        )
    )

    private val model by lazy {
        val config = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.HIGH
            }
            responseMimeType = "application/json"
            responseSchema = studioPlanSchema
        }
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = config
        )
    }

    override suspend fun generateStudioPlan(
        eventName: String,
        eventCategory: String,
        guestQuery: String
    ): Result<AiDirectorSuggestion> {
        return try {
            val prompt = """
                Bạn là đạo diễn hình ảnh Photobooth Studio chuyên nghiệp.
                Sự kiện: "$eventName" (Chủ đề: $eventCategory).
                Yêu cầu của khách/người vận hành: "$guestQuery".
                Hãy lập kịch bản tạo dáng 4 tấm ảnh chi tiết, dễ làm theo, đề xuất chủ đề khung ảnh phù hợp, bộ lọc màu từ các phong cách Studio (Natural, Korean Clean, Soft Pink, Golden Hour, Kodak Gold, Vintage, Neon Cyber, Wedding Ivory) và 3 câu caption tiếng Việt tự nhiên, vui tươi.
            """.trimIndent()

            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val rawJson = response.text
                ?: return Result.failure(IllegalStateException("Gemini trả về nội dung trống."))

            val json = JSONObject(rawJson)
            val poses = json.getJSONArray("posingScript").let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }
            val captions = json.getJSONArray("captionSuggestions").let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }

            Result.success(
                AiDirectorSuggestion(
                    headline = json.getString("headline"),
                    posingScript = poses,
                    recommendedFrameCategory = json.getString("recommendedFrameCategory"),
                    recommendedFilter = json.getString("recommendedFilter"),
                    captionSuggestions = captions,
                    thoughtsTokenCount = response.usageMetadata?.thoughtsTokenCount
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini AI request timed out", e)
            Result.failure(IllegalStateException("Yêu cầu AI quá thời gian 60 giây. Vui lòng thử lại."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI generation failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Không thể kết nối Gemini AI."))
        }
    }
}
