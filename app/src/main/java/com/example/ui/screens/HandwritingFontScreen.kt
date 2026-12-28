package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.graphics.HandwrittenText
import com.example.models.ClockFontChoice
import com.example.models.GlyphStroke
import com.example.models.StrokePoint
import com.example.ui.PrismLockViewModel
import com.example.ui.components.GlassChip
import com.example.ui.theme.LocalMoodTheme

private enum class GlyphGroup(val label: String, val chars: List<Char>) {
    CLOCK("Clock 0-9:", listOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':')),
    UPPER("A - Z", ('A'..'Z').toList()),
    LOWER("a - z", ('a'..'z').toList())
}

@Composable
fun HandwritingFontScreen(
    viewModel: PrismLockViewModel,
    onBack: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    val savedGlyphs by viewModel.handwritingGlyphs.collectAsStateWithLifecycle()

    var activeGroup by remember { mutableStateOf(GlyphGroup.CLOCK) }
    var activeChar by remember { mutableStateOf('0') }
    var strokeThickness by remember { mutableFloatStateOf(0.085f) }
    var testText by remember { mutableStateOf("10:42") }

    val strokes = remember { mutableStateListOf<GlyphStroke>() }
    var currentPoints by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }

    LaunchedEffect(activeChar, savedGlyphs) {
        strokes.clear()
        savedGlyphs[activeChar]?.let { strokes.addAll(it) }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(mood.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(top = statusPadding + 8.dp, bottom = navPadding + 28.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("handwriting_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = mood.onSurface)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Handwriting Font", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface)
                    Text("${savedGlyphs.size} characters drawn · vector smooth Bézier", style = MaterialTheme.typography.bodyMedium, color = mood.onSurfaceMuted)
                }
                IconButton(onClick = { viewModel.clearAllGlyphs() }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all glyphs", tint = mood.onSurfaceMuted)
                }
            }

            // Character group tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GlyphGroup.entries) { grp ->
                    GlassChip(
                        label = grp.label,
                        selected = activeGroup == grp,
                        onClick = {
                            activeGroup = grp
                            activeChar = grp.chars.first()
                        }
                    )
                }
            }

            // Character selector strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activeGroup.chars) { ch ->
                    val isDrawn = savedGlyphs.containsKey(ch)
                    val isSelected = activeChar == ch
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected -> mood.primary
                            isDrawn -> mood.secondary.copy(alpha = 0.25f)
                            else -> mood.surfaceElevated
                        },
                        border = if (isDrawn && !isSelected) BorderStroke(1.dp, mood.secondary) else null,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { activeChar = ch }
                            .testTag("glyph_char_$ch")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ch.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) mood.background else mood.onSurface
                            )
                        }
                    }
                }
            }

            // Drawing pad with guide lines
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = mood.surface,
                border = BorderStroke(1.5.dp, mood.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().height(270.dp).testTag("handwriting_canvas")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = activeChar.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = MaterialTheme.typography.displayLarge.fontSize * 2.6f),
                        color = mood.onSurface.copy(alpha = 0.08f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(activeChar, strokeThickness) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val pt = StrokePoint(
                                            (offset.x / size.width).coerceIn(0f, 1f),
                                            (offset.y / size.height).coerceIn(0f, 1f)
                                        )
                                        currentPoints = listOf(pt)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pt = StrokePoint(
                                            (change.position.x / size.width).coerceIn(0f, 1f),
                                            (change.position.y / size.height).coerceIn(0f, 1f)
                                        )
                                        currentPoints = currentPoints + pt
                                    },
                                    onDragEnd = {
                                        if (currentPoints.isNotEmpty()) {
                                            strokes.add(GlyphStroke(currentPoints, strokeThickness))
                                            viewModel.saveGlyph(activeChar, strokes.toList())
                                        }
                                        currentPoints = emptyList()
                                    },
                                    onDragCancel = {
                                        currentPoints = emptyList()
                                    }
                                )
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val unit = minOf(w, h)
                        // Baseline & midline guides
                        val guideColor = mood.onSurfaceMuted.copy(alpha = 0.22f)
                        drawLine(guideColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 2f)
                        drawLine(guideColor, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 2f)
                        drawLine(mood.primary.copy(alpha = 0.35f), Offset(0f, h * 0.78f), Offset(w, h * 0.78f), strokeWidth = 3f)

                        val all = strokes.toList() + if (currentPoints.isNotEmpty()) {
                            listOf(GlyphStroke(currentPoints, strokeThickness))
                        } else emptyList()

                        for (s in all) {
                            val pts = s.points
                            if (pts.size == 1) {
                                drawCircle(
                                    color = mood.primary,
                                    radius = s.strokeWidth * unit * 0.5f,
                                    center = Offset(pts[0].x * w, pts[0].y * h)
                                )
                            } else if (pts.size > 1) {
                                val path = Path().apply {
                                    moveTo(pts[0].x * w, pts[0].y * h)
                                    for (i in 1 until pts.size) {
                                        val prev = pts[i - 1]
                                        val cur = pts[i]
                                        quadraticTo(
                                            prev.x * w, prev.y * h,
                                            (prev.x + cur.x) * 0.5f * w,
                                            (prev.y + cur.y) * 0.5f * h
                                        )
                                    }
                                    lineTo(pts.last().x * w, pts.last().y * h)
                                }
                                drawPath(
                                    path = path,
                                    color = mood.primary,
                                    style = Stroke(
                                        width = s.strokeWidth * unit,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }

                    // Canvas controls
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (strokes.isNotEmpty()) {
                                    strokes.removeAt(strokes.lastIndex)
                                    viewModel.saveGlyph(activeChar, strokes.toList())
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo stroke", tint = mood.onSurface)
                        }
                        IconButton(
                            onClick = {
                                strokes.clear()
                                viewModel.saveGlyph(activeChar, emptyList())
                            }
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear glyph", tint = mood.onSurface)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pen Weight", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Spacer(Modifier.width(12.dp))
                Slider(
                    value = strokeThickness,
                    onValueChange = { strokeThickness = it },
                    valueRange = 0.04f..0.16f,
                    modifier = Modifier.weight(1f)
                )
            }

            // Live font preview
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = mood.surface,
                border = BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Live Handwriting Preview", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
                    val clockChars = listOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', ':')
                    val drawnClockCount = clockChars.count { savedGlyphs.containsKey(it) }
                    Text(
                        text = "Clock digits drawn: $drawnClockCount / ${clockChars.size} (hybrid rendering shows every drawn glyph immediately)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (drawnClockCount == clockChars.size) mood.tertiary else mood.onSurfaceMuted
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .background(mood.surfaceElevated.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        HandwrittenText(
                            text = testText.ifBlank { "10:42" },
                            glyphs = savedGlyphs,
                            color = mood.primary,
                            charHeight = 46.dp,
                            fallbackStyle = MaterialTheme.typography.displayMedium
                        )
                    }
                    com.example.ui.components.StableOutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        label = "Type characters you drew to preview",
                        maxLength = 12,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = mood.surfaceElevated.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Honor MagicOS Note: Android does not allow third-party apps to replace the global OS system font. Your custom handwriting font works live on PrismLock Home Clocks, Lock Studio, and the PrismLock 3D Live Depth Wallpaper.",
                    style = MaterialTheme.typography.bodySmall,
                    color = mood.onSurfaceMuted,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        viewModel.updateClockConfig { it.copy(font = ClockFontChoice.HANDWRITING) }
                        viewModel.placeClockWidgetOnHome()
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("apply_font_home_clock"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use on Home")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.updateLockScreenConfig { it.copy(clockFont = ClockFontChoice.HANDWRITING) }
                        viewModel.openLiveDepthWallpaperPicker()
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("apply_font_lock_clock"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Use on Lock Live")
                }
            }
        }
    }
}
