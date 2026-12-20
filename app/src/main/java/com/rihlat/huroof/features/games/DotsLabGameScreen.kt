package com.rihlat.huroof.features.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * مختبر النقاط (Dot Placement Lab — directly inspired by Google Stitch nano_banana_5!).
 * Trains Arabic look-alike letter discrimination (ب/ت/ث، ج/ح/خ، د/ذ، ر/ز، س/ش، ص/ض، ط/ظ، ع/غ، ف/ق).
 */
@Composable
fun DotsLabGameScreen(
    preferredLetterIds: List<String>,
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onComplete: (letterId: String, starsEarned: Int, mistakes: Int, successes: Int, attempts: Int) -> Unit
) {
    val challenges = remember(preferredLetterIds) {
        val matching = CompanionCatalog.dotsChallenges.filter { it.letterId in preferredLetterIds }
        val pool = if (matching.size >= 3) matching else matching + CompanionCatalog.dotsChallenges.shuffled()
        pool.distinctBy { it.letterId }.take(4)
    }

    var index by remember { mutableIntStateOf(0) }
    var placedZone by remember { mutableStateOf<String?>(null) }
    var placedCount by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var feedbackText by remember { mutableStateOf("اضغط على مكان النقطة الصحيح!") }
    var solved by remember { mutableStateOf(false) }

    val current = challenges[index]

    LaunchedEffect(index) {
        placedZone = null
        placedCount = 0
        solved = false
        val dotsWord = when (current.requiredDots) {
            1 -> "نقطة واحدة"
            2 -> "نقطتين"
            else -> "٣ نقاط"
        }
        feedbackText = "ضع $dotsWord لصنع حرف ${current.targetNameAr}!"
        onAutoSpeak("ضَعِ النُّقْطَةَ السِّحْرِيَّةَ لِصُنْعِ حَرْفِ ${current.targetNameAr}")
    }

    LaunchedEffect(solved) {
        if (solved) {
            delay(900L)
            if (index + 1 >= challenges.size) {
                val total = challenges.size
                val accuracy = total.toFloat() / (total + mistakes).toFloat()
                val stars = StarsRewardEngine.calculateStarsFromAccuracy(accuracy)
                onComplete(current.letterId, stars, mistakes, total, total + mistakes)
            } else {
                index += 1
            }
        }
    }

    fun handleZoneTap(zone: String) {
        if (solved) return
        if (zone == current.correctZone) {
            placedZone = zone
            placedCount += 1
            onStarChime(placedCount.coerceAtMost(3))
            if (placedCount >= current.requiredDots) {
                solved = true
                feedbackText = "أحسنت! صنعت حرف ${current.targetNameAr} (${current.targetGlyph})!"
                onSpeak("مُمْتَاز! حَرْفُ ${current.targetNameAr}")
            } else {
                feedbackText = "رائع! أضف النقطة التالية (${placedCount}/${current.requiredDots})"
            }
        } else {
            mistakes += 1
            onGentleRetry()
            feedbackText = "ليست هنا يا بطل! جرّب مكانًا آخر."
            onSpeak("جَرِّبْ مَكَانًا آخَر لِحَرْفِ ${current.targetNameAr}")
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_tracing_night) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_back_3d,
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 50.dp
                )
                TitleBanner3D(
                    text = "مختبر النقاط • ${index + 1}/${challenges.size}",
                    bgColor = AppColors.PurplePlay,
                    borderColor = AppColors.OnPurpleSoft,
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "أعد السؤال",
                    onClick = { onSpeak("حَرْفُ ${current.targetNameAr}") },
                    size = 50.dp
                )
            }

            // Instruction Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.PurplePlay.copy(alpha = 0.92f))
                    .border(2.dp, AppColors.GoldStar, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = feedbackText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            // Magic Pedestal Stage with 3 Interactive Dot Zones
            WoodPanel3D(
                backgroundColor = Color(0xFF1E1B4B).copy(alpha = 0.92f),
                borderColor = AppColors.GoldStar,
                bevelColor = AppColors.PurplePlay,
                contentPadding = PaddingValues(vertical = 24.dp, horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DotTargetZone(
                        label = "فوق الحرف",
                        dotsShown = if (placedZone == "above") placedCount else 0,
                        isSolvedTarget = solved && current.correctZone == "above",
                        onClick = { handleZoneTap("above") }
                    )

                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(2.dp, AppColors.GoldStar.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                            .clickable { handleZoneTap("inside") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (solved) current.targetGlyph else current.baseGlyph,
                            fontSize = 112.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (solved) AppColors.MintJoy else AppColors.GoldStar
                        )
                        if (!solved && placedZone == "inside" && placedCount > 0) {
                            DotDotsRow(placedCount)
                        }
                    }

                    DotTargetZone(
                        label = "تحت الحرف",
                        dotsShown = if (placedZone == "below") placedCount else 0,
                        isSolvedTarget = solved && current.correctZone == "below",
                        onClick = { handleZoneTap("below") }
                    )

                    if (current.correctZone == "inside") {
                        Text(
                            text = "تلميح: يمكنك أيضًا الضغط داخل بطن الحرف!",
                            color = AppColors.SkyBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            ChunkyButton3D(
                text = "استمع لاسم الحرف",
                onClick = { onSpeak("اصْنَعْ حَرْفَ ${current.targetNameAr}") },
                containerColor = AppColors.GoldStar,
                bevelColor = AppColors.GoldDark,
                contentColor = AppColors.OnGoldStar,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DotTargetZone(
    label: String,
    dotsShown: Int,
    isSolvedTarget: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.75f)
            .height(60.dp)
            .shadow(4.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(
                when {
                    isSolvedTarget -> AppColors.MintJoy.copy(alpha = 0.85f)
                    dotsShown > 0 -> AppColors.PurplePlay
                    else -> Color.White.copy(alpha = 0.14f)
                }
            )
            .border(
                width = 2.5.dp,
                color = if (isSolvedTarget) Color.White else AppColors.GoldStar.copy(alpha = 0.8f),
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (dotsShown > 0) {
            DotDotsRow(dotsShown)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun DotDotsRow(count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count.coerceAtMost(3)) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AppColors.GoldStar)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}
