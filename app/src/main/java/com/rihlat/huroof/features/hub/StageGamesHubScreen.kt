package com.rihlat.huroof.features.hub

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.LearningStage
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StarRow
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Pixel-faithful Stage Games Hub matching Google Stitch `nano_banana_18`!
 * Uses: clean meadow `_12`, banner `3d_127`, tall cream parchment `3d_55`,
 * real 3D gold letter tiles `3d_140`, and real 3D pill buttons for all 7 mini-games!
 */
@Composable
fun StageGamesHubScreen(
    stage: LearningStage,
    stageBestStars: Int,
    onBack: () -> Unit,
    onLaunchTracing: () -> Unit,
    onLaunchDotsLab: () -> Unit,
    onLaunchSoundBox: () -> Unit,
    onLaunchListenChoose: () -> Unit,
    onLaunchBubblePop: () -> Unit,
    onLaunchMemoryMatch: () -> Unit,
    onLaunchHarakatLab: () -> Unit
) {
    val bgRes = when (stage.worldBgKey) {
        "candy" -> R.drawable.bg_map_candy
        "lake" -> R.drawable.bg_map_lake
        else -> R.drawable.bg_ref_settings_meadow
    }

    WorldScaffold(bgResId = bgRes) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    onClick = onBack,
                    size = 52.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_banner_games_hub),
                    contentDescription = "مكتبة الألعاب",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(54.dp).weight(1f).padding(horizontal = 6.dp)
                )
                Spacer(Modifier.size(52.dp))
            }

            // Stage letters header card
            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "المرحلة ${stage.number}: ${stage.titleAr}",
                            color = AppColors.OnGoldStar,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = stage.worldNameAr,
                            color = AppColors.OnSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    StarRow(earnedStars = stageBestStars, starSize = 22.dp)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    stage.letterIds.forEach { id ->
                        val letter = CurriculumData.letterById(id)
                        Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.ui_tile_gold),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = letter.glyph,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.OnGoldStar
                            )
                        }
                    }
                }
            }

            // All 7 Real 3D Game Launchers on Tall Cream Parchment Board!
            WoodPanel3D(
                useWideWood = false,
                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StitchPillButton(
                        text = "المسار المضيء (تتبع الحرف)",
                        bgDrawable = R.drawable.ui_pill_green,
                        onClick = onLaunchTracing,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "مختبر النقاط (المتشابهات)",
                        bgDrawable = R.drawable.ui_pill_purple_glow,
                        onClick = onLaunchDotsLab,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "الصندوق السحري (الأصوات)",
                        bgDrawable = R.drawable.ui_pill_orange,
                        onClick = onLaunchSoundBox,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "مناطيد الحروف (استمع واختر)",
                        bgDrawable = R.drawable.ui_pill_blue,
                        onClick = onLaunchListenChoose,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "فرقعة الفقاعات (البصر)",
                        bgDrawable = R.drawable.ui_pill_yellow,
                        onClick = onLaunchBubblePop,
                        textColor = AppColors.OnGoldStar,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "ذاكرة الحروف (المطابقة)",
                        bgDrawable = R.drawable.ui_pill_green_play,
                        onClick = onLaunchMemoryMatch,
                        startTextPadding = 38.dp,
                        height = 56.dp,
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StitchPillButton(
                        text = "مختبر الحركات (فتحة/ضمة/كسرة)",
                        bgDrawable = R.drawable.ui_pill_purple_glow,
                        onClick = onLaunchHarakatLab,
                        height = 56.dp,
                        fontSize = 15.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
