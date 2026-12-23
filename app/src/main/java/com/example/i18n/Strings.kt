package com.example.i18n

import com.example.model.AccessoryStyle
import com.example.model.AppLanguage
import com.example.model.AvatarGender
import com.example.model.BoardTheme
import com.example.model.CoachType
import com.example.model.EyeStyle
import com.example.model.HairStyle
import com.example.model.MoveBadge
import com.example.model.PuzzleDifficulty

data class LocalizedStrings(
    val appName: String,
    val tabHome: String,
    val tabPuzzle: String,
    val tabLearn: String,
    val tabSettings: String,
    val onboardingTitle: String,
    val onboardingSubtitle: String,
    val chooseApiProvider: String,
    val geminiDesc: String,
    val openRouterDesc: String,
    val apiKeyLabel: String,
    val apiKeyPlaceholder: String,
    val modelLabel: String,
    val okContinue: String,
    val testConnection: String,
    val connectionOk: String,
    val connectionFailed: String,
    val enterValidKey: String,
    val securityHint: String,
    val homeGreeting: String,
    val playWithBots: String,
    val playWithBotsDesc: String,
    val botTabAi: String,
    val botTabOffline: String,
    val aiBotTabDesc: String,
    val offlineBotTabDesc: String,
    val offlineBadgeLabel: String,
    val playOnline: String,
    val playOnlineDesc: String,
    val tapToCustomizeAvatar: String,
    val customizeAvatarBtn: String,
    val botEloLabel: String,
    val startMatch: String,
    val chooseSide: String,
    val sideWhite: String,
    val sideBlack: String,
    val sideRandom: String,
    val eloBeginner: String,
    val eloIntermediate: String,
    val eloAdvanced: String,
    val eloMaster: String,
    val eloGrandmaster: String,
    val onlineTitle: String,
    val searchingOpponent: String,
    val cancelSearch: String,
    val deviceIsServerHint: String,
    val globalSignalActive: String,
    val globalSignalConnecting: String,
    val playerNameLabel: String,
    val playerNamePlaceholder: String,
    val startSearchBtn: String,
    val detectedCountryLabel: String,
    val defaultPlayerName: String,
    val opponentLabel: String,
    val matchedWithPeer: String,
    val peerDisconnected: String,
    val youPlayWhite: String,
    val youPlayBlack: String,
    val waitingForMove: String,
    val hostLabel: String,
    val clientLabel: String,
    val gameSettings: String,
    val suggestionArrows: String,
    val threatArrows: String,
    val moveSymbols: String,
    val resignGame: String,
    val closeBtn: String,
    val yourTurn: String,
    val thinking: String,
    val checkLabel: String,
    val checkmateWin: String,
    val checkmateLose: String,
    val stalemateDraw: String,
    val drawGame: String,
    val resignedLoss: String,
    val opponentResigned: String,
    val playAgain: String,
    val backToMenu: String,
    val promotePawnTitle: String,
    val moveHistoryEmpty: String,
    val botDefaultGreeting: String,
    val coachDefaultGreeting: String,
    val onlineNoAssistsNote: String,
    val puzzleTitle: String,
    val puzzleProgress: (Int, Int) -> String,
    val puzzleNumber: (Int) -> String,
    val whiteToMove: String,
    val blackToMove: String,
    val puzzleSolved: String,
    val puzzleBrilliantSolved: String,
    val puzzleWrongMove: String,
    val puzzleOpponentReplied: String,
    val puzzleNext: String,
    val puzzleRetry: String,
    val puzzleHint: String,
    val puzzleListAll: String,
    val diffEasy: String,
    val diffMedium: String,
    val diffHard: String,
    val diffBrilliant: String,
    val learnTitle: String,
    val learnSubtitle: String,
    val learnStartButton: String,
    val learnCoachBadge: String,
    val enPassantLesson: String,
    val castleLesson: String,
    val promoLesson: String,
    val fallbackBrilliant: String,
    val fallbackGoodPool: List<String>,
    val fallbackNormalPool: List<String>,
    val fallbackMistake: (String?) -> String,
    val fallbackBlunder: (String?) -> String,
    val fallbackBookPool: List<String>,
    val fallbackCheckPool: List<String>,
    val settingsTitle: String,
    val apiSectionTitle: String,
    val changeApiKey: String,
    val switchProvider: String,
    val saveBtn: String,
    val savedToast: String,
    val boardThemeTitle: String,
    val coachSelectionTitle: String,
    val customizeCoachAvatar: String,
    val languageTitle: String,
    val themeModeNote: String,
    val editBotAvatarTitle: String,
    val editCoachAvatarTitle: String,
    val confirmAvatar: String,
    val genderLabel: String,
    val maleLabel: String,
    val femaleLabel: String,
    val skinToneLabel: String,
    val hairStyleLabel: String,
    val hairColorLabel: String,
    val eyeStyleLabel: String,
    val eyeColorLabel: String,
    val accessoryLabel: String,
    val shirtColorLabel: String,
    val customHueLabel: String,
    val themeName: (BoardTheme) -> String,
    val coachName: (CoachType) -> String,
    val coachRole: (CoachType) -> String,
    val badgeName: (MoveBadge) -> String,
    val hairName: (HairStyle) -> String,
    val eyeName: (EyeStyle) -> String,
    val accessoryName: (AccessoryStyle) -> String,
    val difficultyName: (PuzzleDifficulty) -> String,
    val genderName: (AvatarGender) -> String,
    val aboutSectionTitle: String,
    val developerLabel: String,
    val developerName: String
)

object Strings {
    fun of(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.TURKISH -> TurkishStrings
        AppLanguage.RUSSIAN -> RussianStrings
    }

    private val EnglishStrings = LocalizedStrings(
        appName = "BotMat", tabHome = "Home", tabPuzzle = "Puzzle", tabLearn = "Learn", tabSettings = "Settings",
        onboardingTitle = "Welcome to BotMat",
        onboardingSubtitle = "Connect your AI key once to unlock expressive chess bots, live coaching, and smart commentary.",
        chooseApiProvider = "Choose AI Provider", geminiDesc = "Fast & smart Google Gemini API",
        openRouterDesc = "Access dozens of models via OpenRouter", apiKeyLabel = "API Key",
        apiKeyPlaceholder = "Paste your API key here", modelLabel = "Model (optional)", okContinue = "OK",
        testConnection = "Test Key", connectionOk = "Connection verified!",
        connectionFailed = "Connection failed. Check your key or network.", enterValidKey = "Please enter an API key first.",
        securityHint = "Your key stays stored locally on your device.",
        homeGreeting = "Ready for a match?", playWithBots = "Play with Bots",
        playWithBotsDesc = "AI & offline pre-trained bots (1–2500 Elo)",
        botTabAi = "AI",
        botTabOffline = "BOT",
        aiBotTabDesc = "AI-powered bot with smart commentary via your API.",
        offlineBotTabDesc = "Pre-trained offline bot — works even without internet.",
        offlineBadgeLabel = "OFFLINE BOT",
        playOnline = "Play Online",
        playOnlineDesc = "Global serverless match across countries", tapToCustomizeAvatar = "Tap avatar to customize",
        customizeAvatarBtn = "Customize Avatar",
        botEloLabel = "Bot Elo", startMatch = "Play", chooseSide = "Play as", sideWhite = "White",
        sideBlack = "Black", sideRandom = "Random", eloBeginner = "Beginner", eloIntermediate = "Club Player",
        eloAdvanced = "Advanced", eloMaster = "Master", eloGrandmaster = "Grandmaster",
        onlineTitle = "Global P2P Match", searchingOpponent = "Searching worldwide...", cancelSearch = "Cancel",
        deviceIsServerHint = "No central game server — when you tap Find Opponent, your phone broadcasts a live global signal so you can match with players from any country.",
        globalSignalActive = "Global signal active",
        globalSignalConnecting = "Connecting global signal...",
        playerNameLabel = "Your Player Name",
        playerNamePlaceholder = "Enter your name",
        startSearchBtn = "Find Opponent",
        detectedCountryLabel = "Detected Country",
        defaultPlayerName = "Player",
        opponentLabel = "Opponent",
        matchedWithPeer = "Opponent found! Game starting.", peerDisconnected = "Opponent disconnected.",
        youPlayWhite = "You play White", youPlayBlack = "You play Black", waitingForMove = "Opponent's turn...",
        hostLabel = "Host", clientLabel = "Guest", gameSettings = "Match Options",
        suggestionArrows = "Suggestion Arrows", threatArrows = "Threat Arrows", moveSymbols = "Move Symbols",
        resignGame = "Resign Game", closeBtn = "Close", yourTurn = "Your turn", thinking = "Thinking...",
        checkLabel = "Check!", checkmateWin = "Checkmate! You win!", checkmateLose = "Checkmate! You lost.",
        stalemateDraw = "Stalemate! It's a draw.", drawGame = "Game drawn.", resignedLoss = "You resigned.",
        opponentResigned = "Opponent resigned! You win!", playAgain = "Play Again", backToMenu = "Back",
        promotePawnTitle = "Promote Pawn", moveHistoryEmpty = "Make your first move",
        botDefaultGreeting = "Let's play a great game of chess! Good luck!",
        coachDefaultGreeting = "I'll play at full strength and guide you after every move!",
        onlineNoAssistsNote = "Assists are disabled in online matches for fair play.",
        puzzleTitle = "300 Tactical Puzzles", puzzleProgress = { s, t -> "$s / $t solved" },
        puzzleNumber = { id -> "Puzzle #$id" }, whiteToMove = "White to move — find the best move!",
        blackToMove = "Black to move — find the best move!", puzzleSolved = "Great job! Puzzle solved!",
        puzzleBrilliantSolved = "Brilliant!! What an extraordinary tactic!",
        puzzleWrongMove = "Not quite! Look closer at the board and try again.",
        puzzleOpponentReplied = "Good! Now find the follow-up move!",
        puzzleNext = "Next Puzzle", puzzleRetry = "Retry", puzzleHint = "Hint", puzzleListAll = "All",
        diffEasy = "Easy", diffMedium = "Medium", diffHard = "Hard", diffBrilliant = "Brilliant",
        learnTitle = "Learn with Coach",
        learnSubtitle = "Play against your strongest AI coach. After every move, get instant feedback, better ideas, and special chess rules explained.",
        learnStartButton = "Start Lesson Match", learnCoachBadge = "MAX STRENGTH COACH",
        enPassantLesson = "En passant means 'in passing' in French! When a pawn advances two squares past yours, you may capture it diagonally right away.",
        castleLesson = "Nice castling! It tucks your king into safety while bringing your rook into the center battle.",
        promoLesson = "Pawn promotion! Reaching the last rank turns your pawn into a powerful new piece.",
        fallbackBrilliant = "Brilliant move!! That 3-move vision is razor sharp.",
        fallbackGoodPool = listOf(
            "Clever anticipation — you read my reply well!",
            "Sharp idea! That creates real pressure.",
            "Well spotted! I have to answer carefully now.",
            "Nice planning ahead."
        ),
        fallbackNormalPool = listOf(
            "Solid developing move.",
            "Keeping the position balanced.",
            "A steady move — let's see where this leads.",
            "Okay, my turn to respond."
        ),
        fallbackMistake = { best -> if (best != null) "Not the best — consider $best instead for stronger play." else "Careful, that gives your opponent counterplay." },
        fallbackBlunder = { best -> if (best != null) "Oh no, big blunder! $best was much safer here." else "That drops material or allows a strong threat!" },
        fallbackBookPool = listOf(
            "Classic opening theory!",
            "Straight from the chess book.",
            "Popular grandmaster choice!"
        ),
        fallbackCheckPool = listOf(
            "Whoa, check! Let me protect my king.",
            "Watch out — check!",
            "Pressure on the king!"
        ),
        settingsTitle = "Settings", apiSectionTitle = "AI API Connection", changeApiKey = "API Key",
        switchProvider = "Switch Provider", saveBtn = "Save", savedToast = "Saved!",
        boardThemeTitle = "Board Theme", coachSelectionTitle = "Coach Selection",
        customizeCoachAvatar = "Customize Coach Avatar", languageTitle = "Language",
        themeModeNote = "Follows your device Light / Dark mode automatically.",
        editBotAvatarTitle = "Customize Bot Avatar", editCoachAvatarTitle = "Customize Coach Avatar",
        confirmAvatar = "Confirm", genderLabel = "Gender", maleLabel = "Male", femaleLabel = "Female",
        skinToneLabel = "Skin Tone", hairStyleLabel = "Hair Style", hairColorLabel = "Hair Color",
        eyeStyleLabel = "Eye Shape", eyeColorLabel = "Eye Color", accessoryLabel = "Accessory",
        shirtColorLabel = "Top Color", customHueLabel = "Fine-tune Color",
        themeName = { when (it) { BoardTheme.GREEN_WHITE -> "Green & White"; BoardTheme.BLACK_WHITE -> "Black & White"; BoardTheme.CLASSIC_CREAM -> "Classic Cream" } },
        coachName = { when (it) { CoachType.MAN -> "Viktor"; CoachType.YOUNG_MAN -> "Deniz"; CoachType.WOMAN -> "Elena"; CoachType.YOUNG_WOMAN -> "Sofia" } },
        coachRole = { when (it) { CoachType.MAN -> "Senior Master"; CoachType.YOUNG_MAN -> "Young Tactician"; CoachType.WOMAN -> "Grandmaster"; CoachType.YOUNG_WOMAN -> "Rising Star" } },
        badgeName = { when (it) { MoveBadge.BOOK -> "Book"; MoveBadge.BRILLIANT -> "Brilliant"; MoveBadge.GOOD -> "Good"; MoveBadge.NORMAL -> "Normal"; MoveBadge.MISTAKE -> "Mistake"; MoveBadge.BLUNDER -> "Blunder" } },
        hairName = {
            when (it) {
                HairStyle.SHORT -> "Short"
                HairStyle.CURLY -> "Curly"
                HairStyle.SPIKY -> "Spiky"
                HairStyle.SIDE_PART -> "Side Part"
                HairStyle.BUZZ -> "Buzz"
                HairStyle.POMPADOUR -> "Pompadour"
                HairStyle.FADE -> "Fade"
                HairStyle.AFRO -> "Afro"
                HairStyle.SLICK_BACK -> "Slick"
                HairStyle.BALD -> "Bald"
                HairStyle.LONG -> "Long"
                HairStyle.BOB -> "Bob"
                HairStyle.PONYTAIL -> "Ponytail"
                HairStyle.BUN -> "Bun"
                HairStyle.WAVES -> "Waves"
                HairStyle.CURLY_LONG -> "Curly Long"
                HairStyle.BRAIDS -> "Braids"
                HairStyle.PIXIE -> "Pixie"
                HairStyle.BANGS -> "Bangs"
                HairStyle.SPACE_BUNS -> "Twin Buns"
            }
        },
        eyeName = { when (it) { EyeStyle.ROUND -> "Round"; EyeStyle.ALMOND -> "Almond"; EyeStyle.DETERMINED -> "Sharp"; EyeStyle.HAPPY -> "Happy"; EyeStyle.SERIOUS -> "Calm"; EyeStyle.WIDE -> "Wide" } },
        accessoryName = {
            when (it) {
                AccessoryStyle.NONE -> "None"
                AccessoryStyle.GLASSES -> "Glasses"
                AccessoryStyle.ROUND_GLASSES -> "Round"
                AccessoryStyle.SUNGLASSES -> "Shades"
                AccessoryStyle.AVIATORS -> "Aviator"
                AccessoryStyle.CAP -> "Cap"
                AccessoryStyle.BEANIE -> "Beanie"
                AccessoryStyle.FEDORA -> "Fedora"
                AccessoryStyle.HEADSET -> "Headset"
                AccessoryStyle.CROWN -> "Crown"
                AccessoryStyle.SCARF -> "Scarf"
                AccessoryStyle.TIE -> "Tie"
                AccessoryStyle.BOW -> "Bow"
                AccessoryStyle.EARRINGS -> "Earrings"
                AccessoryStyle.HEADBAND -> "Headband"
            }
        },
        difficultyName = { when (it) { PuzzleDifficulty.EASY -> "Easy"; PuzzleDifficulty.MEDIUM -> "Medium"; PuzzleDifficulty.HARD -> "Hard"; PuzzleDifficulty.BRILLIANT -> "Brilliant" } },
        genderName = { if (it == AvatarGender.MALE) "Male" else "Female" },
        aboutSectionTitle = "About",
        developerLabel = "Developer",
        developerName = "Helfrex Studio"
    )

    private val TurkishStrings = LocalizedStrings(
        appName = "BotMat", tabHome = "Home", tabPuzzle = "Puzzle", tabLearn = "Öğren", tabSettings = "Settings",
        onboardingTitle = "BotMat'a Hoş Geldin",
        onboardingSubtitle = "Canlı bot yorumları, koçluk ve akıllı oyunlar için Gemini veya OpenRouter API anahtarını bir kez bağla.",
        chooseApiProvider = "API Sağlayıcı Seç", geminiDesc = "Hızlı ve akıllı Google Gemini API",
        openRouterDesc = "OpenRouter ile onlarca farklı model", apiKeyLabel = "API Anahtarı",
        apiKeyPlaceholder = "API anahtarını buraya yapıştır", modelLabel = "Model (isteğe bağlı)", okContinue = "Tamam",
        testConnection = "Test Et", connectionOk = "Bağlantı doğrulandı!",
        connectionFailed = "Bağlantı başarısız. Anahtarı veya interneti kontrol et.", enterValidKey = "Lütfen önce bir API anahtarı gir.",
        securityHint = "Anahtarın yalnızca cihazında saklanır.",
        homeGreeting = "Maça hazır mısın?", playWithBots = "Botlarla Oyna",
        playWithBotsDesc = "Yapay zeka ve internetsiz botlar (1–2500 Elo)",
        botTabAi = "AI",
        botTabOffline = "BOT",
        aiBotTabDesc = "API anahtarınla konuşan ve oynayan yapay zeka botu.",
        offlineBotTabDesc = "Önceden eğitilmiş bot — internetsiz de çalışır.",
        offlineBadgeLabel = "İNTERNETSİZ BOT",
        playOnline = "Online Oyna",
        playOnlineDesc = "Ülkeler arası sunucusuz eşleşme", tapToCustomizeAvatar = "Düzenlemek için avatara dokun",
        customizeAvatarBtn = "Avatarı Özelleştir",
        botEloLabel = "Bot Elo", startMatch = "Oyna", chooseSide = "Taraf seç", sideWhite = "Beyaz",
        sideBlack = "Siyah", sideRandom = "Rastgele", eloBeginner = "Başlangıç", eloIntermediate = "Orta Seviye",
        eloAdvanced = "İleri Seviye", eloMaster = "Usta", eloGrandmaster = "Büyükusta",
        onlineTitle = "Küresel Online Maç", searchingOpponent = "Dünya genelinde rakip aranıyor...", cancelSearch = "Durdur",
        deviceIsServerHint = "Merkezi oyun sunucumuz yok — Rakip Ara'ya bastığında telefonun doğrudan küresel sinyal yayını başlatır; dünyanın her yerinden ve başka ülkelerden oyuncularla eşleşebilirsin.",
        globalSignalActive = "Küresel sinyal yayında",
        globalSignalConnecting = "Küresel sinyal bağlanıyor...",
        playerNameLabel = "Oyuncu Adın",
        playerNamePlaceholder = "Adını yaz",
        startSearchBtn = "Rakip Ara",
        detectedCountryLabel = "Algılanan Konum",
        defaultPlayerName = "Oyuncu",
        opponentLabel = "Rakip",
        matchedWithPeer = "Eşleşme bulundu! Maç başlıyor.", peerDisconnected = "Rakibin bağlantısı koptu.",
        youPlayWhite = "Beyaz oynuyorsun", youPlayBlack = "Siyah oynuyorsun", waitingForMove = "Rakibin hamlesi bekleniyor...",
        hostLabel = "Sunucu", clientLabel = "Misafir", gameSettings = "Oyun Ayarları",
        suggestionArrows = "Tavsiye Okları", threatArrows = "Tehdit Okları", moveSymbols = "Hamle Simgesi",
        resignGame = "Oyunu Terk Et", closeBtn = "Kapat", yourTurn = "Sıra sende", thinking = "Düşünüyor...",
        checkLabel = "Şah!", checkmateWin = "Şah Mat! Kazandın!", checkmateLose = "Şah Mat! Kaybettin.",
        stalemateDraw = "Pat! Oyun berabere.", drawGame = "Oyun berabere bitti.", resignedLoss = "Oyunu terk ettin.",
        opponentResigned = "Rakip terk etti! Kazandın!", playAgain = "Tekrar Oyna", backToMenu = "Geri",
        promotePawnTitle = "Piyon Terfisi", moveHistoryEmpty = "İlk hamleni yap",
        botDefaultGreeting = "Harika bir satranç maçı olsun! Başarılar!",
        coachDefaultGreeting = "En güçlü oyunumla oynayıp her hamleden sonra sana yol göstereceğim!",
        onlineNoAssistsNote = "Adil oyun için online maçlarda yardımcılar kapalıdır.",
        puzzleTitle = "300 Satranç Bulmacası", puzzleProgress = { s, t -> "$s / $t çözüldü" },
        puzzleNumber = { id -> "Bulmaca #$id" }, whiteToMove = "Hamle sırası beyazda — en iyi hamleyi bul!",
        blackToMove = "Hamle sırası siyahta — en iyi hamleyi bul!", puzzleSolved = "Harika! Bulmacayı çözdün!",
        puzzleBrilliantSolved = "Brilliant!! İnanılmaz bir hamle!",
        puzzleWrongMove = "Tam olmadı! Tahtaya biraz daha dikkatli bak.",
        puzzleOpponentReplied = "Güzel! Şimdi ikinci hamleyi bul!",
        puzzleNext = "Sonraki", puzzleRetry = "Tekrar", puzzleHint = "İpucu", puzzleListAll = "Tümü",
        diffEasy = "Kolay", diffMedium = "Orta", diffHard = "Zor", diffBrilliant = "Brilliant",
        learnTitle = "Koç ile Öğren",
        learnSubtitle = "En zeki koç botuna karşı oyna. Her hamleden sonra anında analiz, daha iyi hamle önerisi ve özel kural anlatımları al.",
        learnStartButton = "Eğitim Maçına Başla", learnCoachBadge = "EN GÜÇLÜ KOÇ",
        enPassantLesson = "En passant Fransızca 'geçerken' demektir! Rakip piyon iki kare atlayıp yanından geçtiğinde onu çaprazdan hemen alabilirsin.",
        castleLesson = "Güzel rok hamlesi! Şahı güvene alırken kaleyi de oyuna soktun.",
        promoLesson = "Piyon terfisi! Son sıraya ulaşan piyon güçlü bir taşa dönüştü.",
        fallbackBrilliant = "Brilliant!! 3 hamle ileriyi gören efsane bir taktik!",
        fallbackGoodPool = listOf(
            "Karşılığımı iyi okudun, keskin bir hamle!",
            "Planını beğendim, baskı artıyor.",
            "Dikkatli olmam gerekecek, ileriyi düşünmüşsün.",
            "Zekice bir devam yolu hazırlamışsın."
        ),
        fallbackNormalPool = listOf(
            "Sakin ve dengeli bir hamle.",
            "Konumu koruyorsun, bakalım nasıl gelişecek.",
            "Normal bir gelişim hamlesi.",
            "Anlaşıldı, şimdi sıra bende."
        ),
        fallbackMistake = { best -> if (best != null) "Öyle değil, burada $best daha iyi olurdu." else "Dikkatli ol, bu hamle rakibe şans tanıdı." },
        fallbackBlunder = { best -> if (best != null) "Çok kötü hamle! $best çok daha güvenli olurdu." else "Taş kaybedebilir ya da tehlikeli bir tehdit açabilir!" },
        fallbackBookPool = listOf(
            "Klasik açılış teorisi!",
            "Tam kitap hamlesi.",
            "Büyükustaların sevdiği bir başlangıç!"
        ),
        fallbackCheckPool = listOf(
            "Şah! Şahımı korumam lazım.",
            "Güzel baskı, şah çektin!",
            "Eyvah, şah!"
        ),
        settingsTitle = "Ayarlar", apiSectionTitle = "API Anahtarı Yönetimi", changeApiKey = "API Anahtarı",
        switchProvider = "Sağlayıcı Değiştir", saveBtn = "Kaydet", savedToast = "Kaydedildi!",
        boardThemeTitle = "Tahta Teması", coachSelectionTitle = "Koç Seçimi",
        customizeCoachAvatar = "Koç Avatarını Özelleştir", languageTitle = "Dil Seçimi",
        themeModeNote = "Cihazın Açık / Koyu modunu otomatik takip eder.",
        editBotAvatarTitle = "Bot Avatarını Düzenle", editCoachAvatarTitle = "Koç Avatarını Düzenle",
        confirmAvatar = "Onayla", genderLabel = "Cinsiyet", maleLabel = "Erkek", femaleLabel = "Kadın",
        skinToneLabel = "Cilt Rengi", hairStyleLabel = "Saç Şekli", hairColorLabel = "Saç Rengi",
        eyeStyleLabel = "Göz Şekli", eyeColorLabel = "Göz Rengi", accessoryLabel = "Aksesuar",
        shirtColorLabel = "Giysi Rengi", customHueLabel = "Detaylı Renk Ayarı",
        themeName = { when (it) { BoardTheme.GREEN_WHITE -> "Yeşil - Beyaz"; BoardTheme.BLACK_WHITE -> "Siyah - Beyaz"; BoardTheme.CLASSIC_CREAM -> "Klasik Krem - Kahve" } },
        coachName = { when (it) { CoachType.MAN -> "Viktor"; CoachType.YOUNG_MAN -> "Deniz"; CoachType.WOMAN -> "Elena"; CoachType.YOUNG_WOMAN -> "Sofia" } },
        coachRole = { when (it) { CoachType.MAN -> "Erkek Antrenör"; CoachType.YOUNG_MAN -> "Genç Erkek"; CoachType.WOMAN -> "Kadın Antrenör"; CoachType.YOUNG_WOMAN -> "Genç Kadın" } },
        badgeName = { when (it) { MoveBadge.BOOK -> "Kitap"; MoveBadge.BRILLIANT -> "Brilliant"; MoveBadge.GOOD -> "İyi"; MoveBadge.NORMAL -> "Normal"; MoveBadge.MISTAKE -> "Kötü"; MoveBadge.BLUNDER -> "Çok Kötü" } },
        hairName = {
            when (it) {
                HairStyle.SHORT -> "Kısa"
                HairStyle.CURLY -> "Kıvırcık"
                HairStyle.SPIKY -> "Dikenli"
                HairStyle.SIDE_PART -> "Yandan"
                HairStyle.BUZZ -> "Subay"
                HairStyle.POMPADOUR -> "Hacimli"
                HairStyle.FADE -> "Fade"
                HairStyle.AFRO -> "Afro"
                HairStyle.SLICK_BACK -> "Arkaya"
                HairStyle.BALD -> "Kel"
                HairStyle.LONG -> "Uzun"
                HairStyle.BOB -> "Küt"
                HairStyle.PONYTAIL -> "At Kuyruğu"
                HairStyle.BUN -> "Topuz"
                HairStyle.WAVES -> "Dalgalı"
                HairStyle.CURLY_LONG -> "Bukleli"
                HairStyle.BRAIDS -> "Örgülü"
                HairStyle.PIXIE -> "Pixie"
                HairStyle.BANGS -> "Kaküllü"
                HairStyle.SPACE_BUNS -> "Çift Topuz"
            }
        },
        eyeName = { when (it) { EyeStyle.ROUND -> "Yuvarlak"; EyeStyle.ALMOND -> "Badem"; EyeStyle.DETERMINED -> "Keskin"; EyeStyle.HAPPY -> "Gülen"; EyeStyle.SERIOUS -> "Sakin"; EyeStyle.WIDE -> "İri" } },
        accessoryName = {
            when (it) {
                AccessoryStyle.NONE -> "Yok"
                AccessoryStyle.GLASSES -> "Gözlük"
                AccessoryStyle.ROUND_GLASSES -> "Daire Göz."
                AccessoryStyle.SUNGLASSES -> "Güneş Göz."
                AccessoryStyle.AVIATORS -> "Pilot Göz."
                AccessoryStyle.CAP -> "Şapka"
                AccessoryStyle.BEANIE -> "Bere"
                AccessoryStyle.FEDORA -> "Fötr"
                AccessoryStyle.HEADSET -> "Kulaklık"
                AccessoryStyle.CROWN -> "Taç"
                AccessoryStyle.SCARF -> "Atkı"
                AccessoryStyle.TIE -> "Kravat"
                AccessoryStyle.BOW -> "Fiyonk"
                AccessoryStyle.EARRINGS -> "Küpe"
                AccessoryStyle.HEADBAND -> "Bandana"
            }
        },
        difficultyName = { when (it) { PuzzleDifficulty.EASY -> "Kolay"; PuzzleDifficulty.MEDIUM -> "Orta"; PuzzleDifficulty.HARD -> "Zor"; PuzzleDifficulty.BRILLIANT -> "Brilliant" } },
        genderName = { if (it == AvatarGender.MALE) "Erkek" else "Kadın" },
        aboutSectionTitle = "Hakkında",
        developerLabel = "Yapımcı",
        developerName = "Helfrex Studio"
    )

    private val RussianStrings = LocalizedStrings(
        appName = "BotMat", tabHome = "Главная", tabPuzzle = "Задачи", tabLearn = "Учиться", tabSettings = "Настройки",
        onboardingTitle = "Добро пожаловать в BotMat",
        onboardingSubtitle = "Подключите ключ Gemini или OpenRouter один раз для игры с умными ботами и тренером.",
        chooseApiProvider = "Выберите API", geminiDesc = "Быстрый и умный Google Gemini API",
        openRouterDesc = "Десятки моделей через OpenRouter", apiKeyLabel = "API Ключ",
        apiKeyPlaceholder = "Вставьте свой API ключ", modelLabel = "Модель (необязательно)", okContinue = "Готово",
        testConnection = "Проверить", connectionOk = "Подключение успешно!",
        connectionFailed = "Ошибка подключения. Проверьте ключ или сеть.", enterValidKey = "Сначала введите API ключ.",
        securityHint = "Ключ хранится только на вашем устройстве.",
        homeGreeting = "Готовы к партии?", playWithBots = "Игра с ботами",
        playWithBotsDesc = "ИИ и офлайн-боты (1–2500 Elo)",
        botTabAi = "AI",
        botTabOffline = "BOT",
        aiBotTabDesc = "ИИ-бот с комментариями через ваш API.",
        offlineBotTabDesc = "Обученный офлайн-бот — работает без интернета.",
        offlineBadgeLabel = "ОФЛАЙН БОТ",
        playOnline = "Играть онлайн",
        playOnlineDesc = "Глобальный матч без своего сервера", tapToCustomizeAvatar = "Нажмите на аватар для настройки",
        customizeAvatarBtn = "Изменить аватар",
        botEloLabel = "Elo бота", startMatch = "Играть", chooseSide = "Цвет фигур", sideWhite = "Белые",
        sideBlack = "Чёрные", sideRandom = "Случайно", eloBeginner = "Новичок", eloIntermediate = "Любитель",
        eloAdvanced = "Продвинутый", eloMaster = "Мастер", eloGrandmaster = "Гроссмейстер",
        onlineTitle = "Глобальный P2P матч", searchingOpponent = "Поиск по всему миру...", cancelSearch = "Отмена",
        deviceIsServerHint = "Нет центрального игрового сервера — при нажатии телефон сразу отправляет глобальный сигнал, чтобы найти соперника из любой страны.",
        globalSignalActive = "Глобальный сигнал активен",
        globalSignalConnecting = "Подключение сигнала...",
        playerNameLabel = "Ваше имя",
        playerNamePlaceholder = "Введите имя",
        startSearchBtn = "Найти соперника",
        detectedCountryLabel = "Определённая страна",
        defaultPlayerName = "Игрок",
        opponentLabel = "Соперник",
        matchedWithPeer = "Соперник найден! Начинаем.", peerDisconnected = "Соперник отключился.",
        youPlayWhite = "Вы играете белыми", youPlayBlack = "Вы играете чёрными", waitingForMove = "Ход соперника...",
        hostLabel = "Сервер", clientLabel = "Гость", gameSettings = "Параметры игры",
        suggestionArrows = "Стрелки подсказок", threatArrows = "Стрелки угроз", moveSymbols = "Символы ходов",
        resignGame = "Сдаться", closeBtn = "Закрыть", yourTurn = "Ваш ход", thinking = "Думаю...",
        checkLabel = "Шах!", checkmateWin = "Мат! Вы победили!", checkmateLose = "Мат! Вы проиграли.",
        stalemateDraw = "Пат! Ничья.", drawGame = "Ничья.", resignedLoss = "Вы сдались.",
        opponentResigned = "Соперник сдался! Победа!", playAgain = "Ещё раз", backToMenu = "Назад",
        promotePawnTitle = "Превращение пешки", moveHistoryEmpty = "Сделайте первый ход",
        botDefaultGreeting = "Сыграем отличную партию! Удачи!",
        coachDefaultGreeting = "Я буду играть в полную силу и разбирать каждый ваш ход!",
        onlineNoAssistsNote = "В онлайн-игре подсказки отключены для честной игры.",
        puzzleTitle = "300 шахматных задач", puzzleProgress = { s, t -> "$s / $t решено" },
        puzzleNumber = { id -> "Задача #$id" }, whiteToMove = "Ход белых — найдите лучший ход!",
        blackToMove = "Ход чёрных — найдите лучший ход!", puzzleSolved = "Отлично! Задача решена!",
        puzzleBrilliantSolved = "Блестяще!! Невероятная тактика!",
        puzzleWrongMove = "Не совсем! Посмотрите внимательнее и попробуйте снова.",
        puzzleOpponentReplied = "Хорошо! Теперь найдите ответный ход!",
        puzzleNext = "Далее", puzzleRetry = "Заново", puzzleHint = "Подсказка", puzzleListAll = "Все",
        diffEasy = "Лёгкие", diffMedium = "Средние", diffHard = "Сложные", diffBrilliant = "Блестящие",
        learnTitle = "Учиться с тренером",
        learnSubtitle = "Сыграйте против сильнейшего ИИ-тренера. После каждого хода получайте советы, лучшие идеи и объяснения правил.",
        learnStartButton = "Начать урок", learnCoachBadge = "СИЛЬНЕЙШИЙ ТРЕНЕР",
        enPassantLesson = "En passant по-французски означает «на проходе»! Когда пешка проходит мимо вашей на две клетки, её можно сразу взять по диагонали.",
        castleLesson = "Хорошая рокировка! Король в безопасности, а ладья входит в игру.",
        promoLesson = "Превращение пешки! Вы получили мощную новую фигуру.",
        fallbackBrilliant = "Блестящий ход!! Просчёт на три хода вперёд!",
        fallbackGoodPool = listOf(
            "Хороший расчёт — вы предвидели мой ответ!",
            "Острая идея, давление растёт.",
            "Умный ход, нужно отвечать точно.",
            "Отличное планирование на пару ходов!"
        ),
        fallbackNormalPool = listOf(
            "Спокойный развивающий ход.",
            "Позиция остаётся в равновесии.",
            "Обычный надёжный ход.",
            "Принято, теперь мой черёд."
        ),
        fallbackMistake = { best -> if (best != null) "Не лучший выбор — попробуйте $best." else "Осторожно, это даёт шанс сопернику." },
        fallbackBlunder = { best -> if (best != null) "Грубая ошибка! $best был намного надёжнее." else "Это теряет фигуру или создаёт угрозу!" },
        fallbackBookPool = listOf(
            "Классика дебютной теории!",
            "Ход прямо из книги.",
            "Любимое продолжение гроссмейстеров!"
        ),
        fallbackCheckPool = listOf(
            "Шах! Нужно защитить короля.",
            "Опасный шах!",
            "Король под ударом!"
        ),
        settingsTitle = "Настройки", apiSectionTitle = "Подключение API", changeApiKey = "API Ключ",
        switchProvider = "Сменить провайдер", saveBtn = "Сохранить", savedToast = "Сохранено!",
        boardThemeTitle = "Тема доски", coachSelectionTitle = "Выбор тренера",
        customizeCoachAvatar = "Изменить аватар тренера", languageTitle = "Язык",
        themeModeNote = "Автоматически следует светлой / тёмной теме системы.",
        editBotAvatarTitle = "Аватар бота", editCoachAvatarTitle = "Аватар тренера",
        confirmAvatar = "Подтвердить", genderLabel = "Пол", maleLabel = "Мужской", femaleLabel = "Женский",
        skinToneLabel = "Тон кожи", hairStyleLabel = "Причёска", hairColorLabel = "Цвет волос",
        eyeStyleLabel = "Форма глаз", eyeColorLabel = "Цвет глаз", accessoryLabel = "Аксессуар",
        shirtColorLabel = "Цвет одежды", customHueLabel = "Точный оттенок",
        themeName = { when (it) { BoardTheme.GREEN_WHITE -> "Зелёно-белая"; BoardTheme.BLACK_WHITE -> "Чёрно-белая"; BoardTheme.CLASSIC_CREAM -> "Классический крем" } },
        coachName = { when (it) { CoachType.MAN -> "Виктор"; CoachType.YOUNG_MAN -> "Денис"; CoachType.WOMAN -> "Елена"; CoachType.YOUNG_WOMAN -> "София" } },
        coachRole = { when (it) { CoachType.MAN -> "Мужчина"; CoachType.YOUNG_MAN -> "Молодой парень"; CoachType.WOMAN -> "Женщина"; CoachType.YOUNG_WOMAN -> "Девушка" } },
        badgeName = { when (it) { MoveBadge.BOOK -> "Книга"; MoveBadge.BRILLIANT -> "Блестящий"; MoveBadge.GOOD -> "Хороший"; MoveBadge.NORMAL -> "Обычный"; MoveBadge.MISTAKE -> "Ошибка"; MoveBadge.BLUNDER -> "Зевок" } },
        hairName = {
            when (it) {
                HairStyle.SHORT -> "Короткие"
                HairStyle.CURLY -> "Кудрявые"
                HairStyle.SPIKY -> "Ёжик"
                HairStyle.SIDE_PART -> "Набок"
                HairStyle.BUZZ -> "Бокс"
                HairStyle.POMPADOUR -> "Помпадур"
                HairStyle.FADE -> "Фейд"
                HairStyle.AFRO -> "Афро"
                HairStyle.SLICK_BACK -> "Назад"
                HairStyle.BALD -> "Лысый"
                HairStyle.LONG -> "Длинные"
                HairStyle.BOB -> "Каре"
                HairStyle.PONYTAIL -> "Хвост"
                HairStyle.BUN -> "Пучок"
                HairStyle.WAVES -> "Волны"
                HairStyle.CURLY_LONG -> "Локоны"
                HairStyle.BRAIDS -> "Косы"
                HairStyle.PIXIE -> "Пикси"
                HairStyle.BANGS -> "Чёлка"
                HairStyle.SPACE_BUNS -> "Два пучка"
            }
        },
        eyeName = { when (it) { EyeStyle.ROUND -> "Круглые"; EyeStyle.ALMOND -> "Миндаль"; EyeStyle.DETERMINED -> "Строгие"; EyeStyle.HAPPY -> "Весёлые"; EyeStyle.SERIOUS -> "Спокойные"; EyeStyle.WIDE -> "Широкие" } },
        accessoryName = {
            when (it) {
                AccessoryStyle.NONE -> "Нет"
                AccessoryStyle.GLASSES -> "Очки"
                AccessoryStyle.ROUND_GLASSES -> "Круглые"
                AccessoryStyle.SUNGLASSES -> "Тёмные"
                AccessoryStyle.AVIATORS -> "Авиаторы"
                AccessoryStyle.CAP -> "Кепка"
                AccessoryStyle.BEANIE -> "Шапка"
                AccessoryStyle.FEDORA -> "Шляпа"
                AccessoryStyle.HEADSET -> "Наушники"
                AccessoryStyle.CROWN -> "Корона"
                AccessoryStyle.SCARF -> "Шарф"
                AccessoryStyle.TIE -> "Галстук"
                AccessoryStyle.BOW -> "Бант"
                AccessoryStyle.EARRINGS -> "Серьги"
                AccessoryStyle.HEADBAND -> "Ободок"
            }
        },
        difficultyName = { when (it) { PuzzleDifficulty.EASY -> "Лёгкие"; PuzzleDifficulty.MEDIUM -> "Средние"; PuzzleDifficulty.HARD -> "Сложные"; PuzzleDifficulty.BRILLIANT -> "Блестящие" } },
        genderName = { if (it == AvatarGender.MALE) "Мужской" else "Женский" },
        aboutSectionTitle = "О приложении",
        developerLabel = "Разработчик",
        developerName = "Helfrex Studio"
    )
}
