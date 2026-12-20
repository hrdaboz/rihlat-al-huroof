package com.rihlat.huroof.features.letters

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.layout.ContentScale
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
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

/**
 * 28 Arabic Letters picker built 100% from the user's real Google Stitch 3D assets!
 */
@Composable
fun LetterPickerScreen(
    initialLetterId: String,
    masteryMap: Map<String, LetterMasteryEntity>,
    mascotId: String = "arnoob",
    onBack: () -> Unit,
    onSpeakLetter: (ArabicLetter) -> Unit,
    onStartLetter: (ArabicLetter) -> Unit
) {
    var selectedLetter by remember(initialLetterId) {
        mutableStateOf(CurriculumData.letterById(initialLetterId))
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_settings_meadow, maxContentWidth = 680.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    size = 52.dp
                )
                TitleBanner3D(text = "اختر الحرف للبدء")
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_gold,
                    contentDescription = "استمع",
                    onClick = { onSpeakLetter(selectedLetter) },
                    size = 52.dp
                )
            }

            // Selected Letter Spotlight on real wide wood frame (`3d_61`)
            WoodPanel3D(
                useWideWood = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArnoobBadge(size = 56.dp, mascotId = mascotId)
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
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.Primary,
                                fontSize = 14.sp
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
                            painter = painterResource(id = R.drawable.ui_tile_gold),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = selectedLetter.glyph,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AppColors.OnGoldStar
                        )
                    }
                }
            }

            // 28 Letters Grid on tall cream parchment panel (`3d_55`) with REAL 3D tiles!
            WoodPanel3D(
                modifier = Modifier.weight(1f),
                useWideWood = false,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = if (maxWidth >= 500.dp) 7 else 4
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(CurriculumData.letters, key = { it.id }) { letter ->
                            val isSelected = letter.id == selectedLetter.id
                            val stars = masteryMap[letter.id]?.bestStars ?: 0
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1.02f)
                                    .semantics { contentDescription = "حرف ${letter.nameAr}" }
                                    .clickable {
                                        selectedLetter = letter
                                        onSpeakLetter(letter)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = if (isSelected) R.drawable.ui_tile_gold else R.drawable.ui_tile_mint
                                    ),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = letter.glyph,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) AppColors.OnGoldStar else AppColors.OnMintSoft
                                )
                                if (stars > 0) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 3.dp)
                                    ) {
                                        repeat(stars.coerceAtMost(3)) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = AppColors.OrangePop,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StitchPillButton(
                text = "ابدأ بحرف ${selectedLetter.glyph}",
                bgDrawable = R.drawable.ui_pill_yellow,
                onClick = { onStartLetter(selectedLetter) },
                textColor = AppColors.OnGoldStar,
                height = 60.dp,
                fontSize = 19.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
