package com.rihlat.huroof.features.games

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.StarsRewardEngine
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

private data class MemoryCard(
    val uid: Int,
    val letterId: String,
    val label: String,
    val isGlyph: Boolean
)

/**
 * ذاكرة الحروف (Memory Match — 6 pairs / 12 cards).
 * Matches each Arabic letter glyph with its example word to strengthen working memory & reading.
 */
@Composable
fun MemoryMatchGameScreen(
    stageLetters: List<ArabicLetter>,
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onComplete: (letterId: String, starsEarned: Int, mistakesByLetter: Map<String, Int>, successes: Int, attempts: Int) -> Unit
) {
    val pairLetters = remember(stageLetters) {
        val base = stageLetters + CurriculumData.letters.filter { l -> stageLetters.none { it.id == l.id } }.shuffled()
        base.take(6)
    }

    val cards = remember(pairLetters) {
        val list = mutableListOf<MemoryCard>()
        var uid = 0
        pairLetters.forEach { letter ->
            list.add(MemoryCard(uid++, letter.id, letter.glyph, isGlyph = true))
            list.add(MemoryCard(uid++, letter.id, letter.exampleWord, isGlyph = false))
        }
        list.shuffled()
    }

    var flippedUids by remember { mutableStateOf<List<Int>>(emptyList()) }
    var matchedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isResolving by remember { mutableStateOf(false) }
    var mistakes by remember { mutableIntStateOf(0) }
    val mistakesByLetter = remember { mutableMapOf<String, Int>() }

    LaunchedEffect(Unit) {
        onAutoSpeak("طَابِقِ الحَرْفَ بِكَلِمَتِهِ فِي لُعْبَةِ الذَّاكِرَة!")
    }

    LaunchedEffect(flippedUids) {
        if (flippedUids.size == 2) {
            isResolving = true
            val first = cards.first { it.uid == flippedUids[0] }
            val second = cards.first { it.uid == flippedUids[1] }
            if (first.letterId == second.letterId) {
                delay(350L)
                matchedIds = matchedIds + first.letterId
                onStarChime((matchedIds.size % 3) + 1)
                val letter = CurriculumData.letterById(first.letterId)
                onSpeak("${letter.nameAr}، ${letter.exampleWord}")
                mistakesByLetter.putIfAbsent(first.letterId, 0)
            } else {
                delay(750L)
                mistakes += 1
                mistakesByLetter[first.letterId] = (mistakesByLetter[first.letterId] ?: 0) + 1
                onGentleRetry()
            }
            flippedUids = emptyList()
            isResolving = false
        }
    }

    LaunchedEffect(matchedIds.size) {
        if (matchedIds.size == pairLetters.size) {
            delay(650L)
            val totalPairs = pairLetters.size
            val accuracy = totalPairs.toFloat() / (totalPairs + mistakes).toFloat()
            val stars = StarsRewardEngine.calculateStarsFromAccuracy(accuracy)
            onComplete(
                pairLetters.first().id,
                stars,
                mistakesByLetter.toMap(),
                totalPairs,
                totalPairs + mistakes
            )
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_world_meadow) {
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
                    text = "ذاكرة الحروف • ${matchedIds.size}/${pairLetters.size}",
                    bgColor = AppColors.MintJoy,
                    borderColor = AppColors.OnMintSoft,
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "استمع للتعليمات",
                    onClick = { onSpeak("طَابِقِ الحَرْفَ بِكَلِمَتِهِ الصَّحِيحَة!") },
                    size = 50.dp
                )
            }

            WoodPanel3D(
                modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                contentPadding = PaddingValues(12.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(cards, key = { it.uid }) { card ->
                        val isMatched = card.letterId in matchedIds
                        val isFaceUp = isMatched || card.uid in flippedUids
                        val scale by animateFloatAsState(
                            targetValue = if (isFaceUp) 1.0f else 0.95f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "mem_${card.uid}"
                        )
                        Box(
                            modifier = Modifier
                                .aspectRatio(0.95f)
                                .scale(scale)
                                .shadow(if (isFaceUp) 6.dp else 3.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    when {
                                        isMatched -> AppColors.OnMintSoft
                                        isFaceUp -> AppColors.GoldDark
                                        else -> AppColors.OnPurpleSoft
                                    }
                                )
                                .clickable(enabled = !isResolving && !isFaceUp && flippedUids.size < 2) {
                                    flippedUids = flippedUids + card.uid
                                    val letter = CurriculumData.letterById(card.letterId)
                                    onSpeak(if (card.isGlyph) letter.nameAr else letter.exampleWord)
                                }
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isMatched -> AppColors.MintSoft
                                        isFaceUp -> AppColors.WoodCream
                                        else -> AppColors.PurplePlay
                                    }
                                )
                                .border(2.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFaceUp) card.label else "؟",
                                fontSize = if (!isFaceUp) 34.sp else if (card.isGlyph) 38.sp else 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                color = when {
                                    isMatched -> AppColors.OnMintSoft
                                    isFaceUp -> AppColors.OnGoldStar
                                    else -> Color.White
                                },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            ChunkyButton3D(
                text = "اقلب بطاقتين متطابقتين!",
                onClick = { onSpeak("اقْلِبْ بِطَاقَتَيْنِ: الحَرْفَ وَكَلِمَتَهُ!") },
                containerColor = AppColors.GoldStar,
                bevelColor = AppColors.GoldDark,
                contentColor = AppColors.OnGoldStar,
                height = 54.dp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}
