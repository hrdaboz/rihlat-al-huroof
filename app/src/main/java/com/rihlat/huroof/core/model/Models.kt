package com.rihlat.huroof.core.model

enum class AgeGroup(
    val code: String,
    val labelAr: String,
    val tracingToleranceFactor: Float,
    val defaultSoftTimer: Boolean,
    val defaultDailyMinutes: Int
) {
    TODDLER("3-4", "٣ - ٤ سنوات", 1.35f, false, 15),
    EXPLORER("5-6", "٥ - ٦ سنوات", 1.0f, false, 25),
    CHAMPION("7-8", "٧ - ٨ سنوات", 0.78f, true, 35);

    companion object {
        fun fromCode(code: String): AgeGroup = entries.firstOrNull { it.code == code } ?: EXPLORER
    }
}

enum class AudioSpeed(val code: String, val rate: Float, val labelAr: String) {
    SLOW("slow", 0.78f, "بطيء وواضح"),
    NORMAL("normal", 1.0f, "عادي");

    companion object {
        fun fromCode(code: String): AudioSpeed = entries.firstOrNull { it.code == code } ?: SLOW
    }
}

enum class GameType(val code: String, val titleAr: String) {
    TRACING("tracing", "المسار المضيء"),
    LISTEN_CHOOSE("listen_choose", "استمع واختر");

    companion object {
        fun fromCode(code: String): GameType = entries.firstOrNull { it.code == code } ?: TRACING
    }
}

data class StrokePoint(val x: Float, val y: Float)

data class LetterStroke(
    val points: List<StrokePoint>,
    val isDot: Boolean = false
)

data class ArabicLetter(
    val id: String,
    val glyph: String,
    val nameAr: String,
    val exampleWord: String,
    val vocalizedSpeech: String,
    val fatha: String,
    val damma: String,
    val kasra: String,
    val strokes: List<LetterStroke>
)

data class LearningStage(
    val number: Int,
    val titleAr: String,
    val worldNameAr: String,
    val worldBgKey: String,
    val letterIds: List<String>,
    val starsRequiredToUnlock: Int
)

data class BadgeInfo(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val requiredStars: Int
)

data class RewardOutcome(
    val starsEarned: Int,
    val previousBestStars: Int,
    val starsDelta: Int,
    val gemsAwarded: Int,
    val isFirstCompletion: Boolean,
    val unlockedNextStageNumber: Int?
)
