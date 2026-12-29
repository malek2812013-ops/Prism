package com.example.models

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class MoodTheme(
    val displayName: String,
    val subtitle: String,
    val isDark: Boolean,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val surfaceElevatedHex: Long,
    val onSurfaceHex: Long,
    val onSurfaceMutedHex: Long,
) {
    AURORA(
        displayName = "Aurora Focus",
        subtitle = "Deep sky obsidian & electric cyan",
        isDark = true,
        primaryHex = 0xFF38BDF8,
        secondaryHex = 0xFF818CF8,
        tertiaryHex = 0xFF34D399,
        backgroundHex = 0xFF070B14,
        surfaceHex = 0xFF0F172A,
        surfaceElevatedHex = 0xFF18233B,
        onSurfaceHex = 0xFFF1F5F9,
        onSurfaceMutedHex = 0xFF94A3B8,
    ),
    ENERGETIC(
        displayName = "Amber Pulse",
        subtitle = "Warm charcoal & sunlit energy",
        isDark = true,
        primaryHex = 0xFFF59E0B,
        secondaryHex = 0xFFFB7185,
        tertiaryHex = 0xFFFDE68A,
        backgroundHex = 0xFF120C08,
        surfaceHex = 0xFF1F1610,
        surfaceElevatedHex = 0xFF2D2018,
        onSurfaceHex = 0xFFFEF3C7,
        onSurfaceMutedHex = 0xFFD6B99B,
    ),
    CALM(
        displayName = "Sage Mist",
        subtitle = "Botanical dark & misty teal",
        isDark = true,
        primaryHex = 0xFF34D399,
        secondaryHex = 0xFF2DD4BF,
        tertiaryHex = 0xFFA7F3D0,
        backgroundHex = 0xFF06110E,
        surfaceHex = 0xFF0E201B,
        surfaceElevatedHex = 0xFF163029,
        onSurfaceHex = 0xFFECFDF5,
        onSurfaceMutedHex = 0xFF86B8A8,
    ),
    PLAYFUL(
        displayName = "Vapor Berry",
        subtitle = "Plum dusk & vibrant orchid",
        isDark = true,
        primaryHex = 0xFFE879F9,
        secondaryHex = 0xFF22D3EE,
        tertiaryHex = 0xFFFDBA74,
        backgroundHex = 0xFF110817,
        surfaceHex = 0xFF1E1028,
        surfaceElevatedHex = 0xFF2D193D,
        onSurfaceHex = 0xFFFAF5FF,
        onSurfaceMutedHex = 0xFFC0A3D1,
    ),
    MINIMAL(
        displayName = "Ink Paper",
        subtitle = "Crisp daylight canvas & graphite",
        isDark = false,
        primaryHex = 0xFF0F172A,
        secondaryHex = 0xFF3B82F6,
        tertiaryHex = 0xFF64748B,
        backgroundHex = 0xFFF4F6FB,
        surfaceHex = 0xFFFFFFFF,
        surfaceElevatedHex = 0xFFE8ECF4,
        onSurfaceHex = 0xFF0F172A,
        onSurfaceMutedHex = 0xFF475569,
    ),
    INK_FOUNTAIN(
        displayName = "Fountain Ink",
        subtitle = "Warm paper canvas & blue-black ink",
        isDark = false,
        primaryHex = 0xFF152744,
        secondaryHex = 0xFF2B4870,
        tertiaryHex = 0xFF4D6686,
        backgroundHex = 0xFFF5EFE3,
        surfaceHex = 0xFFFDF9F1,
        surfaceElevatedHex = 0xFFECE4D3,
        onSurfaceHex = 0xFF0F1A2B,
        onSurfaceMutedHex = 0xFF3F4F66,
    );

    val primary get() = Color(primaryHex)
    val secondary get() = Color(secondaryHex)
    val tertiary get() = Color(tertiaryHex)
    val background get() = Color(backgroundHex)
    val surface get() = Color(surfaceHex)
    val surfaceElevated get() = Color(surfaceElevatedHex)
    val onSurface get() = Color(onSurfaceHex)
    val onSurfaceMuted get() = Color(onSurfaceMutedHex)
}

enum class IconPackStyle(val displayName: String, val description: String) {
    ORIGINAL("Original", "Authentic app icons"),
    PRISM_TINT("Prism Tint", "Mood-washed glass sheen"),
    FROSTED_MONO("Frosted Mono", "Minimal monochrome silhouette"),
    NEON_RING("Neon Ring", "Glowing mood border frame"),
    SOFT_PASTEL("Mood Tile", "Tinted solid backing cards")
}

enum class IconShapeType(val displayName: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    HEXAGON("Hexagon"),
    TEARDROP("Teardrop")
}

enum class DrawerLayoutMode(val displayName: String) {
    GRID("Grid"),
    CAROUSEL("Carousel"),
    LIST("List A-Z")
}

enum class DrawerDensity(val displayName: String, val verticalSpacingDp: Int) {
    COMPACT("Compact", 10),
    BALANCED("Balanced", 16),
    AIRY("Airy", 24)
}

enum class DrawerScrollOrientation(val displayName: String) {
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal")
}

enum class FolderOpenLayout(val displayName: String) {
    NORMAL("Grid"),
    RING("Ring"),
    SEMI_RING("Half Ring")
}

enum class FolderPageStyle(val displayName: String) {
    MINI_GRID("Mini Grid"),
    STACKED("Stacked"),
    RING_PREVIEW("Orbit"),
    MONO_BADGE("Badge")
}

enum class HomeItemType {
    APP,
    FOLDER,
    WIDGET_CLOCK,
    WIDGET_COMPANION,
    WIDGET_SUGGESTED,
    WIDGET_SPLIT_PAIRS,
    WIDGET_BATTERY_ORB,
    WIDGET_FOCUS_TIMER,
    WIDGET_HABIT_COUNTER,
    WIDGET_SYSTEM,
    WIDGET_PHOTO,
    WIDGET_DIY,
    SHORTCUT_LOCK,
    SHORTCUT_STUDIO
}

data class LauncherFolder(
    val id: String,
    val name: String,
    val openLayout: FolderOpenLayout = FolderOpenLayout.RING,
    val pageStyle: FolderPageStyle = FolderPageStyle.MINI_GRID,
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val tintHex: Long = 0xFF38BDF8,
    val tintAlpha: Float = 0.22f,
    val showLabel: Boolean = true,
    val appPackages: List<String> = emptyList(),
    val tapAsAppPackage: String? = null,
    val popupStyle: Boolean = true,
    val folderCols: Int = 3,
)

data class HomeSlotItem(
    val id: String,
    val row: Int,
    val col: Int,
    val isDock: Boolean = false,
    val spanCols: Int = 1,
    val spanRows: Int = 1,
    val itemType: HomeItemType,
    val packageName: String? = null,
    val folderId: String? = null,
    val page: Int = 0,
    val offsetXFrac: Float = 0f,
    val offsetYFrac: Float = 0f,
    val stackGroupId: String? = null,
    val appWidgetId: Int = -1,
    val rotationZ: Float = 0f,
    val scale: Float = 1f,
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val photoUri: String? = null,
    val customConfigJson: String? = null,
)

enum class WidgetBgStyle(val displayName: String) {
    FROSTED("Frosted"),
    AURORA("Aurora"),
    OBSIDIAN("Solid"),
    GRADIENT("Sunset"),
    WIREFRAME("Outline"),
    PHOTO("Custom Photo")
}

enum class ClockFontChoice(val displayName: String) {
    OUTFIT("Outfit"),
    SPACE_GROTESK("Grotesk"),
    PLAYFAIR("Editorial"),
    JETBRAINS("Mono"),
    PACIFICO("Script"),
    BEBAS_NEUE("Bebas Tall"),
    SYNE("Syne Wide"),
    RIGHTEOUS("Righteous"),
    CAVEAT("Caveat"),
    CORMORANT("Luxury Serif"),
    ORBITRON("Orbitron"),
    HANDWRITING("My Handwriting")
}

enum class ClockStylePreset(val displayName: String) {
    DIGITAL_BOLD("Bold Glass"),
    STACKED_TALL("Stacked 3D"),
    CAPSULE_CARD("Capsule"),
    EDITORIAL_DATE("Editorial"),
    MINIMAL_ANALOG("Minimal Ring"),
    NEON_RING("Neon Ring"),
    SPLIT_FLIP("Flip Tiles"),
    VERTICAL_RAIL("Vertical"),
    ARCH_ARC("Arch Curve"),
    SMART_SCENE("Smart Adaptive")
}

enum class ClockAnimation(val displayName: String) {
    BREATHE("Breathe"),
    SHIMMER("Shimmer"),
    FLOAT("Float"),
    PULSE("Pulse"),
    STATIC("None")
}

enum class ClockEffectType(val displayName: String) {
    NONE("Clean"),
    NEON_GLOW("Neon Glow"),
    GLASS_SHEEN("Glass Sheen"),
    CHROMATIC_EDGE("Chromatic"),
    PULSE_AURA("Pulse Aura"),
    PARTICLE_HALO("Spark Halo")
}

enum class HomeParticleEffect(val displayName: String) {
    NONE("Off"),
    STARLIGHT("Starlight"),
    ORBS("Soft Orbs"),
    PETALS("Light Drift"),
    CYBER_SPARKS("Cyber Sparks")
}

enum class HomePageAnimation(val displayName: String) {
    DEPTH("Depth"),
    SLIDE("Slide"),
    CUBE("Cube"),
    FADE("Fade"),
    NONE("None")
}

enum class HomeThemePreset(val displayName: String, val subtitle: String, val moodTheme: MoodTheme) {
    PRISM_GLASS("Prism Glass", "Frosted aurora & crystal depth", MoodTheme.AURORA),
    SOFT_PASTEL("Soft Pastel", "Warm paper & gentle ink", MoodTheme.INK_FOUNTAIN),
    CYBER_NEON("Cyber Neon", "Vivid berry & glowing borders", MoodTheme.PLAYFUL),
    MINIMAL_ZEN("Minimal Zen", "Quiet sage & clean spacing", MoodTheme.CALM),
    OBSIDIAN_PRO("Obsidian Pro", "Amber highlights & crisp contrast", MoodTheme.ENERGETIC),
    WALLPAPER_MONET("Wallpaper Monet", "Auto colors extracted from wallpaper", MoodTheme.AURORA)
}

enum class SearchBarPosition(val displayName: String) {
    ABOVE_DOCK("Above Dock"),
    BOTTOM_DOCK("Below Dock"),
    TOP("Top"),
    HIDDEN("Hidden")
}

enum class SearchEngine(val displayName: String, val urlPrefix: String) {
    GOOGLE("Google", "https://www.google.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BING("Bing", "https://www.bing.com/search?q="),
    YOUTUBE("YouTube", "https://www.youtube.com/results?search_query="),
    BRAVE("Brave", "https://search.brave.com/search?q=")
}

data class CustomMonetPalette(
    val enabled: Boolean = false,
    val primaryHex: Long = 0xFF38BDF8,
    val secondaryHex: Long = 0xFF818CF8,
    val tertiaryHex: Long = 0xFF34D399,
)

enum class LiveEffectType(val displayName: String) {
    AURORA_DRIFT("Aurora Drift"),
    STARLIGHT("Starlight"),
    FLOATING_PRISMS("Prisms"),
    RAIN_GLASS("Glass Rain"),
    NONE("Static")
}

enum class WallpaperPreset(val displayName: String, val subtitle: String) {
    PRISM_PEAK("Alpine Peak", "Ideal for behind-peak 3D clock"),
    MONSTERA_CRYSTAL("Crystal Leaf", "Clean sunlit botanical cutout"),
    NEBULA_ASTRONAUT("Astronaut", "Helmet depth portrait"),
    CUSTOM_PHOTO("My Photo", "Pick any gallery image")
}

enum class CompanionStyle(val displayName: String) {
    ORB_BUDDY("Orb"),
    PRISM_CAT("Cat"),
    PIXEL_BOT("Bot"),
    CLOUD_SPIRIT("Cloud"),
    BUNNY_DROP("Bunny"),
    GHOST_GLOW("Ghost"),
    HEX_CORE("Hex Core"),
}

enum class CompanionEyeStyle(val displayName: String) {
    DOT("Classic"),
    ANIME("Sparkle"),
    STAR("Stars"),
    HEART("Hearts"),
    SLEEPY("Chill"),
}

enum class CompanionAccessory(val displayName: String) {
    NONE("None"),
    GLASSES("Glasses"),
    HALO("Halo"),
    CROWN("Crown"),
    HEADPHONES("Audio"),
}

enum class EdgeLightingEffect(val displayName: String) {
    GLOW_BORDER("Glow"),
    ECLIPSE_WAVE("Eclipse"),
    SPARKLE_SWEEP("Sweep"),
    NEON_PULSE("Pulse"),
    RAINBOW_FLOW("Rainbow"),
    DUAL_SIDE("Side Bars"),
}

enum class TimeMood(
    val displayName: String,
    val greeting: String,
    val note: String,
    val startHour: Int,
    val endHour: Int,
) {
    MORNING("Morning Spark", "Rise & shine", "Fresh slate for today", 5, 11),
    NOON("Peak Focus", "Stay sharp", "Midday flow active", 11, 16),
    GOLDEN("Golden Hour", "Easy drift", "Warm light ahead", 16, 19),
    EVENING("Cozy Evening", "Unwind slow", "Evening apps ready", 19, 22),
    NIGHT("Sleepy Night", "Rest well", "Dim & quiet mode", 22, 5);

    companion object {
        fun forHour(hour: Int): TimeMood = when (hour) {
            in 5..10 -> MORNING
            in 11..15 -> NOON
            in 16..18 -> GOLDEN
            in 19..21 -> EVENING
            else -> NIGHT
        }
    }
}

data class DrawerConfig(
    val columns: Int = 4,
    val rows: Int = 6,
    val layoutMode: DrawerLayoutMode = DrawerLayoutMode.GRID,
    val density: DrawerDensity = DrawerDensity.BALANCED,
    val scrollOrientation: DrawerScrollOrientation = DrawerScrollOrientation.VERTICAL,
    val dockColumns: Int = 4,
    val iconSizeDp: Float = 52f,
    val showLabels: Boolean = true,
    val iconShape: IconShapeType = IconShapeType.SQUIRCLE,
    val iconPackStyle: IconPackStyle = IconPackStyle.ORIGINAL,
    val honorEdgeDockEnabled: Boolean = true,
    val showFavoritesRow: Boolean = true,
    val uniformIconBacking: Boolean = false,
    val uniformIconBgHex: Long = 0xFF18233B,
)

data class WidgetBgConfig(
    val style: WidgetBgStyle = WidgetBgStyle.FROSTED,
    val opacity: Float = 0.78f,
    val cornerRadiusDp: Float = 26f,
    val customPhotoUri: String? = null,
    val borderGlow: Boolean = true,
)

data class ClockConfig(
    val style: ClockStylePreset = ClockStylePreset.DIGITAL_BOLD,
    val font: ClockFontChoice = ClockFontChoice.OUTFIT,
    val animation: ClockAnimation = ClockAnimation.BREATHE,
    val clockEffect: ClockEffectType = ClockEffectType.NONE,
    val customMessage: String = "Stay curious today",
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val use24Hour: Boolean = false,
    val useMoodAccent: Boolean = true,
    val customColorHex: Long = 0xFFFFFFFF,
    val clockScale: Float = 1.0f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val letterSpacingSp: Float = -1.2f,
    val rotationDeg: Float = 0f,
    val glowStrength: Float = 0.35f,
    val strokeWeightScale: Float = 1.0f,
    val depthEnabled: Boolean = true,
    val depthStrength: Float = 0.72f,
    val depthBehindSubject: Boolean = false,
)

enum class LauncherLockMode(val displayName: String) {
    NONE("Swipe Only"),
    PIN("Local PIN"),
    PATTERN("Local Pattern")
}

data class LockScreenConfig(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.PRISM_PEAK,
    val customWallpaperUri: String? = null,
    val liveEffect: LiveEffectType = LiveEffectType.AURORA_DRIFT,
    val depthEnabled: Boolean = true,
    val depthThreshold: Float = 0.44f,
    val subjectCutoutStartRatio: Float = 0.24f,
    val maskFeather: Float = 0.55f,
    val foregroundOffsetX: Float = 0f,
    val foregroundOffsetY: Float = 0f,
    val foregroundScale: Float = 1.0f,
    val clockHorizontalBias: Float = 0.50f,
    val clockVerticalBias: Float = 0.28f,
    val clockScale: Float = 1.15f,
    val clockRotationDeg: Float = 0f,
    val clock3DIntensity: Float = 0.85f,
    val clockFont: ClockFontChoice = ClockFontChoice.OUTFIT,
    val clockMessage: String = "PrismLock Space",
    val clockColorHex: Long = 0xFFFFFFFF,
    val use24Hour: Boolean = false,
    val showDate: Boolean = true,
    val lockOnlyClock: Boolean = true,
    val coverScreenEnabled: Boolean = false,
    val smartAdaptEnabled: Boolean = true,
    val mirrorLayerEnabled: Boolean = false,
    val mirrorLockMode: LauncherLockMode = LauncherLockMode.NONE,
    val mirrorSecretSalt: String = "",
    val mirrorSecretHash: String = "",
)

data class CompanionConfig(
    val style: CompanionStyle = CompanionStyle.ORB_BUDDY,
    val eyeStyle: CompanionEyeStyle = CompanionEyeStyle.DOT,
    val accessory: CompanionAccessory = CompanionAccessory.NONE,
    val useCustomColor: Boolean = false,
    val primaryColorHex: Long = 0xFF38BDF8,
    val secondaryColorHex: Long = 0xFF818CF8,
    val followSystemTime: Boolean = true,
    val manualMood: TimeMood = TimeMood.MORNING,
    val tiltSensitivity: Float = 1.0f,
    val showGreeting: Boolean = true,
    val customName: String = "Lumi",
)

data class EdgeLightingConfig(
    val enabled: Boolean = false,
    val systemOverlayEnabled: Boolean = false,
    val effect: EdgeLightingEffect = EdgeLightingEffect.GLOW_BORDER,
    val colorHex: Long = 0xFF38BDF8,
    val secondaryColorHex: Long = 0xFFE879F9,
    val useRainbow: Boolean = false,
    val strokeWidthDp: Float = 6f,
    val cornerRadiusDp: Float = 38f,
    val speed: Float = 1.0f,
    val durationSeconds: Float = 3.5f,
    val glowIntensity: Float = 0.85f,
    val showBannerPill: Boolean = true,
)

data class InteractiveWidgetsConfig(
    val habitLabel: String = "Water Cups",
    val habitCount: Int = 0,
    val habitTarget: Int = 8,
    val habitColorHex: Long = 0xFF38BDF8,
    val batteryOrbColorHex: Long = 0xFF34D399,
    val focusMinutes: Int = 25,
    val focusColorHex: Long = 0xFFE879F9,
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val launchCount: Int = 0,
    val lastLaunchedMillis: Long = 0L,
    val isHidden: Boolean = false,
    val isLocked: Boolean = false,
    val customIconPath: String? = null,
    val isSystemApp: Boolean = false,
)

data class StrokePoint(val x: Float, val y: Float)

data class GlyphStroke(val points: List<StrokePoint>, val strokeWidth: Float = 0.08f)

object GlyphSerializer {
    fun encode(strokes: List<GlyphStroke>): String {
        val root = JSONArray()
        for (stroke in strokes) {
            val obj = JSONObject()
            obj.put("w", stroke.strokeWidth.toDouble())
            val pts = JSONArray()
            for (pt in stroke.points) {
                val pair = JSONArray()
                pair.put(pt.x.toDouble())
                pair.put(pt.y.toDouble())
                pts.put(pair)
            }
            obj.put("p", pts)
            root.put(obj)
        }
        return root.toString()
    }

    fun decode(json: String): List<GlyphStroke> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val root = JSONArray(json)
            val result = mutableListOf<GlyphStroke>()
            for (i in 0 until root.length()) {
                val obj = root.getJSONObject(i)
                val w = obj.optDouble("w", 0.08).toFloat()
                val pts = obj.getJSONArray("p")
                val points = mutableListOf<StrokePoint>()
                for (j in 0 until pts.length()) {
                    val pair = pts.getJSONArray(j)
                    points.add(StrokePoint(pair.getDouble(0).toFloat(), pair.getDouble(1).toFloat()))
                }
                if (points.isNotEmpty()) {
                    result.add(GlyphStroke(points, w))
                }
            }
            result
        }.getOrDefault(emptyList())
    }
}

data class SplitAppPair(
    val id: Long = 0,
    val title: String,
    val firstPackage: String,
    val secondPackage: String,
)

enum class DockStyle(val displayName: String) {
    GLASS("Glass Pill"),
    SOLID("Solid Card"),
    TRANSLUCENT("Soft Mist"),
    INVISIBLE("Floating Bare")
}

enum class HomeGestureAction(val displayName: String) {
    NONE("None"),
    NOTIFICATIONS("Notifications"),
    APP_DRAWER("App Drawer"),
    PRISM_STUDIO("Prism Studio"),
    LOCK_STUDIO("Lock Studio"),
    EDIT_PAGE("Edit Home Page"),
    MULTISTAR("Honor Split Hub")
}

enum class EdgeHandleSide(val displayName: String) {
    RIGHT("Right Edge"),
    LEFT("Left Edge")
}

enum class WallpaperTarget(val displayName: String) {
    BOTH("Lock & Home"),
    LOCK_ONLY("Lock Only"),
    HOME_ONLY("Home Only")
}

/**
 * Good Lock Home Up + One Hand Operation+ configuration tailored for Honor MagicOS phones.
 * Default grid starts strictly at 6 rows x 4 columns with clean empty Dock & page.
 */
data class HomeUpConfig(
    val homeRows: Int = 6,
    val homeCols: Int = 4,
    val homePageCount: Int = 3,
    val loopPagesEnabled: Boolean = true,
    val subGridEnabled: Boolean = false,
    val homeIconSizeDp: Float = 52f,
    val homeParallaxEnabled: Boolean = true,
    val homeParallaxStrength: Float = 1.0f,
    val homeParticleEffect: HomeParticleEffect = HomeParticleEffect.STARLIGHT,
    val homeThemePreset: HomeThemePreset = HomeThemePreset.PRISM_GLASS,
    val searchBarPosition: SearchBarPosition = SearchBarPosition.ABOVE_DOCK,
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val contactsSearchEnabled: Boolean = false,
    val searchBarOpacity: Float = 0.86f,
    val searchBarCornerDp: Float = 26f,
    val searchBarGlow: Boolean = true,
    val launcherFont: ClockFontChoice = ClockFontChoice.OUTFIT,
    val pageAnimation: HomePageAnimation = HomePageAnimation.DEPTH,
    val dockStyle: DockStyle = DockStyle.GLASS,
    val dockCornerDp: Float = 30f,
    val defaultFolderLayout: FolderOpenLayout = FolderOpenLayout.RING,
    val swipeDownAction: HomeGestureAction = HomeGestureAction.NOTIFICATIONS,
    val doubleTapAction: HomeGestureAction = HomeGestureAction.EDIT_PAGE,
    val edgeHandleEnabled: Boolean = true,
    val edgeHandleSide: EdgeHandleSide = EdgeHandleSide.RIGHT,
    val edgeHandleVerticalBias: Float = 0.56f,
    val edgeHandleAction: HomeGestureAction = HomeGestureAction.PRISM_STUDIO,
    val edgeHandleOpacity: Float = 0.72f,
    val extraMagicCapsuleTopDp: Float = 0f,
    val hapticFeedback: Boolean = true,
    val floatingCompanionEnabled: Boolean = false,
    val floatingCompanionX: Float = 0.82f,
    val floatingCompanionY: Float = 0.72f,
    val floatingCompanionSizeDp: Float = 110f,
)

