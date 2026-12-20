package com.rihlat.huroof.features.victory

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Matches Google Stitch prototype _42 (الفوز بالمرحلة — رحلة الحروف).
 */
@Composable
fun StageVictoryScreen(
    stage: LearningStage,
    outcome: RewardOutcome,
    totalStarsNow: Int,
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

    WorldScaffold(bgResId = R.drawable.bg_meadow_sky) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top 3D Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_back_3d,
                    contentDescription = "العودة للخريطة",
                    onClick = onBackToMap,
                    size = 52.dp
                )
                TitleBanner3D(
                    text = "فوز رائع!",
                    bgColor = AppColors.MintJoy,
                    borderColor = AppColors.OnMintSoft,
                    textColor = Color.White
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_trophy_3d),
                    contentDescription = "كأس الفوز",
                    modifier = Modifier.size(50.dp)
                )
            }

            // Hero Victory Board
            WoodPanel3D(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Animated 3 Golden Stars Arc
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 1..3) {
                            val earned = i <= revealedStars
                            val scale by animateFloatAsState(
                                targetValue = if (earned) 1.0f else 0.72f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "victory_star_$i"
                            )
                            val size = if (i == 2) 64.dp else 48.dp
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (earned) AppColors.GoldStar else AppColors.LockGray.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .size(size)
                                    .scale(scale)
                            )
                        }
                    }

                    ArnoobBadge(size = 86.dp)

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

                    // Unlocked Letter Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stage.letterIds.forEach { id ->
                            val letter = CurriculumData.letterById(id)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.GoldDark)
                                    .padding(bottom = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppColors.GoldStar),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.glyph,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppColors.OnGoldStar
                                )
                            }
                        }
                    }
                }
            }

            // Reward Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RewardSummaryCard(
                    iconRes = R.drawable.ic_stars_cluster_3d,
                    title = if (outcome.starsDelta > 0) "+${outcome.starsDelta} نجوم ذهبية جديدة"
                    else "حافظت على أعلى نتيجة: ${outcome.previousBestStars}/3",
                    subtitle = "رصيدك الآن: $totalStarsNow نجمة",
                    badgeText = "${outcome.starsEarned} / 3",
                    badgeColor = AppColors.MintJoy
                )

                RewardSummaryCard(
                    iconRes = R.drawable.ic_gems_magic_3d,
                    title = if (outcome.gemsAwarded > 0) "+${outcome.gemsAwarded} جواهر سحرية"
                    else "جرّب تحسين نجومك لكسب جواهر!",
                    subtitle = if (outcome.unlockedNextStageNumber != null)
                        "فُتحت المرحلة ${outcome.unlockedNextStageNumber}!"
                    else "تابع التقدم لفتح المزيد من العوالم",
                    badgeText = if (outcome.unlockedNextStageNumber != null) "مفتوحة" else "رائع",
                    badgeColor = AppColors.PurplePlay
                )
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_retry_3d,
                    contentDescription = "أعد لعب المرحلة",
                    onClick = onReplay,
                    size = 62.dp
                )
                ChunkyButton3D(
                    text = if (stage.number < 10) "المرحلة التالية" else "العودة للخريطة",
                    onClick = onNextStage,
                    containerColor = AppColors.MintJoy,
                    bevelColor = AppColors.OnMintSoft,
                    contentColor = Color.White,
                    height = 60.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RewardSummaryCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color
) {
    WoodPanel3D(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.width(12.dp))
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
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(badgeColor)
                    .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
