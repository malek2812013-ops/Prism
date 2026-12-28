package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.models.ClockAnimation
import com.example.models.ClockConfig
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.CompanionConfig
import com.example.models.CompanionStyle
import com.example.models.DockStyle
import com.example.models.DrawerConfig
import com.example.models.DrawerDensity
import com.example.models.DrawerScrollOrientation
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.HomeGestureAction
import com.example.models.HomeUpConfig
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.LiveEffectType
import com.example.models.LockScreenConfig
import com.example.models.MoodTheme
import com.example.models.TimeMood
import com.example.models.WallpaperPreset
import com.example.models.WidgetBgConfig
import com.example.models.WidgetBgStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prismDataStore: DataStore<Preferences> by preferencesDataStore(name = "prismlock_prefs")

class LauncherPreferences(private val context: Context) {
    private object Keys {
        val MOOD_THEME = stringPreferencesKey("mood_theme")

        // Drawer
        val DRAWER_COLS = intPreferencesKey("drawer_cols")
        val DRAWER_ROWS = intPreferencesKey("drawer_rows")
        val DRAWER_DENSITY = stringPreferencesKey("drawer_density")
        val DRAWER_ORIENTATION = stringPreferencesKey("drawer_orientation")
        val DOCK_COLS = intPreferencesKey("dock_cols")
        val DRAWER_ICON_SIZE = floatPreferencesKey("drawer_icon_size")
        val DRAWER_SHOW_LABELS = booleanPreferencesKey("drawer_show_labels")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val EDGE_DOCK = booleanPreferencesKey("edge_dock")

        // Widget Bg
        val WIDGET_BG_STYLE = stringPreferencesKey("widget_bg_style")
        val WIDGET_BG_OPACITY = floatPreferencesKey("widget_bg_opacity")
        val WIDGET_BG_CORNER = floatPreferencesKey("widget_bg_corner")
        val WIDGET_BG_PHOTO = stringPreferencesKey("widget_bg_photo")
        val WIDGET_BG_GLOW = booleanPreferencesKey("widget_bg_glow")

        // Home Clock
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_ANIM = stringPreferencesKey("clock_anim")
        val CLOCK_MSG = stringPreferencesKey("clock_msg")
        val CLOCK_SECONDS = booleanPreferencesKey("clock_seconds")
        val CLOCK_DATE = booleanPreferencesKey("clock_date")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val CLOCK_USE_MOOD = booleanPreferencesKey("clock_use_mood")
        val CLOCK_COLOR = longPreferencesKey("clock_color")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")

        // Lock Screen
        val LOCK_WALLPAPER = stringPreferencesKey("lock_wallpaper")
        val LOCK_CUSTOM_URI = stringPreferencesKey("lock_custom_uri")
        val LOCK_EFFECT = stringPreferencesKey("lock_effect")
        val LOCK_DEPTH_ON = booleanPreferencesKey("lock_depth_on")
        val LOCK_DEPTH_THRESHOLD = floatPreferencesKey("lock_depth_threshold")
        val LOCK_SUBJECT_TOP = floatPreferencesKey("lock_subject_top")
        val LOCK_CLOCK_BIAS = floatPreferencesKey("lock_clock_bias")
        val LOCK_CLOCK_SCALE = floatPreferencesKey("lock_clock_scale")
        val LOCK_3D_INTENSITY = floatPreferencesKey("lock_3d_intensity")
        val LOCK_CLOCK_FONT = stringPreferencesKey("lock_clock_font")
        val LOCK_CLOCK_MSG = stringPreferencesKey("lock_clock_msg")
        val LOCK_CLOCK_COLOR = longPreferencesKey("lock_clock_color")

        // Interactive Companion
        val COMP_STYLE = stringPreferencesKey("comp_style")
        val COMP_FOLLOW_TIME = booleanPreferencesKey("comp_follow_time")
        val COMP_MANUAL_MOOD = stringPreferencesKey("comp_manual_mood")
        val COMP_TILT_SENS = floatPreferencesKey("comp_tilt_sens")
        val COMP_SHOW_GREETING = booleanPreferencesKey("comp_show_greeting")
        val COMP_NAME = stringPreferencesKey("comp_name")

        // Home Up & Honor One Hand Operation+
        val HOME_ROWS = intPreferencesKey("home_rows")
        val HOME_COLS = intPreferencesKey("home_cols")
        val DOCK_STYLE = stringPreferencesKey("dock_style")
        val DEFAULT_FOLDER_LAYOUT = stringPreferencesKey("default_folder_layout")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val EDGE_HANDLE_ON = booleanPreferencesKey("edge_handle_on")
        val EDGE_HANDLE_SIDE = stringPreferencesKey("edge_handle_side")
        val EDGE_HANDLE_BIAS = floatPreferencesKey("edge_handle_bias")
        val EDGE_HANDLE_ACTION = stringPreferencesKey("edge_handle_action")
        val EDGE_HANDLE_OPACITY = floatPreferencesKey("edge_handle_opacity")
        val MAGIC_CAPSULE_PAD_DP = floatPreferencesKey("magic_capsule_pad_dp")
        val HAPTIC_ON = booleanPreferencesKey("haptic_on")
    }

    val moodTheme: Flow<MoodTheme> = context.prismDataStore.data.map { prefs ->
        enumOrDefault(prefs[Keys.MOOD_THEME], MoodTheme.AURORA)
    }

    val drawerConfig: Flow<DrawerConfig> = context.prismDataStore.data.map { prefs ->
        DrawerConfig(
            columns = (prefs[Keys.DRAWER_COLS] ?: 4).coerceIn(3, 6),
            rows = (prefs[Keys.DRAWER_ROWS] ?: 6).coerceIn(4, 8),
            density = enumOrDefault(prefs[Keys.DRAWER_DENSITY], DrawerDensity.BALANCED),
            scrollOrientation = enumOrDefault(prefs[Keys.DRAWER_ORIENTATION], DrawerScrollOrientation.VERTICAL),
            dockColumns = (prefs[Keys.DOCK_COLS] ?: 4).coerceIn(3, 5),
            iconSizeDp = prefs[Keys.DRAWER_ICON_SIZE] ?: 52f,
            showLabels = prefs[Keys.DRAWER_SHOW_LABELS] ?: true,
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeType.SQUIRCLE),
            iconPackStyle = enumOrDefault(prefs[Keys.ICON_PACK], IconPackStyle.ORIGINAL),
            honorEdgeDockEnabled = prefs[Keys.EDGE_DOCK] ?: true,
        )
    }

    val widgetBgConfig: Flow<WidgetBgConfig> = context.prismDataStore.data.map { prefs ->
        WidgetBgConfig(
            style = enumOrDefault(prefs[Keys.WIDGET_BG_STYLE], WidgetBgStyle.FROSTED),
            opacity = prefs[Keys.WIDGET_BG_OPACITY] ?: 0.78f,
            cornerRadiusDp = prefs[Keys.WIDGET_BG_CORNER] ?: 26f,
            customPhotoUri = prefs[Keys.WIDGET_BG_PHOTO]?.takeIf { it.isNotBlank() },
            borderGlow = prefs[Keys.WIDGET_BG_GLOW] ?: true,
        )
    }

    val clockConfig: Flow<ClockConfig> = context.prismDataStore.data.map { prefs ->
        ClockConfig(
            style = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStylePreset.DIGITAL_BOLD),
            font = enumOrDefault(prefs[Keys.CLOCK_FONT], ClockFontChoice.OUTFIT),
            animation = enumOrDefault(prefs[Keys.CLOCK_ANIM], ClockAnimation.BREATHE),
            customMessage = prefs[Keys.CLOCK_MSG] ?: "Stay curious today",
            showSeconds = prefs[Keys.CLOCK_SECONDS] ?: false,
            showDate = prefs[Keys.CLOCK_DATE] ?: true,
            use24Hour = prefs[Keys.CLOCK_24H] ?: false,
            useMoodAccent = prefs[Keys.CLOCK_USE_MOOD] ?: true,
            customColorHex = prefs[Keys.CLOCK_COLOR] ?: 0xFFFFFFFF,
            clockScale = prefs[Keys.CLOCK_SCALE] ?: 1.0f,
        )
    }

    val lockScreenConfig: Flow<LockScreenConfig> = context.prismDataStore.data.map { prefs ->
        LockScreenConfig(
            wallpaperPreset = enumOrDefault(prefs[Keys.LOCK_WALLPAPER], WallpaperPreset.PRISM_PEAK),
            customWallpaperUri = prefs[Keys.LOCK_CUSTOM_URI]?.takeIf { it.isNotBlank() },
            liveEffect = enumOrDefault(prefs[Keys.LOCK_EFFECT], LiveEffectType.AURORA_DRIFT),
            depthEnabled = prefs[Keys.LOCK_DEPTH_ON] ?: true,
            depthThreshold = prefs[Keys.LOCK_DEPTH_THRESHOLD] ?: 0.44f,
            subjectCutoutStartRatio = prefs[Keys.LOCK_SUBJECT_TOP] ?: 0.28f,
            clockVerticalBias = prefs[Keys.LOCK_CLOCK_BIAS] ?: 0.34f,
            clockScale = prefs[Keys.LOCK_CLOCK_SCALE] ?: 1.15f,
            clock3DIntensity = prefs[Keys.LOCK_3D_INTENSITY] ?: 0.85f,
            clockFont = enumOrDefault(prefs[Keys.LOCK_CLOCK_FONT], ClockFontChoice.OUTFIT),
            clockMessage = prefs[Keys.LOCK_CLOCK_MSG] ?: "PrismLock",
            clockColorHex = prefs[Keys.LOCK_CLOCK_COLOR] ?: 0xFFFFFFFF,
        )
    }

    val companionConfig: Flow<CompanionConfig> = context.prismDataStore.data.map { prefs ->
        CompanionConfig(
            style = enumOrDefault(prefs[Keys.COMP_STYLE], CompanionStyle.ORB_BUDDY),
            followSystemTime = prefs[Keys.COMP_FOLLOW_TIME] ?: true,
            manualMood = enumOrDefault(prefs[Keys.COMP_MANUAL_MOOD], TimeMood.MORNING),
            tiltSensitivity = prefs[Keys.COMP_TILT_SENS] ?: 1.0f,
            showGreeting = prefs[Keys.COMP_SHOW_GREETING] ?: true,
            customName = prefs[Keys.COMP_NAME] ?: "Lumi",
        )
    }

    val homeUpConfig: Flow<HomeUpConfig> = context.prismDataStore.data.map { prefs ->
        HomeUpConfig(
            homeRows = (prefs[Keys.HOME_ROWS] ?: 6).coerceIn(4, 7),
            homeCols = (prefs[Keys.HOME_COLS] ?: 4).coerceIn(3, 6),
            dockStyle = enumOrDefault(prefs[Keys.DOCK_STYLE], DockStyle.GLASS),
            defaultFolderLayout = enumOrDefault(prefs[Keys.DEFAULT_FOLDER_LAYOUT], FolderOpenLayout.RING),
            swipeDownAction = enumOrDefault(prefs[Keys.SWIPE_DOWN_ACTION], HomeGestureAction.NOTIFICATIONS),
            doubleTapAction = enumOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], HomeGestureAction.EDIT_PAGE),
            edgeHandleEnabled = prefs[Keys.EDGE_HANDLE_ON] ?: true,
            edgeHandleSide = enumOrDefault(prefs[Keys.EDGE_HANDLE_SIDE], EdgeHandleSide.RIGHT),
            edgeHandleVerticalBias = (prefs[Keys.EDGE_HANDLE_BIAS] ?: 0.56f).coerceIn(0.2f, 0.85f),
            edgeHandleAction = enumOrDefault(prefs[Keys.EDGE_HANDLE_ACTION], HomeGestureAction.PRISM_STUDIO),
            edgeHandleOpacity = (prefs[Keys.EDGE_HANDLE_OPACITY] ?: 0.72f).coerceIn(0.2f, 1.0f),
            extraMagicCapsuleTopDp = (prefs[Keys.MAGIC_CAPSULE_PAD_DP] ?: 0f).coerceIn(0f, 36f),
            hapticFeedback = prefs[Keys.HAPTIC_ON] ?: true,
        )
    }

    suspend fun setMoodTheme(theme: MoodTheme) {
        context.prismDataStore.edit { it[Keys.MOOD_THEME] = theme.name }
    }

    suspend fun setDrawerConfig(config: DrawerConfig) {
        context.prismDataStore.edit {
            it[Keys.DRAWER_COLS] = config.columns
            it[Keys.DRAWER_ROWS] = config.rows
            it[Keys.DRAWER_DENSITY] = config.density.name
            it[Keys.DRAWER_ORIENTATION] = config.scrollOrientation.name
            it[Keys.DOCK_COLS] = config.dockColumns
            it[Keys.DRAWER_ICON_SIZE] = config.iconSizeDp
            it[Keys.DRAWER_SHOW_LABELS] = config.showLabels
            it[Keys.ICON_SHAPE] = config.iconShape.name
            it[Keys.ICON_PACK] = config.iconPackStyle.name
            it[Keys.EDGE_DOCK] = config.honorEdgeDockEnabled
        }
    }

    suspend fun setWidgetBgConfig(config: WidgetBgConfig) {
        context.prismDataStore.edit {
            it[Keys.WIDGET_BG_STYLE] = config.style.name
            it[Keys.WIDGET_BG_OPACITY] = config.opacity
            it[Keys.WIDGET_BG_CORNER] = config.cornerRadiusDp
            it[Keys.WIDGET_BG_PHOTO] = config.customPhotoUri.orEmpty()
            it[Keys.WIDGET_BG_GLOW] = config.borderGlow
        }
    }

    suspend fun setClockConfig(config: ClockConfig) {
        context.prismDataStore.edit {
            it[Keys.CLOCK_STYLE] = config.style.name
            it[Keys.CLOCK_FONT] = config.font.name
            it[Keys.CLOCK_ANIM] = config.animation.name
            it[Keys.CLOCK_MSG] = config.customMessage
            it[Keys.CLOCK_SECONDS] = config.showSeconds
            it[Keys.CLOCK_DATE] = config.showDate
            it[Keys.CLOCK_24H] = config.use24Hour
            it[Keys.CLOCK_USE_MOOD] = config.useMoodAccent
            it[Keys.CLOCK_COLOR] = config.customColorHex
            it[Keys.CLOCK_SCALE] = config.clockScale
        }
    }

    suspend fun setLockScreenConfig(config: LockScreenConfig) {
        context.prismDataStore.edit {
            it[Keys.LOCK_WALLPAPER] = config.wallpaperPreset.name
            it[Keys.LOCK_CUSTOM_URI] = config.customWallpaperUri.orEmpty()
            it[Keys.LOCK_EFFECT] = config.liveEffect.name
            it[Keys.LOCK_DEPTH_ON] = config.depthEnabled
            it[Keys.LOCK_DEPTH_THRESHOLD] = config.depthThreshold
            it[Keys.LOCK_SUBJECT_TOP] = config.subjectCutoutStartRatio
            it[Keys.LOCK_CLOCK_BIAS] = config.clockVerticalBias
            it[Keys.LOCK_CLOCK_SCALE] = config.clockScale
            it[Keys.LOCK_3D_INTENSITY] = config.clock3DIntensity
            it[Keys.LOCK_CLOCK_FONT] = config.clockFont.name
            it[Keys.LOCK_CLOCK_MSG] = config.clockMessage
            it[Keys.LOCK_CLOCK_COLOR] = config.clockColorHex
        }
    }

    suspend fun setCompanionConfig(config: CompanionConfig) {
        context.prismDataStore.edit {
            it[Keys.COMP_STYLE] = config.style.name
            it[Keys.COMP_FOLLOW_TIME] = config.followSystemTime
            it[Keys.COMP_MANUAL_MOOD] = config.manualMood.name
            it[Keys.COMP_TILT_SENS] = config.tiltSensitivity
            it[Keys.COMP_SHOW_GREETING] = config.showGreeting
            it[Keys.COMP_NAME] = config.customName
        }
    }

    suspend fun setHomeUpConfig(config: HomeUpConfig) {
        context.prismDataStore.edit {
            it[Keys.HOME_ROWS] = config.homeRows.coerceIn(4, 7)
            it[Keys.HOME_COLS] = config.homeCols.coerceIn(3, 6)
            it[Keys.DOCK_STYLE] = config.dockStyle.name
            it[Keys.DEFAULT_FOLDER_LAYOUT] = config.defaultFolderLayout.name
            it[Keys.SWIPE_DOWN_ACTION] = config.swipeDownAction.name
            it[Keys.DOUBLE_TAP_ACTION] = config.doubleTapAction.name
            it[Keys.EDGE_HANDLE_ON] = config.edgeHandleEnabled
            it[Keys.EDGE_HANDLE_SIDE] = config.edgeHandleSide.name
            it[Keys.EDGE_HANDLE_BIAS] = config.edgeHandleVerticalBias.coerceIn(0.2f, 0.85f)
            it[Keys.EDGE_HANDLE_ACTION] = config.edgeHandleAction.name
            it[Keys.EDGE_HANDLE_OPACITY] = config.edgeHandleOpacity.coerceIn(0.2f, 1.0f)
            it[Keys.MAGIC_CAPSULE_PAD_DP] = config.extraMagicCapsuleTopDp.coerceIn(0f, 36f)
            it[Keys.HAPTIC_ON] = config.hapticFeedback
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
}
