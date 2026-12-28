package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.models.WidgetBgConfig
import com.example.models.WidgetBgStyle
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun iconShapeFor(type: IconShapeType): Shape = when (type) {
    IconShapeType.SQUIRCLE -> RoundedCornerShape(30)
    IconShapeType.CIRCLE -> CircleShape
    IconShapeType.ROUNDED -> RoundedCornerShape(20)
    IconShapeType.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 50,
        bottomStartPercent = 12
    )
    IconShapeType.HEXAGON -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(cx, cy)
        for (i in 0 until 6) {
            val angle = (PI / 3.0) * i - PI / 2.0
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

@Composable
fun AppIconTile(
    app: InstalledApp,
    shapeType: IconShapeType,
    packStyle: IconPackStyle,
    size: Dp = 52.dp,
    loadSystemIcon: suspend (String) -> Bitmap?,
    loadCustomFile: suspend (String) -> Bitmap?,
    modifier: Modifier = Modifier,
    uniformBacking: Boolean = false,
    uniformBgHex: Long = 0xFF18233B,
) {
    val mood = LocalMoodTheme.current
    val shape = iconShapeFor(shapeType)

    val customBitmap by produceState<Bitmap?>(initialValue = null, app.customIconPath) {
        value = app.customIconPath?.let { loadCustomFile(it) }
    }
    val systemBitmap by produceState<Bitmap?>(initialValue = null, app.packageName, app.customIconPath) {
        value = if (app.customIconPath == null) loadSystemIcon(app.packageName) else null
    }
    val activeBitmap = customBitmap ?: systemBitmap

    val borderModifier = when {
        packStyle == IconPackStyle.NEON_RING -> Modifier.border(
            width = 2.dp,
            brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
            shape = shape
        )
        packStyle == IconPackStyle.PRISM_TINT || uniformBacking -> Modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.40f),
            shape = shape
        )
        else -> Modifier
    }

    val colorFilter: ColorFilter? = when {
        customBitmap != null -> null // Show user's AI icon in full crisp color!
        packStyle == IconPackStyle.FROSTED_MONO -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0.08f) }
        )
        packStyle == IconPackStyle.PRISM_TINT -> ColorFilter.tint(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
            blendMode = BlendMode.SrcAtop
        )
        else -> null
    }

    val bgBrush = when {
        uniformBacking -> Brush.linearGradient(
            listOf(Color(uniformBgHex), Color(uniformBgHex).copy(alpha = 0.86f))
        )
        packStyle == IconPackStyle.SOFT_PASTEL -> Brush.linearGradient(
            listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.26f), MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f))
        )
        packStyle == IconPackStyle.FROSTED_MONO -> Brush.linearGradient(
            listOf(mood.surfaceElevated, mood.surface)
        )
        else -> Brush.linearGradient(
            listOf(mood.surfaceElevated.copy(alpha = 0.85f), mood.surface.copy(alpha = 0.9f))
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .then(borderModifier),
        contentAlignment = Alignment.Center
    ) {
        if (activeBitmap != null) {
            Image(
                bitmap = activeBitmap.asImageBitmap(),
                contentDescription = app.label,
                contentScale = if (uniformBacking && customBitmap == null) ContentScale.Fit else ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = if (uniformBacking && customBitmap == null) Modifier.fillMaxSize().padding(size * 0.14f) else Modifier.fillMaxSize()
            )
            if (packStyle == IconPackStyle.PRISM_TINT && customBitmap == null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Widget wrapper respecting the user's customizable Widget Background config
 * (Frosted Glass, Aurora, Obsidian Solid, Sunset Gradient, Wireframe, or Custom Photo).
 */
@Composable
fun CustomizableWidgetCard(
    config: WidgetBgConfig,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val mood = LocalMoodTheme.current
    val shape = RoundedCornerShape(config.cornerRadiusDp.dp)
    val alpha = config.opacity.coerceIn(0.18f, 1.0f)

    val borderStroke = if (config.borderGlow || config.style == WidgetBgStyle.WIREFRAME) {
        BorderStroke(
            width = if (config.style == WidgetBgStyle.WIREFRAME) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    mood.primary.copy(alpha = if (config.style == WidgetBgStyle.WIREFRAME) 0.7f else 0.35f),
                    mood.secondary.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        )
    } else null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke,
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            when (config.style) {
                WidgetBgStyle.FROSTED -> {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        mood.surface.copy(alpha = alpha * 0.85f),
                                        mood.surfaceElevated.copy(alpha = alpha * 0.65f)
                                    )
                                )
                            )
                    )
                }
                WidgetBgStyle.AURORA -> {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        mood.primary.copy(alpha = alpha * 0.40f),
                                        mood.secondary.copy(alpha = alpha * 0.34f),
                                        mood.surface.copy(alpha = alpha * 0.88f)
                                    )
                                )
                            )
                    )
                }
                WidgetBgStyle.OBSIDIAN -> {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(mood.surface.copy(alpha = alpha))
                    )
                }
                WidgetBgStyle.GRADIENT -> {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        mood.secondary.copy(alpha = alpha * 0.62f),
                                        mood.tertiary.copy(alpha = alpha * 0.32f),
                                        mood.surface.copy(alpha = alpha * 0.85f)
                                    )
                                )
                            )
                    )
                }
                WidgetBgStyle.WIREFRAME -> {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(mood.background.copy(alpha = alpha * 0.25f))
                    )
                }
                WidgetBgStyle.PHOTO -> {
                    if (!config.customPhotoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(config.customPhotoUri),
                            contentDescription = "Custom widget background",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(mood.background.copy(alpha = (1f - alpha * 0.65f).coerceIn(0.18f, 0.78f)))
                        )
                    } else {
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(mood.primary.copy(alpha = 0.25f), mood.surface.copy(alpha = alpha))
                                    )
                                )
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) mood.primary else mood.surfaceElevated.copy(alpha = 0.72f),
        border = if (selected) null else BorderStroke(1.dp, mood.onSurface.copy(alpha = 0.12f))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) (if (mood.isDark) Color(0xFF06101D) else Color.White) else mood.onSurface
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val mood = LocalMoodTheme.current
    androidx.compose.foundation.layout.Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = mood.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = mood.onSurfaceMuted
                )
            }
        }
        trailing?.invoke()
    }
}
