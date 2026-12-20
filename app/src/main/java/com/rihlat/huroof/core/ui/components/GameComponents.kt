package com.rihlat.huroof.core.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.theme.AppDimens

/**
 * Full-screen world background wrapper that centers game content on tablets/foldables
 * while keeping the colorful 3D background spanning edge-to-edge.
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
                        listOf(Color(0x18000000), Color.Transparent, Color(0x28000000))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize(),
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
 * Tactile 3D chunky game button matching design_system.md (bottom bevel border + bounce press).
 */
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
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chunky_scale"
    )
    val bg = if (enabled) containerColor else AppColors.LockGray
    val bv = if (enabled) bevelColor else AppColors.LockGrayDark
    val fg = if (enabled) contentColor else Color.White

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(bv)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(26.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = fg,
                maxLines = 1
            )
        }
    }
}

/**
 * Tactile wooden/cream 3D card frame that scales cleanly across all screen ratios
 * (never distorts corners unlike stretched raster images).
 */
@Composable
fun WoodPanel3D(
    modifier: Modifier = Modifier,
    backgroundColor: Color = AppColors.WoodCream.copy(alpha = 0.96f),
    borderColor: Color = AppColors.WoodBorder,
    bevelColor: Color = AppColors.WoodShadow,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(bevelColor)
            .padding(bottom = 6.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(backgroundColor)
            .border(4.dp, borderColor, RoundedCornerShape(26.dp))
    ) {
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
        targetValue = if (pressed) 0.90f else 1f,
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

@Composable
fun ArnoobBadge(
    size: Dp = 64.dp,
    ringColor: Color = AppColors.GoldStar
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(ringColor.copy(alpha = 0.25f))
            .border(3.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.frame_avatar_gold),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.mascot_arnoob),
            contentDescription = "أرنوب",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size * 0.68f)
        )
    }
}

@Composable
fun StarPillHud(
    stars: Int,
    gems: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(AppColors.OnSurface.copy(alpha = 0.72f))
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Image(
                painter = painterResource(id = R.drawable.ic_star_gold_3d),
                contentDescription = "نجوم",
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stars.toString(),
                color = AppColors.GoldStar,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Image(
                painter = painterResource(id = R.drawable.ic_gems_magic_3d),
                contentDescription = "جواهر",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = gems.toString(),
                color = AppColors.SkyBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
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

@Composable
fun TitleBanner3D(
    text: String,
    modifier: Modifier = Modifier,
    bgColor: Color = AppColors.GoldStar,
    borderColor: Color = AppColors.GoldDark,
    textColor: Color = AppColors.OnGoldStar
) {
    Box(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(borderColor)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = textColor,
            maxLines = 1
        )
    }
}
