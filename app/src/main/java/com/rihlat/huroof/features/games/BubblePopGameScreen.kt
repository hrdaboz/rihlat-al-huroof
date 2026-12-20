package com.rihlat.huroof.features.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

private data class BubbleItem(
    val uid: Int,
    val letter: ArabicLetter,
    val color: Color
)

/**
 * فرقعة الفقاعات (Bubble Pop Visual Discrimination — البصر).
 * Shows the target letter mixed with look-alike Arabic letters inside colorful 3D bubbles.
 */
@Composable
fun BubblePopGameScreen(
    stageLetters: List<ArabicLetter>,
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onComplete: (letterId: String, starsEarned: Int, mistakes: Int, successes: Int, attempts: Int) -> Unit
) {
    val target = remember(stageLetters) { stageLetters.firstOrNull() ?: CurriculumData.letters.first() }
    val targetCount = 4

    val bubbles = remember(target.id) {
        val distractors = CompanionCatalog.distractorsFor(target.id, count = 4)
        val palette = listOf(
            AppColors.SkyBright,
            AppColors.PurplePlay,
            AppColors.OrangeBright,
            AppColors.PinkJoy,
            AppColors.MintJoy
        )
        val items = mutableListOf<ArabicLetter>()
        repeat(targetCount) { items.add(target) }
        repeat(5) { items.add(distractors[it % distractors.size]) }
        items.shuffled().mapIndexed { idx, letter ->
            BubbleItem(uid = idx, letter = letter, color = palette[idx % palette.size])
        }
    }

    var poppedIds by remember(target.id) { mutableStateOf(emptySet<Int>()) }
    var mistakes by remember(target.id) { mutableIntStateOf(0) }
    var poppedTargets by remember(target.id) { mutableIntStateOf(0) }

    LaunchedEffect(target.id) {
        onAutoSpeak("فَرْقِعْ كُلَّ فُقَّاعَاتِ حَرْفِ ${target.nameAr}")
    }

    LaunchedEffect(poppedTargets) {
        if (poppedTargets >= targetCount) {
            delay(700L)
            val accuracy = targetCount.toFloat() / (targetCount + mistakes).toFloat()
            val stars = StarsRewardEngine.calculateStarsFromAccuracy(accuracy)
            onComplete(target.id, stars, mistakes, targetCount, targetCount + mistakes)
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
                    text = "فرقعة الفقاعات • $poppedTargets/$targetCount",
                    bgColor = AppColors.OrangePop,
                    borderColor = AppColors.OnOrangeBright,
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "استمع",
                    onClick = { onSpeak("حَرْفُ ${target.nameAr}") },
                    size = 50.dp
                )
            }

            WoodPanel3D(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ArnoobBadge(size = 54.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ابحث عن حرف ${target.nameAr}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = AppColors.OnGoldStar
                        )
                        Text(
                            text = "اضغط على كل فقاعات الحرف المتشابه!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppColors.OnSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(AppColors.GoldStar)
                            .border(2.5.dp, AppColors.GoldDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = target.glyph,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AppColors.OnGoldStar
                        )
                    }
                }
            }

            // 3x3 Bubbles Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                itemsIndexed(bubbles, key = { _, item -> item.uid }) { _, bubble ->
                    val isPopped = bubble.uid in poppedIds
                    val scale by animateFloatAsState(
                        targetValue = if (isPopped) 0.0f else 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "bubble_pop_${bubble.uid}"
                    )
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .scale(scale),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedVisibility(visible = !isPopped) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .shadow(8.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.85f),
                                                bubble.color.copy(alpha = 0.88f),
                                                bubble.color
                                            )
                                        )
                                    )
                                    .border(3.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                    .clickable(enabled = poppedTargets < targetCount) {
                                        if (bubble.letter.id == target.id) {
                                            poppedIds = poppedIds + bubble.uid
                                            poppedTargets += 1
                                            onStarChime((poppedTargets % 3) + 1)
                                        } else {
                                            mistakes += 1
                                            onGentleRetry()
                                            onSpeak("هذا حرف ${bubble.letter.nameAr}، نريد ${target.nameAr}")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = bubble.letter.glyph,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            ChunkyButton3D(
                text = "أعد نطق الحرف المطلوب",
                onClick = { onSpeak("فَرْقِعْ فُقَّاعَةَ حَرْفِ ${target.nameAr}") },
                containerColor = AppColors.SkyBright,
                bevelColor = AppColors.Primary,
                contentColor = AppColors.OnSkyBright,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}
