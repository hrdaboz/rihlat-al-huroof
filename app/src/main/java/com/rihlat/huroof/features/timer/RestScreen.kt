package com.rihlat.huroof.features.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ArnoobBadge
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.WoodPanel3D
import com.rihlat.huroof.core.ui.components.WorldScaffold

@Composable
fun RestScreen(
    childName: String,
    onRequestMoreTime: () -> Unit,
    onSwitchChild: () -> Unit
) {
    WorldScaffold(bgResId = R.drawable.bg_tracing_night) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WoodPanel3D(contentPadding = PaddingValues(24.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArnoobBadge(size = 96.dp, ringColor = AppColors.PurplePlay)
                    Text(
                        text = "أحسنت اليوم يا $childName!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = AppColors.OnGoldStar,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "حان وقت راحة العيون وأرنوب أيضًا يريد أن يرتاح. نلتقي غدًا لمغامرة جديدة مع الحروف!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    ChunkyButton3D(
                        text = "تبديل الطفل",
                        onClick = onSwitchChild,
                        containerColor = AppColors.SkyBright,
                        bevelColor = AppColors.Primary,
                        contentColor = AppColors.OnSkyBright,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ChunkyButton3D(
                        text = "إضافة +١٠ دقائق (للوالد)",
                        onClick = onRequestMoreTime,
                        containerColor = AppColors.PurplePlay,
                        bevelColor = AppColors.OnPurpleSoft,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
