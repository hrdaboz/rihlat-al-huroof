package com.rihlat.huroof.features.journey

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.data.local.LetterMasteryEntity
import com.rihlat.huroof.core.data.local.StageProgressEntity
import com.rihlat.huroof.core.engines.ScreenTimeStatus
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.LearningStage
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.StarPillHud
import com.rihlat.huroof.core.ui.components.StarRow
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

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
    val activeMascot = CompanionCatalog.byId(profile.mascotId)
    val reviewLetter = masteryMap.values.firstOrNull { it.needsReview }
    WorldScaffold(bgResId = R.drawable.bg_world_meadow) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Floating Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.88f))
                        .border(2.dp, Color(profile.mascotColorHex), RoundedCornerShape(50))
                        .clickable(onClick = onOpenProfiles)
                        .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    ArnoobBadge(size = 38.dp, ringColor = Color(profile.mascotColorHex))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${activeMascot.emoji} ${profile.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AppColors.OnSurface,
                        maxLines = 1
                    )
                }

                StarPillHud(stars = profile.starsTotal, gems = profile.gemsTotal)

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(AppColors.PurplePlay)
                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "الإعدادات والصوت",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Gentle 3-minute wind-down warning chip
            if (screenTime.isWarningPhase) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.OrangeBright)
                        .border(2.dp, Color.White, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "تبقّى ${TimerSafeguardEngine.formatMinutesSeconds(screenTime.remainingSeconds)} من وقت المغامرة!",
                        color = AppColors.OnOrangeBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TitleBanner3D(
                    text = "رحلة الحروف • ١٠ مراحل",
                    bgColor = AppColors.GoldStar,
                    borderColor = AppColors.GoldDark,
                    textColor = AppColors.OnGoldStar
                )
            }

            // Spaced-Repetition Gentle Daily Review Pill
            if (reviewLetter != null) {
                val letterObj = CurriculumData.letterById(reviewLetter.letterId)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.PinkJoy)
                        .border(2.dp, Color.White, RoundedCornerShape(50))
                        .clickable { onStartReview(letterObj.id) }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "مراجعة لطيفة: هيا نتدرّب على حرف «${letterObj.glyph}» ✨",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Winding 10-Stage Journey Path
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(CurriculumData.stages) { index, stage ->
                    val unlocked = profile.unlockAllStages || profile.starsTotal >= stage.starsRequiredToUnlock
                    val bestStars = stageProgress[stage.number]?.bestStars ?: 0
                    val alignEnd = index % 2 == 1

                    StagePathNode(
                        stage = stage,
                        unlocked = unlocked,
                        bestStars = bestStars,
                        isFinale = stage.number == 10,
                        alignEnd = alignEnd,
                        onClick = { if (unlocked) onStageSelected(stage) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom Quick Game Action Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChunkyButton3D(
                    text = "الحروف ٢٨",
                    onClick = onOpenLetterPicker,
                    containerColor = AppColors.SkyBright,
                    bevelColor = AppColors.Primary,
                    contentColor = AppColors.OnSkyBright,
                    height = 54.dp,
                    modifier = Modifier.weight(1f),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = AppColors.OnSkyBright
                        )
                    }
                )
                ChunkyButton3D(
                    text = "غرفة الكنوز",
                    onClick = onOpenRewards,
                    containerColor = AppColors.PurplePlay,
                    bevelColor = AppColors.OnPurpleSoft,
                    contentColor = Color.White,
                    height = 54.dp,
                    modifier = Modifier.weight(1f),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = AppColors.GoldStar
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun StagePathNode(
    stage: LearningStage,
    unlocked: Boolean,
    bestStars: Int,
    isFinale: Boolean,
    alignEnd: Boolean,
    onClick: () -> Unit
) {
    val nodeBg = when {
        !unlocked -> AppColors.LockGray
        isFinale -> AppColors.GoldStar
        bestStars >= 3 -> AppColors.MintJoy
        bestStars >= 1 -> AppColors.SkyBright
        else -> AppColors.OrangeBright
    }
    val nodeBevel = when {
        !unlocked -> AppColors.LockGrayDark
        isFinale -> AppColors.GoldDark
        bestStars >= 3 -> AppColors.OnMintSoft
        bestStars >= 1 -> AppColors.Primary
        else -> AppColors.OrangePop
    }
    val glyphs = stage.letterIds.joinToString(" ") { CurriculumData.letterById(it).glyph }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .shadow(6.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(if (unlocked) AppColors.WoodShadow else AppColors.LockGrayDark)
                .clickable(enabled = unlocked, onClick = onClick)
                .padding(bottom = 5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (unlocked) AppColors.WoodCream.copy(alpha = 0.96f) else Color(0xFFE2E8F0))
                .border(
                    width = 3.dp,
                    color = if (unlocked) nodeBevel else AppColors.LockGray,
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(nodeBevel)
                    .padding(bottom = 4.dp)
                    .clip(CircleShape)
                    .background(nodeBg)
                    .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !unlocked -> Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "مقفل",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    isFinale -> Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "التتويج",
                        tint = AppColors.OnGoldStar,
                        modifier = Modifier.size(30.dp)
                    )
                    else -> Text(
                        text = stage.number.toString(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = if (bestStars >= 3) Color.White else AppColors.OnSurface
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "المرحلة ${stage.number}: ${stage.titleAr}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (unlocked) AppColors.OnGoldStar else AppColors.OnSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = if (unlocked) "$glyphs • ${stage.worldNameAr}" else "تفتح عند ${stage.starsRequiredToUnlock} نجوم",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.OnSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(Modifier.width(6.dp))

            if (unlocked) {
                StarRow(earnedStars = bestStars, starSize = 20.dp)
            }
        }
    }
}
