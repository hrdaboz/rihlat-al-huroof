package com.rihlat.huroof.features.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Pixel-faithful Dots Lab (مختبر النقاط) matching Google Stitch reference `nano_banana_5`!
 * Uses: glowing crystal cave `_7` (already has the glowing pedestal!), banner `3d_37`,
 * purple pill `3d_38`, back `3d_5`, speaker `3d_23`, dashed glowing dot target rings!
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
            1 -> "النقطة السحرية"
            2 -> "نقطتين"
            else -> "٣ نقاط"
        }
        feedbackText = "ضع $dotsWord لصنع حرف ${current.targetNameAr} (${current.targetGlyph})!"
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

    WorldScaffold(bgResId = R.drawable.bg_ref_dots_cave) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: speaker + real banner `3d_37` + back
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_back_blue,
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 52.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_banner_dots_lab),
                    contentDescription = "مختبر النقاط",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(54.dp).weight(1f).padding(horizontal = 6.dp)
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_gold,
                    contentDescription = "استمع",
                    onClick = { onSpeak("حَرْفُ ${current.targetNameAr}") },
                    size = 52.dp
                )
            }

            // Real Purple Instruction Pill (3d_38)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_pill_purple_glow),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = feedbackText,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Giant Golden Arabic Letter floating directly above the crystal cave pedestal!
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DotRingTarget(
                    label = "فوق الحرف",
                    dotsShown = if (placedZone == "above") placedCount else 0,
                    isSolved = solved && current.correctZone == "above",
                    onClick = { handleZoneTap("above") }
                )

                Box(
                    modifier = Modifier
                        .size(185.dp)
                        .clickable { handleZoneTap("inside") },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (solved) current.targetGlyph else current.baseGlyph,
                        fontSize = 138.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (solved) Color(0xFF4ADE80) else AppColors.GoldStar
                    )
                    if (!solved && placedZone == "inside" && placedCount > 0) {
                        GlowingDots(placedCount)
                    }
                }

                DotRingTarget(
                    label = "تحت الحرف",
                    dotsShown = if (placedZone == "below") placedCount else 0,
                    isSolved = solved && current.correctZone == "below",
                    onClick = { handleZoneTap("below") }
                )
            }

            // Bottom purple prompt pill (matching nano_banana_5)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(56.dp)
                    .clickable { onSpeak("اصْنَعْ حَرْفَ ${current.targetNameAr}") },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_pill_purple_glow),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "اضغط على مكان النقطة الصحيح! (${index + 1}/${challenges.size})",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun DotRingTarget(
    label: String,
    dotsShown: Int,
    isSolved: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSolved) Color(0xCC047857) else Color(0x883B0764))
            .border(
                width = 2.5.dp,
                color = if (isSolved) Color.White else AppColors.GoldStar,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (dotsShown > 0) {
            GlowingDots(dotsShown)
            Spacer(Modifier.width(8.dp))
        }
        Text(text = label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}

@Composable
private fun GlowingDots(count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count.coerceAtMost(3)) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(AppColors.GoldStar)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}
