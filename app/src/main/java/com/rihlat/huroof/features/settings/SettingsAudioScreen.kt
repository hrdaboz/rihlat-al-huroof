package com.rihlat.huroof.features.settings

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Matches Google Stitch prototype _39 (الإعدادات والتحكم بالصوت — رحلة الحروف).
 */
@Composable
fun SettingsAudioScreen(
    profile: ChildProfileEntity,
    onBack: () -> Unit,
    onChangeProfile: () -> Unit,
    onSelectMascot: (String) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleAutoRead: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSpeedChanged: (AudioSpeed) -> Unit,
    onToggleSoftTimer: (Boolean) -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val speed = AudioSpeed.fromCode(profile.audioSpeedCode)
    val currentMascot = CompanionCatalog.byId(profile.mascotId)

    WorldScaffold(bgResId = R.drawable.bg_settings_world) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_back_3d,
                    contentDescription = "العودة للرحلة",
                    onClick = onBack,
                    size = 52.dp
                )
                TitleBanner3D(
                    text = "الإعدادات والصوت",
                    bgColor = AppColors.GoldStar,
                    borderColor = AppColors.GoldDark,
                    textColor = AppColors.OnGoldStar
                )
                Spacer(Modifier.size(52.dp))
            }

            // Companion / Active Child Card
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArnoobBadge(size = 62.dp, ringColor = Color(profile.mascotColorHex))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "رفيقك في الرحلة: ${currentMascot.emoji} ${currentMascot.nameAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.OnSurfaceVariant
                            )
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = AppColors.OnGoldStar
                            )
                        }
                    }

                    ChunkyButton3D(
                        text = "تغيير",
                        onClick = onChangeProfile,
                        containerColor = AppColors.SkyBright,
                        bevelColor = AppColors.Primary,
                        contentColor = AppColors.OnSkyBright,
                        height = 46.dp
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompanionCatalog.mascots.forEach { mascot ->
                        val selected = mascot.id == profile.mascotId
                        val accent = Color(mascot.accentHex)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) accent.copy(alpha = 0.22f) else AppColors.SurfaceLow)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) accent else AppColors.OutlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectMascot(mascot.id) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = mascot.emoji, fontSize = 24.sp)
                            Text(
                                text = mascot.nameAr,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = AppColors.OnGoldStar
                            )
                        }
                    }
                }
            }

            // Audio & Experience Controls Panel
            WoodPanel3D(contentPadding = PaddingValues(18.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_btn_audio_3d),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "التحكم بالصوت والتجربة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppColors.OnGoldStar
                        )
                    }

                    SettingToggleRow(
                        iconRes = R.drawable.ic_star_gold_3d,
                        title = "المؤثرات والتشجيع",
                        subtitle = "أصوات الفرح عند الإجابة الصحيحة",
                        checked = profile.sfxEnabled,
                        onCheckedChange = onToggleSfx
                    )

                    HorizontalDivider(color = AppColors.OutlineVariant.copy(alpha = 0.45f))

                    SettingToggleRow(
                        iconRes = R.drawable.ic_voice_auto_3d,
                        title = "نطق التعليمات تلقائياً",
                        subtitle = "قراءة سؤال اللعبة تلقائياً عند البدء",
                        checked = profile.autoReadEnabled,
                        onCheckedChange = onToggleAutoRead
                    )

                    HorizontalDivider(color = AppColors.OutlineVariant.copy(alpha = 0.45f))

                    // Speed Selector (Slow / Normal)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "سرعة نطق الحروف",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AppColors.OnGoldStar
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(AppColors.SurfaceContainer)
                                .border(2.dp, AppColors.OutlineVariant, RoundedCornerShape(50))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AudioSpeed.entries.forEach { option ->
                                val selected = option == speed
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) AppColors.Primary else Color.Transparent)
                                        .clickable { onSpeedChanged(option) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option.labelAr,
                                        color = if (selected) Color.White else AppColors.OnGoldStar,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = AppColors.OutlineVariant.copy(alpha = 0.45f))

                    SettingToggleRow(
                        iconRes = R.drawable.ic_timer_3d,
                        title = "المؤقت اللطيف داخل اللعبة",
                        subtitle = "يعرض مؤقتًا مرئيًا اختياريًا دون خسارة",
                        checked = profile.softTimerEnabled,
                        onCheckedChange = onToggleSoftTimer
                    )

                    HorizontalDivider(color = AppColors.OutlineVariant.copy(alpha = 0.45f))

                    SettingToggleRow(
                        iconRes = R.drawable.ic_gems_magic_3d,
                        title = "الاهتزاز الحسي اللطيف",
                        subtitle = "استجابة خفيفة باللمس مع النجوم والأزرار",
                        checked = profile.hapticsEnabled,
                        onCheckedChange = onToggleHaptics
                    )
                }
            }

            // Parental Gate Protected Area Button
            ChunkyButton3D(
                text = "لوحة ولي الأمر (محمية)",
                onClick = onOpenParentDashboard,
                containerColor = AppColors.PurplePlay,
                bevelColor = AppColors.OnPurpleSoft,
                contentColor = Color.White,
                height = 58.dp,
                modifier = Modifier.fillMaxWidth(),
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    iconRes: Int,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AppColors.OnGoldStar
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.OnSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.MintJoy,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = AppColors.LockGray
            )
        )
    }
}
