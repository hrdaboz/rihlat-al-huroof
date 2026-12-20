package com.rihlat.huroof.core.model

/**
 * Full 28 Arabic letters curriculum organized into 10 progressive stages
 * (aligned with the Google Stitch victory prototype: Stage 3 = د، ذ، ر، ز).
 */
object CurriculumData {

    private fun verticalLine(x: Float, y1: Float = 0.22f, y2: Float = 0.72f) = LetterStroke(
        points = listOf(StrokePoint(x, y1), StrokePoint(x, (y1 + y2) / 2f), StrokePoint(x, y2))
    )

    private fun bowlStroke() = LetterStroke(
        points = listOf(
            StrokePoint(0.76f, 0.45f),
            StrokePoint(0.72f, 0.62f),
            StrokePoint(0.50f, 0.68f),
            StrokePoint(0.28f, 0.62f),
            StrokePoint(0.24f, 0.45f)
        )
    )

    private fun dalCurve() = LetterStroke(
        points = listOf(
            StrokePoint(0.45f, 0.34f),
            StrokePoint(0.58f, 0.42f),
            StrokePoint(0.62f, 0.56f),
            StrokePoint(0.48f, 0.66f),
            StrokePoint(0.36f, 0.64f)
        )
    )

    private fun raCurve() = LetterStroke(
        points = listOf(
            StrokePoint(0.56f, 0.38f),
            StrokePoint(0.58f, 0.52f),
            StrokePoint(0.50f, 0.66f),
            StrokePoint(0.34f, 0.74f)
        )
    )

    private fun jeemCurve() = LetterStroke(
        points = listOf(
            StrokePoint(0.36f, 0.30f),
            StrokePoint(0.56f, 0.29f),
            StrokePoint(0.66f, 0.34f),
            StrokePoint(0.46f, 0.48f),
            StrokePoint(0.36f, 0.62f),
            StrokePoint(0.48f, 0.74f),
            StrokePoint(0.66f, 0.70f)
        )
    )

    private fun dotAt(x: Float, y: Float) = LetterStroke(
        points = listOf(StrokePoint(x, y)),
        isDot = true
    )

    val letters: List<ArabicLetter> = listOf(
        ArabicLetter(
            "alif", "أ", "الألف", "أرنب", "حرفُ الأَلِف، أَرْنَب", "أَ", "أُ", "إِ",
            listOf(verticalLine(0.50f, 0.28f, 0.76f), StrokePoint(0.50f, 0.18f).let { LetterStroke(listOf(it), true) })
        ),
        ArabicLetter(
            "ba", "ب", "الباء", "بطة", "حرفُ البَاء، بَطَّة", "بَ", "بُ", "بِ",
            listOf(bowlStroke(), dotAt(0.50f, 0.80f))
        ),
        ArabicLetter(
            "ta", "ت", "التاء", "تفاحة", "حرفُ التَّاء، تُفَّاحَة", "تَ", "تُ", "تِ",
            listOf(bowlStroke(), dotAt(0.44f, 0.36f), dotAt(0.56f, 0.36f))
        ),
        ArabicLetter(
            "tha", "ث", "الثاء", "ثوب", "حرفُ الثَّاء، ثَوْب", "ثَ", "ثُ", "ثِ",
            listOf(bowlStroke(), dotAt(0.44f, 0.37f), dotAt(0.56f, 0.37f), dotAt(0.50f, 0.28f))
        ),
        ArabicLetter(
            "jeem", "ج", "الجيم", "جمل", "حرفُ الجِيم، جَمَل", "جَ", "جُ", "جِ",
            listOf(jeemCurve(), dotAt(0.52f, 0.56f))
        ),
        ArabicLetter(
            "haa", "ح", "الحاء", "حصان", "حرفُ الحَاء، حِصَان", "حَ", "حُ", "حِ",
            listOf(jeemCurve())
        ),
        ArabicLetter(
            "khaa", "خ", "الخاء", "خروف", "حرفُ الخَاء، خَرُوف", "خَ", "خُ", "خِ",
            listOf(jeemCurve(), dotAt(0.52f, 0.20f))
        ),
        ArabicLetter(
            "dal", "د", "الدال", "ديك", "حرفُ الدَّال، دِيك", "دَ", "دُ", "دِ",
            listOf(dalCurve())
        ),
        ArabicLetter(
            "dhal", "ذ", "الذال", "ذرة", "حرفُ الذَّال، ذُرَة", "ذَ", "ذُ", "ذِ",
            listOf(dalCurve(), dotAt(0.50f, 0.22f))
        ),
        ArabicLetter(
            "ra", "ر", "الراء", "رمان", "حرفُ الرَّاء، رُمَّان", "رَ", "رُ", "رِ",
            listOf(raCurve())
        ),
        ArabicLetter(
            "zay", "ز", "الزاي", "زرافة", "حرفُ الزَّاي، زَرَافَة", "زَ", "زُ", "زِ",
            listOf(raCurve(), dotAt(0.54f, 0.26f))
        ),
        ArabicLetter(
            "seen", "س", "السين", "سمكة", "حرفُ السِّين، سَمَكَة", "سَ", "سُ", "سِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.76f, 0.42f), StrokePoint(0.68f, 0.55f),
                        StrokePoint(0.58f, 0.42f), StrokePoint(0.50f, 0.55f),
                        StrokePoint(0.42f, 0.42f), StrokePoint(0.32f, 0.66f),
                        StrokePoint(0.22f, 0.56f)
                    )
                )
            )
        ),
        ArabicLetter(
            "sheen", "ش", "الشين", "شمس", "حرفُ الشِّين، شَمْس", "شَ", "شُ", "شِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.76f, 0.42f), StrokePoint(0.68f, 0.55f),
                        StrokePoint(0.58f, 0.42f), StrokePoint(0.50f, 0.55f),
                        StrokePoint(0.42f, 0.42f), StrokePoint(0.32f, 0.66f),
                        StrokePoint(0.22f, 0.56f)
                    )
                ),
                dotAt(0.56f, 0.30f), dotAt(0.66f, 0.30f), dotAt(0.61f, 0.21f)
            )
        ),
        ArabicLetter(
            "sad", "ص", "الصاد", "صقر", "حرفُ الصَّاد، صَقْر", "صَ", "صُ", "صِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.56f, 0.52f), StrokePoint(0.72f, 0.40f),
                        StrokePoint(0.78f, 0.50f), StrokePoint(0.60f, 0.56f),
                        StrokePoint(0.44f, 0.54f), StrokePoint(0.32f, 0.68f),
                        StrokePoint(0.22f, 0.56f)
                    )
                )
            )
        ),
        ArabicLetter(
            "dad", "ض", "الضاد", "ضفدع", "حرفُ الضَّاد، ضِفْدَع", "ضَ", "ضُ", "ضِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.56f, 0.52f), StrokePoint(0.72f, 0.40f),
                        StrokePoint(0.78f, 0.50f), StrokePoint(0.60f, 0.56f),
                        StrokePoint(0.44f, 0.54f), StrokePoint(0.32f, 0.68f),
                        StrokePoint(0.22f, 0.56f)
                    )
                ),
                dotAt(0.64f, 0.28f)
            )
        ),
        ArabicLetter(
            "tah", "ط", "الطاء", "طائرة", "حرفُ الطَّاء، طَائِرَة", "طَ", "طُ", "طِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.36f, 0.62f), StrokePoint(0.56f, 0.46f),
                        StrokePoint(0.72f, 0.52f), StrokePoint(0.62f, 0.62f),
                        StrokePoint(0.30f, 0.62f)
                    )
                ),
                verticalLine(0.42f, 0.22f, 0.58f)
            )
        ),
        ArabicLetter(
            "zah", "ظ", "الظاء", "ظرف", "حرفُ الظَّاء، ظَرْف", "ظَ", "ظُ", "ظِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.36f, 0.62f), StrokePoint(0.56f, 0.46f),
                        StrokePoint(0.72f, 0.52f), StrokePoint(0.62f, 0.62f),
                        StrokePoint(0.30f, 0.62f)
                    )
                ),
                verticalLine(0.42f, 0.22f, 0.58f),
                dotAt(0.62f, 0.34f)
            )
        ),
        ArabicLetter(
            "ain", "ع", "العين", "عصفور", "حرفُ العَيْن، عُصْفُور", "عَ", "عُ", "عِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.62f, 0.28f), StrokePoint(0.46f, 0.28f),
                        StrokePoint(0.42f, 0.40f), StrokePoint(0.56f, 0.44f),
                        StrokePoint(0.38f, 0.58f), StrokePoint(0.44f, 0.74f),
                        StrokePoint(0.66f, 0.72f)
                    )
                )
            )
        ),
        ArabicLetter(
            "ghain", "غ", "الغين", "غزال", "حرفُ الغَيْن، غَزَال", "غَ", "غُ", "غِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.62f, 0.28f), StrokePoint(0.46f, 0.28f),
                        StrokePoint(0.42f, 0.40f), StrokePoint(0.56f, 0.44f),
                        StrokePoint(0.38f, 0.58f), StrokePoint(0.44f, 0.74f),
                        StrokePoint(0.66f, 0.72f)
                    )
                ),
                dotAt(0.50f, 0.18f)
            )
        ),
        ArabicLetter(
            "fa", "ف", "الفاء", "فراشة", "حرفُ الفَاء، فَرَاشَة", "فَ", "فُ", "فِ",
            listOf(bowlStroke(), dotAt(0.68f, 0.30f))
        ),
        ArabicLetter(
            "qaf", "ق", "القاف", "قمر", "حرفُ القَاف، قَمَر", "قَ", "قُ", "قِ",
            listOf(bowlStroke(), dotAt(0.56f, 0.26f), dotAt(0.44f, 0.26f))
        ),
        ArabicLetter(
            "kaf", "ك", "الكاف", "كتاب", "حرفُ الكَاف، كِتَاب", "كَ", "كُ", "كِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.66f, 0.24f), StrokePoint(0.66f, 0.58f),
                        StrokePoint(0.48f, 0.64f), StrokePoint(0.28f, 0.58f)
                    )
                ),
                dotAt(0.48f, 0.44f)
            )
        ),
        ArabicLetter(
            "lam", "ل", "اللام", "ليمون", "حرفُ اللَّام، لَيْمُون", "لَ", "لُ", "لِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.62f, 0.22f), StrokePoint(0.62f, 0.60f),
                        StrokePoint(0.50f, 0.74f), StrokePoint(0.34f, 0.68f),
                        StrokePoint(0.32f, 0.56f)
                    )
                )
            )
        ),
        ArabicLetter(
            "meem", "م", "الميم", "موز", "حرفُ المِيم، مَوْز", "مَ", "مُ", "مِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.54f, 0.36f), StrokePoint(0.66f, 0.44f),
                        StrokePoint(0.54f, 0.54f), StrokePoint(0.38f, 0.52f),
                        StrokePoint(0.34f, 0.74f)
                    )
                )
            )
        ),
        ArabicLetter(
            "noon", "ن", "النون", "نحلة", "حرفُ النُّون، نَحْلَة", "نَ", "نُ", "نِ",
            listOf(bowlStroke(), dotAt(0.50f, 0.34f))
        ),
        ArabicLetter(
            "ha", "هـ", "الهاء", "هلال", "حرفُ الهَاء، هِلَال", "هَ", "هُ", "هِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.60f, 0.34f), StrokePoint(0.44f, 0.44f),
                        StrokePoint(0.50f, 0.62f), StrokePoint(0.66f, 0.54f),
                        StrokePoint(0.56f, 0.36f)
                    )
                )
            )
        ),
        ArabicLetter(
            "waw", "و", "الواو", "وردة", "حرفُ الوَاو، وَرْدَة", "وَ", "وُ", "وِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.54f, 0.30f), StrokePoint(0.64f, 0.40f),
                        StrokePoint(0.54f, 0.50f), StrokePoint(0.48f, 0.64f),
                        StrokePoint(0.34f, 0.74f)
                    )
                )
            )
        ),
        ArabicLetter(
            "ya", "ي", "الياء", "يد", "حرفُ اليَاء، يَد", "يَ", "يُ", "يِ",
            listOf(
                LetterStroke(
                    listOf(
                        StrokePoint(0.64f, 0.32f), StrokePoint(0.50f, 0.42f),
                        StrokePoint(0.60f, 0.54f), StrokePoint(0.52f, 0.70f),
                        StrokePoint(0.32f, 0.66f)
                    )
                ),
                dotAt(0.44f, 0.80f), dotAt(0.56f, 0.80f)
            )
        )
    )

    private val letterMap: Map<String, ArabicLetter> = letters.associateBy { it.id }

    fun letterById(id: String): ArabicLetter = letterMap[id] ?: letters.first()

    val stages: List<LearningStage> = listOf(
        LearningStage(1, "عالم الانطلاق", "المزرعة الخضراء", "meadow", listOf("alif", "ba", "ta", "tha"), 0),
        LearningStage(2, "عالم الجسر", "الواحة المائية", "lake", listOf("jeem", "haa", "khaa"), 1),
        LearningStage(3, "الانطلاق والمدود", "أرض الحلوى", "candy", listOf("dal", "dhal", "ra", "zay"), 3),
        LearningStage(4, "عالم البحر", "شاطئ الأسماك", "lake", listOf("seen", "sheen", "sad", "dad"), 5),
        LearningStage(5, "عالم الغيوم", "سماء المغامرات", "meadow", listOf("tah", "zah", "ain", "ghain"), 7),
        LearningStage(6, "عالم الغابة", "وادي النجوم", "lake", listOf("fa", "qaf", "kaf", "lam"), 9),
        LearningStage(7, "القصر السحري", "قلعة الحروف", "candy", listOf("meem", "noon", "ha", "waw", "ya"), 11),
        LearningStage(8, "تحدي الأشكال", "ساحة الإتقان", "meadow", listOf("ba", "jeem", "seen", "ain"), 14),
        LearningStage(9, "تحدي الحركات", "مختبر الأصوات", "lake", listOf("alif", "dal", "ra", "meem"), 16),
        LearningStage(10, "تتويج البطل", "قمة الكنز الذهبي", "candy", listOf("alif", "ba", "dal", "ya"), 18)
    )

    val badges: List<BadgeInfo> = listOf(
        BadgeInfo("first_star", "النجمة الأولى", "بدأت رحلتك في عالم الحروف!", 1),
        BadgeInfo("meadow_hero", "بطل المزرعة", "جمعت ٦ نجوم ذهبية!", 6),
        BadgeInfo("voice_master", "المستمع الذكي", "جمعت ١٢ نجمة ذهبية!", 12),
        BadgeInfo("tracing_star", "خطّاط النجوم", "جمعت ١٨ نجمة ذهبية!", 18),
        BadgeInfo("champion_28", "بطل الأبجدية", "أكملت مسيرة الـ ٢٨ حرفًا!", 24)
    )
}
