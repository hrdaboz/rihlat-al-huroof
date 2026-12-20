package com.rihlat.huroof.core.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.theme.AppDimens

/** Returns the real full-body 3D mascot cutout for the chosen companion ID. */
fun mascotDrawableFor(mascotId: String): Int = when (mascotId) {
    "noqta" -> R.drawable.mascot_fox_full
    "hakeem" -> R.drawable.mascot_owl_full
    else -> R.drawable.mascot_bunny_full
}

/**
 * Full-screen clean world background wrapper matching the user's Google Stitch reference scenes.
 * Keeps background edge-to-edge on all Android phones/tablets while centering interactive UI cleanly.
 */
@Composable
fun WorldScaffold(
    bgResId: Int,
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 540.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = bgResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x14000000), Color.Transparent, Color(0x1C000000))
                    )
                )
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = maxContentWidth),
                content = content
            )
        }
    }
}

/**
 * Real Google Stitch 3D pill button using the user's cutout 3D button art.
 */
@Composable
fun StitchPillButton(
    text: String,
    bgDrawable: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    height: Dp = 60.dp,
    fontSize: TextUnit = 18.sp,
    enabled: Boolean = true,
    startTextPadding: Dp = 20.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "stitch_pill_scale"
    )
    val effectiveBg = if (enabled) bgDrawable else R.drawable.ui_pill_gray

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = effectiveBg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Text(
            text = text,
            color = if (enabled) textColor else Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(start = startTextPadding, end = 18.dp, bottom = 3.dp)
        )
    }
}

/** Backwards-compatible wrapper that renders the user's real 3D Stitch pills! */
@Composable
fun ChunkyButton3D(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AppColors.GoldStar,
    bevelColor: Color = AppColors.GoldDark,
    contentColor: Color = AppColors.OnGoldStar,
    height: Dp = 58.dp,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val drawable = when {
        !enabled -> R.drawable.ui_pill_gray
        containerColor == AppColors.MintJoy -> R.drawable.ui_pill_green
        containerColor == AppColors.PurplePlay -> R.drawable.ui_pill_purple_glow
        containerColor == AppColors.SkyBright || containerColor == AppColors.Primary -> R.drawable.ui_pill_blue
        containerColor == AppColors.OrangePop || containerColor == AppColors.OrangeBright -> R.drawable.ui_pill_orange
        else -> R.drawable.ui_pill_yellow
    }
    @Suppress("UNUSED_VARIABLE")
    val ignoredBevel = bevelColor
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chunky_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawable),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = if (enabled) contentColor else Color.White,
                maxLines = 1
            )
        }
    }
}

/**
 * Real Google Stitch carved wooden / cream parchment panel (uses ui_panel_cream_tall / ui_panel_wood_wide).
 */
@Composable
fun WoodPanel3D(
    modifier: Modifier = Modifier,
    backgroundColor: Color = AppColors.WoodCream,
    borderColor: Color = AppColors.WoodBorder,
    bevelColor: Color = AppColors.WoodShadow,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 20.dp),
    useWideWood: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    @Suppress("UNUSED_VARIABLE")
    val ignored = Triple(backgroundColor, borderColor, bevelColor)
    val frameRes = if (useWideWood) R.drawable.ui_panel_wood_wide else R.drawable.ui_panel_cream_tall
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = frameRes),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun ImageIconButton3D(
    drawableRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = AppDimens.MinKidTouchTarget
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.89f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "icon_btn_scale"
    )
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Real 3D ON/OFF toggle switch from Google Stitch (3d_56 / 3d_57). */
@Composable
fun StitchToggle3D(
    checked: Boolean,
    contentDescription: String,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "toggle_scale"
    )
    Image(
        painter = painterResource(id = if (checked) R.drawable.ui_toggle_on else R.drawable.ui_toggle_off),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(width = 66.dp, height = 38.dp)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            )
    )
}

/** Real carved golden avatar frame (3d_144) with the selected full-body 3D mascot inside. */
@Composable
fun ArnoobBadge(
    size: Dp = 64.dp,
    ringColor: Color = AppColors.GoldStar,
    mascotId: String = "arnoob"
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.80f)
                .clip(CircleShape)
                .background(ringColor.copy(alpha = 0.28f))
        )
        Image(
            painter = painterResource(id = mascotDrawableFor(mascotId)),
            contentDescription = mascotId,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size * 0.72f)
        )
        Image(
            painter = painterResource(id = R.drawable.ui_frame_avatar_gold),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Real Google Stitch Star & Gem HUD pills (3d_141 & 3d_142). */
@Composable
fun StarPillHud(
    stars: Int,
    gems: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(width = 76.dp, height = 34.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ui_pill_stars),
                contentDescription = "نجوم",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = stars.toString(),
                color = AppColors.OnGoldStar,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 18.dp, bottom = 1.dp)
            )
        }
        Box(
            modifier = Modifier.size(width = 72.dp, height = 34.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ui_pill_gems),
                contentDescription = "جواهر",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = gems.toString(),
                color = AppColors.OnPurpleSoft,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 18.dp, bottom = 1.dp)
            )
        }
    }
}

@Composable
fun StarRow(
    earnedStars: Int,
    totalStars: Int = 3,
    starSize: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalStars) { index ->
            val filled = index < earnedStars
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (filled) AppColors.GoldStar else AppColors.LockGray.copy(alpha = 0.45f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

/** Real wooden/yellow title banner from Google Stitch (3d_136 / 3d_75 / 3d_38). */
@Composable
fun TitleBanner3D(
    text: String,
    modifier: Modifier = Modifier,
    bgColor: Color = AppColors.GoldStar,
    borderColor: Color = AppColors.GoldDark,
    textColor: Color = AppColors.OnGoldStar
) {
    @Suppress("UNUSED_VARIABLE")
    val ignored = borderColor
    val drawable = when (bgColor) {
        AppColors.PurplePlay -> R.drawable.ui_pill_purple_glow
        AppColors.MintJoy -> R.drawable.ui_pill_green
        AppColors.OrangePop, AppColors.PinkJoy -> R.drawable.ui_pill_orange
        else -> R.drawable.ui_plank_header
    }
    Box(
        modifier = modifier.height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawable),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (drawable == R.drawable.ui_plank_header) AppColors.OnGoldStar else textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )
    }
}
