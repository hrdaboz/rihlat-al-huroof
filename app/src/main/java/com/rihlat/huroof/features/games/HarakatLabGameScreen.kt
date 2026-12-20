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

private data class HarakaOption(
    val code: String,
    val labelAr: String,
    val glyph: String,
    val color: Color,
    val bevel: Color
)

/**
 * مختبر الحركات (Short Vowels Lab — فتحة، ضمة، كسرة).
 * Trains Arabic Tashkeel phonetic discrimination using every letter's fatha/damma/kasra forms.
 */
@Composable
fun HarakatLabGameScreen(
    stageLetters: List<ArabicLetter>,
    onBack: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onGentleRetry: () -> Unit,
    onComplete: (letterId: String, starsEarned: Int, mistakesByLetter: Map<String, Int>, successes: Int, attempts: Int) -> Unit
) {
    val lettersPool = remember(stageLetters) {
        val base = stageLetters + CurriculumData.letters.filter { l -> stageLetters.none { it.id == l.id } }.shuffled()
        base.take(4)
    }

    var questionIndex by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val mistakesByLetter = remember { mutableMapOf<String, Int>() }
    var solved by remember { mutableStateOf(false) }
    var wrongCode by remember { mutableStateOf<String?>(null) }

    val letter = lettersPool[questionIndex]
    val options = remember(questionIndex, letter.id) {
        listOf(
            HarakaOption("fatha", "فتحة", letter.fatha, AppColors.OrangeBright, AppColors.OrangePop),
            HarakaOption("damma", "ضمة", letter.damma, AppColors.SkyBright, AppColors.Primary),
            HarakaOption("kasra", "كسرة", letter.kasra, AppColors.MintJoy, AppColors.OnMintSoft)
        )
    }
    val target = remember(questionIndex, letter.id) { options.random() }

    LaunchedEffect(questionIndex) {
        solved = false
        wrongCode = null
        mistakesByLetter.putIfAbsent(letter.id, 0)
        onAutoSpeak("اخْتَرْ حَرْفَ ${letter.nameAr} بِالـ${target.labelAr}: ${target.glyph}")
    }

    LaunchedEffect(solved) {
        if (solved) {
            delay(800L)
            if (questionIndex + 1 >= lettersPool.size) {
                val total = lettersPool.size
                val accuracy = total.toFloat() / (total + mistakes).toFloat()
                val stars = StarsRewardEngine.calculateStarsFromAccuracy(accuracy)
                onComplete(letter.id, stars, mistakesByLetter.toMap(), total, total + mistakes)
            } else {
                questionIndex += 1
            }
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_world_candy) {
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
                    text = "مختبر الحركات • ${questionIndex + 1}/${lettersPool.size}",
                    bgColor = AppColors.PinkJoy,
                    borderColor = Color(0xFF831843),
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "استمع",
                    onClick = { onSpeak("${target.glyph} — ${target.labelAr}") },
                    size = 50.dp
                )
            }

            WoodPanel3D(contentPadding = PaddingValues(20.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArnoobBadge(size = 66.dp)
                    Text(
                        text = "أين حرف ${letter.nameAr} بالـ${target.labelAr}؟",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.OnGoldStar
                    )
                    Text(
                        text = "استمع للصوت ثم اختر الحركة الصحيحة!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.OnSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEach { opt ->
                    val isRight = solved && opt.code == target.code
                    val isWrong = wrongCode == opt.code
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(8.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isWrong) AppColors.ErrorText else opt.bevel)
                            .clickable(enabled = !solved) {
                                if (opt.code == target.code) {
                                    solved = true
                                    wrongCode = null
                                    onStarChime(3)
                                    onSpeak("أَحْسَنْت! ${opt.glyph}")
                                } else {
                                    wrongCode = opt.code
                                    mistakes += 1
                                    mistakesByLetter[letter.id] = (mistakesByLetter[letter.id] ?: 0) + 1
                                    onGentleRetry()
                                    onSpeak("هَذِهِ ${opt.labelAr}، نُرِيدُ ${target.labelAr}!")
                                }
                            }
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (isRight) AppColors.GoldStar else opt.color)
                            .border(3.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                            .padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = opt.glyph,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isRight) AppColors.OnGoldStar else Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = opt.labelAr,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isRight) AppColors.OnGoldStar else Color.White.copy(alpha = 0.95f)
                        )
                    }
                }
            }

            ChunkyButton3D(
                text = "استمع لصوت الحركة",
                onClick = { onSpeak("${target.glyph} — ${letter.nameAr} بالـ${target.labelAr}") },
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
