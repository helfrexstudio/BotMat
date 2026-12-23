package com.example.model

enum class ApiProvider(val id: String, val displayName: String, val defaultModel: String) {
    GEMINI("gemini", "Gemini API", "gemini-2.5-flash"),
    OPENROUTER("openrouter", "OpenRouter API", "google/gemini-2.0-flash-001")
}

enum class AppLanguage(val code: String, val nativeName: String, val aiLanguageName: String) {
    ENGLISH("en", "English", "English"),
    TURKISH("tr", "Türkçe", "Turkish"),
    RUSSIAN("ru", "Русский", "Russian");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class BoardTheme(
    val id: String,
    val lightSquareHex: Long,
    val darkSquareHex: Long,
    val lastMoveLightHex: Long,
    val lastMoveDarkHex: Long,
    val borderHex: Long
) {
    GREEN_WHITE(
        id = "green_white",
        lightSquareHex = 0xFFEBECD0,
        darkSquareHex = 0xFF739552,
        lastMoveLightHex = 0xFFF5F682,
        lastMoveDarkHex = 0xFFB9CA43,
        borderHex = 0xFF4F6B36
    ),
    BLACK_WHITE(
        id = "black_white",
        lightSquareHex = 0xFFF2F2F2,
        darkSquareHex = 0xFF5A5D63,
        lastMoveLightHex = 0xFFD0D5DD,
        lastMoveDarkHex = 0xFF7A869A,
        borderHex = 0xFF3A3C42
    ),
    CLASSIC_CREAM(
        id = "classic_cream",
        lightSquareHex = 0xFFF0D9B5,
        darkSquareHex = 0xFFB58863,
        lastMoveLightHex = 0xFFF7EC7A,
        lastMoveDarkHex = 0xFFDAB74F,
        borderHex = 0xFF7D5A3E
    );

    companion object {
        fun fromId(id: String): BoardTheme =
            entries.firstOrNull { it.id == id } ?: GREEN_WHITE
    }
}

enum class AvatarGender(val id: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromId(id: String): AvatarGender =
            entries.firstOrNull { it.id == id } ?: MALE
    }
}

enum class HairStyle(val id: String, val gender: AvatarGender) {
    // Male styles
    SHORT("short", AvatarGender.MALE),
    CURLY("curly", AvatarGender.MALE),
    SPIKY("spiky", AvatarGender.MALE),
    SIDE_PART("side_part", AvatarGender.MALE),
    BUZZ("buzz", AvatarGender.MALE),
    POMPADOUR("pompadour", AvatarGender.MALE),
    FADE("fade", AvatarGender.MALE),
    AFRO("afro", AvatarGender.MALE),
    SLICK_BACK("slick_back", AvatarGender.MALE),
    BALD("bald", AvatarGender.MALE),

    // Female styles
    LONG("long", AvatarGender.FEMALE),
    BOB("bob", AvatarGender.FEMALE),
    PONYTAIL("ponytail", AvatarGender.FEMALE),
    BUN("bun", AvatarGender.FEMALE),
    WAVES("waves", AvatarGender.FEMALE),
    CURLY_LONG("curly_long", AvatarGender.FEMALE),
    BRAIDS("braids", AvatarGender.FEMALE),
    PIXIE("pixie", AvatarGender.FEMALE),
    BANGS("bangs", AvatarGender.FEMALE),
    SPACE_BUNS("space_buns", AvatarGender.FEMALE);

    companion object {
        fun fromId(id: String): HairStyle =
            entries.firstOrNull { it.id == id } ?: SHORT

        fun forGender(gender: AvatarGender): List<HairStyle> =
            entries.filter { it.gender == gender }

        fun defaultFor(gender: AvatarGender): HairStyle =
            if (gender == AvatarGender.MALE) SHORT else LONG
    }
}

enum class EyeStyle(val id: String) {
    ROUND("round"),
    ALMOND("almond"),
    DETERMINED("determined"),
    HAPPY("happy"),
    SERIOUS("serious"),
    WIDE("wide");

    companion object {
        fun fromId(id: String): EyeStyle =
            entries.firstOrNull { it.id == id } ?: ROUND
    }
}

enum class AccessoryStyle(val id: String, val genderFilter: AvatarGender? = null) {
    NONE("none"),
    GLASSES("glasses"),
    ROUND_GLASSES("round_glasses"),
    SUNGLASSES("sunglasses"),
    AVIATORS("aviators"),
    CAP("cap"),
    BEANIE("beanie"),
    FEDORA("fedora"),
    HEADSET("headset"),
    CROWN("crown"),
    SCARF("scarf"),
    TIE("tie", AvatarGender.MALE),
    BOW("bow", AvatarGender.FEMALE),
    EARRINGS("earrings", AvatarGender.FEMALE),
    HEADBAND("headband", AvatarGender.FEMALE);

    companion object {
        fun fromId(id: String): AccessoryStyle =
            entries.firstOrNull { it.id == id } ?: NONE

        fun forGender(gender: AvatarGender): List<AccessoryStyle> =
            entries.filter { it.genderFilter == null || it.genderFilter == gender }
    }
}

data class AvatarConfig(
    val gender: AvatarGender = AvatarGender.MALE,
    val skinColorHex: Long = 0xFFE0AC69,
    val hairStyle: HairStyle = HairStyle.SHORT,
    val hairColorHex: Long = 0xFF2C1B18,
    val eyeStyle: EyeStyle = EyeStyle.ROUND,
    val eyeColorHex: Long = 0xFF3B6E8C,
    val accessory: AccessoryStyle = AccessoryStyle.NONE,
    val shirtColorHex: Long = 0xFF2D5B88
)

enum class CoachType(val id: String, val defaultAvatar: AvatarConfig) {
    MAN(
        id = "man",
        defaultAvatar = AvatarConfig(
            gender = AvatarGender.MALE,
            skinColorHex = 0xFFD9A679,
            hairStyle = HairStyle.SIDE_PART,
            hairColorHex = 0xFF4A4A4F,
            eyeStyle = EyeStyle.DETERMINED,
            eyeColorHex = 0xFF3D5A80,
            accessory = AccessoryStyle.GLASSES,
            shirtColorHex = 0xFF354F52
        )
    ),
    YOUNG_MAN(
        id = "young_man",
        defaultAvatar = AvatarConfig(
            gender = AvatarGender.MALE,
            skinColorHex = 0xFFE5B887,
            hairStyle = HairStyle.SPIKY,
            hairColorHex = 0xFF2C1B18,
            eyeStyle = EyeStyle.HAPPY,
            eyeColorHex = 0xFF4E3629,
            accessory = AccessoryStyle.HEADSET,
            shirtColorHex = 0xFF2563EB
        )
    ),
    WOMAN(
        id = "woman",
        defaultAvatar = AvatarConfig(
            gender = AvatarGender.FEMALE,
            skinColorHex = 0xFFF1C27D,
            hairStyle = HairStyle.BUN,
            hairColorHex = 0xFF5C3A21,
            eyeStyle = EyeStyle.ALMOND,
            eyeColorHex = 0xFF2F6F4E,
            accessory = AccessoryStyle.GLASSES,
            shirtColorHex = 0xFF7B2CBF
        )
    ),
    YOUNG_WOMAN(
        id = "young_woman",
        defaultAvatar = AvatarConfig(
            gender = AvatarGender.FEMALE,
            skinColorHex = 0xFFF5D0B0,
            hairStyle = HairStyle.LONG,
            hairColorHex = 0xFF8C5319,
            eyeStyle = EyeStyle.WIDE,
            eyeColorHex = 0xFF3B82A6,
            accessory = AccessoryStyle.BOW,
            shirtColorHex = 0xFFC2410C
        )
    );

    companion object {
        fun fromId(id: String): CoachType =
            entries.firstOrNull { it.id == id } ?: MAN
    }
}

enum class MainTab {
    HOME,
    PUZZLE,
    LEARN,
    SETTINGS
}

enum class GameMode {
    BOT,
    OFFLINE_BOT,
    ONLINE,
    PUZZLE,
    LEARN
}

enum class MoveBadge(val symbol: String, val badgeColorHex: Long, val textColorHex: Long) {
    BOOK("BOOK", 0xFF8B5A2B, 0xFFFFFFFF),
    BRILLIANT("!!", 0xFF14B8C4, 0xFFFFFFFF),
    GOOD("!", 0xFF2B7DE9, 0xFFFFFFFF),
    NORMAL("!?", 0xFF18181B, 0xFFFFFFFF),
    MISTAKE("?", 0xFFDC2626, 0xFFFFFFFF),
    BLUNDER("??", 0xFF6B0F1A, 0xFFFFFFFF)
}

data class MoveArrow(
    val fromSquare: Int,
    val toSquare: Int,
    val isThreat: Boolean
)

data class PuzzleItem(
    val id: Int,
    val fen: String,
    val solutionUci: List<String>,
    val difficulty: PuzzleDifficulty,
    val themeTag: String,
    val isBrilliant: Boolean = false
)

enum class PuzzleDifficulty {
    EASY,
    MEDIUM,
    HARD,
    BRILLIANT
}

data class BotMatSettings(
    val isOnboarded: Boolean = false,
    val apiProvider: ApiProvider = ApiProvider.GEMINI,
    val apiKey: String = "",
    val modelName: String = ApiProvider.GEMINI.defaultModel,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val boardTheme: BoardTheme = BoardTheme.GREEN_WHITE,
    val selectedCoach: CoachType = CoachType.MAN,
    val botElo: Int = 800,
    val offlineBotElo: Int = 900,
    val botAvatar: AvatarConfig = AvatarConfig(
        gender = AvatarGender.MALE,
        skinColorHex = 0xFFC68642,
        hairStyle = HairStyle.CURLY,
        hairColorHex = 0xFF1E1E22,
        eyeStyle = EyeStyle.HAPPY,
        eyeColorHex = 0xFF2C5F2D,
        accessory = AccessoryStyle.CROWN,
        shirtColorHex = 0xFF1D6F5E
    ),
    val offlineBotAvatar: AvatarConfig = AvatarConfig(
        gender = AvatarGender.FEMALE,
        skinColorHex = 0xFFF1C27D,
        hairStyle = HairStyle.WAVES,
        hairColorHex = 0xFF4E3629,
        eyeStyle = EyeStyle.ALMOND,
        eyeColorHex = 0xFF2563EB,
        accessory = AccessoryStyle.ROUND_GLASSES,
        shirtColorHex = 0xFF334155
    ),
    val coachAvatars: Map<CoachType, AvatarConfig> = CoachType.entries.associateWith { it.defaultAvatar },
    val solvedPuzzleIds: Set<Int> = emptySet(),
    val showSuggestions: Boolean = true,
    val showThreats: Boolean = false,
    val showMoveSymbols: Boolean = true,
    val playerName: String = ""
)
