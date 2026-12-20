package com.rihlat.huroof.features.journey

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.data.local.LetterMasteryEntity
import com.rihlat.huroof.core.data.local.StageProgressEntity
import com.rihlat.huroof.core.engines.ScreenTimeStatus
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.LearningStage
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StarPillHud
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Journey Map screen built 100% from the user's real Google Stitch 3D assets
 * (clean winding map backgrounds + real 3D nodes + real banner, chest card, pills, gear!).
 */
@Composable
fun JourneyMapScreen(
    profile: ChildProfileEntity,
    stageProgress: Map<Int, StageProgressEntity>,
    masteryMap: Map<String, LetterMasteryEntity>,
    screenTime: ScreenTimeStatus,
    onStageSelected: (LearningStage) -> Unit,
    onOpenLetterPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenRewards: () -> Unit,
    onStartReview: (String) -> Unit
) {
    val reviewLetter = masteryMap.values.firstOrNull { it.needsReview }
    val completedStages = stageProgress.values.count { it.bestStars > 0 }

    WorldScaffold(bgResId = R.drawable.bg_map_meadow) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top HUD: avatar + real star/gem pills + real 3D settings gear
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.clickable(onClick = onOpenProfiles)) {
                    ArnoobBadge(
                        size = 48.dp,
                        ringColor = Color(profile.mascotColorHex),
                        mascotId = profile.mascotId
                    )
                }

                StarPillHud(stars = profile.starsTotal, gems = profile.gemsTotal)

                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_settings_blue,
                    contentDescription = "الإعدادات والصوت",
                    onClick = onOpenSettings,
                    size = 48.dp
                )
            }

            Spacer(Modifier.height(6.dp))

            // Real Google Stitch Journey Map Banner (3d_150)
            Image(
                painter = painterResource(id = R.drawable.ui_banner_journey_map),
                contentDescription = "خريطة الرحلة",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            )

            // Gentle 3-minute wind-down warning chip
            if (screenTime.isWarningPhase) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_pill_orange),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize()
                    )
                    Text(
                        text = "تبقّى ${TimerSafeguardEngine.formatMinutesSeconds(screenTime.remainingSeconds)} من المغامرة!",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Gentle Review Pill (when any letter needs review)
            if (reviewLetter != null) {
                val letterObj = CurriculumData.letterById(reviewLetter.letterId)
                Spacer(Modifier.height(4.dp))
                StitchPillButton(
                    text = "مراجعة لطيفة لحرف «${letterObj.glyph}»",
                    bgDrawable = R.drawable.ui_pill_purple_glow,
                    onClick = { onStartReview(letterObj.id) },
                    textColor = Color.White,
                    height = 40.dp,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Real Treasure Chest Progress Card (3d_146)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clickable(onClick = onOpenRewards),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_card_chest_prog),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 78.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تقدّم ${profile.name}",
                        color = AppColors.OnGoldStar,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "$completedStages / 10 مراحل",
                        color = AppColors.Primary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            // Winding 10-Stage Map with REAL 3D Google Stitch Nodes (3d_89..3d_110)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(CurriculumData.stages) { index, stage ->
                    val unlocked = profile.unlockAllStages || profile.starsTotal >= stage.starsRequiredToUnlock
                    val bestStars = stageProgress[stage.number]?.bestStars ?: 0
                    val alignEnd = index % 2 == 1

                    RealStageNodeRow(
                        stage = stage,
                        unlocked = unlocked,
                        bestStars = bestStars,
                        alignEnd = alignEnd,
                        onClick = { if (unlocked) onStageSelected(stage) }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Bottom Dock: Real 3D Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StitchPillButton(
                    text = "الحروف ٢٨",
                    bgDrawable = R.drawable.ui_pill_blue,
                    onClick = onOpenLetterPicker,
                    textColor = Color.White,
                    height = 56.dp,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                StitchPillButton(
                    text = "غرفة الكنوز",
                    bgDrawable = R.drawable.ui_pill_purple_glow,
                    onClick = onOpenRewards,
                    textColor = Color.White,
                    height = 56.dp,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RealStageNodeRow(
    stage: LearningStage,
    unlocked: Boolean,
    bestStars: Int,
    alignEnd: Boolean,
    onClick: () -> Unit
) {
    val nodeRes = when {
        !unlocked -> R.drawable.ui_node_locked
        stage.number == 10 -> R.drawable.ui_node_crown_orange
        bestStars >= 3 && stage.number % 3 == 0 -> R.drawable.ui_node_shield_3s
        bestStars >= 3 && stage.number % 2 == 0 -> R.drawable.ui_node_cyan_3s
        bestStars >= 3 -> R.drawable.ui_node_mint_3s
        bestStars == 2 -> R.drawable.ui_node_gray_2s
        bestStars == 1 -> R.drawable.ui_node_gray_1s
        stage.number % 3 == 0 -> R.drawable.ui_node_purple_3s
        else -> R.drawable.ui_node_gold_3s
    }
    val glyphs = stage.letterIds.joinToString(" ") { CurriculumData.letterById(it).glyph }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clickable(enabled = unlocked, onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = nodeRes),
                    contentDescription = "المرحلة ${stage.number}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                if (unlocked && stage.number < 10) {
                    Text(
                        text = stage.number.toString(),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }
            }

            Spacer(Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(62.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Image(
                    painter = painterResource(
                        id = if (unlocked) R.drawable.ui_pill_cream else R.drawable.ui_pill_gray
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Text(
                        text = "المرحلة ${stage.number}: ${stage.titleAr}",
                        color = if (unlocked) AppColors.OnGoldStar else Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                    Text(
                        text = if (unlocked) glyphs else "تفتح عند ${stage.starsRequiredToUnlock} نجوم",
                        color = if (unlocked) AppColors.Primary else Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
