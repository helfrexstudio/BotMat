package com.example.ai

import com.example.engine.ChessEngine
import com.example.engine.ChessState
import com.example.model.ApiProvider
import com.example.model.AppLanguage
import com.example.model.CoachType
import com.example.model.MoveBadge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiMoveResponse(val moveUci: String?, val comment: String?)

class ChessAiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(provider: ApiProvider, apiKey: String, modelName: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) return@withContext Result.failure(IllegalArgumentException("API key is empty"))
            try {
                val reply = callProvider(provider, apiKey.trim(), modelName.ifBlank { provider.defaultModel }, "Reply with only OK.", "Ping")
                if (reply != null) Result.success(true) else Result.failure(IllegalStateException("Empty response"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun requestBotMoveAndComment(
        provider: ApiProvider, apiKey: String, modelName: String, language: AppLanguage,
        elo: Int, state: ChessState, lastPlayerSan: String?, lastPlayerBadge: MoveBadge?,
        isEnPassant: Boolean, isCastle: Boolean, legalMovesUci: List<String>,
        shouldComment: Boolean = true
    ): AiMoveResponse = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext AiMoveResponse(null, null)
        val fen = ChessEngine.toFen(state)
        val legalSample = legalMovesUci.take(45).joinToString(", ")
        val systemPrompt = buildString {
            append("You are a realistic chess bot inside BotMat playing at Elo $elo (1=beginner, 2500=grandmaster). ")
            append("Respond strictly in ${language.aiLanguageName}. ")
            if (shouldComment) {
                append("Return ONLY valid JSON: {\"move\":\"<uci from legal list>\",\"comment\":\"<short natural reaction, max 14 words>\"}. ")
                append("NEVER repeat generic phrases like 'good move' or 'güzel hamle'. Mention the piece, square, plan, or mood naturally. ")
                if (lastPlayerSan != null) append("React specifically to $lastPlayerSan (quality=${lastPlayerBadge?.name ?: "NORMAL"}). ")
                if (isEnPassant) append("Celebrate the en passant capture briefly! ")
                if (isCastle) append("React to the castling move! ")
            } else {
                append("Return ONLY valid JSON: {\"move\":\"<uci from legal list>\",\"comment\":\"\"}. Leave comment empty. ")
            }
            append("Play appropriately for Elo $elo.")
        }
        val userPrompt = "FEN: $fen\nLegal UCI moves: $legalSample\nReturn JSON."
        val raw = runCatching {
            callProvider(provider, apiKey.trim(), modelName.ifBlank { provider.defaultModel }, systemPrompt, userPrompt)
        }.getOrNull() ?: return@withContext AiMoveResponse(null, null)
        val parsed = parseMoveJson(raw, legalMovesUci)
        if (!shouldComment) parsed.copy(comment = null) else parsed
    }

    suspend fun requestCoachFeedback(
        provider: ApiProvider, apiKey: String, modelName: String, language: AppLanguage,
        coachType: CoachType, playerSan: String, bestSan: String?, badge: MoveBadge,
        isEnPassant: Boolean, isCastle: Boolean, isPromotion: Boolean, isCheck: Boolean,
        openingName: String?, fenAfter: String
    ): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        val persona = when (coachType) {
            CoachType.MAN -> "experienced calm male grandmaster chess coach"
            CoachType.YOUNG_MAN -> "energetic young male chess coach"
            CoachType.WOMAN -> "wise warm female chess master coach"
            CoachType.YOUNG_WOMAN -> "enthusiastic encouraging young female chess coach"
        }
        val systemPrompt = buildString {
            append("You are an $persona teaching a student inside BotMat. Reply strictly in ${language.aiLanguageName}. ")
            append("Keep feedback concise (1-2 sentences, max 28 words), plain text only. ")
            if (isEnPassant) append("CRITICAL: Explain that 'en passant' means 'in passing' in French and briefly how it works. ")
            else if (isCastle) append("Mention why castling helps king safety and rook activity. ")
            else if (isPromotion) append("Congratulate the pawn promotion! ")
            if (badge == MoveBadge.MISTAKE || badge == MoveBadge.BLUNDER) append("Gently explain why $playerSan was inaccurate and suggest ${bestSan ?: "a safer move"} instead. ")
            else if (badge == MoveBadge.BRILLIANT || badge == MoveBadge.GOOD) append("Praise $playerSan warmly and briefly explain why it is strong. ")
        }
        val userPrompt = "Move: $playerSan (${badge.name}). Best: ${bestSan ?: "n/a"}. Opening: ${openingName ?: "n/a"}. Check: $isCheck. FEN: $fenAfter."
        runCatching {
            callProvider(provider, apiKey.trim(), modelName.ifBlank { provider.defaultModel }, systemPrompt, userPrompt)
                ?.replace("\"", "")?.trim()?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    suspend fun requestPuzzleCoachComment(
        provider: ApiProvider, apiKey: String, modelName: String, language: AppLanguage,
        coachType: CoachType, solved: Boolean, themeTag: String, isBrilliant: Boolean
    ): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        val systemPrompt = "You are a chess coach ($coachType). Reply strictly in ${language.aiLanguageName}, 1 short encouraging sentence (max 16 words)."
        val userPrompt = if (solved) "Student solved puzzle (theme: $themeTag, brilliant=$isBrilliant). Congratulate them!"
        else "Student made wrong move on puzzle (theme: $themeTag). Give a brief hint without exact square."
        runCatching {
            callProvider(provider, apiKey.trim(), modelName.ifBlank { provider.defaultModel }, systemPrompt, userPrompt)?.trim()
        }.getOrNull()
    }

    private fun parseMoveJson(raw: String, legalMovesUci: List<String>): AiMoveResponse {
        val cleaned = raw.replace("```json", "").replace("```", "").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start >= 0 && end > start) {
            runCatching {
                val obj = JSONObject(cleaned.substring(start, end + 1))
                val moveCandidate = obj.optString("move", "").trim().lowercase()
                val validMove = legalMovesUci.firstOrNull { it.equals(moveCandidate, ignoreCase = true) }
                    ?: legalMovesUci.firstOrNull { moveCandidate.startsWith(it.take(4)) }
                val comment = obj.optString("comment", "").trim().ifBlank { null }
                return AiMoveResponse(validMove, comment)
            }
        }
        val lower = cleaned.lowercase()
        return AiMoveResponse(legalMovesUci.firstOrNull { lower.contains(it) }, null)
    }

    private fun callProvider(provider: ApiProvider, apiKey: String, modelName: String, systemPrompt: String, userPrompt: String): String? =
        when (provider) {
            ApiProvider.GEMINI -> callGemini(apiKey, modelName, systemPrompt, userPrompt)
            ApiProvider.OPENROUTER -> callOpenRouter(apiKey, modelName, systemPrompt, userPrompt)
        }

    private fun callGemini(apiKey: String, modelName: String, systemPrompt: String, userPrompt: String): String? {
        val safeModel = modelName.trim().ifBlank { ApiProvider.GEMINI.defaultModel }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$apiKey"
        val bodyJson = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))))
            put("generationConfig", JSONObject().put("temperature", 0.65).put("maxOutputTokens", 140))
        }
        val req = Request.Builder().url(url).post(bodyJson.toString().toRequestBody(jsonMedia)).build()
        client.newCall(req).execute().use { resp ->
            val respText = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException("Gemini API HTTP ${resp.code}")
            val candidates = JSONObject(respText).optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts") ?: return null
            return if (parts.length() > 0) parts.getJSONObject(0).optString("text", "").trim() else null
        }
    }

    private fun callOpenRouter(apiKey: String, modelName: String, systemPrompt: String, userPrompt: String): String? {
        val safeModel = modelName.trim().ifBlank { ApiProvider.OPENROUTER.defaultModel }
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemPrompt))
            .put(JSONObject().put("role", "user").put("content", userPrompt))
        val bodyJson = JSONObject().apply {
            put("model", safeModel); put("messages", messages); put("temperature", 0.65); put("max_tokens", 140)
        }
        val req = Request.Builder()
            .url("https://openrouter.ai/api/v1/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("HTTP-Referer", "https://botmat.app")
            .addHeader("X-Title", "BotMat")
            .post(bodyJson.toString().toRequestBody(jsonMedia)).build()
        client.newCall(req).execute().use { resp ->
            val respText = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw IllegalStateException("OpenRouter API HTTP ${resp.code}")
            val choices = JSONObject(respText).optJSONArray("choices") ?: return null
            if (choices.length() == 0) return null
            return choices.getJSONObject(0).optJSONObject("message")?.optString("content", "")?.trim()
        }
    }
}
