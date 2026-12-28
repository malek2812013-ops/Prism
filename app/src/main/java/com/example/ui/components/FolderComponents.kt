package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.models.LauncherFolder
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val FolderTintSwatches = listOf(
    0xFF38BDF8, 0xFF818CF8, 0xFF34D399, 0xFFF59E0B,
    0xFFFB7185, 0xFFE879F9, 0xFFFFFFFF, 0xFF0F172A
)

/**
 * Renders a customizable folder tile on the Home page or Dock.
 */
@Composable
fun FolderPageIcon(
    folder: LauncherFolder,
    allApps: List<InstalledApp>,
    packStyle: IconPackStyle,
    size: Dp,
    viewModel: PrismLockViewModel,
    modifier: Modifier = Modifier,
    uniformBacking: Boolean = false,
    uniformBgHex: Long = 0xFF18233B,
) {
    val mood = LocalMoodTheme.current
    val shape = iconShapeFor(folder.iconShape)
    val tint = Color(folder.tintHex)
    val apps = remember(folder.appPackages, allApps) {
        val map = allApps.associateBy { it.packageName }
        folder.appPackages.mapNotNull { map[it] }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = folder.tintAlpha.coerceIn(0.12f, 0.92f)))
            .border(1.dp, tint.copy(alpha = 0.55f), shape)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        when (folder.pageStyle) {
            FolderPageStyle.MINI_GRID -> {
                val preview = apps.take(4)
                val miniSize = (size - 18.dp) / 2f
                Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (i in 0..1) {
                            val app = preview.getOrNull(i)
                            if (app != null) {
                                AppIconTile(
                                    app = app,
                                    shapeType = folder.iconShape,
                                    packStyle = packStyle,
                                    size = miniSize,
                                    uniformBacking = uniformBacking,
                                    uniformBgHex = uniformBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            } else {
                                Box(Modifier.size(miniSize).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.14f)))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (i in 2..3) {
                            val app = preview.getOrNull(i)
                            if (app != null) {
                                AppIconTile(
                                    app = app,
                                    shapeType = folder.iconShape,
                                    packStyle = packStyle,
                                    size = miniSize,
                                    uniformBacking = uniformBacking,
                                    uniformBgHex = uniformBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                            } else {
                                Box(Modifier.size(miniSize).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.10f)))
                            }
                        }
                    }
                }
            }

            FolderPageStyle.STACKED -> {
                val preview = apps.take(3).reversed()
                if (preview.isEmpty()) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                } else {
                    preview.forEachIndexed { idx, app ->
                        val offset = ((idx - (preview.size - 1) / 2f) * 6f).dp
                        AppIconTile(
                            app = app,
                            shapeType = folder.iconShape,
                            packStyle = packStyle,
                            size = size * 0.56f,
                            uniformBacking = uniformBacking,
                            uniformBgHex = uniformBgHex,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) },
                            modifier = Modifier.offset(x = offset, y = -offset * 0.5f)
                        )
                    }
                }
            }

            FolderPageStyle.RING_PREVIEW -> {
                val preview = apps.take(5)
                val orbitR = (size.value * 0.28f).dp
                val dotSize = size * 0.27f
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(tint.copy(alpha = 0.9f)))
                    preview.forEachIndexed { idx, app ->
                        val ang = (2.0 * PI * idx / preview.size.coerceAtLeast(1)) - PI / 2.0
                        AppIconTile(
                            app = app,
                            shapeType = IconShapeType.CIRCLE,
                            packStyle = packStyle,
                            size = dotSize,
                            uniformBacking = uniformBacking,
                            uniformBgHex = uniformBgHex,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) },
                            modifier = Modifier.offset(
                                x = (orbitR.value * cos(ang)).dp,
                                y = (orbitR.value * sin(ang)).dp
                            )
                        )
                    }
                }
            }

            FolderPageStyle.MONO_BADGE -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = folder.name.take(1).uppercase().ifBlank { "F" },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = mood.onSurface
                    )
                    Text(
                        text = "${apps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tint
                    )
                }
            }
        }
    }
}

/**
 * Full-screen interactive folder popup supporting Normal Grid, 360° Ring, and 180° Half-Ring fan layouts!
 */
@Composable
fun FolderOverlay(
    folder: LauncherFolder,
    allApps: List<InstalledApp>,
    packStyle: IconPackStyle,
    viewModel: PrismLockViewModel,
    onDismiss: () -> Unit,
    onCustomize: () -> Unit,
    uniformBacking: Boolean = false,
    uniformBgHex: Long = 0xFF18233B,
) {
    val mood = LocalMoodTheme.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val apps = remember(folder.appPackages, allApps) {
        val map = allApps.associateBy { it.packageName }
        folder.appPackages.mapNotNull { map[it] }
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(folder.id) { revealed = true }
    BackHandler(onBack = onDismiss)

    val progress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "folderExpand"
    )
    val tint = Color(folder.tintHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f * progress))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        when (folder.openLayout) {
            FolderOpenLayout.NORMAL -> {
                val isPopup = folder.popupStyle
                val safeCols = folder.folderCols.coerceIn(2, 5)
                Surface(
                    shape = RoundedCornerShape(if (isPopup) 26.dp else 30.dp),
                    color = if (isPopup) mood.surface.copy(alpha = 0.92f) else mood.surface.copy(alpha = 0.97f),
                    border = BorderStroke(if (isPopup) 1.5.dp else 1.dp, tint.copy(alpha = if (isPopup) 0.58f else 0.38f)),
                    shadowElevation = if (isPopup) 18.dp else 4.dp,
                    modifier = Modifier
                        .padding(horizontal = if (isPopup) 28.dp else 18.dp)
                        .widthIn(max = if (isPopup) 310.dp else 420.dp)
                        .scale((if (isPopup) 0.78f else 0.88f) + (if (isPopup) 0.22f else 0.12f) * progress)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                            onClick = {}
                        )
                        .testTag("folder_overlay_grid")
                ) {
                    Column(modifier = Modifier.padding(if (isPopup) 16.dp else 20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = folder.name,
                                style = if (isPopup) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                                color = mood.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onCustomize, modifier = Modifier.testTag("folder_customize_button")) {
                                Icon(Icons.Default.Settings, contentDescription = "Customize folder", tint = tint)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close folder", tint = mood.onSurfaceMuted)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (apps.isEmpty()) {
                            OutlinedButton(onClick = onCustomize, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Add apps to ${folder.name}")
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(safeCols),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(max = if (isPopup) 290.dp else 460.dp)
                            ) {
                                items(apps, key = { it.packageName }) { app ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                onDismiss()
                                                viewModel.launchAppWithLockCheck(context, app)
                                            }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        AppIconTile(
                                            app = app,
                                            shapeType = folder.iconShape,
                                            packStyle = packStyle,
                                            size = if (safeCols >= 4) 46.dp else 54.dp,
                                            uniformBacking = uniformBacking,
                                            uniformBgHex = uniformBgHex,
                                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                                            loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = mood.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FolderOpenLayout.RING, FolderOpenLayout.SEMI_RING -> {
                val isHalf = folder.openLayout == FolderOpenLayout.SEMI_RING
                val pageSize = if (isHalf) 5 else 8
                val totalPages = ((apps.size + pageSize - 1) / pageSize).coerceAtLeast(1)
                var currentPage by remember(folder.id, totalPages) { mutableIntStateOf(0) }
                var dragAccum by remember { mutableFloatStateOf(0f) }
                val radiusPx = with(density) { (if (isHalf) 140.dp else 128.dp).toPx() } * progress
                val spinOffsetDeg by animateFloatAsState(
                    targetValue = (dragAccum / 6f).coerceIn(-22f, 22f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "ringDragSpin"
                )
                val pageApps = remember(apps, currentPage, pageSize) {
                    val start = (currentPage * pageSize).coerceAtMost(apps.size)
                    val end = (start + pageSize).coerceAtMost(apps.size)
                    if (start < end) apps.subList(start, end) else emptyList()
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.pointerInput(totalPages, currentPage) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                            },
                            onDragEnd = {
                                if (totalPages > 1) {
                                    if (dragAccum < -70f) {
                                        currentPage = (currentPage + 1) % totalPages
                                    } else if (dragAccum > 70f) {
                                        currentPage = if (currentPage - 1 < 0) totalPages - 1 else currentPage - 1
                                    }
                                }
                                dragAccum = 0f
                            },
                            onDragCancel = { dragAccum = 0f }
                        )
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(346.dp)
                            .testTag(if (isHalf) "folder_overlay_half_ring" else "folder_overlay_ring"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle glowing orbital ring guide
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                            if (isHalf) {
                                drawArc(
                                    color = tint.copy(alpha = 0.35f * progress),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(center.x - radiusPx, center.y - radiusPx),
                                    size = androidx.compose.ui.geometry.Size(radiusPx * 2f, radiusPx * 2f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                )
                            } else {
                                drawCircle(
                                    color = tint.copy(alpha = 0.35f * progress),
                                    radius = radiusPx,
                                    center = center,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                )
                            }
                        }

                        // Apps positioned along the full circle (360°) or upper half-ring (180° arc)
                        val spinRad = spinOffsetDeg * PI / 180.0
                        pageApps.forEachIndexed { idx, app ->
                            val angleRad = if (isHalf) {
                                val base = if (pageApps.size == 1) -PI / 2.0
                                else PI + (PI * idx / (pageApps.size - 1))
                                base + spinRad * 0.45
                            } else {
                                (2.0 * PI * idx / pageApps.size.coerceAtLeast(1)) - PI / 2.0 + spinRad
                            }
                            val ox = (radiusPx * cos(angleRad)).roundToInt()
                            val oy = (radiusPx * sin(angleRad)).roundToInt()

                            Column(
                                modifier = Modifier
                                    .offset { IntOffset(ox, oy) }
                                    .alpha(progress.coerceIn(0f, 1f))
                                    .scale(0.5f + 0.5f * progress)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onDismiss()
                                        viewModel.launchAppWithLockCheck(context, app)
                                    }
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AppIconTile(
                                    app = app,
                                    shapeType = folder.iconShape,
                                    packStyle = packStyle,
                                    size = 54.dp,
                                    uniformBacking = uniformBacking,
                                    uniformBgHex = uniformBgHex,
                                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                                )
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 68.dp)
                                )
                            }
                        }

                        // Center hub with folder name + page count + Customize button
                        Surface(
                            shape = CircleShape,
                            color = mood.surface.copy(alpha = 0.94f),
                            border = BorderStroke(2.dp, tint),
                            modifier = Modifier
                                .size(98.dp)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = onCustomize
                                )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = mood.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (apps.isEmpty()) "Tap + Add" else if (totalPages > 1) "${currentPage + 1} / $totalPages" else "Edit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tint
                                )
                                if (totalPages > 1) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Edit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mood.onSurfaceMuted
                                    )
                                }
                            }
                        }
                    }

                    // Swipeable pagination dots + tap-to-switch support
                    if (totalPages > 1) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (p in 0 until totalPages) {
                                val active = p == currentPage
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(width = if (active) 22.dp else 9.dp, height = 9.dp)
                                        .clip(CircleShape)
                                        .background(if (active) tint else Color.White.copy(alpha = 0.42f))
                                        .clickable { currentPage = p }
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Swipe left or right for more apps (${apps.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderCustomizerSheet(
    folder: LauncherFolder,
    allApps: List<InstalledApp>,
    viewModel: PrismLockViewModel,
    packStyle: IconPackStyle = IconPackStyle.ORIGINAL,
    onDismiss: () -> Unit,
    onSave: (LauncherFolder) -> Unit,
    onDelete: () -> Unit,
    uniformBacking: Boolean = false,
    uniformBgHex: Long = 0xFF18233B,
) {
    val mood = LocalMoodTheme.current
    var draft by remember(folder) { mutableStateOf(folder) }
    var appQuery by remember { mutableStateOf("") }
    val filteredApps = remember(allApps, appQuery) {
        if (appQuery.isBlank()) allApps else allApps.filter { it.label.contains(appQuery, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = mood.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Customize Folder", style = MaterialTheme.typography.headlineMedium, color = mood.onSurface, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete folder", tint = MaterialTheme.colorScheme.error)
                }
            }

            StableOutlinedTextField(
                value = draft.name,
                onValueChange = { draft = draft.copy(name = it) },
                label = "Folder name",
                maxLength = 18,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Opening Layout", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FolderOpenLayout.entries.forEach { layout ->
                    GlassChip(
                        label = layout.displayName,
                        selected = draft.openLayout == layout,
                        onClick = { draft = draft.copy(openLayout = layout) }
                    )
                }
            }

            Text("Appearance on Page", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FolderPageStyle.entries) { st ->
                    GlassChip(
                        label = st.displayName,
                        selected = draft.pageStyle == st,
                        onClick = { draft = draft.copy(pageStyle = st) }
                    )
                }
            }

            Text("Folder Shape", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconShapeType.entries) { shape ->
                    GlassChip(
                        label = shape.displayName,
                        selected = draft.iconShape == shape,
                        onClick = { draft = draft.copy(iconShape = shape) }
                    )
                }
            }

            Text("Tint Color", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                FolderTintSwatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (draft.tintHex == hex) 2.5.dp else 1.dp,
                                color = if (draft.tintHex == hex) mood.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { draft = draft.copy(tintHex = hex) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Background Opacity", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                Spacer(Modifier.width(12.dp))
                Slider(
                    value = draft.tintAlpha,
                    onValueChange = { draft = draft.copy(tintAlpha = it) },
                    valueRange = 0.12f..0.85f,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Show folder label on page", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                Switch(
                    checked = draft.showLabel,
                    onCheckedChange = { draft = draft.copy(showLabel = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Floating Pop-up Window", style = MaterialTheme.typography.bodyLarge, color = mood.onSurface)
                    Text("Compact card instead of large folder overlay", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
                }
                Switch(
                    checked = draft.popupStyle,
                    onCheckedChange = { draft = draft.copy(popupStyle = it) }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Grid Columns", style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
                listOf(2, 3, 4, 5).forEach { cols ->
                    GlassChip(
                        label = "$cols",
                        selected = draft.folderCols == cols,
                        onClick = { draft = draft.copy(folderCols = cols) }
                    )
                }
            }

            Text("Tap Opens App (Swipe Opens Folder)", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip(
                        label = "Disabled",
                        selected = draft.tapAsAppPackage.isNullOrBlank(),
                        onClick = { draft = draft.copy(tapAsAppPackage = null) }
                    )
                }
                val tapCandidates = allApps.filter { it.packageName in draft.appPackages }.ifEmpty { allApps.take(12) }
                items(tapCandidates, key = { "tap_${it.packageName}" }) { app ->
                    GlassChip(
                        label = app.label,
                        selected = draft.tapAsAppPackage == app.packageName,
                        onClick = { draft = draft.copy(tapAsAppPackage = app.packageName) }
                    )
                }
            }

            Text("Apps Inside (${draft.appPackages.size})", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            StableOutlinedTextField(
                value = appQuery,
                onValueChange = { appQuery = it },
                placeholder = "Search apps to add/remove...",
                modifier = Modifier.fillMaxWidth()
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                filteredApps.take(40).forEach { app ->
                    val inside = app.packageName in draft.appPackages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (inside) Color(draft.tintHex).copy(alpha = 0.18f) else Color.Transparent)
                            .clickable {
                                val next = if (inside) draft.appPackages - app.packageName else draft.appPackages + app.packageName
                                draft = draft.copy(appPackages = next)
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppIconTile(
                            app = app,
                            shapeType = draft.iconShape,
                            packStyle = packStyle,
                            size = 38.dp,
                            uniformBacking = uniformBacking,
                            uniformBgHex = uniformBgHex,
                            loadSystemIcon = { viewModel.loadAppIcon(it) },
                            loadCustomFile = { viewModel.loadCustomIconFile(it) }
                        )
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = mood.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (inside) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color(draft.tintHex))
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Folder")
            }
        }
    }
}
