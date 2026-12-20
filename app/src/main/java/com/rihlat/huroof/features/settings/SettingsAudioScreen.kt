package com.rihlat.huroof.features.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.rihlat.huroof.core.model.AudioSpeed
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.StitchToggle3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Pixel-faithful Settings & Audio screen matching Google Stitch `nano_banana_8` & `_39`!
 * Uses: clean meadow `_12`, banner `3d_53`, wood panel `3d_61`, tall cream panel `3d_55`,
 * real 3D toggles (`3d_56`/`3d_57`), speed track `3d_83`, change button `3d_58`, gold avatar frame `3d_144`.
 */
@Composable
fun SettingsAudioScreen(
    profile: ChildProfileEntity,
    onBack: () -> Unit,
    onChangeProfile: () -> Unit,
    onSelectMascot: (String) -> Unit,
    onOpenWelcomeMascot: () -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleAutoRead: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSpeedChanged: (AudioSpeed) -> Unit,
    onToggleSoftTimer: (Boolean) -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val speed = AudioSpeed.fromCode(profile.audioSpeedCode)
    val currentMascot = CompanionCatalog.byId(profile.mascotId)

    WorldScaffold(bgResId = R.drawable.bg_ref_settings_meadow) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: real back button + real 3D Arabic settings banner!
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_back_blue,
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 54.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_banner_settings),
                    contentDescription = "الإعدادات والصوت",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(64.dp).weight(1f).padding(horizontal = 6.dp)
                )
                Spacer(Modifier.size(54.dp))
            }

            // Active Companion & Child Card on real carved wide wooden frame (3d_61)
            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArnoobBadge(
                            size = 66.dp,
                            ringColor = Color(profile.mascotColorHex),
                            mascotId = profile.mascotId
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "رفيقك: ${currentMascot.nameAr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = AppColors.OnSurfaceVariant
                            )
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = AppColors.OnGoldStar
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.ui_btn_change_orange),
                        contentDescription = "تغيير الرفيق",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(width = 96.dp, height = 50.dp)
                            .clickable(onClick = onOpenWelcomeMascot)
                    )
                }
            }

            // Main Settings Panel on real tall cream parchment frame (3d_55)
            WoodPanel3D(
                useWideWood = false,
                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ui_btn_speaker_gold),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "التحكم بالصوت",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppColors.OnGoldStar
                        )
                    }

                    StitchToggleRow(
                        title = "المؤثرات والتشجيع",
                        subtitle = "أصوات الفرح عند الإجابة",
                        checked = profile.sfxEnabled,
                        onCheckedChange = onToggleSfx
                    )

                    HorizontalDivider(color = AppColors.WoodBorder.copy(alpha = 0.25f))

                    StitchToggleRow(
                        title = "نطق التعليمات تلقائياً",
                        subtitle = "قراءة سؤال اللعبة تلقائياً",
                        checked = profile.autoReadEnabled,
                        onCheckedChange = onToggleAutoRead
                    )

                    HorizontalDivider(color = AppColors.WoodBorder.copy(alpha = 0.25f))

                    // Speed Selector on real carved wood track (3d_83) + real blue pill (3d_70)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "سرعة نطق الحروف",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = AppColors.OnGoldStar
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ui_speed_track_wood),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AudioSpeed.entries.forEach { option ->
                                    val selected = option == speed
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clickable { onSpeedChanged(option) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ui_pill_blue),
                                                contentDescription = null,
                                                contentScale = ContentScale.FillBounds,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Text(
                                            text = option.labelAr,
                                            color = if (selected) Color.White else AppColors.OnGoldStar,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = AppColors.WoodBorder.copy(alpha = 0.25f))

                    StitchToggleRow(
                        title = "المؤقت اللطيف",
                        subtitle = "مؤقت اختياري داخل الألعاب",
                        checked = profile.softTimerEnabled,
                        onCheckedChange = onToggleSoftTimer
                    )

                    HorizontalDivider(color = AppColors.WoodBorder.copy(alpha = 0.25f))

                    StitchToggleRow(
                        title = "الاهتزاز الحسي",
                        subtitle = "استجابة خفيفة عند اللمس",
                        checked = profile.hapticsEnabled,
                        onCheckedChange = onToggleHaptics
                    )
                }
            }

            // Switch Child + Parent Dashboard real 3D pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StitchPillButton(
                    text = "تبديل الطفل",
                    bgDrawable = R.drawable.ui_pill_blue,
                    onClick = onChangeProfile,
                    textColor = Color.White,
                    height = 56.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                StitchPillButton(
                    text = "لوحة ولي الأمر",
                    bgDrawable = R.drawable.ui_pill_purple_glow,
                    onClick = onOpenParentDashboard,
                    textColor = Color.White,
                    height = 56.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            @Suppress("UNUSED_VARIABLE")
            val keptCallback = onSelectMascot
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StitchToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
        StitchToggle3D(
            checked = checked,
            contentDescription = title,
            onCheckedChange = onCheckedChange
        )
    }
}
