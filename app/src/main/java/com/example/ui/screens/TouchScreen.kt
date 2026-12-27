package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.theme.MonoFontFamily
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TouchScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Multi-Touch", "Tap Lab", "Swipe", "Fire Pad")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOUCH ASSISTANT",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${telemetry.touchDeviceName} • ${telemetry.displayRefreshHz.roundToInt()} Hz display",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    NeonPillBadge(
                        text = "${telemetry.displayRefreshHz.roundToInt()}Hz",
                        color = secondary,
                        icon = Icons.Default.TouchApp
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = primary,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = primary
                    )
                },
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == idx) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("touch_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> MultiTouchLab()
                1 -> TapResponseLab()
                2 -> SwipeSmoothnessLab()
                3 -> CustomFireAreaLab(
                    savedPct = prefs.customFireButtonPct,
                    onSavePct = { viewModel.saveFireButtonPct(it) }
                )
            }
        }
    }
}

@Composable
private fun MultiTouchLab() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val pointerColors = listOf(primary, secondary, Color(0xFFFFB020), Color(0xFFFF4D6A), Color(0xFFA8FF3E))

    val activePointers = remember { mutableStateMapOf<PointerId, Offset>() }
    var peakTouches by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TouchMetricChip("ACTIVE FINGERS", "${activePointers.size}", primary, Modifier.weight(1f))
                TouchMetricChip("PEAK RECORDED", "$peakTouches", secondary, Modifier.weight(1f))
                OutlinedButton(
                    onClick = { peakTouches = 0 },
                    modifier = Modifier.testTag("reset_multitouch_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset peak count", modifier = Modifier.size(16.dp))
                }
            }
        }

        item {
            val grid = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF06080C))
                    .border(1.5.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            do {
                                val event = awaitPointerEvent()
                                val currentIds = mutableSetOf<PointerId>()
                                event.changes.forEach { change ->
                                    if (change.pressed) {
                                        currentIds.add(change.id)
                                        activePointers[change.id] = change.position
                                        change.consume()
                                    } else {
                                        activePointers.remove(change.id)
                                    }
                                }
                                activePointers.keys.retainAll(currentIds)
                                if (activePointers.size > peakTouches) peakTouches = activePointers.size
                            } while (event.changes.any { it.pressed })
                            activePointers.clear()
                        }
                    }
                    .testTag("multitouch_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 40.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                    activePointers.entries.forEachIndexed { idx, (_, pos) ->
                        val c = pointerColors[idx % pointerColors.size]
                        drawLine(c.copy(alpha = 0.35f), Offset(0f, pos.y), Offset(size.width, pos.y), 1.5f)
                        drawLine(c.copy(alpha = 0.35f), Offset(pos.x, 0f), Offset(pos.x, size.height), 1.5f)
                        drawCircle(c.copy(alpha = 0.2f), radius = 42.dp.toPx(), center = pos)
                        drawCircle(c, radius = 34.dp.toPx(), center = pos, style = Stroke(width = 3.dp.toPx()))
                        drawCircle(Color.White, radius = 5.dp.toPx(), center = pos)
                    }
                }
                if (activePointers.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Place 2–5+ fingers on this pad", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Test claw-grip multi-touch tracking", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            ComplianceBanner(text = stringResource(R.string.disclaimer_touch_hw))
        }
    }
}

@Composable
private fun TapResponseLab() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    var tapCount by remember { mutableIntStateOf(0) }
    var lastHoldMs by remember { mutableIntStateOf(0) }
    var lastIntervalMs by remember { mutableIntStateOf(0) }
    var lastDownMs by remember { mutableLongStateOf(0L) }
    var prevDownMs by remember { mutableLongStateOf(0L) }
    val intervals = remember { mutableStateListOf<Int>() }
    var lastRipple by remember { mutableStateOf<Offset?>(null) }

    val avgInterval = if (intervals.isNotEmpty()) intervals.average().roundToInt() else 0
    val jitterMs = if (intervals.size >= 2) {
        var s = 0
        for (i in 1 until intervals.size) s += abs(intervals[i] - intervals[i - 1])
        (s.toFloat() / (intervals.size - 1)).roundToInt()
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouchMetricChip("TAPS", "$tapCount", primary, Modifier.weight(1f))
                TouchMetricChip("HOLD", "${lastHoldMs}ms", secondary, Modifier.weight(1f))
                TouchMetricChip("AVG GAP", "${avgInterval}ms", primary, Modifier.weight(1f))
                TouchMetricChip("JITTER", "${jitterMs}ms", secondary, Modifier.weight(1f))
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(listOf(primary.copy(alpha = 0.14f), Color(0xFF06080C)))
                    )
                    .border(1.5.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val now = System.currentTimeMillis()
                            lastRipple = down.position
                            if (prevDownMs > 0L) {
                                val gap = (now - prevDownMs).toInt().coerceIn(1, 5000)
                                lastIntervalMs = gap
                                if (gap < 2000) {
                                    intervals.add(gap)
                                    if (intervals.size > 20) intervals.removeAt(0)
                                }
                            }
                            prevDownMs = now
                            lastDownMs = now
                            tapCount++
                            while (true) {
                                val ev = awaitPointerEvent()
                                if (ev.changes.none { it.pressed }) {
                                    lastHoldMs = (System.currentTimeMillis() - lastDownMs).toInt().coerceAtLeast(1)
                                    break
                                }
                            }
                        }
                    }
                    .testTag("tap_response_pad")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    lastRipple?.let { center ->
                        drawCircle(primary.copy(alpha = 0.25f), radius = 48.dp.toPx(), center = center)
                        drawCircle(primary, radius = 26.dp.toPx(), center = center, style = Stroke(width = 2.5.dp.toPx()))
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TAP RHYTHM PAD", style = MaterialTheme.typography.headlineMedium, color = primary)
                    Text(
                        text = if (lastIntervalMs > 0) "Last interval: ${lastIntervalMs}ms" else "Tap rapidly to measure consistency",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    tapCount = 0; lastHoldMs = 0; lastIntervalMs = 0; prevDownMs = 0L; intervals.clear(); lastRipple = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Tap Stats")
            }
        }

        item {
            GlassCard {
                Text("CALIBRATION GUIDANCE", style = MaterialTheme.typography.labelLarge, color = secondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Keep screen protectors clean and dry. Thick tempered glass or moisture causes missed taps and phantom jitter. Lower hold duration (< 90ms) helps fast tap-fire weapons.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SwipeSmoothnessLab() {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val points = remember { mutableStateListOf<Pair<Offset, Long>>() }
    var smoothness by remember { mutableIntStateOf(0) }
    var sampleRateHz by remember { mutableIntStateOf(0) }
    var peakSpeedPx by remember { mutableIntStateOf(0) }

    fun analyzeSwipe() {
        if (points.size < 4) return
        val dtTotalMs = (points.last().second - points.first().second).coerceAtLeast(1L)
        sampleRateHz = ((points.size * 1000f) / dtTotalMs).roundToInt().coerceIn(0, 480)
        var maxV = 0f
        var angleDiffSum = 0f
        var angleSamples = 0
        for (i in 1 until points.size) {
            val dx = points[i].first.x - points[i - 1].first.x
            val dy = points[i].first.y - points[i - 1].first.y
            val dt = (points[i].second - points[i - 1].second).coerceAtLeast(1L) / 1000f
            val v = hypot(dx, dy) / dt
            if (v > maxV) maxV = v
            if (i >= 2) {
                val dx0 = points[i - 1].first.x - points[i - 2].first.x
                val dy0 = points[i - 1].first.y - points[i - 2].first.y
                val a1 = atan2(dy0, dx0)
                val a2 = atan2(dy, dx)
                var diff = abs(a2 - a1)
                if (diff > Math.PI) diff = (2 * Math.PI - diff).toFloat()
                angleDiffSum += diff
                angleSamples++
            }
        }
        peakSpeedPx = maxV.roundToInt()
        val avgTurnRad = if (angleSamples > 0) angleDiffSum / angleSamples else 0f
        smoothness = (100 - (avgTurnRad * 65f)).roundToInt().coerceIn(15, 100)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouchMetricChip("SMOOTH", if (smoothness > 0) "$smoothness%" else "--", primary, Modifier.weight(1f))
                TouchMetricChip("SAMPLES", if (sampleRateHz > 0) "${sampleRateHz}Hz" else "--", secondary, Modifier.weight(1f))
                TouchMetricChip("SPEED", if (peakSpeedPx > 0) "$peakSpeedPx" else "--", primary, Modifier.weight(1f))
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF06080C))
                    .border(1.5.dp, secondary.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            points.clear()
                            points.add(down.position to System.currentTimeMillis())
                            do {
                                val ev = awaitPointerEvent()
                                ev.changes.firstOrNull { it.pressed }?.let { c ->
                                    points.add(c.position to System.currentTimeMillis())
                                    c.consume()
                                }
                            } while (ev.changes.any { it.pressed })
                            analyzeSwipe()
                        }
                    }
                    .testTag("swipe_smoothness_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (points.size >= 2) {
                        val path = Path().apply {
                            moveTo(points.first().first.x, points.first().first.y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].first.x, points[i].first.y)
                            }
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(listOf(secondary, primary)),
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        points.forEach { (pt, _) ->
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = 2.dp.toPx(), center = pt)
                        }
                    }
                }
                if (points.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Swipe diagonally or upward", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Visualize event smoothness & touch report rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            ComplianceBanner(text = stringResource(R.string.disclaimer_touch_hw))
        }
    }
}

@Composable
private fun CustomFireAreaLab(
    savedPct: Int,
    onSavePct: (Int) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val density = LocalDensity.current

    var btnPct by remember(savedPct) { mutableFloatStateOf(savedPct.toFloat()) }
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragEnd by remember { mutableStateOf<Offset?>(null) }
    var dragAngleDeg by remember { mutableIntStateOf(0) }
    var dragDistanceDp by remember { mutableIntStateOf(0) }
    var dragDurationMs by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TouchMetricChip("ANGLE", "${dragAngleDeg}°", primary, Modifier.weight(1f))
                TouchMetricChip("DIST", "${dragDistanceDp}dp", secondary, Modifier.weight(1f))
                TouchMetricChip("TIME", "${dragDurationMs}ms", primary, Modifier.weight(1f))
            }
        }

        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Practice Fire Button Size", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("${btnPct.roundToInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = primary))
                }
                Slider(
                    value = btnPct,
                    onValueChange = { btnPct = it },
                    onValueChangeFinished = { onSavePct(btnPct.roundToInt()) },
                    valueRange = 30f..80f,
                    colors = SliderDefaults.colors(thumbColor = primary, activeTrackColor = primary)
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF06080C))
                    .border(1.5.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startTime = System.currentTimeMillis()
                            dragStart = down.position
                            dragEnd = down.position
                            do {
                                val ev = awaitPointerEvent()
                                ev.changes.firstOrNull { it.pressed }?.let { c ->
                                    dragEnd = c.position
                                    c.consume()
                                }
                            } while (ev.changes.any { it.pressed })
                            val s = dragStart
                            val e = dragEnd
                            if (s != null && e != null) {
                                val dx = e.x - s.x
                                val dy = s.y - e.y // upward is positive
                                val distPx = hypot(dx, dy)
                                dragDistanceDp = with(density) { distPx.toDp().value.roundToInt() }
                                dragAngleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).roundToInt()
                                dragDurationMs = (System.currentTimeMillis() - startTime).toInt().coerceAtLeast(1)
                            }
                        }
                    }
                    .testTag("custom_fire_practice_area")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val btnRadius = ((btnPct / 100f) * 58f).dp.toPx()
                    val restCenter = Offset(size.width * 0.7f, size.height * 0.74f)
                    // Practice button outline
                    drawCircle(primary.copy(alpha = 0.14f), radius = btnRadius, center = restCenter)
                    drawCircle(primary.copy(alpha = 0.8f), radius = btnRadius, center = restCenter, style = Stroke(width = 2.5.dp.toPx()))
                    drawCircle(Color.White.copy(alpha = 0.6f), radius = 4.dp.toPx(), center = restCenter)

                    val s = dragStart
                    val e = dragEnd
                    if (s != null && e != null) {
                        drawLine(secondary, s, e, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(secondary, radius = 8.dp.toPx(), center = e)
                    }
                }
                Text(
                    text = "Press inside the ring & drag upward (90° = straight up)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun TouchMetricChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
