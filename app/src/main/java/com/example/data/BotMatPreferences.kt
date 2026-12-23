package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AccessoryStyle
import com.example.model.ApiProvider
import com.example.model.AppLanguage
import com.example.model.AvatarConfig
import com.example.model.AvatarGender
import com.example.model.BoardTheme
import com.example.model.BotMatSettings
import com.example.model.CoachType
import com.example.model.EyeStyle
import com.example.model.HairStyle
import org.json.JSONObject

class BotMatPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("botmat_prefs", Context.MODE_PRIVATE)

    fun load(): BotMatSettings {
        val providerId = prefs.getString(KEY_PROVIDER, ApiProvider.GEMINI.id) ?: ApiProvider.GEMINI.id
        val provider = ApiProvider.entries.firstOrNull { it.id == providerId } ?: ApiProvider.GEMINI
        val solvedRaw = prefs.getStringSet(KEY_SOLVED_PUZZLES, emptySet()) ?: emptySet()
        val solvedIds = solvedRaw.mapNotNull { it.toIntOrNull() }.toSet()
        val coachAvatars = CoachType.entries.associateWith { coach ->
            val json = prefs.getString("${KEY_COACH_AVATAR_PREFIX}${coach.id}", null)
            if (json != null) decodeAvatar(json, coach.defaultAvatar) else coach.defaultAvatar
        }
        val defaultSettings = BotMatSettings()
        val botAvatarJson = prefs.getString(KEY_BOT_AVATAR, null)
        val botAvatar = if (botAvatarJson != null) decodeAvatar(botAvatarJson, defaultSettings.botAvatar) else defaultSettings.botAvatar
        val offlineAvatarJson = prefs.getString(KEY_OFFLINE_BOT_AVATAR, null)
        val offlineBotAvatar = if (offlineAvatarJson != null) decodeAvatar(offlineAvatarJson, defaultSettings.offlineBotAvatar) else defaultSettings.offlineBotAvatar
        return BotMatSettings(
            isOnboarded = prefs.getBoolean(KEY_ONBOARDED, false),
            apiProvider = provider,
            apiKey = prefs.getString(KEY_API_KEY, "") ?: "",
            modelName = prefs.getString(KEY_MODEL_NAME, provider.defaultModel) ?: provider.defaultModel,
            language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code) ?: "en"),
            boardTheme = BoardTheme.fromId(prefs.getString(KEY_BOARD_THEME, BoardTheme.GREEN_WHITE.id) ?: "green_white"),
            selectedCoach = CoachType.fromId(prefs.getString(KEY_COACH_TYPE, CoachType.MAN.id) ?: "man"),
            botElo = prefs.getInt(KEY_BOT_ELO, 800).coerceIn(1, 2500),
            offlineBotElo = prefs.getInt(KEY_OFFLINE_BOT_ELO, 900).coerceIn(1, 2500),
            botAvatar = botAvatar,
            offlineBotAvatar = offlineBotAvatar,
            coachAvatars = coachAvatars,
            solvedPuzzleIds = solvedIds,
            showSuggestions = prefs.getBoolean(KEY_SHOW_SUGGESTIONS, true),
            showThreats = prefs.getBoolean(KEY_SHOW_THREATS, false),
            showMoveSymbols = prefs.getBoolean(KEY_SHOW_MOVE_SYMBOLS, true),
            playerName = prefs.getString(KEY_PLAYER_NAME, "") ?: ""
        )
    }

    fun save(settings: BotMatSettings) {
        val editor = prefs.edit()
            .putBoolean(KEY_ONBOARDED, settings.isOnboarded)
            .putString(KEY_PROVIDER, settings.apiProvider.id)
            .putString(KEY_API_KEY, settings.apiKey)
            .putString(KEY_MODEL_NAME, settings.modelName)
            .putString(KEY_LANGUAGE, settings.language.code)
            .putString(KEY_BOARD_THEME, settings.boardTheme.id)
            .putString(KEY_COACH_TYPE, settings.selectedCoach.id)
            .putInt(KEY_BOT_ELO, settings.botElo.coerceIn(1, 2500))
            .putInt(KEY_OFFLINE_BOT_ELO, settings.offlineBotElo.coerceIn(1, 2500))
            .putString(KEY_BOT_AVATAR, encodeAvatar(settings.botAvatar))
            .putString(KEY_OFFLINE_BOT_AVATAR, encodeAvatar(settings.offlineBotAvatar))
            .putStringSet(KEY_SOLVED_PUZZLES, settings.solvedPuzzleIds.map { it.toString() }.toSet())
            .putBoolean(KEY_SHOW_SUGGESTIONS, settings.showSuggestions)
            .putBoolean(KEY_SHOW_THREATS, settings.showThreats)
            .putBoolean(KEY_SHOW_MOVE_SYMBOLS, settings.showMoveSymbols)
            .putString(KEY_PLAYER_NAME, settings.playerName)
        settings.coachAvatars.forEach { (coach, avatar) ->
            editor.putString("${KEY_COACH_AVATAR_PREFIX}${coach.id}", encodeAvatar(avatar))
        }
        editor.apply()
    }

    private fun encodeAvatar(a: AvatarConfig): String = JSONObject().apply {
        put("gender", a.gender.id); put("skin", a.skinColorHex); put("hairStyle", a.hairStyle.id)
        put("hairColor", a.hairColorHex); put("eyeStyle", a.eyeStyle.id); put("eyeColor", a.eyeColorHex)
        put("accessory", a.accessory.id); put("shirt", a.shirtColorHex)
    }.toString()

    private fun decodeAvatar(raw: String, fallback: AvatarConfig): AvatarConfig = try {
        val o = JSONObject(raw)
        val g = AvatarGender.fromId(o.optString("gender", fallback.gender.id))
        val parsedHair = HairStyle.fromId(o.optString("hairStyle", fallback.hairStyle.id))
        val validHair = if (parsedHair.gender == g) parsedHair else HairStyle.defaultFor(g)
        val parsedAcc = AccessoryStyle.fromId(o.optString("accessory", fallback.accessory.id))
        val validAcc = if (parsedAcc.genderFilter == null || parsedAcc.genderFilter == g) parsedAcc else AccessoryStyle.NONE
        AvatarConfig(
            gender = g,
            skinColorHex = o.optLong("skin", fallback.skinColorHex),
            hairStyle = validHair,
            hairColorHex = o.optLong("hairColor", fallback.hairColorHex),
            eyeStyle = EyeStyle.fromId(o.optString("eyeStyle", fallback.eyeStyle.id)),
            eyeColorHex = o.optLong("eyeColor", fallback.eyeColorHex),
            accessory = validAcc,
            shirtColorHex = o.optLong("shirt", fallback.shirtColorHex)
        )
    } catch (_: Exception) { fallback }

    companion object {
        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_PROVIDER = "api_provider"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_MODEL_NAME = "model_name"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_BOARD_THEME = "board_theme"
        private const val KEY_COACH_TYPE = "coach_type"
        private const val KEY_BOT_ELO = "bot_elo"
        private const val KEY_OFFLINE_BOT_ELO = "offline_bot_elo"
        private const val KEY_BOT_AVATAR = "bot_avatar"
        private const val KEY_OFFLINE_BOT_AVATAR = "offline_bot_avatar"
        private const val KEY_COACH_AVATAR_PREFIX = "coach_avatar_"
        private const val KEY_SOLVED_PUZZLES = "solved_puzzles"
        private const val KEY_SHOW_SUGGESTIONS = "show_suggestions"
        private const val KEY_SHOW_THREATS = "show_threats"
        private const val KEY_SHOW_MOVE_SYMBOLS = "show_move_symbols"
        private const val KEY_PLAYER_NAME = "player_name"
    }
}
