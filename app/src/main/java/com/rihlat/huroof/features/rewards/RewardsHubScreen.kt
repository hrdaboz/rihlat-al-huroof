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
import androidx.compose.ui.layout.ContentScale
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
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Pixel-faithful Rewards & Treasure Room matching Google Stitch reference `nano_banana_1`!
 * Uses: cozy treasure room `_2`, banner `3d_6`, open chest `3d_8`, diamond medal `3d_170`,
 * star medal `3d_171`, gold trophy `3d_172`, heart shield `3d_73`!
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

    WorldScaffold(bgResId = R.drawable.bg_ref_treasure_room, maxContentWidth = 640.dp) {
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
                    contentDescription = "العودة",
                    onClick = onBack,
                    size = 50.dp
                )
                StarPillHud(stars = profile.starsTotal, gems = profile.gemsTotal)
            }

            Image(
                painter = painterResource(id = R.drawable.ui_banner_treasure),
                contentDescription = "غرفة الكنوز والإتقان",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth(0.92f).height(64.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.ui_chest_open_gold),
                contentDescription = "صندوق الكنز",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(135.dp)
            )

            // 4 Skill Gems Dashboard
            WoodPanel3D(
                useWideWood = false,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Text(
                    text = "جواهر مهاراتك السحرية",
                    style = MaterialTheme.typography.titleLarge,
                    color = AppColors.OnGoldStar,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(10.dp))

                val items = listOf(
                    Triple(SkillDomain.VISUAL, R.drawable.ui_medal_diamond, AppColors.Primary),
                    Triple(SkillDomain.AUDITORY, R.drawable.ui_medal_star, AppColors.PurplePlay),
                    Triple(SkillDomain.TRACING, R.drawable.ui_trophy_gold, AppColors.MintJoy),
                    Triple(SkillDomain.DOTS, R.drawable.ui_shield_heart, AppColors.OrangePop)
                )

                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (domain, iconRes, accent) ->
                            val score = skillScores[domain.code]
                            val pct = if (score != null && score.attemptCount > 0) {
                                ((score.successCount.toFloat() / score.attemptCount.toFloat()) * 100).toInt().coerceIn(0, 100)
                            } else 0
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.86f))
                                    .border(2.5.dp, accent, RoundedCornerShape(18.dp))
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = domain.labelAr,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = domain.labelAr,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = accent
                                )
                                Text(
                                    text = if (score == null || score.attemptCount == 0) "ابدأ!" else "$pct%",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = AppColors.OnSurface
                                )
                            }
                        }
                    }
                }
            }

            // Badges Gallery using real 3D heart shield & gold medals
            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "أوسمة البطولة",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AppColors.OnGoldStar
                )
                Spacer(Modifier.height(8.dp))
                CurriculumData.badges.forEach { badge ->
                    val unlocked = profile.starsTotal >= badge.requiredStars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (unlocked) AppColors.MintSoft else Color(0xFFE2E8F0))
                            .padding(10.dp)
                            .alpha(if (unlocked) 1f else 0.65f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = if (unlocked) R.drawable.ui_shield_heart else R.drawable.ui_node_locked),
                            contentDescription = badge.titleAr,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.titleAr, fontWeight = FontWeight.ExtraBold, color = AppColors.OnGoldStar)
                            Text(
                                text = if (unlocked) badge.descriptionAr else "يُفتح عند ${badge.requiredStars} نجوم",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.OnSurfaceVariant
                            )
                        }
                        Text(
                            text = if (unlocked) "✓" else "🔒",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) AppColors.MintJoy else AppColors.OnSurfaceVariant
                        )
                    }
                }
            }

            // Magic Gems Collectible Sticker Shop
            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "متجر الملصقات (بالجواهر فقط)",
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
                            .padding(horizontal = 10.dp, vertical = 6.dp),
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
                Spacer(Modifier.height(8.dp))

                CompanionCatalog.shopItems.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            val owned = item.id in unlockedItemIds
                            val canAfford = profile.gemsTotal >= item.costGems
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(104.dp)
                                    .clickable(enabled = !owned) {
                                        if (canAfford) {
                                            shopMessage = "مبروك! حصلت على ${item.titleAr}"
                                            onBuySticker(item)
                                        } else {
                                            shopMessage = "تحتاج ${item.costGems - profile.gemsTotal} جواهر إضافية!"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (owned) R.drawable.ui_tile_mint else R.drawable.ui_tile_gold
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = item.emoji, fontSize = 30.sp)
                                    Text(
                                        text = item.titleAr,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        color = AppColors.OnGoldStar
                                    )
                                    Text(
                                        text = if (owned) "مملوك ✓" else "${item.costGems} جوهرة",
                                        color = if (owned) AppColors.MintJoy else AppColors.Primary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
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
