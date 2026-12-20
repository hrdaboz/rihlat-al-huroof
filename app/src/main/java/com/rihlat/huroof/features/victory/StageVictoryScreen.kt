package com.rihlat.huroof.features.victory

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.LearningStage
import com.rihlat.huroof.core.model.RewardOutcome
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import com.rihlat.huroof.core.ui.components.mascotDrawableFor
import kotlinx.coroutines.delay

/**
 * Victory celebration screen built 100% from the user's real Google Stitch 3D assets!
 */
@Composable
fun StageVictoryScreen(
    stage: LearningStage,
    outcome: RewardOutcome,
    totalStarsNow: Int,
    mascotId: String = "arnoob",
    onReplay: () -> Unit,
    onNextStage: () -> Unit,
    onBackToMap: () -> Unit,
    onStarPopSound: (Int) -> Unit
) {
    var revealedStars by remember { mutableIntStateOf(0) }

    LaunchedEffect(outcome) {
        for (i in 1..outcome.starsEarned) {
            delay(260L)
            revealedStars = i
            onStarPopSound(i)
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_settings_meadow) {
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
                    drawableRes = R.drawable.ui_btn_back_blue,
                    contentDescription = "العودة للخريطة",
                    onClick = onBackToMap,
                    size = 54.dp
                )
                TitleBanner3D(
                    text = "فوز رائع!",
                    bgColor = AppColors.MintJoy,
                    textColor = Color.White
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_trophy_gold),
                    contentDescription = "كأس الفوز",
                    modifier = Modifier.size(56.dp)
                )
            }

            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 3 Real 3D Golden Star Medallions (3d_171!)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..3) {
                            val earned = i <= revealedStars
                            val scale by animateFloatAsState(
                                targetValue = if (earned) 1f else 0.72f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "vstar_$i"
                            )
                            Image(
                                painter = painterResource(id = R.drawable.ui_medal_star),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(if (i == 2) 68.dp else 52.dp)
                                    .scale(scale)
                                    .alpha(if (earned) 1f else 0.28f)
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = mascotDrawableFor(mascotId)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(110.dp)
                    )

                    Text(
                        text = if (outcome.starsEarned == 3) "أحسنت يا بطل!" else "محاولة رائعة!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = AppColors.OnGoldStar
                    )
                    Text(
                        text = "أكملت المرحلة ${stage.number}: ${stage.titleAr}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stage.letterIds.forEach { id ->
                            val letter = CurriculumData.letterById(id)
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ui_tile_gold),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = letter.glyph,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppColors.OnGoldStar
                                )
                            }
                        }
                    }
                }
            }

            // Reward Cards using real 3D star/diamond medallions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                VictoryRewardRow(
                    iconRes = R.drawable.ui_medal_star,
                    title = if (outcome.starsDelta > 0) "+${outcome.starsDelta} نجوم ذهبية جديدة"
                    else "حافظت على أعلى نتيجة: ${outcome.previousBestStars}/3",
                    subtitle = "رصيدك الآن: $totalStarsNow نجمة",
                    badgeText = "${outcome.starsEarned} / 3",
                    badgeDrawable = R.drawable.ui_pill_green
                )
                VictoryRewardRow(
                    iconRes = R.drawable.ui_medal_diamond,
                    title = if (outcome.gemsAwarded > 0) "+${outcome.gemsAwarded} جواهر سحرية"
                    else "حسّن نجومك لكسب جواهر إضافية!",
                    subtitle = if (outcome.unlockedNextStageNumber != null)
                        "فُتحت المرحلة ${outcome.unlockedNextStageNumber}!"
                    else "تابع التقدم لفتح العوالم الجديدة",
                    badgeText = if (outcome.unlockedNextStageNumber != null) "مفتوحة" else "رائع",
                    badgeDrawable = R.drawable.ui_pill_purple_glow
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_retry_blue,
                    contentDescription = "إعادة اللعب",
                    onClick = onReplay,
                    size = 62.dp
                )
                StitchPillButton(
                    text = if (stage.number < 10) "المرحلة التالية" else "العودة للخريطة",
                    bgDrawable = R.drawable.ui_pill_green_play,
                    onClick = onNextStage,
                    textColor = Color.White,
                    height = 64.dp,
                    fontSize = 19.sp,
                    startTextPadding = 40.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VictoryRewardRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeDrawable: Int
) {
    WoodPanel3D(
        useWideWood = true,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(46.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = AppColors.OnGoldStar
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.OnSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier.size(width = 76.dp, height = 34.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = badgeDrawable),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
