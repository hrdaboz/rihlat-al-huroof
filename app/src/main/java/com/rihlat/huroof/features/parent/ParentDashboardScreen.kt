package com.rihlat.huroof.features.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.data.local.LetterMasteryEntity
import com.rihlat.huroof.core.engines.ParentalGateEngine
import com.rihlat.huroof.core.engines.ScreenTimeStatus
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

@Composable
fun ParentalGateDialog(
    engine: ParentalGateEngine,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var challenge by remember { mutableStateOf(engine.generateChallenge()) }
    var input by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بوابة ولي الأمر", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("لحماية الطفل، يرجى حل المسألة التالية:")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AppColors.SkySoft)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = challenge.questionAr,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.Primary
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 4) input = it.filter(Char::isDigit) },
                    label = { Text("الإجابة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AppColors.ErrorText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val now = System.currentTimeMillis()
                if (engine.isLocked(now)) {
                    errorMsg = "حاول بعد ${engine.remainingLockSeconds(now)} ثانية"
                    return@TextButton
                }
                val ok = engine.verify(challenge, input.toIntOrNull(), now)
                if (ok) {
                    onSuccess()
                } else if (engine.isLocked(now)) {
                    errorMsg = "محاولات خاطئة متكررة. انتظر ${engine.remainingLockSeconds(now)} ثانية"
                } else {
                    errorMsg = "إجابة غير صحيحة، حاول مرة أخرى"
                    input = ""
                    challenge = engine.generateChallenge()
                }
            }) {
                Text("تأكيد", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun ParentDashboardScreen(
    profiles: List<ChildProfileEntity>,
    activeProfile: ChildProfileEntity,
    masteryMap: Map<String, LetterMasteryEntity>,
    screenTime: ScreenTimeStatus,
    onBack: () -> Unit,
    onSelectProfile: (Long) -> Unit,
    onSaveControls: (childId: Long, dailyLimitMinutes: Int, unlockAll: Boolean, ageGroup: AgeGroup) -> Unit,
    onGrantBonusMinutes: (Int) -> Unit,
    onResetProgress: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit
) {
    var limitMinutes by remember(activeProfile.id, activeProfile.dailyLimitMinutes) {
        mutableIntStateOf(activeProfile.dailyLimitMinutes)
    }
    var unlockAll by remember(activeProfile.id, activeProfile.unlockAllStages) {
        mutableStateOf(activeProfile.unlockAllStages)
    }
    var ageGroup by remember(activeProfile.id, activeProfile.ageGroupCode) {
        mutableStateOf(AgeGroup.fromCode(activeProfile.ageGroupCode))
    }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showSavedBanner by remember(activeProfile.id) { mutableStateOf(false) }

    val masteredCount = masteryMap.values.count { it.bestStars >= 2 }
    val reviewLetters = masteryMap.values.filter { it.needsReview }

    WorldScaffold(bgResId = R.drawable.bg_settings_world, maxContentWidth = 640.dp) {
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
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 50.dp
                )
                TitleBanner3D(
                    text = "لوحة تحكم ولي الأمر",
                    bgColor = AppColors.PurplePlay,
                    borderColor = AppColors.OnPurpleSoft,
                    textColor = Color.White
                )
                Spacer(Modifier.size(50.dp))
            }

            // Child selector chips (horizontally scrollable for up to 6 children)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                profiles.forEach { p ->
                    val active = p.id == activeProfile.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) Color(p.mascotColorHex) else Color.White.copy(alpha = 0.85f))
                            .border(2.dp, Color(p.mascotColorHex), RoundedCornerShape(50))
                            .clickable { onSelectProfile(p.id) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = p.name,
                            color = if (active) Color.White else AppColors.OnSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Summary KPI Card
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "ملخص ${activeProfile.name}",
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.OnGoldStar
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    KpiBox("الحروف المتقنة", "$masteredCount / 28", AppColors.MintJoy)
                    KpiBox("النجوم", "${activeProfile.starsTotal}", AppColors.GoldDark)
                    KpiBox("الأيام المتتالية", "${activeProfile.streakDays}", AppColors.OrangePop)
                    KpiBox(
                        "وقت اليوم",
                        TimerSafeguardEngine.formatMinutesSeconds(screenTime.secondsPlayedToday),
                        AppColors.Primary
                    )
                }
                if (reviewLetters.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    val glyphs = reviewLetters.joinToString(" ، ") {
                        CurriculumData.letterById(it.letterId).glyph
                    }
                    Text(
                        text = "حروف يُنصح بمراجعتها: $glyphs",
                        color = AppColors.OrangePop,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // 28-Letter Mastery Heatmap
            WoodPanel3D(contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = "خريطة إتقان الحروف الـ ٢٨",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                Spacer(Modifier.height(8.dp))
                CurriculumData.letters.chunked(7).forEach { rowLetters ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowLetters.forEach { letter ->
                            val mastery = masteryMap[letter.id]
                            val bg = when {
                                mastery == null -> Color(0xFFE2E8F0)
                                mastery.needsReview -> Color(0xFFFEF08A)
                                mastery.bestStars >= 2 -> Color(0xFFA7F3D0)
                                else -> Color(0xFFBAE6FD)
                            }
                            val fg = when {
                                mastery == null -> AppColors.OnSurfaceVariant
                                mastery.needsReview -> AppColors.OnGoldStar
                                mastery.bestStars >= 2 -> AppColors.OnMintSoft
                                else -> AppColors.OnSkySoft
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.glyph,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = fg
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "أخضر: متقَن  •  أصفر: يحتاج مراجعة  •  رمادي: لم يُدرس بعد",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppColors.OnSurfaceVariant
                )
            }

            // Screen-Time & Rules Controls
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "ضوابط الوقت والمنهج",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (limitMinutes == 0) "الحد اليومي: بلا حد" else "الحد اليومي: $limitMinutes دقيقة",
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Primary
                )
                Slider(
                    value = limitMinutes.toFloat(),
                    onValueChange = { limitMinutes = it.toInt() },
                    valueRange = 0f..60f,
                    steps = 11
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("فتح جميع المراحل للمراجعة الحرة", fontWeight = FontWeight.Bold)
                    Switch(checked = unlockAll, onCheckedChange = { unlockAll = it })
                }

                Spacer(Modifier.height(6.dp))
                Text("الفئة العمرية:", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AgeGroup.entries.forEach { g ->
                        val active = g == ageGroup
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) AppColors.Primary else AppColors.SkySoft)
                                .clickable { ageGroup = g }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = g.labelAr,
                                color = if (active) Color.White else AppColors.OnSkySoft,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChunkyButton3D(
                        text = "حفظ الإعدادات",
                        onClick = {
                            onSaveControls(activeProfile.id, limitMinutes, unlockAll, ageGroup)
                            showSavedBanner = true
                        },
                        containerColor = AppColors.MintJoy,
                        bevelColor = AppColors.OnMintSoft,
                        contentColor = Color.White,
                        height = 50.dp,
                        modifier = Modifier.weight(1f)
                    )
                    ChunkyButton3D(
                        text = "+١٠ دقائق",
                        onClick = {
                            onGrantBonusMinutes(10)
                            showSavedBanner = true
                        },
                        containerColor = AppColors.SkyBright,
                        bevelColor = AppColors.Primary,
                        contentColor = AppColors.OnSkyBright,
                        height = 50.dp
                    )
                }

                if (showSavedBanner) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.MintSoft)
                            .border(1.5.dp, AppColors.MintJoy, RoundedCornerShape(12.dp))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "تم حفظ الإعدادات بنجاح ✓",
                            color = AppColors.OnMintSoft,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showResetConfirm = true }) {
                        Text("إعادة تعيين تقدم الطفل", color = AppColors.ErrorText, fontWeight = FontWeight.Bold)
                    }
                    if (profiles.size > 1) {
                        TextButton(onClick = { onDeleteProfile(activeProfile.id) }) {
                            Text("حذف الحساب", color = AppColors.ErrorText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("تأكيد إعادة التعيين") },
            text = { Text("سيتم تصفير نجوم ومراحل «${activeProfile.name}» فقط دون المساس ببقية الأطفال.") },
            confirmButton = {
                TextButton(onClick = {
                    onResetProgress(activeProfile.id)
                    showResetConfirm = false
                }) { Text("نعم، أعد التعيين", color = AppColors.ErrorText) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun KpiBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = AppColors.OnSurfaceVariant)
    }
}
