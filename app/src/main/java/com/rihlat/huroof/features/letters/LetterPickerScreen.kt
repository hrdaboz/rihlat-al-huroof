package com.rihlat.huroof.features.letters

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.data.local.LetterMasteryEntity
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * Matches Google Stitch prototype _40 (اختيار الحرف للبدء — رحلة الحروف).
 * Adapts automatically from 4 columns on phones to 7 columns on tablets.
 */
@Composable
fun LetterPickerScreen(
    initialLetterId: String,
    masteryMap: Map<String, LetterMasteryEntity>,
    onBack: () -> Unit,
    onSpeakLetter: (ArabicLetter) -> Unit,
    onStartLetter: (ArabicLetter) -> Unit
) {
    var selectedLetter by remember(initialLetterId) {
        mutableStateOf(CurriculumData.letterById(initialLetterId))
    }

    WorldScaffold(bgResId = R.drawable.bg_meadow_sky, maxContentWidth = 680.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top 3D Header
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
                    text = "اختر الحرف للبدء",
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "استمع للتعليمات",
                    onClick = { onSpeakLetter(selectedLetter) },
                    size = 52.dp
                )
            }

            // Selected Letter Spotlight with Arnoob
            WoodPanel3D(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArnoobBadge(size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "الحرف المختار",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.OnSurfaceVariant
                            )
                            Text(
                                text = "${selectedLetter.glyph} • ${selectedLetter.exampleWord}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AppColors.OnGoldStar
                            )
                            Text(
                                text = "${selectedLetter.fatha}  ${selectedLetter.damma}  ${selectedLetter.kasra}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = AppColors.Primary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clickable { onSpeakLetter(selectedLetter) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.tile_letter_gold_3d),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = selectedLetter.glyph,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AppColors.OnGoldStar
                        )
                    }
                }
            }

            // 28 Arabic Letters Responsive Grid
            WoodPanel3D(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(12.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = if (maxWidth >= 500.dp) 7 else 4
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(CurriculumData.letters, key = { it.id }) { letter ->
                            val isSelected = letter.id == selectedLetter.id
                            val stars = masteryMap[letter.id]?.bestStars ?: 0
                            LetterTile3D(
                                letter = letter,
                                isSelected = isSelected,
                                bestStars = stars,
                                onClick = {
                                    selectedLetter = letter
                                    onSpeakLetter(letter)
                                }
                            )
                        }
                    }
                }
            }

            // Primary Start CTA
            ChunkyButton3D(
                text = "ابدأ بحرف ${selectedLetter.glyph}",
                onClick = { onStartLetter(selectedLetter) },
                containerColor = AppColors.GoldStar,
                bevelColor = AppColors.GoldDark,
                contentColor = AppColors.OnGoldStar,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LetterTile3D(
    letter: ArabicLetter,
    isSelected: Boolean,
    bestStars: Int,
    onClick: () -> Unit
) {
    val bg = if (isSelected) AppColors.GoldStar else AppColors.MintSoft
    val bevel = if (isSelected) AppColors.GoldDark else AppColors.MintJoy
    val textColor = if (isSelected) AppColors.OnGoldStar else AppColors.OnMintSoft

    Box(
        modifier = Modifier
            .aspectRatio(1.05f)
            .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(bevel)
            .semantics { contentDescription = "حرف ${letter.nameAr} ${letter.exampleWord}" }
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = if (isSelected) 3.dp else 1.5.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.glyph,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
        if (bestStars > 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(bestStars.coerceAtMost(3)) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isSelected) AppColors.OrangePop else AppColors.GoldDark,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}
