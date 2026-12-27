package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SensitivityProfile
import com.example.ui.MainViewModel
import com.example.ui.components.ComplianceBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalShvColors
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun HeadshotScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Profiles", "Aim Drill", "Drag Guide")

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_headshot_banner)
    } else null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_headshot_banner,
                    contentDescription = "Headshot smooth training banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEB07090D), Color(0xA607090D), Color(0x4007090D))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        NeonPillBadge("Manual Training", primary, icon = Icons.Default.TrackChanges)
                        Text(
                            text = "HEADSHOT SMOOTH LAB",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Sensitivity presets, drag guides & reflex timer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selectedTab == idx) primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("aim_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> SensitivityProfilesTab(
                    profiles = profiles,
                    activeProfileId = prefs.activeProfileId,
                    onSelectProfile = { viewModel.selectActiveProfile(it) },
                    onSaveProfile = { profile, isUpdate -> viewModel.saveSensitivityProfile(profile, isUpdate) },
                    onDeleteProfile = { viewModel.deleteSensitivityProfile(it) }
                )
                1 -> ManualAimDrillTab(
                    bestScore = prefs.bestAimScore,
                    bestReactionMs = prefs.bestReactionMs,
                    hapticsEnabled = prefs.hapticsEnabled,
                    onFinishDrill = { score, avgReact -> viewModel.recordAimDrill(score, avgReact) }
                )
                2 -> DragGuideTab(secondary = secondary)
            }
        }
    }
}

@Composable
private fun SensitivityProfilesTab(
    profiles: List<SensitivityProfile>,
    activeProfileId: Int,
    onSelectProfile: (Int) -> Unit,
    onSaveProfile: (SensitivityProfile, Boolean) -> Unit,
    onDeleteProfile: (SensitivityProfile) -> Unit
) {
    val context = LocalContext.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

    val activeProfile = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()

    var general by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.general ?: 148).toFloat()) }
    var redDot by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.redDot ?: 132).toFloat()) }
    var scope2x by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.scope2x ?: 114).toFloat()) }
    var scope4x by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.scope4x ?: 98).toFloat()) }
    var sniper by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.sniperScope ?: 64).toFloat()) }
    var freeLook by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.freeLook ?: 105).toFloat()) }
    var fireBtn by remember(activeProfile?.id) { mutableFloatStateOf((activeProfile?.fireButtonSize ?: 52).toFloat()) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newTier by remember { mutableStateOf("Custom") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Sensitivity Presets",
                subtitle = "${profiles.size} saved locally",
                trailing = {
                    TextButton(
                        onClick = {
                            newName = ""
                            newTier = "Custom"
                            showSaveDialog = true
                        },
                        modifier = Modifier.testTag("new_sensitivity_button")
                    ) {
                        Icon(Icons.Default.Add, null, tint = primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save New", color = primary)
                    }
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(profiles, key = { it.id }) { profile ->
                    val selected = activeProfile?.id == profile.id
                    Column(
                        modifier = Modifier
                            .width(154.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) primary.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (selected) primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectProfile(profile.id) }
                            .padding(12.dp)
                            .testTag("preset_card_${profile.id}"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonPillBadge(
                                text = if (profile.isBuiltIn) "Preset" else "Custom",
                                color = if (profile.isBuiltIn) secondary else primary
                            )
                            if (!profile.isBuiltIn) {
                                IconButton(
                                    onClick = { onDeleteProfile(profile) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete preset",
                                        tint = ext.critical,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.deviceTier} • Gen ${profile.general}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                borderColor = primary.copy(alpha = 0.3f),
                accentStripColor = primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = activeProfile?.name ?: "Active Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "DPI Note: ${activeProfile?.dpiNote ?: "Default"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val summary = buildString {
                                append("SHV FF Smooth Sensitivity (${activeProfile?.name ?: "Custom"})\n")
                                append("General: ${general.roundToInt()} | Red Dot: ${redDot.roundToInt()}\n")
                                append("2X Scope: ${scope2x.roundToInt()} | 4X Scope: ${scope4x.roundToInt()}\n")
                                append("Sniper: ${sniper.roundToInt()} | Free Look: ${freeLook.roundToInt()}\n")
                                append("Fire Button Size: ${fireBtn.roundToInt()}%")
                            }
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("FF Sensitivity", summary))
                            Toast.makeText(context, "Sensitivity values copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_sensitivity_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy sensitivity", tint = secondary)
                    }
                }

                Spacer(Modifier.height(10.dp))
                SensitivitySlider("General", general, 0f..200f, primary) { general = it }
                SensitivitySlider("Red Dot", redDot, 0f..200f, primary) { redDot = it }
                SensitivitySlider("2X Scope", scope2x, 0f..200f, secondary) { scope2x = it }
                SensitivitySlider("4X Scope", scope4x, 0f..200f, secondary) { scope4x = it }
                SensitivitySlider("Sniper Scope", sniper, 0f..200f, primary) { sniper = it }
                SensitivitySlider("Free Look", freeLook, 0f..200f, secondary) { freeLook = it }
                SensitivitySlider("Fire Button Size (%)", fireBtn, 30f..80f, primary) { fireBtn = it }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeProfile != null && !activeProfile.isBuiltIn) {
                        Button(
                            onClick = {
                                onSaveProfile(
                                    activeProfile.copy(
                                        general = general.roundToInt(),
                                        redDot = redDot.roundToInt(),
                                        scope2x = scope2x.roundToInt(),
                                        scope4x = scope4x.roundToInt(),
                                        sniperScope = sniper.roundToInt(),
                                        freeLook = freeLook.roundToInt(),
                                        fireButtonSize = fireBtn.roundToInt()
                                    ),
                                    true
                                )
                                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_profile_button")
                        ) {
                            Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Update")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            newName = "${activeProfile?.name ?: "Custom"} Copy"
                            newTier = activeProfile?.deviceTier ?: "Custom"
                            showSaveDialog = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_as_new_profile_button")
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Preset")
                    }
                }
            }
        }

        item {
            ComplianceBanner(text = stringResource(R.string.disclaimer_manual_aim))
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Save Custom Sensitivity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Profile name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = newTier,
                        onValueChange = { newTier = it },
                        label = { Text("Device / Refresh tier") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newName.trim().ifEmpty { "My Custom Preset" }
                        onSaveProfile(
                            SensitivityProfile(
                                name = trimmed,
                                deviceTier = newTier.trim().ifEmpty { "Custom" },
                                general = general.roundToInt(),
                                redDot = redDot.roundToInt(),
                                scope2x = scope2x.roundToInt(),
                                scope4x = scope4x.roundToInt(),
                                sniperScope = sniper.roundToInt(),
                                freeLook = freeLook.roundToInt(),
                                fireButtonSize = fireBtn.roundToInt(),
                                isBuiltIn = false
                            ),
                            false
                        )
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_profile_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SensitivitySlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${value.roundToInt()}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    color = accent
                )
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun ManualAimDrillTab(
    bestScore: Int,
    bestReactionMs: Int,
    hapticsEnabled: Boolean,
    onFinishDrill: (score: Int, avgReactionMs: Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val ext = LocalShvColors.current

    var durationSec by remember { mutableIntStateOf(30) }
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var hits by remember { mutableIntStateOf(0) }
    var headHits by remember { mutableIntStateOf(0) }
    var shots by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var lastHitLabel by remember { mutableStateOf("Tap START to begin") }
    var lastReactionMs by remember { mutableIntStateOf(0) }
    var reactionSum by remember { mutableLongStateOf(0L) }
    var targetSpawnMs by remember { mutableLongStateOf(0L) }
    var targetNorm by remember { mutableStateOf(Offset(0.5f, 0.45f)) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }
    var lastTapFeedback by remember { mutableStateOf<Pair<Offset, Color>?>(null) }

    fun spawnNextTarget() {
        val nx = 0.16f + Random.nextFloat() * 0.68f
        val ny = 0.18f + Random.nextFloat() * 0.58f
        targetNorm = Offset(nx, ny)
        targetSpawnMs = System.currentTimeMillis()
    }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        score = 0
        hits = 0
        headHits = 0
        shots = 0
        streak = 0
        reactionSum = 0L
        lastReactionMs = 0
        timeLeft = durationSec
        lastHitLabel = "Tap the green head ring!"
        spawnNextTarget()

        while (timeLeft > 0 && running) {
            delay(1000L)
            timeLeft--
        }
        if (running) {
            running = false
            val avg = if (hits > 0) (reactionSum / hits).toInt() else 0
            lastHitLabel = "Drill complete! Score $score"
            onFinishDrill(score, avg)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60).forEach { sec ->
                        FilterChip(
                            selected = durationSec == sec,
                            onClick = { if (!running) { durationSec = sec; timeLeft = sec } },
                            label = { Text("${sec}s") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary.copy(alpha = 0.2f),
                                selectedLabelColor = primary
                            )
                        )
                    }
                }
                Button(
                    onClick = { running = !running },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (running) ext.critical else primary
                    ),
                    modifier = Modifier.testTag("start_aim_drill_button")
                ) {
                    Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (running) "Stop" else "Start")
                }
            }
        }

        // Live Drill Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStat("TIME", "${timeLeft}s", secondary, Modifier.weight(1f))
                MiniStat("SCORE", "$score", primary, Modifier.weight(1f))
                MiniStat("STREAK", "${streak}x", if (streak >= 3) primary else secondary, Modifier.weight(1f))
                val acc = if (shots > 0) (hits * 100 / shots) else 0
                MiniStat("ACC", "$acc%", secondary, Modifier.weight(1f))
            }
        }

        // Interactive Manual Aim Target Range
        item {
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF06080C))
                    .border(
                        1.5.dp,
                        if (running) primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(22.dp)
                    )
                    .onSizeChanged { arenaSize = it }
                    .pointerInput(running, targetNorm, arenaSize) {
                        detectTapGestures { tap ->
                            if (!running || arenaSize.width == 0) return@detectTapGestures
                            shots++
                            val tx = targetNorm.x * arenaSize.width
                            val ty = targetNorm.y * arenaSize.height
                            val headCenter = Offset(tx, ty)
                            val bodyCenter = Offset(tx, ty + 30.dp.toPx())
                            val headDist = hypot(tap.x - headCenter.x, tap.y - headCenter.y)
                            val bodyDist = hypot(tap.x - bodyCenter.x, tap.y - bodyCenter.y)
                            val headRadius = 24.dp.toPx()
                            val bodyRadius = 32.dp.toPx()
                            val rt = (System.currentTimeMillis() - targetSpawnMs).coerceAtLeast(1L)

                            when {
                                headDist <= headRadius -> {
                                    hits++
                                    headHits++
                                    streak++
                                    score += 100 + (streak * 10).coerceAtMost(50)
                                    lastReactionMs = rt.toInt()
                                    reactionSum += rt
                                    lastHitLabel = "HEADSHOT! ${rt}ms"
                                    lastTapFeedback = tap to primary
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    spawnNextTarget()
                                }
                                bodyDist <= bodyRadius -> {
                                    hits++
                                    streak++
                                    score += 40
                                    lastReactionMs = rt.toInt()
                                    reactionSum += rt
                                    lastHitLabel = "Body hit (+40) • Aim slightly higher"
                                    lastTapFeedback = tap to secondary
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    spawnNextTarget()
                                }
                                else -> {
                                    streak = 0
                                    lastHitLabel = "Miss • Focus center ring"
                                    lastTapFeedback = tap to ext.critical
                                }
                            }
                        }
                    }
                    .testTag("aim_drill_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 44.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }

                    if (running) {
                        val tx = targetNorm.x * size.width
                        val ty = targetNorm.y * size.height
                        // Lower body zone silhouette
                        drawCircle(
                            color = secondary.copy(alpha = 0.22f),
                            radius = 28.dp.toPx(),
                            center = Offset(tx, ty + 30.dp.toPx())
                        )
                        drawCircle(
                            color = secondary.copy(alpha = 0.7f),
                            radius = 28.dp.toPx(),
                            center = Offset(tx, ty + 30.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        // Head zone glowing target ring
                        drawCircle(
                            color = primary.copy(alpha = 0.24f),
                            radius = 22.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                        drawCircle(
                            color = primary,
                            radius = 22.dp.toPx(),
                            center = Offset(tx, ty),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                    }

                    lastTapFeedback?.let { (pt, color) ->
                        drawCircle(color = color.copy(alpha = 0.45f), radius = 14.dp.toPx(), center = pt)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xCC0A0E14))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lastHitLabel,
                        style = MaterialTheme.typography.labelMedium.copy(color = primary)
                    )
                }
            }
        }

        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("PERSONAL BEST", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "$bestScore pts",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily, color = primary)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("HEAD HITS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "$headHits / $hits",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily, color = secondary)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BEST REACTION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (bestReactionMs > 0) "${bestReactionMs}ms" else "--",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily, color = primary)
                        )
                    }
                }
                if (lastReactionMs > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Last target reaction: ${lastReactionMs}ms",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            ComplianceBanner(text = stringResource(R.string.disclaimer_manual_aim))
        }
    }
}

@Composable
private fun DragGuideTab(secondary: Color) {
    val primary = MaterialTheme.colorScheme.primary
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = secondary.copy(alpha = 0.35f), accentStripColor = secondary) {
                Text(
                    text = "MANUAL DRAG-CONTROL CURVES",
                    style = MaterialTheme.typography.labelLarge,
                    color = secondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Use a smooth upward acceleration instead of a jerky flick. Match curve shape to opponent distance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DragCurveCard("Straight Drag", "Mid / Long Range", primary, isJCurve = false, modifier = Modifier.weight(1f))
                    DragCurveCard("J-Curve Drag", "Close Range Rush", secondary, isJCurve = true, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            GuideExerciseCard(
                step = "01",
                title = "Chest-Level Crosshair Pre-Aim",
                body = "Keep your idle crosshair at upper-chest height while moving. Shorter upward drag distance gives steadier accuracy across repeated fights.",
                accent = primary
            )
        }
        item {
            GuideExerciseCard(
                step = "02",
                title = "Controlled Speed Ramp (Training Grounds)",
                body = "Start slow for 10 taps on the stationary dummy, then increase drag speed only when your crosshair lands consistently above the collar.",
                accent = secondary
            )
        }
        item {
            GuideExerciseCard(
                step = "03",
                title = "Lower Fire Button Placement",
                body = "Positioning the fire button slightly lower on the right side provides extra thumb travel room before running out of screen space.",
                accent = primary
            )
        }
        item {
            GuideExerciseCard(
                step = "04",
                title = "Consistent Reset Rhythm",
                body = "Lift your thumb briefly after 3–5 shots or switch weapons cleanly so your grip returns to the center of the fire button every round.",
                accent = secondary
            )
        }
        item {
            ComplianceBanner(text = stringResource(R.string.disclaimer_manual_aim))
        }
    }
}

@Composable
private fun DragCurveCard(
    title: String,
    subtitle: String,
    color: Color,
    isJCurve: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF06080C))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val w = size.width
            val h = size.height
            val start = Offset(w * 0.5f, h * 0.85f)
            val end = Offset(w * 0.5f, h * 0.16f)

            val path = Path().apply {
                moveTo(start.x, start.y)
                if (isJCurve) {
                    cubicTo(w * 0.82f, h * 0.78f, w * 0.75f, h * 0.4f, end.x, end.y)
                } else {
                    lineTo(end.x, end.y)
                }
            }
            drawPath(path, color = color, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(color = color.copy(alpha = 0.35f), radius = 12.dp.toPx(), center = start)
            drawCircle(color = color, radius = 5.dp.toPx(), center = start)
            // Arrow head
            drawLine(color, end, Offset(end.x - 8.dp.toPx(), end.y + 10.dp.toPx()), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color, end, Offset(end.x + 8.dp.toPx(), end.y + 10.dp.toPx()), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun GuideExerciseCard(step: String, title: String, body: String, accent: Color) {
    GlassCard(borderColor = accent.copy(alpha = 0.24f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, color = accent)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
