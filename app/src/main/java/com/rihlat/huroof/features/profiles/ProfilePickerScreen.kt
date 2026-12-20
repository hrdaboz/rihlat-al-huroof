package com.rihlat.huroof.features.profiles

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

private val MASCOT_COLORS = listOf(
    0xFF38BDF8L,
    0xFF8B5CF6L,
    0xFF10B981L,
    0xFFFB923CL,
    0xFFF43F5EL,
    0xFFFACC15L
)

@Composable
fun ProfilePickerScreen(
    profiles: List<ChildProfileEntity>,
    onBack: () -> Unit,
    onSelectProfile: (ChildProfileEntity) -> Unit,
    onCreateProfile: (name: String, ageGroup: AgeGroup, colorHex: Long) -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    WorldScaffold(bgResId = R.drawable.bg_world_candy) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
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
                    size = 52.dp
                )
                TitleBanner3D(
                    text = "من سيلعب الآن؟",
                    bgColor = AppColors.GoldStar,
                    borderColor = AppColors.GoldDark,
                    textColor = AppColors.OnGoldStar
                )
                Spacer(Modifier.size(52.dp))
            }

            WoodPanel3D(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = "لكل طفل نجومه وتقدمه ومؤقته الخاص (حتى ٦ أطفال):",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.OnSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        val color = Color(profile.mascotColorHex)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(color.copy(alpha = 0.14f))
                                .border(
                                    width = if (profile.isActive) 3.5.dp else 2.dp,
                                    color = if (profile.isActive) color else AppColors.OutlineVariant,
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable { onSelectProfile(profile) }
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box {
                                ArnoobBadge(size = 68.dp, ringColor = color, mascotId = profile.mascotId)
                                if (profile.isActive) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "نشط",
                                        tint = AppColors.MintJoy,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .align(Alignment.TopStart)
                                    )
                                }
                            }
                            val mascot = CompanionCatalog.byId(profile.mascotId)
                            Text(
                                text = "${mascot.emoji} ${profile.name}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AppColors.OnGoldStar,
                                maxLines = 1
                            )
                            Text(
                                text = "⭐ ${profile.starsTotal}  •  💎 ${profile.gemsTotal}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.OnSurfaceVariant
                            )
                            Text(
                                text = AgeGroup.fromCode(profile.ageGroupCode).labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.Primary
                            )
                        }
                    }

                    if (profiles.size < 6) {
                        item(key = "add_child") {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(AppColors.SkySoft)
                                    .border(2.dp, AppColors.Primary, RoundedCornerShape(22.dp))
                                    .clickable { showAddDialog = true }
                                    .padding(vertical = 28.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "إضافة طفل",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "إضافة طفل",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AppColors.Primary
                                )
                            }
                        }
                    }
                }
            }

            ChunkyButton3D(
                text = "لوحة ولي الأمر",
                onClick = onOpenParentDashboard,
                containerColor = AppColors.PurplePlay,
                bevelColor = AppColors.OnPurpleSoft,
                contentColor = Color.White,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth(),
                leadingContent = {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White)
                }
            )
        }
    }

    if (showAddDialog) {
        AddChildProfileDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, age, color ->
                onCreateProfile(name, age, color)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddChildProfileDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, ageGroup: AgeGroup, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var ageGroup by remember { mutableStateOf(AgeGroup.EXPLORER) }
    var selectedColor by remember { mutableLongStateOf(MASCOT_COLORS.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("إضافة حساب طفل جديد", fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 16) name = it },
                    label = { Text("اسم الطفل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("الفئة العمرية:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AgeGroup.entries.forEach { group ->
                        val active = group == ageGroup
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) AppColors.Primary else AppColors.SkySoft)
                                .clickable { ageGroup = group }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = group.labelAr,
                                color = if (active) Color.White else AppColors.OnSkySoft,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                Text("لون الرفيق:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MASCOT_COLORS.forEach { hex ->
                        val chosen = hex == selectedColor
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (chosen) 3.5.dp else 1.dp,
                                    color = if (chosen) AppColors.OnSurface else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.ifBlank { "مستكشف صغير" }, ageGroup, selectedColor) }) {
                Text("إنشاء الحساب", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
