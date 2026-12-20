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
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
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
import com.rihlat.huroof.core.ui.components.ChunkyButton3D
import com.rihlat.huroof.core.ui.components.ImageIconButton3D
import com.rihlat.huroof.core.ui.components.TitleBanner3D
import com.rihlat.huroof.core.ui.components.WorldScaffold
import kotlinx.coroutines.delay

/**
 * Matches Google Stitch prototype _41 (اللعب التفاعلي وتتبع رسم الحرف — رحلة الحروف).
 * Features real geometric stroke checkpoints, age-adaptive tolerance, glowing stars,
 * optional soft timer, quick letter switcher, and audio pronunciation.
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
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )
    val guideProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200),
            repeatMode = RepeatMode.Restart
        ),
        label = "ghost_hand_progress"
    )

    // Auto-speak instruction only when auto-read is enabled in Settings
    LaunchedEffect(activeLetter.id) {
        onAutoSpeak("تَتَبَّعِ النُّجُومَ لِتَكْتُبَ حَرْفَ ${activeLetter.nameAr}")
    }

    // Optional soft timer (never punishes or fails harshly!)
    LaunchedEffect(activeLetter.id, softTimerEnabled) {
        if (softTimerEnabled) {
            while (softSecondsLeft > 0) {
                delay(1_000L)
                softSecondsLeft -= 1
            }
            showEncouragementHint = true
        }
    }

    WorldScaffold(bgResId = R.drawable.bg_tracing_night) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Game Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_close_3d,
                    contentDescription = "إغلاق اللعبة",
                    onClick = onClose,
                    size = 50.dp
                )
                TitleBanner3D(
                    text = "المسار المضيء",
                    bgColor = AppColors.PurplePlay,
                    borderColor = AppColors.OnPurpleSoft,
                    textColor = Color.White
                )
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_audio_3d,
                    contentDescription = "استمع لصوت الحرف",
                    onClick = { onSpeak(activeLetter.vocalizedSpeech) },
                    size = 50.dp
                )
            }

            // Instruction Banner + Stage Letter Switcher
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.OnSurface.copy(alpha = 0.85f))
                        .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_arnoob),
                        contentDescription = "أرنوب",
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "تتبّع النجوم لتكتب حرف ${activeLetter.nameAr}!",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                // Quick Letter Switcher
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    stageLetters.take(5).forEach { letter ->
                        val selected = letter.id == activeLetter.id
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) AppColors.GoldDark else AppColors.Outline)
                                .clickable {
                                    activeLetter = letter
                                    paths.clear()
                                    currentStroke = emptyList()
                                    hitCheckpoints = emptySet()
                                }
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) AppColors.GoldStar else AppColors.OnSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter.glyph,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) AppColors.OnGoldStar else Color.White
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = softTimerEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.OnSurface.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (softSecondsLeft > 0)
                                "المؤقت اللطيف: ${TimerSafeguardEngine.formatMinutesSeconds(softSecondsLeft)}"
                            else "خذ وقتك يا بطل! ابدأ من النقطة ١",
                            color = if (softSecondsLeft > 10) AppColors.SkyBright else AppColors.GoldStar,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Interactive Tracing Canvas Zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.frame_tracing_glow),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize(0.80f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(AppColors.NightCanvas.copy(alpha = 0.92f))
                ) {
                    // Giant faded letter guide behind canvas
                    Text(
                        text = activeLetter.glyph,
                        fontSize = 175.sp,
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

                        // Writing baseline guides
                        drawLine(
                            color = AppColors.SkyBright.copy(alpha = 0.25f),
                            start = Offset(w * 0.08f, h * 0.50f),
                            end = Offset(w * 0.92f, h * 0.50f),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                        )
                        drawLine(
                            color = AppColors.SkyBright.copy(alpha = 0.35f),
                            start = Offset(w * 0.08f, h * 0.72f),
                            end = Offset(w * 0.92f, h * 0.72f),
                            strokeWidth = 3.5f
                        )

                        // Draw dashed guide strokes + checkpoint stars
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
                                    color = AppColors.GoldStar.copy(alpha = 0.6f),
                                    style = Stroke(
                                        width = 14f,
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
                                    // Pulsing glowing ring guiding exact next point in Arabic stroke order
                                    drawCircle(
                                        color = AppColors.OrangeBright.copy(alpha = 0.42f),
                                        radius = baseRadius * guidePulse * 1.25f,
                                        center = Offset(pt.x * w, pt.y * h)
                                    )
                                }
                                drawCircle(
                                    color = when {
                                        hit -> AppColors.MintJoy
                                        isNextTarget -> AppColors.OrangePop
                                        else -> AppColors.GoldStar.copy(alpha = 0.72f)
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

                        // Animated Ghost Guide orb traveling along the active stroke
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
                            drawCircle(
                                color = Color.White.copy(alpha = 0.35f),
                                radius = 26f,
                                center = Offset(gx, gy)
                            )
                            drawCircle(
                                color = AppColors.SkyBright.copy(alpha = 0.90f),
                                radius = 12f,
                                center = Offset(gx, gy)
                            )
                        }

                        // Draw child's glowing finger strokes
                        val allStrokes = if (currentStroke.isNotEmpty()) paths + listOf(currentStroke) else paths
                        allStrokes.forEach { pts ->
                            if (pts.size == 1) {
                                drawCircle(
                                    color = AppColors.SkyBright,
                                    radius = 18f,
                                    center = Offset(pts[0].x * w, pts[0].y * h)
                                )
                            } else if (pts.size >= 2) {
                                val userPath = Path().apply {
                                    moveTo(pts.first().x * w, pts.first().y * h)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].x * w, pts[i].y * h)
                                    }
                                }
                                drawPath(
                                    path = userPath,
                                    color = AppColors.SkyBright.copy(alpha = 0.35f),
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

                    // Helper Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.GoldStar)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (evaluation.isComplete) "ممتاز! اضغط أضئ النجوم" else "ابدأ من النقطة الحمراء",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.OnGoldStar
                        )
                    }
                }
            }

            // Progress Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { evaluation.coverageRatio.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AppColors.GoldStar,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (showEncouragementHint) "رائع! أكمل النقاط الذهبية لتُضيء النجوم"
                    else "التقدم: ${(evaluation.coverageRatio * 100).toInt()}%",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom Action Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageIconButton3D(
                    drawableRes = R.drawable.ic_btn_retry_3d,
                    contentDescription = "مسح الرسم وإعادة المحاولة",
                    onClick = {
                        paths.clear()
                        currentStroke = emptyList()
                        hitCheckpoints = emptySet()
                    },
                    size = 62.dp
                )

                ChunkyButton3D(
                    text = "أضئ النجوم!",
                    onClick = {
                        onComplete(activeLetter, evaluation.starsEarned)
                    },
                    enabled = hitCheckpoints.isNotEmpty() || paths.isNotEmpty(),
                    containerColor = AppColors.GoldStar,
                    bevelColor = AppColors.GoldDark,
                    contentColor = AppColors.OnGoldStar,
                    height = 60.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
