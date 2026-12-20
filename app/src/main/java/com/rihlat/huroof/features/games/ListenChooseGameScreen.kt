package com.rihlat.huroof.features.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Companion mini-game: استمع واختر (Listen & Choose).
 * Tracks mistakes per letter so the Parent Dashboard heatmap & spaced repetition stay accurate.
 */
@Composable
fun ListenChooseGameScreen(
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

    LaunchedEffect(questionIndex) {
        wrongSelectedId = null
        correctSelectedId = null
        mistakesByLetter.putIfAbsent(target.id, 0)
        onAutoSpeak("أَيْنَ حَرْفُ ${target.nameAr}؟")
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

    WorldScaffold(bgResId = R.drawable.bg_world_lake) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_back_3d,
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 52.dp
                )
                TitleBanner3D(
                    text = "استمع واختر • ${questionIndex + 1}/$totalQuestions",
                    bgColor = AppColors.PurplePlay,
                    borderColor = AppColors.OnPurpleSoft,
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "أعد النطق",
                    onClick = { onSpeak("أَيْنَ حَرْفُ ${target.nameAr}؟ ${target.exampleWord}") },
                    size = 52.dp
                )
            }

            // Prompt Card
            WoodPanel3D(contentPadding = PaddingValues(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArnoobBadge(size = 64.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "استمع إلى أرنوب:",
                            style = MaterialTheme.typography.labelLarge,
                            color = AppColors.OnSurfaceVariant
                        )
                        Text(
                            text = "أين حرف ${target.nameAr}؟",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppColors.OnGoldStar
                        )
                        Text(
                            text = "مثال: ${target.exampleWord}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.Primary
                        )
                    }
                }
            }

            // 2x2 Chunky Letter Choices
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                options.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowItems.forEach { letter ->
                            val isCorrect = correctSelectedId == letter.id
                            val isWrong = wrongSelectedId == letter.id
                            val bg = when {
                                isCorrect -> AppColors.MintJoy
                                isWrong -> AppColors.OrangeBright
                                else -> AppColors.WoodCream
                            }
                            val bevel = when {
                                isCorrect -> AppColors.OnMintSoft
                                isWrong -> AppColors.OrangePop
                                else -> AppColors.WoodBorder
                            }
                            val fg = if (isCorrect) Color.White else AppColors.OnGoldStar

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.1f)
                                    .shadow(8.dp, RoundedCornerShape(26.dp))
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(bevel)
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
                                    }
                                    .padding(bottom = 6.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(bg)
                                    .border(3.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = letter.glyph,
                                        fontSize = 58.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = fg
                                    )
                                    if (isCorrect) {
                                        Spacer(Modifier.height(2.dp))
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_star_gold_3d),
                                            contentDescription = "صحيح",
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Replay Audio Button
            ChunkyButton3D(
                text = "استمع مرة أخرى",
                onClick = { onSpeak("حَرْفُ ${target.nameAr}، ${target.exampleWord}") },
                containerColor = AppColors.SkyBright,
                bevelColor = AppColors.Primary,
                contentColor = AppColors.OnSkyBright,
                height = 58.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
