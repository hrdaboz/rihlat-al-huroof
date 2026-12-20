package com.rihlat.huroof.features.rewards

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.ChildProfileEntity
import com.rihlat.huroof.core.data.local.SkillScoreEntity
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.ShopStickerItem
import com.rihlat.huroof.core.model.SkillDomain
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StarPillHud
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * غرفة الكنوز والإتقان (Rewards, Skills & Sticker Shop).
 * Directly inspired by Google Stitch nano_banana_1:
 * - 4 Magic Skill Gems (البصر / السمع / التتبع / المتشابهات %)
 * - Unlockable Badges Gallery (using ic_badge_shield_3d)
 * - Magic Gems Collectible Sticker Shop (100% free, zero real money / zero IAP!)
 */
@Composable
fun RewardsHubScreen(
    profile: ChildProfileEntity,
    skillScores: Map<String, SkillScoreEntity>,
    unlockedItemIds: Set<String>,
    onBack: () -> Unit,
    onBuySticker: (ShopStickerItem) -> Unit
) {
    var shopMessage by remember { mutableStateOf<String?>(null) }
    WorldScaffold(bgResId = R.drawable.bg_world_candy, maxContentWidth = 640.dp) {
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
                    text = "غرفة الكنوز والإتقان",
                    bgColor = AppColors.PurplePlay,
                    borderColor = AppColors.OnPurpleSoft,
                    textColor = Color.White
                )
                StarPillHud(stars = profile.starsTotal, gems = profile.gemsTotal)
            }

            // 4 Skill Gems Dashboard
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "جواهر مهاراتك السحرية",
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.OnGoldStar,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(12.dp))

                val items = listOf(
                    Triple(SkillDomain.VISUAL, AppColors.Primary, AppColors.SkySoft),
                    Triple(SkillDomain.AUDITORY, AppColors.PurplePlay, AppColors.PurpleSoft),
                    Triple(SkillDomain.TRACING, AppColors.MintJoy, AppColors.MintSoft),
                    Triple(SkillDomain.DOTS, AppColors.OrangePop, AppColors.GoldStar.copy(alpha = 0.25f))
                )

                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (domain, accent, softBg) ->
                            val score = skillScores[domain.code]
                            val pct = if (score != null && score.attemptCount > 0) {
                                ((score.successCount.toFloat() / score.attemptCount.toFloat()) * 100).toInt().coerceIn(0, 100)
                            } else 0
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(softBg)
                                    .border(2.5.dp, accent, RoundedCornerShape(20.dp))
                                    .padding(vertical = 14.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_gems_magic_3d),
                                    contentDescription = domain.labelAr,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = domain.labelAr,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = accent
                                )
                                Text(
                                    text = if (score == null || score.attemptCount == 0) "ابدأ اللعب!" else "$pct%",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = AppColors.OnSurface
                                )
                            }
                        }
                    }
                }
            }

            // Badges Showcase
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "أوسمة البطولة",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                Spacer(Modifier.height(10.dp))
                CurriculumData.badges.forEach { badge ->
                    val unlocked = profile.starsTotal >= badge.requiredStars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (unlocked) AppColors.MintSoft else Color(0xFFE2E8F0))
                            .border(
                                2.dp,
                                if (unlocked) AppColors.MintJoy else AppColors.LockGray,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(10.dp)
                            .alpha(if (unlocked) 1f else 0.65f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_badge_shield_3d),
                            contentDescription = badge.titleAr,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = badge.titleAr,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.OnGoldStar
                            )
                            Text(
                                text = if (unlocked) badge.descriptionAr else "يُفتح عند ${badge.requiredStars} نجوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.OnSurfaceVariant
                            )
                        }
                        Text(
                            text = if (unlocked) "مفتوح ✓" else "🔒",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) AppColors.MintJoy else AppColors.OnSurfaceVariant
                        )
                    }
                }
            }

            // Collectible Sticker Shop (Magic Gems only — zero real money!)
            WoodPanel3D(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "متجر الملصقات (بالجواهر السحرية فقط)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                if (shopMessage != null) {
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.SkySoft)
                            .border(1.5.dp, AppColors.Primary, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shopMessage!!,
                            color = AppColors.OnSkySoft,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                CompanionCatalog.shopItems.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            val owned = item.id in unlockedItemIds
                            val canAfford = profile.gemsTotal >= item.costGems
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (owned) AppColors.MintSoft else AppColors.WoodCream)
                                    .border(
                                        2.5.dp,
                                        when {
                                            owned -> AppColors.MintJoy
                                            canAfford -> AppColors.GoldDark
                                            else -> AppColors.LockGray
                                        },
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable(enabled = !owned) {
                                        if (canAfford) {
                                            shopMessage = "مبروك! حصلت على ${item.titleAr} 🎉"
                                            onBuySticker(item)
                                        } else {
                                            val needed = item.costGems - profile.gemsTotal
                                            shopMessage = "تحتاج $needed جواهر إضافية — أكمل مرحلة لجمعها! 💎"
                                        }
                                    }
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = item.emoji, fontSize = 36.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.titleAr,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    color = AppColors.OnGoldStar
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            when {
                                                owned -> AppColors.MintJoy
                                                canAfford -> AppColors.Primary
                                                else -> AppColors.LockGray
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (owned) "مملوك ✓" else "💎 ${item.costGems}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
