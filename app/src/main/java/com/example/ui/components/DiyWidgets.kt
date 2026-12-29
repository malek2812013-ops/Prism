package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.models.ClockFontChoice
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.ui.PrismLockViewModel
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class DiyWidgetConfig(
    val title: String = "My widget",
    val subtitle: String = "",
    val showClock: Boolean = true,
    val showTitle: Boolean = true,
    val clockFont: ClockFontChoice = ClockFontChoice.OUTFIT,
    val textSizeSp: Float = 18f,
    val cornerDp: Float = 26f,
    val backgroundHex: Long = 0xFF0F172A,
    val accentHex: Long = 0xFF38BDF8,
    val photoUri: String? = null,
    val appPackage: String? = null,
) {
    fun toJson(): String = JSONObject().apply {
        put("title", title)
        put("subtitle", subtitle)
        put("showClock", showClock)
        put("showTitle", showTitle)
        put("clockFont", clockFont.name)
        put("textSizeSp", textSizeSp.toDouble())
        put("cornerDp", cornerDp.toDouble())
        put("backgroundHex", backgroundHex)
        put("accentHex", accentHex)
        put("photoUri", photoUri ?: "")
        put("appPackage", appPackage ?: "")
    }.toString()

    companion object {
        fun fromJson(raw: String?): DiyWidgetConfig {
            if (raw.isNullOrBlank()) return DiyWidgetConfig()
            return runCatching {
                val obj = JSONObject(raw)
                DiyWidgetConfig(
                    title = obj.optString("title", "My widget"),
                    subtitle = obj.optString("subtitle", ""),
                    showClock = obj.optBoolean("showClock", true),
                    showTitle = obj.optBoolean("showTitle", true),
                    clockFont = runCatching {
                        ClockFontChoice.valueOf(obj.optString("clockFont", ClockFontChoice.OUTFIT.name))
                    }.getOrDefault(ClockFontChoice.OUTFIT),
                    textSizeSp = obj.optDouble("textSizeSp", 18.0).toFloat().coerceIn(10f, 40f),
                    cornerDp = obj.optDouble("cornerDp", 26.0).toFloat().coerceIn(0f, 48f),
                    backgroundHex = obj.optLong("backgroundHex", 0xFF0F172A),
                    accentHex = obj.optLong("accentHex", 0xFF38BDF8),
                    photoUri = obj.optString("photoUri").takeIf { it.isNotBlank() },
                    appPackage = obj.optString("appPackage").takeIf { it.isNotBlank() },
                )
            }.getOrDefault(DiyWidgetConfig())
        }
    }
}

@Composable
fun DiyWidgetView(
    config: DiyWidgetConfig,
    appMap: Map<String, InstalledApp>,
    viewModel: PrismLockViewModel,
    modifier: Modifier = Modifier,
) {
    val nowMillis = rememberCurrentTimeMillis(tickSeconds = true)
    val clockText = remember(nowMillis) {
        val time = Calendar.getInstance().apply { timeInMillis = nowMillis }
        String.format(Locale.getDefault(), "%02d:%02d", time.get(Calendar.HOUR_OF_DAY), time.get(Calendar.MINUTE))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(config.cornerDp.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(config.backgroundHex), Color(config.accentHex).copy(alpha = 0.35f))
                )
            )
    ) {
        if (!config.photoUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(config.photoUri),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showClock) {
                Text(
                    text = clockText,
                    color = Color.White,
                    fontSize = (config.textSizeSp * 1.9f).sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamilyFor(config.clockFont)
                )
                Spacer(Modifier.height(4.dp))
            }
            if (config.showTitle && config.title.isNotBlank()) {
                Text(
                    text = config.title,
                    color = Color.White,
                    fontSize = config.textSizeSp.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            if (config.subtitle.isNotBlank()) {
                Text(
                    text = config.subtitle,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = (config.textSizeSp * 0.75f).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            val app = config.appPackage?.let { appMap[it] }
            if (app != null) {
                Spacer(Modifier.height(8.dp))
                AppIconTile(
                    app = app,
                    shapeType = IconShapeType.SQUIRCLE,
                    packStyle = IconPackStyle.ORIGINAL,
                    size = 36.dp,
                    loadSystemIcon = { viewModel.loadAppIcon(it) },
                    loadCustomFile = { viewModel.loadCustomIconFile(it) }
                )
            }
        }
    }
}

@Composable
fun PhotoFrameWidget(
    photoUri: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (photoUri.isNullOrBlank()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Pick a photo", style = MaterialTheme.typography.labelMedium)
            }
        } else {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "Photo widget",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
