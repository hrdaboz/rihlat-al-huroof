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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import com.rihlat.huroof.core.ui.components.mascotDrawableFor
import kotlinx.coroutines.delay

/**
 * Pixel-faithful Hot-Air Balloons Listen & Choose game matching Google Stitch `nano_banana_3`!
 * Uses: dreamy clouds sky `_5` + real 3D balloons (`3d_28`, `3d_29`, `3d_30`, `3d_31`)
 * + close `3d_13` + speaker `3d_23` + peeking mascot + real green pill prompt!
 */
@Composable
fun ListenChooseGameScreen(
    mascotId: String = "noqta",
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onRoundComplete: (target: ArabicLetter, starsEarned: Int, mistakesByLetter: Map<String, Int>) -> Unit
) {
    val totalQuestions = 4
    var questionIndex by remember { mutableIntStateOf(0) }
    var totalMistakes by remember { mutableIntStateOf(0) }
    val mistakesByLetter = remember { mutableMapOf<String, Int>() }
    var wrongSelectedId by remember { mutableStateOf<String?>(null) }
    var correctSelectedId by remember { mutableStateOf<String?>(null) }

    val roundData = remember(questionIndex) {
        val shuffled = CurriculumData.letters.shuffled()
        val options = shuffled.take(4)
        val target = options.random()
        options to target
    }
    val options = roundData.first
    val target = roundData.second

    val balloonDrawables = listOf(
        R.drawable.ui_balloon_purple,
        R.drawable.ui_balloon_orange,
        R.drawable.ui_balloon_pink,
        R.drawable.ui_balloon_green
    )

    val floatAnim = rememberInfiniteTransition(label = "balloon_drift")
    val drift by floatAnim.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2100), RepeatMode.Reverse),
        label = "drift_y"
    )

    LaunchedEffect(questionIndex) {
        wrongSelectedId = null
        correctSelectedId = null
        mistakesByLetter.putIfAbsent(target.id, 0)
        onAutoSpeak("أَيْنَ مِنْطَادُ حَرْفِ ${target.nameAr}؟")
    }

    LaunchedEffect(correctSelectedId) {
        if (correctSelectedId != null) {
            delay(750L)
            if (questionIndex + 1 >= totalQuestions) {
                val accuracy = (totalQuestions.toFloat() / (totalQuestions + totalMistakes).toFloat())
                val stars = StarsRewardEngine.calculateStarsFromAccuracy(accuracy)
                onRoundComplete(target, stars, mistakesByLetter.toMap())
            } else {
                questionIndex += 1
            }
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_clouds_sky) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: close + counter + speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_close_blue,
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 52.dp
                )
                Box(
                    modifier = Modifier.size(width = 120.dp, height = 42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_pill_stars),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${questionIndex + 1} / $totalQuestions",
                        color = AppColors.OnGoldStar,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(end = 22.dp)
                    )
                }
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_gold,
                    contentDescription = "أعد النطق",
                    onClick = { onSpeak("أَيْنَ مِنْطَادُ حَرْفِ ${target.nameAr}؟ ${target.exampleWord}") },
                    size = 52.dp
                )
            }

            // 4 Real Floating 3D Hot-Air Balloons (2x2 staggered sky!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                options.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        pair.forEachIndexed { colIdx, letter ->
                            val bIdx = rowIdx * 2 + colIdx
                            val isCorrect = correctSelectedId == letter.id
                            val isWrong = wrongSelectedId == letter.id
                            val sign = if ((rowIdx + colIdx) % 2 == 0) 1f else -1f
                            Box(
                                modifier = Modifier
                                    .size(width = 152.dp, height = 198.dp)
                                    .offset(y = (drift * sign).dp)
                                    .scale(if (isCorrect) 1.12f else 1f)
                                    .alpha(if (isWrong) 0.52f else 1f)
                                    .clickable(enabled = correctSelectedId == null) {
                                        if (letter.id == target.id) {
                                            correctSelectedId = letter.id
                                            wrongSelectedId = null
                                            onStarChime(3)
                                            onSpeak("أَحْسَنْت! حَرْفُ ${letter.nameAr}")
                                        } else {
                                            wrongSelectedId = letter.id
                                            totalMistakes += 1
                                            mistakesByLetter[target.id] = (mistakesByLetter[target.id] ?: 0) + 1
                                            onGentleRetry()
                                            onSpeak("جَرِّبْ مَرَّةً أُخْرَى! أَيْنَ حَرْفُ ${target.nameAr}؟")
                                        }
                                    },
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Image(
                                    painter = painterResource(id = balloonDrawables[bIdx % balloonDrawables.size]),
                                    contentDescription = letter.nameAr,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = letter.glyph,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCorrect) AppColors.GoldStar else Color.White,
                                    modifier = Modifier.padding(top = 42.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom: Peeking mascot + green prompt pill matching nano_banana_3!
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .clickable { onSpeak("أَيْنَ مِنْطَادُ حَرْفِ ${target.nameAr}؟") },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_pill_green),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "أين منطاد حرف ${target.nameAr}؟",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
                Image(
                    painter = painterResource(id = mascotDrawableFor(mascotId)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
