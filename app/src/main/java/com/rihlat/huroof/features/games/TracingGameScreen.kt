package com.rihlat.huroof.features.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rihlat.huroof.R
import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import com.rihlat.huroof.core.engines.TracingEngine
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.StrokePoint
import com.rihlat.huroof.core.theme.AppColors
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Pixel-faithful Tracing game matching Google Stitch reference `nano_banana_4`!
 * Uses: clean night forest `_6`, banner `3d_32`, glowing blue frame `3d_35`,
 * close `3d_13`, speaker `3d_23`, retry `3d_34`, real button `3d_33` (أضئ النجوم!).
 */
@Composable
fun TracingGameScreen(
    stageLetters: List<ArabicLetter>,
    initialLetterId: String,
    ageGroup: AgeGroup,
    softTimerEnabled: Boolean,
    onClose: () -> Unit,
    onAutoSpeak: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStarChime: (Int) -> Unit,
    onComplete: (letter: ArabicLetter, starsEarned: Int) -> Unit
) {
    var activeLetter by remember(initialLetterId) {
        mutableStateOf(
            stageLetters.firstOrNull { it.id == initialLetterId }
                ?: CurriculumData.letterById(initialLetterId)
        )
    }

    val paths = remember(activeLetter.id) { mutableStateListOf<List<StrokePoint>>() }
    var currentStroke by remember(activeLetter.id) { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var hitCheckpoints by remember(activeLetter.id) { mutableStateOf(emptySet<Pair<Int, Int>>()) }
    var softSecondsLeft by remember(activeLetter.id, softTimerEnabled) {
        mutableIntStateOf(TimerSafeguardEngine.SOFT_GAME_TIMER_SECONDS)
    }
    var showEncouragementHint by remember(activeLetter.id) { mutableStateOf(false) }

    val evaluation = remember(activeLetter, hitCheckpoints) {
        TracingEngine.evaluate(activeLetter, hitCheckpoints)
    }

    val pulseTransition = rememberInfiniteTransition(label = "guide_pulse")
    val guidePulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulse_radius"
    )
    val guideProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Restart),
        label = "ghost_hand_progress"
    )

    LaunchedEffect(activeLetter.id) {
        onAutoSpeak("تَتَبَّعِ النُّجُومَ لِتَكْتُبَ حَرْفَ ${activeLetter.nameAr}")
    }

    LaunchedEffect(activeLetter.id, softTimerEnabled) {
        if (softTimerEnabled) {
            while (softSecondsLeft > 0) {
                delay(1_000L)
                softSecondsLeft -= 1
            }
            showEncouragementHint = true
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_ref_tracing_night) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: real 3D close + banner `3d_32` + real speaker `3d_23`
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_close_blue,
                    contentDescription = "إغلاق اللعبة",
                    onClick = onClose,
                    size = 52.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_banner_tracing),
                    contentDescription = "المسار المضيء",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(54.dp).weight(1f).padding(horizontal = 6.dp)
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_speaker_gold,
                    contentDescription = "استمع لصوت الحرف",
                    onClick = { onSpeak(activeLetter.vocalizedSpeech) },
                    size = 52.dp
                )
            }

            // Instruction + quick letter switcher using real 3D square tiles!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تتبّع النجوم لتكتب حرف ${activeLetter.nameAr}!",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    stageLetters.take(5).forEach { letter ->
                        val selected = letter.id == activeLetter.id
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clickable {
                                    activeLetter = letter
                                    paths.clear()
                                    currentStroke = emptyList()
                                    hitCheckpoints = emptySet()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (selected) R.drawable.ui_tile_gold else R.drawable.ui_tile_mint
                                ),
                                contentDescription = letter.nameAr,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = letter.glyph,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) AppColors.OnGoldStar else AppColors.OnMintSoft
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = softTimerEnabled) {
                    Text(
                        text = if (softSecondsLeft > 0)
                            "المؤقت: ${TimerSafeguardEngine.formatMinutesSeconds(softSecondsLeft)}"
                        else "خذ وقتك يا بطل!",
                        color = AppColors.GoldStar,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Real Glowing Night Tracing Frame (3d_35!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ui_frame_night_glow),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize(0.84f)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Text(
                        text = activeLetter.glyph,
                        fontSize = 180.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.GoldStar.copy(alpha = 0.14f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(activeLetter.id, ageGroup) {
                                detectTapGestures { offset ->
                                    val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                    val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                    val nextHit = TracingEngine.hitTest(
                                        activeLetter, StrokePoint(nx, ny), hitCheckpoints, ageGroup
                                    )
                                    if (nextHit.size > hitCheckpoints.size) {
                                        hitCheckpoints = nextHit
                                        onStarChime((nextHit.size % 3) + 1)
                                    }
                                    paths.add(listOf(StrokePoint(nx, ny)))
                                }
                            }
                            .pointerInput(activeLetter.id, ageGroup) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val pt = StrokePoint(
                                            (offset.x / size.width).coerceIn(0f, 1f),
                                            (offset.y / size.height).coerceIn(0f, 1f)
                                        )
                                        currentStroke = listOf(pt)
                                        val nextHit = TracingEngine.hitTest(
                                            activeLetter, pt, hitCheckpoints, ageGroup
                                        )
                                        if (nextHit.size > hitCheckpoints.size) {
                                            hitCheckpoints = nextHit
                                            onStarChime(1)
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pt = StrokePoint(
                                            (change.position.x / size.width).coerceIn(0f, 1f),
                                            (change.position.y / size.height).coerceIn(0f, 1f)
                                        )
                                        currentStroke = currentStroke + pt
                                        val nextHit = TracingEngine.hitTest(
                                            activeLetter, pt, hitCheckpoints, ageGroup
                                        )
                                        if (nextHit.size > hitCheckpoints.size) {
                                            hitCheckpoints = nextHit
                                            onStarChime((nextHit.size % 3) + 1)
                                        }
                                    },
                                    onDragEnd = {
                                        if (currentStroke.isNotEmpty()) {
                                            paths.add(currentStroke)
                                            currentStroke = emptyList()
                                        }
                                    }
                                )
                            }
                    ) {
                        val w = size.width
                        val h = size.height

                        activeLetter.strokes.forEachIndexed { sIdx, stroke ->
                            if (!stroke.isDot && stroke.points.size >= 2) {
                                val guidePath = Path().apply {
                                    moveTo(stroke.points.first().x * w, stroke.points.first().y * h)
                                    for (i in 1 until stroke.points.size) {
                                        lineTo(stroke.points[i].x * w, stroke.points[i].y * h)
                                    }
                                }
                                drawPath(
                                    path = guidePath,
                                    color = AppColors.GoldStar.copy(alpha = 0.72f),
                                    style = Stroke(
                                        width = 16f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                                    )
                                )
                            }

                            stroke.points.forEachIndexed { pIdx, pt ->
                                val key = sIdx to pIdx
                                val hit = key in hitCheckpoints
                                val isNextTarget = key == evaluation.nextTargetKey
                                val baseRadius = if (stroke.isDot) 20f else if (isNextTarget) 22f else 12f
                                if (isNextTarget) {
                                    drawCircle(
                                        color = AppColors.OrangeBright.copy(alpha = 0.45f),
                                        radius = baseRadius * guidePulse * 1.25f,
                                        center = Offset(pt.x * w, pt.y * h)
                                    )
                                }
                                drawCircle(
                                    color = when {
                                        hit -> AppColors.MintJoy
                                        isNextTarget -> AppColors.OrangePop
                                        else -> AppColors.GoldStar.copy(alpha = 0.75f)
                                    },
                                    radius = baseRadius,
                                    center = Offset(pt.x * w, pt.y * h)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = baseRadius,
                                    center = Offset(pt.x * w, pt.y * h),
                                    style = Stroke(width = if (isNextTarget) 4.5f else 2.2f)
                                )
                            }
                        }

                        // Ghost guide orb
                        val activeStrokeIdx = evaluation.nextTargetKey?.first
                        val activeStroke = activeStrokeIdx?.let { activeLetter.strokes.getOrNull(it) }
                        if (activeStroke != null && !activeStroke.isDot && activeStroke.points.size >= 2) {
                            val segments = activeStroke.points.size - 1
                            val scaled = (guideProgress * segments).coerceIn(0f, segments.toFloat())
                            val segIdx = scaled.toInt().coerceAtMost(segments - 1)
                            val frac = scaled - segIdx
                            val p0 = activeStroke.points[segIdx]
                            val p1 = activeStroke.points[segIdx + 1]
                            val gx = (p0.x + (p1.x - p0.x) * frac) * w
                            val gy = (p0.y + (p1.y - p0.y) * frac) * h
                            drawCircle(Color.White.copy(alpha = 0.35f), 26f, Offset(gx, gy))
                            drawCircle(AppColors.SkyBright.copy(alpha = 0.90f), 12f, Offset(gx, gy))
                        }

                        val allStrokes = if (currentStroke.isNotEmpty()) paths + listOf(currentStroke) else paths
                        allStrokes.forEach { pts ->
                            if (pts.size == 1) {
                                drawCircle(AppColors.SkyBright, 18f, Offset(pts[0].x * w, pts[0].y * h))
                            } else if (pts.size >= 2) {
                                val userPath = Path().apply {
                                    moveTo(pts.first().x * w, pts.first().y * h)
                                    for (i in 1 until pts.size) lineTo(pts[i].x * w, pts[i].y * h)
                                }
                                drawPath(
                                    path = userPath,
                                    color = AppColors.SkyBright.copy(alpha = 0.38f),
                                    style = Stroke(width = 36f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = userPath,
                                    color = Color(0xFFFEF08A),
                                    style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { evaluation.coverageRatio.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AppColors.GoldStar,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (showEncouragementHint) "أكمل النقاط المضيئة!"
                    else "التقدم: ${(evaluation.coverageRatio * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom: real retry button `3d_34` + real golden Arabic button `3d_33` (أضئ النجوم!)
            val ready = hitCheckpoints.isNotEmpty() || paths.isNotEmpty()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ui_btn_retry_blue,
                    contentDescription = "مسح وإعادة",
                    onClick = {
                        paths.clear()
                        currentStroke = emptyList()
                        hitCheckpoints = emptySet()
                    },
                    size = 64.dp
                )
                Image(
                    painter = painterResource(id = R.drawable.ui_btn_light_stars),
                    contentDescription = "أضئ النجوم!",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .alpha(if (ready) 1f else 0.55f)
                        .clickable(enabled = ready) {
                            onComplete(activeLetter, evaluation.starsEarned)
                        }
                )
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}
