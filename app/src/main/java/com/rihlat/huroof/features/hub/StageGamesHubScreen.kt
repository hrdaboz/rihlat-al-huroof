package com.rihlat.huroof.features.hub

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.LearningStage
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StarRow
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

@Composable
fun StageGamesHubScreen(
    stage: LearningStage,
    stageBestStars: Int,
    onBack: () -> Unit,
    onLaunchTracing: () -> Unit,
    onLaunchDotsLab: () -> Unit,
    onLaunchListenChoose: () -> Unit,
    onLaunchBubblePop: () -> Unit,
    onLaunchMemoryMatch: () -> Unit,
    onLaunchHarakatLab: () -> Unit
) {
    val bgRes = when (stage.worldBgKey) {
        "candy" -> R.drawable.bg_world_candy
        "lake" -> R.drawable.bg_world_lake
        else -> R.drawable.bg_world_meadow
    }

    WorldScaffold(bgResId = bgRes) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_back_3d,
                    contentDescription = "العودة للخريطة",
                    onClick = onBack,
                    size = 52.dp
                )
                TitleBanner3D(
                    text = "المرحلة ${stage.number}: ${stage.titleAr}",
                    bgColor = AppColors.GoldStar,
                    borderColor = AppColors.GoldDark,
                    textColor = AppColors.OnGoldStar
                )
                Spacer(Modifier.size(52.dp))
            }

            // Stage Letters Preview Card
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArnoobBadge(size = 58.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stage.worldNameAr,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AppColors.OnGoldStar
                            )
                            Text(
                                text = "اختر لعبة لتتقن حروف المرحلة!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.OnSurfaceVariant
                            )
                        }
                    }
                    StarRow(earnedStars = stageBestStars, starSize = 22.dp)
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    stage.letterIds.forEach { id ->
                        val letter = CurriculumData.letterById(id)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.GoldDark)
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.GoldStar),
                            contentAlignment = Alignment.Center
                        ) {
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

            // 4 Skill Games Cards
            GameHubCard(
                title = "المسار المضيء",
                subtitle = "تتبّع النجوم وتعلّم كتابة الحرف بخط جميل",
                skillTag = "التتبع",
                icon = Icons.Rounded.Gesture,
                accentColor = AppColors.MintJoy,
                bevelColor = AppColors.OnMintSoft,
                onClick = onLaunchTracing
            )

            GameHubCard(
                title = "مختبر النقاط",
                subtitle = "ضع النقطة السحرية في مكانها الصحيح!",
                skillTag = "المتشابهات",
                icon = Icons.Rounded.AutoAwesome,
                accentColor = AppColors.PurplePlay,
                bevelColor = AppColors.OnPurpleSoft,
                onClick = onLaunchDotsLab
            )

            GameHubCard(
                title = "استمع واختر",
                subtitle = "استمع لصوت الحرف واختر البطاقة الصحيحة",
                skillTag = "السمع",
                icon = Icons.Rounded.VolumeUp,
                accentColor = AppColors.Primary,
                bevelColor = AppColors.OnSkyBright,
                onClick = onLaunchListenChoose
            )

            GameHubCard(
                title = "فرقعة الفقاعات",
                subtitle = "فرقع فقاعات الحرف المطلوب وسط الحروف المتشابهة",
                skillTag = "البصر",
                icon = Icons.Rounded.BubbleChart,
                accentColor = AppColors.OrangePop,
                bevelColor = AppColors.OnOrangeBright,
                onClick = onLaunchBubblePop
            )

            GameHubCard(
                title = "ذاكرة الحروف",
                subtitle = "طابق الحرف بكلمته لتقوية الذاكرة والقراءة",
                skillTag = "الذاكرة",
                icon = Icons.Rounded.GridView,
                accentColor = AppColors.MintJoy,
                bevelColor = AppColors.OnMintSoft,
                onClick = onLaunchMemoryMatch
            )

            GameHubCard(
                title = "مختبر الحركات",
                subtitle = "تدرّب على الفتحة والضمة والكسرة مع كل حرف!",
                skillTag = "التشكيل",
                icon = Icons.Rounded.RecordVoiceOver,
                accentColor = AppColors.PinkJoy,
                bevelColor = Color(0xFF831843),
                onClick = onLaunchHarakatLab
            )
        }
    }
}

@Composable
private fun GameHubCard(
    title: String,
    subtitle: String,
    skillTag: String,
    icon: ImageVector,
    accentColor: Color,
    bevelColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(bevelColor)
            .clickable(onClick = onClick)
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AppColors.WoodCream.copy(alpha = 0.96f))
            .border(3.dp, accentColor, RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = skillTag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.OnSurfaceVariant
            )
        }
    }
}
