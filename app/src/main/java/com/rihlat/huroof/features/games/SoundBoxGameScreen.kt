package com.rihlat.huroof.features.games

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Pixel-faithful Magic Sound Box game (الصندوق السحري) matching Google Stitch `nano_banana_14` & `_38`!
 * Uses: clean meadow `_10`, banner `3d_148`, magic chest `3d_133`, `3d_134` (اضغط للاستماع),
 * close green `3d_123`, speaker red `3d_124`, and real 3D square letter tiles (`3d_138/139/140`).
 */
@Composable
fun SoundBoxGameScreen(
    stageLetters: List<ArabicLetter>,
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onComplete: (letterId: String, starsEarned: Int, mistakesByLetter: Map<String, Int>, successes: Int, attempts: Int) -> Unit
) {
    val totalRounds = 4
    var roundIdx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val mistakesByLetter = remember { mutableMapOf<String, Int>() }
    var solved by remember { mutableStateOf(false) }
    var wrongId by remember { mutableStateOf<String?>(null) }

    val target = remember(roundIdx, stageLetters) {
        val pool = if (stageLetters.isNotEmpty()) stageLetters else CurriculumData.letters
        pool[roundIdx % pool.size]
    }
    val options = remember(roundIdx, target.id) {
        val distractors = CompanionCatalog.distractorsFor(target.id, count = 3)
        (distractors + target).shuffled()
    }

    val tileResList = listOf(
        R.drawable.ui_tile_mint,
        R.drawable.ui_tile_gold,
        R.drawable.ui_tile_coral,
        R.drawable.ui_tile_mint
    )

    val wobbleAnim = rememberInfiniteTransition(label = "chest_wobble")
    val wobble by wobbleAnim.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "chest_deg"
    )

    LaunchedEffect(roundIdx) {
        solved = false
        wrongId = null
        mistakesByLetter.putIfAbsent(target.id, 0)
        onAutoSpeak("افْتَحِ الصُّنْدُوقَ السِّحْرِيَّ وَاخْتَرْ حَرْفَ ${target.nameAr}!")
    }

    LaunchedEffect(solved) {
        if (solved) {
            delay(750L)
            if (roundIdx + 1 >= totalRounds) {
                val acc = totalRounds.toFloat() / (totalRounds + mistakes).toFloat()
                val stars = StarsRewardEngine.calculateStarsFromAccuracy(acc)
                onComplete(target.id, stars, mistakesByLetter.toMap(), totalRounds, totalRounds + mistakes)
            } else {
                roundIdx += 1
            }
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_fence_meadow) {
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
                    drawableRes = R.drawable.ui_btn_close_green,
                    contentDescription = "إغلاق",
                    onClick = onBack,
                    size = 52.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_banner_magic_box),
                    contentDescription = "الصندوق السحري",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(50.dp).weight(1f).padding(horizontal = 6.dp)
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_red,
                    contentDescription = "استمع",
                    onClick = { onSpeak(target.vocalizedSpeech) },
                    size = 52.dp
                )
            }

            // Wooden plank prompt
            Box(
                modifier = Modifier.fillMaxWidth().height(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_plank_header),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "افتح الصندوق السحري واختر الحرف! (${roundIdx + 1}/$totalRounds)",
                    color = AppColors.OnGoldStar,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }

            // Glowing Open Treasure Chest (3d_133) + Tap to Listen Button (3d_134)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.ui_chest_magic_open),
                    contentDescription = "الصندوق السحري",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(185.dp)
                        .rotate(if (solved) 0f else wobble)
                        .clickable {
                            onStarChime(1)
                            onSpeak("${target.nameAr}، ${target.exampleWord}")
                        }
                )
                Spacer(Modifier.height(4.dp))
                Image(
                    painter = painterResource(id = R.drawable.ui_btn_tap_listen),
                    contentDescription = "اضغط للاستماع",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 190.dp, height = 46.dp)
                        .clickable { onSpeak(target.vocalizedSpeech) }
                )
            }

            // 2x2 Real 3D Square Letter Tiles (3d_138 / 3d_139 / 3d_140)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.chunked(2).forEachIndexed { rIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        pair.forEachIndexed { cIdx, letter ->
                            val idx = rIdx * 2 + cIdx
                            val isRight = solved && letter.id == target.id
                            val isWrong = wrongId == letter.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.08f)
                                    .scale(if (isRight) 1.08f else 1f)
                                    .alpha(if (isWrong) 0.55f else 1f)
                                    .clickable(enabled = !solved) {
                                        if (letter.id == target.id) {
                                            solved = true
                                            wrongId = null
                                            onStarChime(3)
                                            onSpeak("رَائِع! حَرْفُ ${letter.nameAr}")
                                        } else {
                                            wrongId = letter.id
                                            mistakes += 1
                                            mistakesByLetter[target.id] = (mistakesByLetter[target.id] ?: 0) + 1
                                            onGentleRetry()
                                            onSpeak("جَرِّبْ مَرَّةً أُخْرَى! نُرِيدُ ${target.nameAr}")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (isRight) R.drawable.ui_tile_gold else tileResList[idx]
                                    ),
                                    contentDescription = letter.nameAr,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = letter.glyph,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (idx == 2 && !isRight) Color.White else AppColors.OnGoldStar
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
