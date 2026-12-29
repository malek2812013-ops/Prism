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
import com.example.models.ClockEffectType
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.CompanionConfig
import com.example.models.CompanionStyle
import com.example.models.CustomMonetPalette
import com.example.models.DockStyle
import com.example.models.DrawerConfig
import com.example.models.DrawerDensity
import com.example.models.DrawerLayoutMode
import com.example.models.DrawerScrollOrientation
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.HomeGestureAction
import com.example.models.HomePageAnimation
import com.example.models.HomeParticleEffect
import com.example.models.HomeThemePreset
import com.example.models.HomeUpConfig
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.LauncherLockMode
import com.example.models.LiveEffectType
import com.example.models.LockScreenConfig
import com.example.models.MoodTheme
import com.example.models.SearchBarPosition
import com.example.models.SearchEngine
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
        val DRAWER_LAYOUT_MODE = stringPreferencesKey("drawer_layout_mode")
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
        val CLOCK_OFF_X = floatPreferencesKey("clock_off_x")
        val CLOCK_OFF_Y = floatPreferencesKey("clock_off_y")
        val CLOCK_SPACING = floatPreferencesKey("clock_spacing")
        val CLOCK_ROTATION = floatPreferencesKey("clock_rotation")
        val CLOCK_GLOW = floatPreferencesKey("clock_glow")
        val CLOCK_STROKE_SCALE = floatPreferencesKey("clock_stroke_scale")
        val CLOCK_DEPTH_ON = booleanPreferencesKey("clock_depth_on")
        val CLOCK_DEPTH_STRENGTH = floatPreferencesKey("clock_depth_strength")
        val CLOCK_DEPTH_BEHIND_SUBJECT = booleanPreferencesKey("clock_depth_behind_subject")

        // Lock Screen
        val LOCK_WALLPAPER = stringPreferencesKey("lock_wallpaper")
        val LOCK_CUSTOM_URI = stringPreferencesKey("lock_custom_uri")
        val LOCK_EFFECT = stringPreferencesKey("lock_effect")
        val LOCK_DEPTH_ON = booleanPreferencesKey("lock_depth_on")
        val LOCK_DEPTH_THRESHOLD = floatPreferencesKey("lock_depth_threshold")
        val LOCK_SUBJECT_TOP = floatPreferencesKey("lock_subject_top")
        val LOCK_MASK_FEATHER = floatPreferencesKey("lock_mask_feather")
        val LOCK_FG_OFF_X = floatPreferencesKey("lock_fg_off_x")
        val LOCK_FG_OFF_Y = floatPreferencesKey("lock_fg_off_y")
        val LOCK_FG_SCALE = floatPreferencesKey("lock_fg_scale")
        val LOCK_CLOCK_H_BIAS = floatPreferencesKey("lock_clock_h_bias")
        val LOCK_CLOCK_BIAS = floatPreferencesKey("lock_clock_bias")
        val LOCK_CLOCK_SCALE = floatPreferencesKey("lock_clock_scale")
        val LOCK_CLOCK_ROT = floatPreferencesKey("lock_clock_rot")
        val LOCK_3D_INTENSITY = floatPreferencesKey("lock_3d_intensity")
        val LOCK_CLOCK_FONT = stringPreferencesKey("lock_clock_font")
        val LOCK_CLOCK_MSG = stringPreferencesKey("lock_clock_msg")
        val LOCK_CLOCK_COLOR = longPreferencesKey("lock_clock_color")
        val LOCK_24H = booleanPreferencesKey("lock_24h")
        val LOCK_SHOW_DATE = booleanPreferencesKey("lock_show_date")
        val LOCK_ONLY_CLOCK = booleanPreferencesKey("lock_only_clock")
        val LOCK_COVER_ON = booleanPreferencesKey("lock_cover_on")
        val LOCK_SMART_ADAPT = booleanPreferencesKey("lock_smart_adapt")
        val LOCK_MIRROR_ON = booleanPreferencesKey("lock_mirror_on")
        val LOCK_MIRROR_MODE = stringPreferencesKey("lock_mirror_mode")
        val LOCK_MIRROR_SALT = stringPreferencesKey("lock_mirror_salt")
        val LOCK_MIRROR_HASH = stringPreferencesKey("lock_mirror_hash")

        // Interactive Companion
        val COMP_STYLE = stringPreferencesKey("comp_style")
        val COMP_EYE_STYLE = stringPreferencesKey("comp_eye_style")
        val COMP_ACCESSORY = stringPreferencesKey("comp_accessory")
        val COMP_USE_CUSTOM = booleanPreferencesKey("comp_use_custom")
        val COMP_PRIMARY = longPreferencesKey("comp_primary")
        val COMP_SECONDARY = longPreferencesKey("comp_secondary")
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
        val FLOATING_COMPANION_ON = booleanPreferencesKey("floating_companion_on")
        val FLOATING_COMPANION_X = floatPreferencesKey("floating_companion_x")
        val FLOATING_COMPANION_Y = floatPreferencesKey("floating_companion_y")
        val FLOATING_COMPANION_SIZE = floatPreferencesKey("floating_companion_size")

        // Edge Lighting+
        val EDGE_LIGHT_ON = booleanPreferencesKey("edge_light_on")
        val EDGE_LIGHT_OVERLAY = booleanPreferencesKey("edge_light_overlay")
        val EDGE_LIGHT_EFFECT = stringPreferencesKey("edge_light_effect")
        val EDGE_LIGHT_COLOR = longPreferencesKey("edge_light_color")
        val EDGE_LIGHT_COLOR2 = longPreferencesKey("edge_light_color2")
        val EDGE_LIGHT_RAINBOW = booleanPreferencesKey("edge_light_rainbow")
        val EDGE_LIGHT_WIDTH = floatPreferencesKey("edge_light_width")
        val EDGE_LIGHT_CORNER = floatPreferencesKey("edge_light_corner")
        val EDGE_LIGHT_SPEED = floatPreferencesKey("edge_light_speed")
        val EDGE_LIGHT_DURATION = floatPreferencesKey("edge_light_duration")
        val EDGE_LIGHT_GLOW = floatPreferencesKey("edge_light_glow")
        val EDGE_LIGHT_BANNER = booleanPreferencesKey("edge_light_banner")

        // Interactive Extra Widgets
        val HABIT_LABEL = stringPreferencesKey("habit_label")
        val HABIT_COUNT = intPreferencesKey("habit_count")
        val HABIT_TARGET = intPreferencesKey("habit_target")
        val HABIT_COLOR = longPreferencesKey("habit_color")
        val BATTERY_ORB_COLOR = longPreferencesKey("battery_orb_color")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val FOCUS_COLOR = longPreferencesKey("focus_color")

        // New Theme Park, Sub-grid, Loops, Particles, Search & Clock FX keys
        val DRAWER_SHOW_FAVS = booleanPreferencesKey("drawer_show_favs")
        val UNIFORM_ICON_BG = booleanPreferencesKey("uniform_icon_bg")
        val UNIFORM_ICON_BG_HEX = longPreferencesKey("uniform_icon_bg_hex")
        val CLOCK_EFFECT = stringPreferencesKey("clock_effect")
        val HOME_PAGE_COUNT = intPreferencesKey("home_page_count")
        val LOOP_PAGES = booleanPreferencesKey("loop_pages")
        val SUB_GRID = booleanPreferencesKey("sub_grid")
        val HOME_ICON_SIZE = floatPreferencesKey("home_icon_size")
        val HOME_PARALLAX = booleanPreferencesKey("home_parallax")
        val HOME_PARALLAX_STRENGTH = floatPreferencesKey("home_parallax_strength")
        val HOME_PARTICLES = stringPreferencesKey("home_particles")
        val HOME_THEME_PRESET = stringPreferencesKey("home_theme_preset")
        val SEARCH_BAR_POS = stringPreferencesKey("search_bar_pos")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val CONTACTS_SEARCH_ON = booleanPreferencesKey("contacts_search_on")
        val SEARCH_BAR_OPACITY = floatPreferencesKey("search_bar_opacity")
        val SEARCH_BAR_CORNER = floatPreferencesKey("search_bar_corner")
        val SEARCH_BAR_GLOW = booleanPreferencesKey("search_bar_glow")
        val LAUNCHER_FONT = stringPreferencesKey("launcher_font")
        val PAGE_ANIMATION = stringPreferencesKey("page_animation")
        val DOCK_CORNER = floatPreferencesKey("dock_corner")
        val MONET_ENABLED = booleanPreferencesKey("monet_enabled")
        val MONET_PRIMARY = longPreferencesKey("monet_primary")
        val MONET_SECONDARY = longPreferencesKey("monet_secondary")
        val MONET_TERTIARY = longPreferencesKey("monet_tertiary")
    }

    val moodTheme: Flow<MoodTheme> = context.prismDataStore.data.map { prefs ->
        enumOrDefault(prefs[Keys.MOOD_THEME], MoodTheme.AURORA)
    }

    val drawerConfig: Flow<DrawerConfig> = context.prismDataStore.data.map { prefs ->
        DrawerConfig(
            columns = (prefs[Keys.DRAWER_COLS] ?: 4).coerceIn(3, 6),
            rows = (prefs[Keys.DRAWER_ROWS] ?: 6).coerceIn(4, 8),
            layoutMode = enumOrDefault(prefs[Keys.DRAWER_LAYOUT_MODE], DrawerLayoutMode.GRID),
            density = enumOrDefault(prefs[Keys.DRAWER_DENSITY], DrawerDensity.BALANCED),
            scrollOrientation = enumOrDefault(prefs[Keys.DRAWER_ORIENTATION], DrawerScrollOrientation.VERTICAL),
            dockColumns = (prefs[Keys.DOCK_COLS] ?: 4).coerceIn(3, 5),
            iconSizeDp = prefs[Keys.DRAWER_ICON_SIZE] ?: 52f,
            showLabels = prefs[Keys.DRAWER_SHOW_LABELS] ?: true,
            iconShape = enumOrDefault(prefs[Keys.ICON_SHAPE], IconShapeType.SQUIRCLE),
            iconPackStyle = enumOrDefault(prefs[Keys.ICON_PACK], IconPackStyle.ORIGINAL),
            honorEdgeDockEnabled = prefs[Keys.EDGE_DOCK] ?: true,
            showFavoritesRow = prefs[Keys.DRAWER_SHOW_FAVS] ?: true,
            uniformIconBacking = prefs[Keys.UNIFORM_ICON_BG] ?: false,
            uniformIconBgHex = prefs[Keys.UNIFORM_ICON_BG_HEX] ?: 0xFF18233B,
        )
    }

    val monetPalette: Flow<CustomMonetPalette> = context.prismDataStore.data.map { prefs ->
        CustomMonetPalette(
            enabled = prefs[Keys.MONET_ENABLED] ?: false,
            primaryHex = prefs[Keys.MONET_PRIMARY] ?: 0xFF38BDF8,
            secondaryHex = prefs[Keys.MONET_SECONDARY] ?: 0xFF818CF8,
            tertiaryHex = prefs[Keys.MONET_TERTIARY] ?: 0xFF34D399,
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
            clockEffect = enumOrDefault(prefs[Keys.CLOCK_EFFECT], ClockEffectType.NONE),
            customMessage = prefs[Keys.CLOCK_MSG] ?: "Stay curious today",
            showSeconds = prefs[Keys.CLOCK_SECONDS] ?: false,
            showDate = prefs[Keys.CLOCK_DATE] ?: true,
            use24Hour = prefs[Keys.CLOCK_24H] ?: false,
            useMoodAccent = prefs[Keys.CLOCK_USE_MOOD] ?: true,
            customColorHex = prefs[Keys.CLOCK_COLOR] ?: 0xFFFFFFFF,
            clockScale = prefs[Keys.CLOCK_SCALE] ?: 1.0f,
            offsetX = prefs[Keys.CLOCK_OFF_X] ?: 0f,
            offsetY = prefs[Keys.CLOCK_OFF_Y] ?: 0f,
            letterSpacingSp = prefs[Keys.CLOCK_SPACING] ?: -1.2f,
            rotationDeg = prefs[Keys.CLOCK_ROTATION] ?: 0f,
            glowStrength = prefs[Keys.CLOCK_GLOW] ?: 0.35f,
            strokeWeightScale = prefs[Keys.CLOCK_STROKE_SCALE] ?: 1.0f,
            depthEnabled = prefs[Keys.CLOCK_DEPTH_ON] ?: true,
            depthStrength = prefs[Keys.CLOCK_DEPTH_STRENGTH] ?: 0.72f,
            depthBehindSubject = prefs[Keys.CLOCK_DEPTH_BEHIND_SUBJECT] ?: false,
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
            maskFeather = prefs[Keys.LOCK_MASK_FEATHER] ?: 0.55f,
            foregroundOffsetX = prefs[Keys.LOCK_FG_OFF_X] ?: 0f,
            foregroundOffsetY = prefs[Keys.LOCK_FG_OFF_Y] ?: 0f,
            foregroundScale = prefs[Keys.LOCK_FG_SCALE] ?: 1.0f,
            clockHorizontalBias = prefs[Keys.LOCK_CLOCK_H_BIAS] ?: 0.50f,
            clockVerticalBias = prefs[Keys.LOCK_CLOCK_BIAS] ?: 0.30f,
            clockScale = prefs[Keys.LOCK_CLOCK_SCALE] ?: 1.15f,
            clockRotationDeg = prefs[Keys.LOCK_CLOCK_ROT] ?: 0f,
            clock3DIntensity = prefs[Keys.LOCK_3D_INTENSITY] ?: 0.85f,
            clockFont = enumOrDefault(prefs[Keys.LOCK_CLOCK_FONT], ClockFontChoice.OUTFIT),
            clockMessage = prefs[Keys.LOCK_CLOCK_MSG] ?: "PrismLock",
            clockColorHex = prefs[Keys.LOCK_CLOCK_COLOR] ?: 0xFFFFFFFF,
            use24Hour = prefs[Keys.LOCK_24H] ?: false,
            showDate = prefs[Keys.LOCK_SHOW_DATE] ?: true,
            lockOnlyClock = prefs[Keys.LOCK_ONLY_CLOCK] ?: true,
            coverScreenEnabled = prefs[Keys.LOCK_COVER_ON] ?: false,
            smartAdaptEnabled = prefs[Keys.LOCK_SMART_ADAPT] ?: true,
            mirrorLayerEnabled = prefs[Keys.LOCK_MIRROR_ON] ?: false,
            mirrorLockMode = enumOrDefault(prefs[Keys.LOCK_MIRROR_MODE], LauncherLockMode.NONE),
            mirrorSecretSalt = prefs[Keys.LOCK_MIRROR_SALT] ?: "",
            mirrorSecretHash = prefs[Keys.LOCK_MIRROR_HASH] ?: "",
        )
    }

    val companionConfig: Flow<CompanionConfig> = context.prismDataStore.data.map { prefs ->
        CompanionConfig(
            style = enumOrDefault(prefs[Keys.COMP_STYLE], CompanionStyle.ORB_BUDDY),
            eyeStyle = enumOrDefault(prefs[Keys.COMP_EYE_STYLE], com.example.models.CompanionEyeStyle.DOT),
            accessory = enumOrDefault(prefs[Keys.COMP_ACCESSORY], com.example.models.CompanionAccessory.NONE),
            useCustomColor = prefs[Keys.COMP_USE_CUSTOM] ?: false,
            primaryColorHex = prefs[Keys.COMP_PRIMARY] ?: 0xFF38BDF8,
            secondaryColorHex = prefs[Keys.COMP_SECONDARY] ?: 0xFF818CF8,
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
            homePageCount = (prefs[Keys.HOME_PAGE_COUNT] ?: 3).coerceIn(1, 6),
            loopPagesEnabled = prefs[Keys.LOOP_PAGES] ?: true,
            subGridEnabled = prefs[Keys.SUB_GRID] ?: false,
            homeIconSizeDp = (prefs[Keys.HOME_ICON_SIZE] ?: 52f).coerceIn(36f, 68f),
            homeParallaxEnabled = prefs[Keys.HOME_PARALLAX] ?: true,
            homeParallaxStrength = (prefs[Keys.HOME_PARALLAX_STRENGTH] ?: 1.0f).coerceIn(0f, 1.8f),
            homeParticleEffect = enumOrDefault(prefs[Keys.HOME_PARTICLES], HomeParticleEffect.STARLIGHT),
            homeThemePreset = enumOrDefault(prefs[Keys.HOME_THEME_PRESET], HomeThemePreset.PRISM_GLASS),
            searchBarPosition = enumOrDefault(prefs[Keys.SEARCH_BAR_POS], SearchBarPosition.ABOVE_DOCK),
            searchEngine = enumOrDefault(prefs[Keys.SEARCH_ENGINE], SearchEngine.GOOGLE),
            contactsSearchEnabled = prefs[Keys.CONTACTS_SEARCH_ON] ?: false,
            searchBarOpacity = (prefs[Keys.SEARCH_BAR_OPACITY] ?: 0.86f).coerceIn(0.15f, 1f),
            searchBarCornerDp = (prefs[Keys.SEARCH_BAR_CORNER] ?: 26f).coerceIn(8f, 40f),
            searchBarGlow = prefs[Keys.SEARCH_BAR_GLOW] ?: true,
            launcherFont = enumOrDefault(prefs[Keys.LAUNCHER_FONT], ClockFontChoice.OUTFIT),
            pageAnimation = enumOrDefault(prefs[Keys.PAGE_ANIMATION], HomePageAnimation.DEPTH),
            dockStyle = enumOrDefault(prefs[Keys.DOCK_STYLE], DockStyle.GLASS),
            dockCornerDp = (prefs[Keys.DOCK_CORNER] ?: 30f).coerceIn(12f, 44f),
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
            floatingCompanionEnabled = prefs[Keys.FLOATING_COMPANION_ON] ?: false,
            floatingCompanionX = (prefs[Keys.FLOATING_COMPANION_X] ?: 0.82f).coerceIn(0f, 1f),
            floatingCompanionY = (prefs[Keys.FLOATING_COMPANION_Y] ?: 0.72f).coerceIn(0f, 1f),
            floatingCompanionSizeDp = (prefs[Keys.FLOATING_COMPANION_SIZE] ?: 110f).coerceIn(64f, 180f),
        )
    }

    val edgeLightingConfig: Flow<com.example.models.EdgeLightingConfig> = context.prismDataStore.data.map { prefs ->
        com.example.models.EdgeLightingConfig(
            enabled = prefs[Keys.EDGE_LIGHT_ON] ?: false,
            systemOverlayEnabled = prefs[Keys.EDGE_LIGHT_OVERLAY] ?: false,
            effect = enumOrDefault(prefs[Keys.EDGE_LIGHT_EFFECT], com.example.models.EdgeLightingEffect.GLOW_BORDER),
            colorHex = prefs[Keys.EDGE_LIGHT_COLOR] ?: 0xFF38BDF8,
            secondaryColorHex = prefs[Keys.EDGE_LIGHT_COLOR2] ?: 0xFFE879F9,
            useRainbow = prefs[Keys.EDGE_LIGHT_RAINBOW] ?: false,
            strokeWidthDp = (prefs[Keys.EDGE_LIGHT_WIDTH] ?: 6f).coerceIn(2f, 16f),
            cornerRadiusDp = (prefs[Keys.EDGE_LIGHT_CORNER] ?: 38f).coerceIn(0f, 64f),
            speed = (prefs[Keys.EDGE_LIGHT_SPEED] ?: 1.0f).coerceIn(0.4f, 2.5f),
            durationSeconds = (prefs[Keys.EDGE_LIGHT_DURATION] ?: 3.5f).coerceIn(1.5f, 8.0f),
            glowIntensity = (prefs[Keys.EDGE_LIGHT_GLOW] ?: 0.85f).coerceIn(0.2f, 1.0f),
            showBannerPill = prefs[Keys.EDGE_LIGHT_BANNER] ?: true,
        )
    }

    val interactiveWidgetsConfig: Flow<com.example.models.InteractiveWidgetsConfig> = context.prismDataStore.data.map { prefs ->
        com.example.models.InteractiveWidgetsConfig(
            habitLabel = prefs[Keys.HABIT_LABEL] ?: "Water Cups",
            habitCount = (prefs[Keys.HABIT_COUNT] ?: 0).coerceAtLeast(0),
            habitTarget = (prefs[Keys.HABIT_TARGET] ?: 8).coerceIn(1, 99),
            habitColorHex = prefs[Keys.HABIT_COLOR] ?: 0xFF38BDF8,
            batteryOrbColorHex = prefs[Keys.BATTERY_ORB_COLOR] ?: 0xFF34D399,
            focusMinutes = (prefs[Keys.FOCUS_MINUTES] ?: 25).coerceIn(1, 90),
            focusColorHex = prefs[Keys.FOCUS_COLOR] ?: 0xFFE879F9,
        )
    }

    suspend fun setMoodTheme(theme: MoodTheme) {
        context.prismDataStore.edit { it[Keys.MOOD_THEME] = theme.name }
    }

    suspend fun setDrawerConfig(config: DrawerConfig) {
        context.prismDataStore.edit {
            it[Keys.DRAWER_COLS] = config.columns
            it[Keys.DRAWER_ROWS] = config.rows
            it[Keys.DRAWER_LAYOUT_MODE] = config.layoutMode.name
            it[Keys.DRAWER_DENSITY] = config.density.name
            it[Keys.DRAWER_ORIENTATION] = config.scrollOrientation.name
            it[Keys.DOCK_COLS] = config.dockColumns
            it[Keys.DRAWER_ICON_SIZE] = config.iconSizeDp
            it[Keys.DRAWER_SHOW_LABELS] = config.showLabels
            it[Keys.ICON_SHAPE] = config.iconShape.name
            it[Keys.ICON_PACK] = config.iconPackStyle.name
            it[Keys.EDGE_DOCK] = config.honorEdgeDockEnabled
            it[Keys.DRAWER_SHOW_FAVS] = config.showFavoritesRow
            it[Keys.UNIFORM_ICON_BG] = config.uniformIconBacking
            it[Keys.UNIFORM_ICON_BG_HEX] = config.uniformIconBgHex
        }
    }

    suspend fun setMonetPalette(palette: CustomMonetPalette) {
        context.prismDataStore.edit {
            it[Keys.MONET_ENABLED] = palette.enabled
            it[Keys.MONET_PRIMARY] = palette.primaryHex
            it[Keys.MONET_SECONDARY] = palette.secondaryHex
            it[Keys.MONET_TERTIARY] = palette.tertiaryHex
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
            it[Keys.CLOCK_EFFECT] = config.clockEffect.name
            it[Keys.CLOCK_MSG] = config.customMessage
            it[Keys.CLOCK_SECONDS] = config.showSeconds
            it[Keys.CLOCK_DATE] = config.showDate
            it[Keys.CLOCK_24H] = config.use24Hour
            it[Keys.CLOCK_USE_MOOD] = config.useMoodAccent
            it[Keys.CLOCK_COLOR] = config.customColorHex
            it[Keys.CLOCK_SCALE] = config.clockScale
            it[Keys.CLOCK_OFF_X] = config.offsetX
            it[Keys.CLOCK_OFF_Y] = config.offsetY
            it[Keys.CLOCK_SPACING] = config.letterSpacingSp
            it[Keys.CLOCK_ROTATION] = config.rotationDeg
            it[Keys.CLOCK_GLOW] = config.glowStrength
            it[Keys.CLOCK_STROKE_SCALE] = config.strokeWeightScale
            it[Keys.CLOCK_DEPTH_ON] = config.depthEnabled
            it[Keys.CLOCK_DEPTH_STRENGTH] = config.depthStrength
            it[Keys.CLOCK_DEPTH_BEHIND_SUBJECT] = config.depthBehindSubject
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
            it[Keys.LOCK_MASK_FEATHER] = config.maskFeather
            it[Keys.LOCK_FG_OFF_X] = config.foregroundOffsetX
            it[Keys.LOCK_FG_OFF_Y] = config.foregroundOffsetY
            it[Keys.LOCK_FG_SCALE] = config.foregroundScale
            it[Keys.LOCK_CLOCK_H_BIAS] = config.clockHorizontalBias
            it[Keys.LOCK_CLOCK_BIAS] = config.clockVerticalBias
            it[Keys.LOCK_CLOCK_SCALE] = config.clockScale
            it[Keys.LOCK_CLOCK_ROT] = config.clockRotationDeg
            it[Keys.LOCK_3D_INTENSITY] = config.clock3DIntensity
            it[Keys.LOCK_CLOCK_FONT] = config.clockFont.name
            it[Keys.LOCK_CLOCK_MSG] = config.clockMessage
            it[Keys.LOCK_CLOCK_COLOR] = config.clockColorHex
            it[Keys.LOCK_24H] = config.use24Hour
            it[Keys.LOCK_SHOW_DATE] = config.showDate
            it[Keys.LOCK_ONLY_CLOCK] = config.lockOnlyClock
            it[Keys.LOCK_COVER_ON] = config.coverScreenEnabled
            it[Keys.LOCK_SMART_ADAPT] = config.smartAdaptEnabled
            it[Keys.LOCK_MIRROR_ON] = config.mirrorLayerEnabled
            it[Keys.LOCK_MIRROR_MODE] = config.mirrorLockMode.name
            it[Keys.LOCK_MIRROR_SALT] = config.mirrorSecretSalt
            it[Keys.LOCK_MIRROR_HASH] = config.mirrorSecretHash
        }
    }

    suspend fun setCompanionConfig(config: CompanionConfig) {
        context.prismDataStore.edit {
            it[Keys.COMP_STYLE] = config.style.name
            it[Keys.COMP_EYE_STYLE] = config.eyeStyle.name
            it[Keys.COMP_ACCESSORY] = config.accessory.name
            it[Keys.COMP_USE_CUSTOM] = config.useCustomColor
            it[Keys.COMP_PRIMARY] = config.primaryColorHex
            it[Keys.COMP_SECONDARY] = config.secondaryColorHex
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
            it[Keys.HOME_PAGE_COUNT] = config.homePageCount.coerceIn(1, 6)
            it[Keys.LOOP_PAGES] = config.loopPagesEnabled
            it[Keys.SUB_GRID] = config.subGridEnabled
            it[Keys.HOME_ICON_SIZE] = config.homeIconSizeDp.coerceIn(36f, 68f)
            it[Keys.HOME_PARALLAX] = config.homeParallaxEnabled
            it[Keys.HOME_PARALLAX_STRENGTH] = config.homeParallaxStrength.coerceIn(0f, 1.8f)
            it[Keys.HOME_PARTICLES] = config.homeParticleEffect.name
            it[Keys.HOME_THEME_PRESET] = config.homeThemePreset.name
            it[Keys.SEARCH_BAR_POS] = config.searchBarPosition.name
            it[Keys.SEARCH_ENGINE] = config.searchEngine.name
            it[Keys.CONTACTS_SEARCH_ON] = config.contactsSearchEnabled
            it[Keys.SEARCH_BAR_OPACITY] = config.searchBarOpacity.coerceIn(0.15f, 1f)
            it[Keys.SEARCH_BAR_CORNER] = config.searchBarCornerDp.coerceIn(8f, 40f)
            it[Keys.SEARCH_BAR_GLOW] = config.searchBarGlow
            it[Keys.LAUNCHER_FONT] = config.launcherFont.name
            it[Keys.PAGE_ANIMATION] = config.pageAnimation.name
            it[Keys.DOCK_STYLE] = config.dockStyle.name
            it[Keys.DOCK_CORNER] = config.dockCornerDp.coerceIn(12f, 44f)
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
            it[Keys.FLOATING_COMPANION_ON] = config.floatingCompanionEnabled
            it[Keys.FLOATING_COMPANION_X] = config.floatingCompanionX.coerceIn(0f, 1f)
            it[Keys.FLOATING_COMPANION_Y] = config.floatingCompanionY.coerceIn(0f, 1f)
            it[Keys.FLOATING_COMPANION_SIZE] = config.floatingCompanionSizeDp.coerceIn(64f, 180f)
        }
    }

    suspend fun setEdgeLightingConfig(config: com.example.models.EdgeLightingConfig) {
        context.prismDataStore.edit {
            it[Keys.EDGE_LIGHT_ON] = config.enabled
            it[Keys.EDGE_LIGHT_OVERLAY] = config.systemOverlayEnabled
            it[Keys.EDGE_LIGHT_EFFECT] = config.effect.name
            it[Keys.EDGE_LIGHT_COLOR] = config.colorHex
            it[Keys.EDGE_LIGHT_COLOR2] = config.secondaryColorHex
            it[Keys.EDGE_LIGHT_RAINBOW] = config.useRainbow
            it[Keys.EDGE_LIGHT_WIDTH] = config.strokeWidthDp
            it[Keys.EDGE_LIGHT_CORNER] = config.cornerRadiusDp
            it[Keys.EDGE_LIGHT_SPEED] = config.speed
            it[Keys.EDGE_LIGHT_DURATION] = config.durationSeconds
            it[Keys.EDGE_LIGHT_GLOW] = config.glowIntensity
            it[Keys.EDGE_LIGHT_BANNER] = config.showBannerPill
        }
    }

    suspend fun setInteractiveWidgetsConfig(config: com.example.models.InteractiveWidgetsConfig) {
        context.prismDataStore.edit {
            it[Keys.HABIT_LABEL] = config.habitLabel
            it[Keys.HABIT_COUNT] = config.habitCount
            it[Keys.HABIT_TARGET] = config.habitTarget
            it[Keys.HABIT_COLOR] = config.habitColorHex
            it[Keys.BATTERY_ORB_COLOR] = config.batteryOrbColorHex
            it[Keys.FOCUS_MINUTES] = config.focusMinutes
            it[Keys.FOCUS_COLOR] = config.focusColorHex
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
        raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
}
