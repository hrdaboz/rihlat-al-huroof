package com.rihlat.huroof.core.model

enum class SkillDomain(val code: String, val labelAr: String) {
    VISUAL("visual", "البصر"),
    AUDITORY("auditory", "السمع"),
    TRACING("tracing", "التتبع"),
    DOTS("dots", "المتشابهات");

    companion object {
        fun fromCode(code: String): SkillDomain = entries.firstOrNull { it.code == code } ?: TRACING
    }
}

data class MascotCompanion(
    val id: String,
    val nameAr: String,
    val taglineAr: String,
    val emoji: String,
    val accentHex: Long
)

data class ShopStickerItem(
    val id: String,
    val titleAr: String,
    val emoji: String,
    val costGems: Int
)

/**
 * Defines a dot-placement challenge for مختبر النقاط (matching Google Stitch nano_banana_5).
 * Zone codes: "above" (فوق الحرف), "inside" (داخل الحرف), "below" (تحت الحرف).
 */
data class DotsChallenge(
    val letterId: String,
    val baseGlyph: String,
    val targetGlyph: String,
    val targetNameAr: String,
    val correctZone: String,
    val requiredDots: Int,
    val lookAlikeIds: List<String>
)

object CompanionCatalog {
    val mascots: List<MascotCompanion> = listOf(
        MascotCompanion("arnoob", "أرنوب", "صديق المغامرة والقفز!", "🐰", 0xFF38BDF8L),
        MascotCompanion("noqta", "نُقطة", "ذكي وسريع في كشف الحروف!", "🦊", 0xFFFB923CL),
        MascotCompanion("hakeem", "حكيم", "هادئ ويحب القصص والحركات!", "🦉", 0xFF8B5CF6L)
    )

    fun byId(id: String): MascotCompanion = mascots.firstOrNull { it.id == id } ?: mascots.first()

    val shopItems: List<ShopStickerItem> = listOf(
        ShopStickerItem("sticker_crown", "تاج البطل الذهبي", "👑", 3),
        ShopStickerItem("sticker_rocket", "صاروخ الحروف", "🚀", 5),
        ShopStickerItem("sticker_star_wand", "عصا النجوم السحرية", "🪄", 6),
        ShopStickerItem("sticker_book", "كتاب القصص العجيب", "📖", 8),
        ShopStickerItem("sticker_rainbow", "قوس قزح الفرح", "🌈", 10),
        ShopStickerItem("sticker_trophy", "كأس الإتقان الكبير", "🏆", 14)
    )

    val dotsChallenges: List<DotsChallenge> = listOf(
        DotsChallenge("ba", "ٮ", "ب", "الباء", "below", 1, listOf("ta", "tha")),
        DotsChallenge("ta", "ٮ", "ت", "التاء", "above", 2, listOf("ba", "tha")),
        DotsChallenge("tha", "ٮ", "ث", "الثاء", "above", 3, listOf("ba", "ta")),
        DotsChallenge("jeem", "ح", "ج", "الجيم", "inside", 1, listOf("haa", "khaa")),
        DotsChallenge("khaa", "ح", "خ", "الخاء", "above", 1, listOf("haa", "jeem")),
        DotsChallenge("dhal", "د", "ذ", "الذال", "above", 1, listOf("dal")),
        DotsChallenge("zay", "ر", "ز", "الزاي", "above", 1, listOf("ra")),
        DotsChallenge("sheen", "س", "ش", "الشين", "above", 3, listOf("seen")),
        DotsChallenge("dad", "ص", "ض", "الضاد", "above", 1, listOf("sad")),
        DotsChallenge("zah", "ط", "ظ", "الظاء", "above", 1, listOf("tah")),
        DotsChallenge("ghain", "ع", "غ", "الغين", "above", 1, listOf("ain")),
        DotsChallenge("fa", "ڡ", "ف", "الفاء", "above", 1, listOf("qaf")),
        DotsChallenge("qaf", "ڡ", "ق", "القاف", "above", 2, listOf("fa"))
    )

    /** Look-alike families used by Bubble Pop visual discrimination mini-game. */
    val lookAlikeGroups: List<List<String>> = listOf(
        listOf("ba", "ta", "tha", "noon"),
        listOf("jeem", "haa", "khaa"),
        listOf("dal", "dhal", "ra", "zay"),
        listOf("seen", "sheen", "sad", "dad"),
        listOf("tah", "zah", "ain", "ghain"),
        listOf("fa", "qaf", "kaf", "lam")
    )

    fun distractorsFor(letterId: String, count: Int = 3): List<ArabicLetter> {
        val group = lookAlikeGroups.firstOrNull { letterId in it }
        val poolIds = (group?.filter { it != letterId } ?: emptyList()) +
            CurriculumData.letters.map { it.id }.filter { it != letterId }.shuffled()
        return poolIds.distinct().take(count).map { CurriculumData.letterById(it) }
    }
}
