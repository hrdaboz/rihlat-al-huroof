package com.rihlat.huroof.features.welcome

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.StitchPillButton
import com.rihlat.huroof.core.ui.components.WorldScaffold
import com.rihlat.huroof.core.ui.components.mascotDrawableFor

/**
 * Pixel-faithful Welcome Mascot screen matching Google Stitch reference `nano_banana_10`!
 * Uses: clean meadow `_13` + pedestal `3d_76` + full-body mascots (`3d_80`, `3d_46`, `3d_81`)
 * + real wooden mascot cards (`3d_79` / `3d_78`) + green play CTA (`3d_77`).
 */
@Composable
fun WelcomeMascotScreen(
    initialMascotId: String,
    onSpeak: (String) -> Unit,
    onConfirmMascot: (String) -> Unit
) {
    var selectedId by remember(initialMascotId) { mutableStateOf(initialMascotId) }
    val selected = CompanionCatalog.byId(selectedId)

    val floatAnim = rememberInfiniteTransition(label = "mascot_float")
    val dy by floatAnim.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "mascot_dy"
    )

    LaunchedEffect(Unit) {
        onSpeak("مَرْحَبًا يَا صَدِيقِي! اخْتَرْ رَفِيقَكَ فِي الرِّحْلَةِ!")
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_welcome_meadow) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: logo cube + speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_logo_alif_cube),
                        contentDescription = "رحلة الحروف",
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "رحلة\nالحروف",
                        color = AppColors.OnGoldStar,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_gold,
                    contentDescription = "استمع",
                    onClick = { onSpeak("مَرْحَبًا يَا صَدِيقِي! اخْتَرْ رَفِيقَكَ: أَرْنُوب، نُقْطَة، أَوْ حَكِيم!") },
                    size = 54.dp
                )
            }

            // Hero Mascot standing on the carved 3D stone pedestal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(265.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.prop_stone_pedestal),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = 250.dp, height = 90.dp)
                )
                Image(
                    painter = painterResource(id = mascotDrawableFor(selected.id)),
                    contentDescription = selected.nameAr,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(210.dp)
                        .offset(y = (-42 + dy).dp)
                )
            }

            // Greeting Banner
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(width = 260.dp, height = 50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_pill_yellow),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "مرحباً يا صديقي!",
                        color = AppColors.OnGoldStar,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "اختر رفيقك في الرحلة",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center
                )
            }

            // 3 Real 3D Wooden Mascot Selection Cards (3d_79 & 3d_78!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompanionCatalog.mascots.forEach { mascot ->
                    val isSel = mascot.id == selectedId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                            .clickable {
                                selectedId = mascot.id
                                onSpeak("${mascot.nameAr}! ${mascot.taglineAr}")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (isSel) R.drawable.ui_card_mascot_sel else R.drawable.ui_card_mascot_wood
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(id = mascotDrawableFor(mascot.id)),
                                contentDescription = mascot.nameAr,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(88.dp)
                            )
                            Text(
                                text = mascot.nameAr,
                                color = if (isSel) Color.White else AppColors.OnGoldStar,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            // Primary Green Play CTA (3d_77!)
            StitchPillButton(
                text = "ابدأ الرحلة مع ${selected.nameAr}",
                bgDrawable = R.drawable.ui_pill_green_play,
                onClick = { onConfirmMascot(selectedId) },
                textColor = Color.White,
                height = 66.dp,
                fontSize = 19.sp,
                startTextPadding = 44.dp,
                modifier = Modifier.fillMaxWidth(0.92f)
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
