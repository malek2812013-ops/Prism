package com.example.ui

import android.app.Application
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.AiIconGeneratorService
import com.example.ai.FirebaseSupport
import com.example.ai.IconGenResult
import com.example.ai.SmartInsightResult
import com.example.ai.SmartLauncherInsight
import com.example.ai.SmartSuggestionAiService
import com.example.data.AppUsageEntity
import com.example.data.CustomIconEntity
import com.example.data.HonorCompatHelper
import com.example.data.HonorDeviceInfo
import com.example.data.HonorHealthStatus
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherDatabase
import com.example.data.LauncherPreferences
import com.example.data.LauncherRepository
import com.example.data.RawInstalledApp
import com.example.data.SavedClockEntity
import com.example.graphics.DepthMaskProcessor
import com.example.models.ClockAnimation
import com.example.models.ClockConfig
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.CompanionConfig
import com.example.models.DrawerConfig
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.GlyphStroke
import com.example.models.HomeItemType
import com.example.models.HomeSlotItem
import com.example.models.HomeUpConfig
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.models.LauncherFolder
import com.example.models.LockScreenConfig
import com.example.models.MoodTheme
import com.example.models.SplitAppPair
import com.example.models.TimeMood
import com.example.models.WallpaperPreset
import com.example.models.WallpaperTarget
import com.example.models.WidgetBgConfig
import com.example.sensors.TiltSensorManager
import com.example.sensors.TiltState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

private const val TAG = "PrismLockVM"

sealed interface AiIconUiState {
    data object Idle : AiIconUiState
    data object Loading : AiIconUiState
    data class Success(val bitmap: Bitmap, val savedEntity: CustomIconEntity?) : AiIconUiState
    data class Error(val message: String) : AiIconUiState
}

sealed interface SmartInsightUiState {
    data object Idle : SmartInsightUiState
    data object Loading : SmartInsightUiState
    data class Success(val insight: SmartLauncherInsight) : SmartInsightUiState
    data class Error(val message: String) : SmartInsightUiState
}

class PrismLockViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LauncherDatabase.getInstance(application)
    private val prefs = LauncherPreferences(application)
    val appsRepo = InstalledAppsRepository(application)
    private val repo = LauncherRepository(application, db, prefs, appsRepo)
    private val tiltManager = TiltSensorManager(application)
    private val aiIconService = AiIconGeneratorService()
    private val smartInsightService = SmartSuggestionAiService()

    val aiAvailable: Boolean by lazy {
        FirebaseSupport.isConfigured(getApplication<Application>().applicationContext)
    }

    private val rawApps = MutableStateFlow<List<RawInstalledApp>>(emptyList())

    val moodTheme: StateFlow<MoodTheme> = repo.moodTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, MoodTheme.AURORA)

    val drawerConfig: StateFlow<DrawerConfig> = repo.drawerConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, DrawerConfig())

    val widgetBgConfig: StateFlow<WidgetBgConfig> = repo.widgetBgConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, WidgetBgConfig())

    val clockConfig: StateFlow<ClockConfig> = repo.clockConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, ClockConfig())

    val lockScreenConfig: StateFlow<LockScreenConfig> = repo.lockScreenConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, LockScreenConfig())

    val companionConfig: StateFlow<CompanionConfig> = repo.companionConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, CompanionConfig())

    val homeUpConfig: StateFlow<HomeUpConfig> = repo.homeUpConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, HomeUpConfig())

    val edgeLightingConfig: StateFlow<com.example.models.EdgeLightingConfig> = repo.edgeLightingConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.example.models.EdgeLightingConfig())

    val interactiveWidgetsConfig: StateFlow<com.example.models.InteractiveWidgetsConfig> = repo.interactiveWidgetsConfig
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.example.models.InteractiveWidgetsConfig())

    val monetPalette: StateFlow<com.example.models.CustomMonetPalette> = repo.monetPalette
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.example.models.CustomMonetPalette())

    private val _activeEdgeEvent = MutableStateFlow<com.example.services.EdgeLightingEvent?>(null)
    val activeEdgeEvent: StateFlow<com.example.services.EdgeLightingEvent?> = _activeEdgeEvent.asStateFlow()

    val honorDeviceInfo: HonorDeviceInfo = HonorCompatHelper.getDeviceInfo()

    private val _honorHealth = MutableStateFlow(
        HonorCompatHelper.checkHealth(application, appsRepo.isDefaultHomeLauncher())
    )
    val honorHealth: StateFlow<HonorHealthStatus> = _honorHealth.asStateFlow()

    val customIcons: StateFlow<List<CustomIconEntity>> = repo.customIconsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val handwritingGlyphs: StateFlow<Map<Char, List<GlyphStroke>>> = repo.handwritingGlyphsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val splitPairs: StateFlow<List<SplitAppPair>> = repo.splitPairsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val savedClocks: StateFlow<List<SavedClockEntity>> = repo.savedClocksFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folders: StateFlow<List<LauncherFolder>> = repo.foldersFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val homeItems: StateFlow<List<HomeSlotItem>> = repo.homeItemsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tiltState: StateFlow<TiltState> = tiltManager.observeTilt()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TiltState())

    val installedApps: StateFlow<List<InstalledApp>> = combine(
        rawApps,
        repo.usageFlow,
        repo.customIconsFlow
    ) { raw, usageList, icons ->
        val usageMap = usageList.associateBy { it.packageName }
        val iconByPkg = icons.filter { !it.assignedPackage.isNullOrBlank() }
            .associate { it.assignedPackage!! to it.filePath }
        raw.map { app ->
            val u = usageMap[app.packageName]
            InstalledApp(
                packageName = app.packageName,
                label = app.label,
                launchCount = u?.launchCount ?: 0,
                lastLaunchedMillis = u?.lastLaunchedMillis ?: 0L,
                isHidden = u?.isHidden ?: false,
                isLocked = u?.isLocked ?: false,
                customIconPath = iconByPkg[app.packageName],
                isSystemApp = app.isSystemApp,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val suggestedApps: StateFlow<List<InstalledApp>> = combine(
        installedApps,
        repo.usageFlow
    ) { apps, usageList ->
        repo.rankSuggestedApps(apps, usageList, limit = 8)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalLaunches: StateFlow<Int> = repo.usageFlow
        .combine(rawApps) { usageList, _ -> usageList.sumOf { it.launchCount } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _aiIconState = MutableStateFlow<AiIconUiState>(AiIconUiState.Idle)
    val aiIconState: StateFlow<AiIconUiState> = _aiIconState.asStateFlow()

    private val _smartInsightState = MutableStateFlow<SmartInsightUiState>(SmartInsightUiState.Idle)
    val smartInsightState: StateFlow<SmartInsightUiState> = _smartInsightState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        refreshInstalledApps()
        viewModelScope.launch {
            com.example.services.EdgeLightingBus.events.collect { event ->
                if (edgeLightingConfig.value.enabled) {
                    _activeEdgeEvent.value = event
                    val durMs = (edgeLightingConfig.value.durationSeconds.coerceIn(1.5f, 8f) * 1000f).toLong()
                    kotlinx.coroutines.delay(durMs)
                    if (_activeEdgeEvent.value?.id == event.id) {
                        _activeEdgeEvent.value = null
                    }
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            rawApps.value = appsRepo.loadLaunchableApps()
        }
    }

    fun refreshHonorHealth() {
        _honorHealth.value = HonorCompatHelper.checkHealth(getApplication(), appsRepo.isDefaultHomeLauncher())
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    private fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun launchApp(app: InstalledApp) {
        viewModelScope.launch {
            repo.recordAppLaunch(app.packageName)
        }
        val launched = appsRepo.launchApp(app.packageName)
        if (!launched) {
            postToast("Could not open ${app.label}")
        }
    }

    fun launchAppAdjacent(app: InstalledApp) {
        viewModelScope.launch {
            repo.recordAppLaunch(app.packageName)
        }
        val ok = appsRepo.launchAppAdjacent(app.packageName)
        if (!ok) {
            postToast("Split-screen launch unavailable for ${app.label}")
        } else {
            postToast("Launching ${app.label} in split view")
        }
    }

    fun launchSplitPair(pair: SplitAppPair) {
        viewModelScope.launch {
            repo.recordAppLaunch(pair.firstPackage)
            repo.recordAppLaunch(pair.secondPackage)
        }
        appsRepo.launchSplitPair(pair.firstPackage, pair.secondPackage)
    }

    fun showMessage(msg: String) = postToast(msg)

    fun toggleHideApp(packageName: String) {
        viewModelScope.launch {
            repo.toggleHidden(packageName)
        }
    }

    fun toggleLockApp(packageName: String) {
        viewModelScope.launch {
            repo.toggleLocked(packageName)
        }
    }

    fun launchAppWithLockCheck(context: android.content.Context, app: InstalledApp) {
        if (!app.isLocked) {
            launchApp(app)
            return
        }
        com.example.data.BiometricAppLockHelper.authenticate(
            context = context,
            title = "Unlock ${app.label}",
            subtitle = "Verify fingerprint, face, or PIN to open",
            onSuccess = { launchApp(app) },
            onFailure = { msg -> postToast(msg) }
        )
    }

    fun applyHomeThemePreset(preset: com.example.models.HomeThemePreset) {
        viewModelScope.launch {
            updateHomeUpConfig { it.copy(homeThemePreset = preset) }
            if (preset == com.example.models.HomeThemePreset.WALLPAPER_MONET) {
                extractAndApplyMonetPalette()
            } else {
                repo.preferences.setMonetPalette(monetPalette.value.copy(enabled = false))
                repo.preferences.setMoodTheme(preset.moodTheme)
                postToast("Applied ${preset.displayName} theme")
            }
        }
    }

    fun extractAndApplyMonetPalette() {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val lock = lockScreenConfig.value
            val resId = when (lock.wallpaperPreset) {
                WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
                WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
                WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
                WallpaperPreset.CUSTOM_PHOTO -> null
            }
            val bmp = DepthMaskProcessor.decodeSampledWallpaper(
                context = app,
                drawableResId = resId,
                customUri = if (lock.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) lock.customWallpaperUri else null,
                maxDimen = 360
            )
            val analysis = com.example.graphics.WallpaperSceneAnalyzer.analyze(bmp, null)
            val palette = com.example.models.CustomMonetPalette(
                enabled = true,
                primaryHex = analysis.accentHex,
                secondaryHex = analysis.secondaryHex,
                tertiaryHex = if (analysis.isLightSky) 0xFF152744 else 0xFF34D399,
            )
            repo.preferences.setMonetPalette(palette)
            repo.preferences.setHomeUpConfig(homeUpConfig.value.copy(homeThemePreset = com.example.models.HomeThemePreset.WALLPAPER_MONET))
            postToast("Monet palette applied (${analysis.sceneLabel})")
        }
    }

    fun clearMonetPalette() {
        viewModelScope.launch {
            repo.preferences.setMonetPalette(monetPalette.value.copy(enabled = false))
            postToast("Monet colors reset")
        }
    }

    suspend fun exportBackupJson(): String = com.example.data.LauncherBackupManager.exportToJson(db, prefs)

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = com.example.data.LauncherBackupManager.importFromJson(rawJson, db, prefs, repo)
            res.onSuccess { info ->
                postToast("Restored ${info.restoredItems} items & ${info.restoredFolders} folders")
            }.onFailure { err ->
                postToast(err.localizedMessage ?: "Invalid backup JSON")
            }
        }
    }

    fun createSplitPair(title: String, firstPkg: String, secondPkg: String) {
        viewModelScope.launch {
            repo.addSplitPair(title, firstPkg, secondPkg)
            postToast("Saved Honor split pair: $title")
        }
    }

    fun deleteSplitPair(id: Long) {
        viewModelScope.launch {
            repo.deleteSplitPair(id)
        }
    }

    fun setMoodTheme(theme: MoodTheme) {
        viewModelScope.launch {
            repo.preferences.setMoodTheme(theme)
        }
    }

    fun updateDrawerConfig(transform: (DrawerConfig) -> DrawerConfig) {
        viewModelScope.launch {
            repo.preferences.setDrawerConfig(transform(drawerConfig.value))
        }
    }

    fun updateWidgetBgConfig(transform: (WidgetBgConfig) -> WidgetBgConfig) {
        viewModelScope.launch {
            repo.preferences.setWidgetBgConfig(transform(widgetBgConfig.value))
        }
    }

    fun updateClockConfig(transform: (ClockConfig) -> ClockConfig) {
        viewModelScope.launch {
            repo.preferences.setClockConfig(transform(clockConfig.value))
        }
    }

    fun updateLockScreenConfig(transform: (LockScreenConfig) -> LockScreenConfig) {
        viewModelScope.launch {
            repo.preferences.setLockScreenConfig(transform(lockScreenConfig.value))
        }
    }

    fun updateCompanionConfig(transform: (CompanionConfig) -> CompanionConfig) {
        viewModelScope.launch {
            repo.preferences.setCompanionConfig(transform(companionConfig.value))
        }
    }

    fun updateHomeUpConfig(transform: (HomeUpConfig) -> HomeUpConfig) {
        viewModelScope.launch {
            repo.preferences.setHomeUpConfig(transform(homeUpConfig.value))
        }
    }

    fun updateEdgeLightingConfig(transform: (com.example.models.EdgeLightingConfig) -> com.example.models.EdgeLightingConfig) {
        viewModelScope.launch {
            repo.preferences.setEdgeLightingConfig(transform(edgeLightingConfig.value))
        }
    }

    fun updateInteractiveWidgetsConfig(transform: (com.example.models.InteractiveWidgetsConfig) -> com.example.models.InteractiveWidgetsConfig) {
        viewModelScope.launch {
            repo.preferences.setInteractiveWidgetsConfig(transform(interactiveWidgetsConfig.value))
        }
    }

    fun triggerTestEdgeLighting() {
        viewModelScope.launch {
            val ev = com.example.services.EdgeLightingEvent(
                id = System.currentTimeMillis(),
                appName = "PrismLock Edge+",
                title = "New message preview"
            )
            _activeEdgeEvent.value = ev
            val durMs = (edgeLightingConfig.value.durationSeconds.coerceIn(1.5f, 8f) * 1000f).toLong()
            kotlinx.coroutines.delay(durMs)
            if (_activeEdgeEvent.value?.id == ev.id) {
                _activeEdgeEvent.value = null
            }
        }
    }

    fun openLiveDepthWallpaperPicker() {
        val app = getApplication<Application>()
        val component = android.content.ComponentName(app, com.example.services.PrismLockLiveWallpaperService::class.java)
        val opened = HonorCompatHelper.openLiveWallpaperPicker(app, component)
        if (!opened) {
            postToast("Open Honor Wallpaper → Live Wallpapers → PrismLock 3D Depth Clock")
        }
    }

    fun pinClockPreset(name: String, config: ClockConfig) {
        viewModelScope.launch {
            repo.preferences.setClockConfig(config)
            repo.saveClockPreset(name, config)
            postToast("Clock pinned to Home Screen")
        }
    }

    fun applySavedClock(saved: SavedClockEntity) {
        viewModelScope.launch {
            val config = ClockConfig(
                style = runCatching { ClockStylePreset.valueOf(saved.style) }.getOrDefault(ClockStylePreset.DIGITAL_BOLD),
                font = runCatching { ClockFontChoice.valueOf(saved.font) }.getOrDefault(ClockFontChoice.OUTFIT),
                animation = runCatching { ClockAnimation.valueOf(saved.animation) }.getOrDefault(ClockAnimation.BREATHE),
                customMessage = saved.message,
                showSeconds = saved.showSeconds,
                showDate = saved.showDate,
                customColorHex = saved.colorHex,
            )
            repo.preferences.setClockConfig(config)
            postToast("Applied \"${saved.name}\" to Home")
        }
    }

    fun deleteSavedClock(id: Long) {
        viewModelScope.launch {
            repo.deleteClockPreset(id)
        }
    }

    fun saveGlyph(ch: Char, strokes: List<GlyphStroke>) {
        viewModelScope.launch {
            repo.saveGlyph(ch, strokes)
        }
    }

    fun clearAllGlyphs() {
        viewModelScope.launch {
            repo.clearAllGlyphs()
            postToast("Cleared handwriting glyphs")
        }
    }

    fun clearUsageHistory() {
        viewModelScope.launch {
            repo.clearUsageHistory()
            postToast("Smart usage habits reset")
        }
    }

    fun generateAiIcon(
        prompt: String,
        stylePreset: String,
        targetApp: InstalledApp?,
    ) {
        if (prompt.isBlank() && targetApp == null) {
            _aiIconState.value = AiIconUiState.Error("Describe the icon you want to create.")
            return
        }
        if (!aiAvailable) {
            _aiIconState.value = AiIconUiState.Error(FirebaseSupport.MISSING_CONFIG_MESSAGE)
            return
        }
        viewModelScope.launch {
            _aiIconState.value = AiIconUiState.Loading
            when (
                val result = aiIconService.generateAppIcon(
                    userPrompt = prompt.ifBlank { targetApp?.label ?: "Prism app icon" },
                    stylePreset = stylePreset,
                    targetAppName = targetApp?.label,
                    moodAccentName = moodTheme.value.displayName,
                )
            ) {
                is IconGenResult.Success -> {
                    val saved = repo.saveGeneratedIcon(
                        bitmap = result.bitmap,
                        label = targetApp?.label ?: prompt.take(24),
                        prompt = prompt.ifBlank { stylePreset },
                        style = stylePreset,
                        assignPackage = targetApp?.packageName,
                    )
                    _aiIconState.value = AiIconUiState.Success(result.bitmap, saved)
                    postToast(
                        if (targetApp != null) "Applied AI icon to ${targetApp.label}"
                        else "AI icon saved to your studio"
                    )
                }
                is IconGenResult.Error -> {
                    _aiIconState.value = AiIconUiState.Error(result.message)
                }
            }
        }
    }

    fun assignCustomIcon(iconId: String, packageName: String?) {
        viewModelScope.launch {
            repo.assignIconToPackage(iconId, packageName)
            postToast(if (packageName != null) "Icon applied" else "Icon unassigned")
        }
    }

    fun deleteCustomIcon(icon: CustomIconEntity) {
        viewModelScope.launch {
            repo.deleteCustomIcon(icon)
            postToast("Deleted icon")
        }
    }

    fun clearAiIconError() {
        _aiIconState.value = AiIconUiState.Idle
    }

    fun requestSmartInsight() {
        if (!aiAvailable) {
            _smartInsightState.value = SmartInsightUiState.Error(FirebaseSupport.MISSING_CONFIG_MESSAGE)
            return
        }
        viewModelScope.launch {
            _smartInsightState.value = SmartInsightUiState.Loading
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val timeMood = TimeMood.forHour(hour)
            val topLabels = suggestedApps.value.take(5).map { it.label }
            when (
                val result = smartInsightService.generateInsight(
                    timeOfDayLabel = timeMood.displayName,
                    topApps = topLabels,
                    currentMood = moodTheme.value.displayName,
                    totalLaunches = totalLaunches.value,
                )
            ) {
                is SmartInsightResult.Success -> {
                    _smartInsightState.value = SmartInsightUiState.Success(result.insight)
                }
                is SmartInsightResult.Error -> {
                    _smartInsightState.value = SmartInsightUiState.Error(result.message)
                }
            }
        }
    }

    fun applyRecommendedMood(moodName: String) {
        val mood = runCatching { MoodTheme.valueOf(moodName) }.getOrNull() ?: return
        setMoodTheme(mood)
        postToast("Switched mood to ${mood.displayName}")
    }

    fun applyLockWallpaperToSystem(
        config: LockScreenConfig,
        target: WallpaperTarget = WallpaperTarget.BOTH,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val app = getApplication<Application>()
                val wm = WallpaperManager.getInstance(app)
                val drawableRes = when (config.wallpaperPreset) {
                    WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
                    WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
                    WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
                    WallpaperPreset.CUSTOM_PHOTO -> null
                }
                // Downsample safely to avoid OOM crashes on high-megapixel Honor cameras (50MP/200MP)
                val bitmap: Bitmap? = DepthMaskProcessor.decodeSampledWallpaper(
                    context = app,
                    drawableResId = drawableRes,
                    customUri = if (config.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) config.customWallpaperUri else null,
                    maxDimen = 2048
                )
                if (bitmap != null) {
                    val flags = when (target) {
                        WallpaperTarget.LOCK_ONLY -> WallpaperManager.FLAG_LOCK
                        WallpaperTarget.HOME_ONLY -> WallpaperManager.FLAG_SYSTEM
                        WallpaperTarget.BOTH -> WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
                    }
                    try {
                        wm.setBitmap(bitmap, null, true, flags)
                        postToast("Wallpaper applied (${target.displayName})")
                    } catch (sec: Exception) {
                        // Some MagicOS builds restrict FLAG_LOCK separately — gracefully fall back to BOTH
                        if (target == WallpaperTarget.LOCK_ONLY) {
                            wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM)
                            postToast("MagicOS required setting both Lock & Home")
                        } else {
                            throw sec
                        }
                    }
                } else {
                    postToast("Pick a wallpaper first")
                }
            }.onFailure { e ->
                Log.e(TAG, "Failed setting wallpaper", e)
                postToast("Could not set system wallpaper: ${e.localizedMessage}")
            }
        }
    }

    suspend fun loadAppIcon(pkg: String): Bitmap? = appsRepo.loadAppIconBitmap(pkg)

    suspend fun loadCustomIconFile(path: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(path) else null
        }.getOrNull()
    }

    fun placeAppAt(row: Int, col: Int, isDock: Boolean, packageName: String, page: Int = 0) {
        viewModelScope.launch {
            val id = java.util.UUID.randomUUID().toString()
            repo.upsertHomeItem(
                HomeSlotItem(
                    id = id,
                    row = row,
                    col = col,
                    isDock = isDock,
                    spanCols = 1,
                    itemType = HomeItemType.APP,
                    packageName = packageName,
                    page = if (isDock) 0 else page.coerceAtLeast(0),
                )
            )
        }
    }

    fun placeWidgetAt(
        row: Int,
        col: Int,
        type: HomeItemType,
        spanCols: Int = homeUpConfig.value.homeCols,
        spanRows: Int = 1,
        page: Int = 0,
        photoUri: String? = null,
        customConfigJson: String? = null,
    ) {
        viewModelScope.launch {
            val cols = homeUpConfig.value.homeCols
            val rows = homeUpConfig.value.homeRows
            val safeSpanCols = spanCols.coerceIn(1, cols)
            val safeSpanRows = spanRows.coerceIn(1, rows)
            val id = java.util.UUID.randomUUID().toString()
            val safeCol = if (safeSpanCols >= cols) 0 else col.coerceIn(0, cols - safeSpanCols)
            val safeRow = row.coerceIn(0, rows - safeSpanRows)
            repo.upsertHomeItem(
                HomeSlotItem(
                    id = id,
                    row = safeRow,
                    col = safeCol,
                    isDock = false,
                    spanCols = safeSpanCols,
                    spanRows = safeSpanRows,
                    itemType = type,
                    page = page.coerceAtLeast(0),
                    photoUri = photoUri,
                    customConfigJson = customConfigJson,
                )
            )
            postToast("Added to Home")
        }
    }

    fun placeSystemWidgetAt(
        row: Int,
        col: Int,
        page: Int,
        appWidgetId: Int,
        spanCols: Int = homeUpConfig.value.homeCols,
        spanRows: Int = 2,
    ) {
        viewModelScope.launch {
            val cols = homeUpConfig.value.homeCols
            val rows = homeUpConfig.value.homeRows
            val safeSpanCols = spanCols.coerceIn(1, cols)
            val safeSpanRows = spanRows.coerceIn(1, rows)
            val safeCol = if (safeSpanCols >= cols) 0 else col.coerceIn(0, cols - safeSpanCols)
            val safeRow = row.coerceIn(0, rows - safeSpanRows)
            repo.upsertHomeItem(
                HomeSlotItem(
                    id = java.util.UUID.randomUUID().toString(),
                    row = safeRow,
                    col = safeCol,
                    isDock = false,
                    spanCols = safeSpanCols,
                    spanRows = safeSpanRows,
                    itemType = HomeItemType.WIDGET_SYSTEM,
                    page = page.coerceAtLeast(0),
                    appWidgetId = appWidgetId,
                )
            )
            postToast("Added Android widget to Home")
        }
    }

    fun addWidgetToStack(anchorItem: HomeSlotItem, newType: HomeItemType) {
        viewModelScope.launch {
            val groupId = anchorItem.stackGroupId ?: java.util.UUID.randomUUID().toString()
            if (anchorItem.stackGroupId == null) {
                repo.upsertHomeItem(anchorItem.copy(stackGroupId = groupId), replaceOverlap = false)
            }
            repo.upsertHomeItem(
                HomeSlotItem(
                    id = java.util.UUID.randomUUID().toString(),
                    row = anchorItem.row,
                    col = anchorItem.col,
                    isDock = false,
                    spanCols = anchorItem.spanCols,
                    spanRows = anchorItem.spanRows,
                    itemType = newType,
                    page = anchorItem.page,
                    offsetXFrac = anchorItem.offsetXFrac,
                    offsetYFrac = anchorItem.offsetYFrac,
                    stackGroupId = groupId,
                ),
                replaceOverlap = false
            )
            postToast("Stacked widget — swipe left/right to flip!")
        }
    }

    fun nudgeHomeItemSubGrid(item: HomeSlotItem, offsetXFrac: Float, offsetYFrac: Float) {
        viewModelScope.launch {
            repo.upsertHomeItem(
                item.copy(
                    offsetXFrac = offsetXFrac.coerceIn(-0.55f, 0.55f),
                    offsetYFrac = offsetYFrac.coerceIn(-0.55f, 0.55f),
                ),
                replaceOverlap = false
            )
        }
    }

    fun placeWidgetOnNextFreeRow(type: HomeItemType, spanCols: Int = homeUpConfig.value.homeCols, spanRows: Int = 1) {
        val rows = homeUpConfig.value.homeRows
        val occupiedRows = buildSet {
            homeItems.value.filter { !it.isDock && it.page == 0 }.forEach { item ->
                for (r in item.row until (item.row + item.spanRows)) add(r)
            }
        }
        val freeRow = (0 until rows).firstOrNull { it !in occupiedRows } ?: 0
        placeWidgetAt(row = freeRow, col = 0, type = type, spanCols = spanCols, spanRows = spanRows, page = 0)
    }

    fun resizeHomeItem(item: HomeSlotItem, newSpanCols: Int, newSpanRows: Int) {
        viewModelScope.launch {
            val cols = homeUpConfig.value.homeCols
            val rows = homeUpConfig.value.homeRows
            val safeCols = newSpanCols.coerceIn(1, cols)
            val safeRows = newSpanRows.coerceIn(1, rows.coerceAtMost(4))
            val safeCol = item.col.coerceIn(0, cols - safeCols)
            val safeRow = item.row.coerceIn(0, rows - safeRows)
            repo.upsertHomeItem(
                item.copy(
                    row = safeRow,
                    col = safeCol,
                    spanCols = safeCols,
                    spanRows = safeRows,
                )
            )
        }
    }

    fun placeClockWidgetOnHome() {
        val desiredRows = if (clockConfig.value.depthBehindSubject) 2 else 1
        val exists = homeItems.value.any { !it.isDock && it.itemType == HomeItemType.WIDGET_CLOCK }
        if (exists) {
            postToast("Clock widget updated on Home")
            return
        }
        placeWidgetOnNextFreeRow(HomeItemType.WIDGET_CLOCK, spanCols = homeUpConfig.value.homeCols, spanRows = desiredRows)
    }

    fun createAndPlaceFolder(
        row: Int,
        col: Int,
        isDock: Boolean,
        name: String,
        openLayout: FolderOpenLayout = homeUpConfig.value.defaultFolderLayout,
        pageStyle: FolderPageStyle = FolderPageStyle.MINI_GRID,
        iconShape: IconShapeType = drawerConfig.value.iconShape,
        tintHex: Long = moodTheme.value.primaryHex,
        appPackages: List<String> = emptyList(),
        page: Int = 0,
        popupStyle: Boolean = true,
    ) {
        viewModelScope.launch {
            val folderId = java.util.UUID.randomUUID().toString()
            val folder = LauncherFolder(
                id = folderId,
                name = name.ifBlank { "Folder" },
                openLayout = openLayout,
                pageStyle = pageStyle,
                iconShape = iconShape,
                tintHex = tintHex,
                tintAlpha = 0.28f,
                showLabel = true,
                appPackages = appPackages,
                popupStyle = popupStyle,
            )
            repo.upsertFolder(folder)
            repo.upsertHomeItem(
                HomeSlotItem(
                    id = java.util.UUID.randomUUID().toString(),
                    row = row,
                    col = col,
                    isDock = isDock,
                    spanCols = 1,
                    itemType = HomeItemType.FOLDER,
                    folderId = folderId,
                    page = if (isDock) 0 else page.coerceAtLeast(0),
                )
            )
            postToast("Created folder \"${folder.name}\"")
        }
    }

    fun updateFolder(folder: LauncherFolder) {
        viewModelScope.launch {
            repo.upsertFolder(folder)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            repo.deleteFolder(folderId)
            postToast("Folder removed")
        }
    }

    fun removeHomeItem(id: String) {
        viewModelScope.launch {
            val existing = homeItems.value.firstOrNull { it.id == id }
            if (existing != null && existing.appWidgetId > 0) {
                com.example.data.HomeAppWidgetManager.deleteWidgetId(getApplication(), existing.appWidgetId)
            }
            repo.removeHomeItem(id)
        }
    }

    fun clearHomeLayout() {
        viewModelScope.launch {
            repo.clearHomeLayout()
            postToast("Home page & Dock cleared")
        }
    }

    fun moveHomeItemTo(item: HomeSlotItem, targetRow: Int, targetCol: Int, targetDock: Boolean) {
        viewModelScope.launch {
            repo.removeHomeItem(item.id)
            val cols = if (targetDock) drawerConfig.value.dockColumns else homeUpConfig.value.homeCols
            val safeCol = if (item.spanCols >= cols) 0 else targetCol.coerceIn(0, cols - item.spanCols)
            val safeRow = if (targetDock) 0 else targetRow.coerceIn(0, homeUpConfig.value.homeRows - 1)
            repo.upsertHomeItem(item.copy(row = safeRow, col = safeCol, isDock = targetDock))
        }
    }

    fun updateHomeItemTransform(
        item: HomeSlotItem,
        rotationZ: Float,
        scale: Float,
        tiltX: Float,
        tiltY: Float,
    ) {
        viewModelScope.launch {
            repo.upsertHomeItem(
                item.copy(
                    rotationZ = rotationZ.coerceIn(-180f, 180f),
                    scale = scale.coerceIn(0.5f, 2f),
                    tiltX = tiltX.coerceIn(-45f, 45f),
                    tiltY = tiltY.coerceIn(-45f, 45f),
                ),
                replaceOverlap = false
            )
        }
    }

    fun applyTransformToAllItems(rotationZ: Float, scale: Float, tiltX: Float, tiltY: Float) {
        viewModelScope.launch {
            homeItems.value.forEach { item ->
                repo.upsertHomeItem(
                    item.copy(
                        rotationZ = rotationZ.coerceIn(-180f, 180f),
                        scale = scale.coerceIn(0.5f, 2f),
                        tiltX = tiltX.coerceIn(-45f, 45f),
                        tiltY = tiltY.coerceIn(-45f, 45f),
                    ),
                    replaceOverlap = false
                )
            }
            postToast("Applied to all home items")
        }
    }

    fun resetAllItemTransforms() {
        viewModelScope.launch {
            homeItems.value.forEach { item ->
                repo.upsertHomeItem(
                    item.copy(rotationZ = 0f, scale = 1f, tiltX = 0f, tiltY = 0f),
                    replaceOverlap = false
                )
            }
            postToast("Reset all item angles")
        }
    }

    fun compactHomePages() {
        viewModelScope.launch {
            val items = homeItems.value.filter { !it.isDock }
            val usedPages = items.map { it.page }.distinct().sorted()
            val pageMap = usedPages.withIndex().associate { (index, oldPage) -> oldPage to index }
            items.forEach { item ->
                val newPage = pageMap[item.page] ?: return@forEach
                if (newPage != item.page) {
                    repo.upsertHomeItem(item.copy(page = newPage), replaceOverlap = false)
                }
            }
            val config = homeUpConfig.value
            val newCount = usedPages.size.coerceIn(1, 6)
            if (newCount != config.homePageCount) {
                repo.preferences.setHomeUpConfig(config.copy(homePageCount = newCount))
            }
            postToast(if (newCount < config.homePageCount) "Empty pages removed" else "Pages are already compact")
        }
    }

    fun placeAppInFirstFreeHomeSlot(app: InstalledApp) {
        val rows = homeUpConfig.value.homeRows
        val cols = homeUpConfig.value.homeCols
        val current = homeItems.value.filter { !it.isDock }
        val occupied = buildSet {
            current.forEach { item ->
                for (r in item.row until (item.row + item.spanRows).coerceAtMost(rows)) {
                    for (c in item.col until (item.col + item.spanCols).coerceAtMost(cols)) {
                        add(r to c)
                    }
                }
            }
        }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if ((r to c) !in occupied) {
                    placeAppAt(r, c, isDock = false, packageName = app.packageName)
                    postToast("Added ${app.label} to Home")
                    return
                }
            }
        }
        postToast("Home ${rows}×${cols} page is full")
    }

    fun placeAppInFirstFreeDockSlot(app: InstalledApp) {
        val dockCols = drawerConfig.value.dockColumns
        val occupiedCols = homeItems.value.filter { it.isDock }.map { it.col }.toSet()
        for (c in 0 until dockCols) {
            if (c !in occupiedCols) {
                placeAppAt(0, c, isDock = true, packageName = app.packageName)
                postToast("Pinned ${app.label} to Dock")
                return
            }
        }
        postToast("Dock is full")
    }
}
