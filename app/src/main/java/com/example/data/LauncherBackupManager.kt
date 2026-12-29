package com.example.data

import com.example.models.ClockAnimation
import com.example.models.ClockConfig
import com.example.models.ClockEffectType
import com.example.models.ClockFontChoice
import com.example.models.ClockStylePreset
import com.example.models.CustomMonetPalette
import com.example.models.DockStyle
import com.example.models.DrawerConfig
import com.example.models.DrawerDensity
import com.example.models.DrawerScrollOrientation
import com.example.models.EdgeHandleSide
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.HomeGestureAction
import com.example.models.HomeItemType
import com.example.models.HomeParticleEffect
import com.example.models.HomeSlotItem
import com.example.models.HomeThemePreset
import com.example.models.HomeUpConfig
import com.example.models.IconPackStyle
import com.example.models.IconShapeType
import com.example.models.LauncherFolder
import com.example.models.MoodTheme
import com.example.models.SearchBarPosition
import com.example.models.SearchEngine
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class BackupImportResult(
    val restoredItems: Int,
    val restoredFolders: Int,
)

/**
 * Full Nova-grade JSON backup & restore of the user's PrismLock layout, folders,
 * sub-grid offsets, widget stacks, themes, Monet palette, clock FX, and drawer config.
 */
object LauncherBackupManager {

    suspend fun exportToJson(
        db: LauncherDatabase,
        prefs: LauncherPreferences,
    ): String {
        val mood = prefs.moodTheme.first()
        val monet = prefs.monetPalette.first()
        val drawer = prefs.drawerConfig.first()
        val homeUp = prefs.homeUpConfig.first()
        val clock = prefs.clockConfig.first()
        val items = db.homeItemDao().observeAll().first()
        val folders = db.folderDao().observeAll().first()

        val root = JSONObject().apply {
            put("app", "PrismLock")
            put("schemaVersion", 4)
            put("exportedAtMillis", System.currentTimeMillis())
            put("moodTheme", mood.name)

            put("monet", JSONObject().apply {
                put("enabled", monet.enabled)
                put("primaryHex", monet.primaryHex)
                put("secondaryHex", monet.secondaryHex)
                put("tertiaryHex", monet.tertiaryHex)
            })

            put("drawer", JSONObject().apply {
                put("columns", drawer.columns)
                put("rows", drawer.rows)
                put("layoutMode", drawer.layoutMode.name)
                put("density", drawer.density.name)
                put("scrollOrientation", drawer.scrollOrientation.name)
                put("dockColumns", drawer.dockColumns)
                put("iconSizeDp", drawer.iconSizeDp.toDouble())
                put("showLabels", drawer.showLabels)
                put("iconShape", drawer.iconShape.name)
                put("iconPackStyle", drawer.iconPackStyle.name)
                put("showFavoritesRow", drawer.showFavoritesRow)
                put("uniformIconBacking", drawer.uniformIconBacking)
                put("uniformIconBgHex", drawer.uniformIconBgHex)
            })

            put("homeUp", JSONObject().apply {
                put("homeRows", homeUp.homeRows)
                put("homeCols", homeUp.homeCols)
                put("homePageCount", homeUp.homePageCount)
                put("loopPagesEnabled", homeUp.loopPagesEnabled)
                put("subGridEnabled", homeUp.subGridEnabled)
                put("homeIconSizeDp", homeUp.homeIconSizeDp.toDouble())
                put("homeParallaxEnabled", homeUp.homeParallaxEnabled)
                put("homeParallaxStrength", homeUp.homeParallaxStrength.toDouble())
                put("homeParticleEffect", homeUp.homeParticleEffect.name)
                put("homeThemePreset", homeUp.homeThemePreset.name)
                put("searchBarPosition", homeUp.searchBarPosition.name)
                put("searchEngine", homeUp.searchEngine.name)
                put("searchBarOpacity", homeUp.searchBarOpacity.toDouble())
                put("searchBarCornerDp", homeUp.searchBarCornerDp.toDouble())
                put("searchBarGlow", homeUp.searchBarGlow)
                put("launcherFont", homeUp.launcherFont.name)
                put("pageAnimation", homeUp.pageAnimation.name)
                put("dockStyle", homeUp.dockStyle.name)
                put("dockCornerDp", homeUp.dockCornerDp.toDouble())
                put("defaultFolderLayout", homeUp.defaultFolderLayout.name)
                put("swipeDownAction", homeUp.swipeDownAction.name)
                put("doubleTapAction", homeUp.doubleTapAction.name)
                put("edgeHandleEnabled", homeUp.edgeHandleEnabled)
                put("edgeHandleSide", homeUp.edgeHandleSide.name)
                put("edgeHandleVerticalBias", homeUp.edgeHandleVerticalBias.toDouble())
                put("edgeHandleAction", homeUp.edgeHandleAction.name)
                put("edgeHandleOpacity", homeUp.edgeHandleOpacity.toDouble())
                put("hapticFeedback", homeUp.hapticFeedback)
                put("floatingCompanionEnabled", homeUp.floatingCompanionEnabled)
                put("floatingCompanionX", homeUp.floatingCompanionX.toDouble())
                put("floatingCompanionY", homeUp.floatingCompanionY.toDouble())
                put("floatingCompanionSizeDp", homeUp.floatingCompanionSizeDp.toDouble())
            })

            put("clock", JSONObject().apply {
                put("style", clock.style.name)
                put("font", clock.font.name)
                put("animation", clock.animation.name)
                put("clockEffect", clock.clockEffect.name)
                put("customMessage", clock.customMessage)
                put("showSeconds", clock.showSeconds)
                put("showDate", clock.showDate)
                put("use24Hour", clock.use24Hour)
                put("useMoodAccent", clock.useMoodAccent)
                put("customColorHex", clock.customColorHex)
                put("clockScale", clock.clockScale.toDouble())
                put("offsetX", clock.offsetX.toDouble())
                put("offsetY", clock.offsetY.toDouble())
                put("letterSpacingSp", clock.letterSpacingSp.toDouble())
                put("rotationDeg", clock.rotationDeg.toDouble())
                put("depthEnabled", clock.depthEnabled)
                put("depthStrength", clock.depthStrength.toDouble())
                put("depthBehindSubject", clock.depthBehindSubject)
            })

            val foldersArr = JSONArray()
            folders.forEach { f ->
                foldersArr.put(JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("openLayout", f.openLayout)
                    put("pageStyle", f.pageStyle)
                    put("iconShape", f.iconShape)
                    put("tintHex", f.tintHex)
                    put("tintAlpha", f.tintAlpha.toDouble())
                    put("showLabel", f.showLabel)
                    put("appPackagesCsv", f.appPackagesCsv)
                    put("tapAsAppPackage", f.tapAsAppPackage ?: "")
                    put("popupStyle", f.popupStyle)
                    put("folderCols", f.folderCols)
                })
            }
            put("folders", foldersArr)

            val itemsArr = JSONArray()
            items.forEach { item ->
                // Skip live system appWidgetIds when exporting since Android binds them per device install
                if (item.itemType == HomeItemType.WIDGET_SYSTEM.name) return@forEach
                itemsArr.put(JSONObject().apply {
                    put("id", item.id)
                    put("row", item.row)
                    put("col", item.col)
                    put("isDock", item.isDock)
                    put("spanCols", item.spanCols)
                    put("spanRows", item.spanRows)
                    put("itemType", item.itemType)
                    put("packageName", item.packageName ?: "")
                    put("folderId", item.folderId ?: "")
                    put("page", item.page)
                    put("offsetXFrac", item.offsetXFrac.toDouble())
                    put("offsetYFrac", item.offsetYFrac.toDouble())
                    put("stackGroupId", item.stackGroupId ?: "")
                    put("rotationZ", item.rotationZ.toDouble())
                    put("scale", item.scale.toDouble())
                    put("tiltX", item.tiltX.toDouble())
                    put("tiltY", item.tiltY.toDouble())
                    put("photoUri", item.photoUri ?: "")
                    put("customConfigJson", item.customConfigJson ?: "")
                })
            }
            put("homeItems", itemsArr)
        }
        return root.toString(2)
    }

    suspend fun importFromJson(
        rawJson: String,
        db: LauncherDatabase,
        prefs: LauncherPreferences,
        repo: LauncherRepository,
    ): Result<BackupImportResult> = runCatching {
        val root = JSONObject(rawJson)
        require(root.optString("app") == "PrismLock") { "Not a valid PrismLock backup file." }

        root.optString("moodTheme").takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { MoodTheme.valueOf(raw) }.getOrNull()?.let { prefs.setMoodTheme(it) }
        }

        root.optJSONObject("monet")?.let { obj ->
            prefs.setMonetPalette(
                CustomMonetPalette(
                    enabled = obj.optBoolean("enabled", false),
                    primaryHex = obj.optLong("primaryHex", 0xFF38BDF8),
                    secondaryHex = obj.optLong("secondaryHex", 0xFF818CF8),
                    tertiaryHex = obj.optLong("tertiaryHex", 0xFF34D399),
                )
            )
        }

        root.optJSONObject("drawer")?.let { obj ->
            val current = prefs.drawerConfig.first()
            prefs.setDrawerConfig(
                current.copy(
                    columns = obj.optInt("columns", current.columns).coerceIn(3, 6),
                    rows = obj.optInt("rows", current.rows).coerceIn(4, 8),
                    layoutMode = enumOr(obj.optString("layoutMode"), current.layoutMode),
                    density = enumOr(obj.optString("density"), current.density),
                    scrollOrientation = enumOr(obj.optString("scrollOrientation"), current.scrollOrientation),
                    dockColumns = obj.optInt("dockColumns", current.dockColumns).coerceIn(3, 5),
                    iconSizeDp = obj.optDouble("iconSizeDp", current.iconSizeDp.toDouble()).toFloat().coerceIn(38f, 68f),
                    showLabels = obj.optBoolean("showLabels", current.showLabels),
                    iconShape = enumOr(obj.optString("iconShape"), current.iconShape),
                    iconPackStyle = enumOr(obj.optString("iconPackStyle"), current.iconPackStyle),
                    showFavoritesRow = obj.optBoolean("showFavoritesRow", current.showFavoritesRow),
                    uniformIconBacking = obj.optBoolean("uniformIconBacking", current.uniformIconBacking),
                    uniformIconBgHex = obj.optLong("uniformIconBgHex", current.uniformIconBgHex),
                )
            )
        }

        root.optJSONObject("homeUp")?.let { obj ->
            val cur = prefs.homeUpConfig.first()
            prefs.setHomeUpConfig(
                cur.copy(
                    homeRows = obj.optInt("homeRows", cur.homeRows).coerceIn(4, 7),
                    homeCols = obj.optInt("homeCols", cur.homeCols).coerceIn(3, 6),
                    homePageCount = obj.optInt("homePageCount", cur.homePageCount).coerceIn(1, 6),
                    loopPagesEnabled = obj.optBoolean("loopPagesEnabled", cur.loopPagesEnabled),
                    subGridEnabled = obj.optBoolean("subGridEnabled", cur.subGridEnabled),
                    homeIconSizeDp = obj.optDouble("homeIconSizeDp", cur.homeIconSizeDp.toDouble()).toFloat().coerceIn(36f, 68f),
                    homeParallaxEnabled = obj.optBoolean("homeParallaxEnabled", cur.homeParallaxEnabled),
                    homeParallaxStrength = obj.optDouble("homeParallaxStrength", cur.homeParallaxStrength.toDouble()).toFloat().coerceIn(0f, 1.8f),
                    homeParticleEffect = enumOr(obj.optString("homeParticleEffect"), cur.homeParticleEffect),
                    homeThemePreset = enumOr(obj.optString("homeThemePreset"), cur.homeThemePreset),
                    searchBarPosition = enumOr(obj.optString("searchBarPosition"), cur.searchBarPosition),
                    searchEngine = enumOr(obj.optString("searchEngine"), cur.searchEngine),
                    searchBarOpacity = obj.optDouble("searchBarOpacity", cur.searchBarOpacity.toDouble()).toFloat().coerceIn(0.15f, 1f),
                    searchBarCornerDp = obj.optDouble("searchBarCornerDp", cur.searchBarCornerDp.toDouble()).toFloat().coerceIn(8f, 40f),
                    searchBarGlow = obj.optBoolean("searchBarGlow", cur.searchBarGlow),
                    launcherFont = enumOr(obj.optString("launcherFont"), cur.launcherFont),
                    pageAnimation = enumOr(obj.optString("pageAnimation"), cur.pageAnimation),
                    dockStyle = enumOr(obj.optString("dockStyle"), cur.dockStyle),
                    dockCornerDp = obj.optDouble("dockCornerDp", cur.dockCornerDp.toDouble()).toFloat().coerceIn(12f, 44f),
                    defaultFolderLayout = enumOr(obj.optString("defaultFolderLayout"), cur.defaultFolderLayout),
                    swipeDownAction = enumOr(obj.optString("swipeDownAction"), cur.swipeDownAction),
                    doubleTapAction = enumOr(obj.optString("doubleTapAction"), cur.doubleTapAction),
                    edgeHandleEnabled = obj.optBoolean("edgeHandleEnabled", cur.edgeHandleEnabled),
                    edgeHandleSide = enumOr(obj.optString("edgeHandleSide"), cur.edgeHandleSide),
                    edgeHandleVerticalBias = obj.optDouble("edgeHandleVerticalBias", cur.edgeHandleVerticalBias.toDouble()).toFloat().coerceIn(0.2f, 0.85f),
                    edgeHandleAction = enumOr(obj.optString("edgeHandleAction"), cur.edgeHandleAction),
                    edgeHandleOpacity = obj.optDouble("edgeHandleOpacity", cur.edgeHandleOpacity.toDouble()).toFloat().coerceIn(0.2f, 1.0f),
                    hapticFeedback = obj.optBoolean("hapticFeedback", cur.hapticFeedback),
                    floatingCompanionEnabled = obj.optBoolean("floatingCompanionEnabled", cur.floatingCompanionEnabled),
                    floatingCompanionX = obj.optDouble("floatingCompanionX", cur.floatingCompanionX.toDouble()).toFloat().coerceIn(0f, 1f),
                    floatingCompanionY = obj.optDouble("floatingCompanionY", cur.floatingCompanionY.toDouble()).toFloat().coerceIn(0f, 1f),
                    floatingCompanionSizeDp = obj.optDouble("floatingCompanionSizeDp", cur.floatingCompanionSizeDp.toDouble()).toFloat().coerceIn(64f, 180f),
                )
            )
        }

        root.optJSONObject("clock")?.let { obj ->
            val cur = prefs.clockConfig.first()
            prefs.setClockConfig(
                cur.copy(
                    style = enumOr(obj.optString("style"), cur.style),
                    font = enumOr(obj.optString("font"), cur.font),
                    animation = enumOr(obj.optString("animation"), cur.animation),
                    clockEffect = enumOr(obj.optString("clockEffect"), cur.clockEffect),
                    customMessage = obj.optString("customMessage", cur.customMessage).take(48),
                    showSeconds = obj.optBoolean("showSeconds", cur.showSeconds),
                    showDate = obj.optBoolean("showDate", cur.showDate),
                    use24Hour = obj.optBoolean("use24Hour", cur.use24Hour),
                    useMoodAccent = obj.optBoolean("useMoodAccent", cur.useMoodAccent),
                    customColorHex = obj.optLong("customColorHex", cur.customColorHex),
                    clockScale = obj.optDouble("clockScale", cur.clockScale.toDouble()).toFloat().coerceIn(0.65f, 1.55f),
                    offsetX = obj.optDouble("offsetX", cur.offsetX.toDouble()).toFloat().coerceIn(-1f, 1f),
                    offsetY = obj.optDouble("offsetY", cur.offsetY.toDouble()).toFloat().coerceIn(-1f, 1f),
                    letterSpacingSp = obj.optDouble("letterSpacingSp", cur.letterSpacingSp.toDouble()).toFloat().coerceIn(-4f, 8f),
                    rotationDeg = obj.optDouble("rotationDeg", cur.rotationDeg.toDouble()).toFloat().coerceIn(-18f, 18f),
                    depthEnabled = obj.optBoolean("depthEnabled", cur.depthEnabled),
                    depthStrength = obj.optDouble("depthStrength", cur.depthStrength.toDouble()).toFloat().coerceIn(0.1f, 1.0f),
                    depthBehindSubject = obj.optBoolean("depthBehindSubject", cur.depthBehindSubject),
                )
            )
        }

        var restoredFolders = 0
        root.optJSONArray("folders")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                val folder = LauncherFolder(
                    id = id,
                    name = obj.optString("name", "Folder").take(24),
                    openLayout = enumOr(obj.optString("openLayout"), FolderOpenLayout.RING),
                    pageStyle = enumOr(obj.optString("pageStyle"), FolderPageStyle.MINI_GRID),
                    iconShape = enumOr(obj.optString("iconShape"), IconShapeType.SQUIRCLE),
                    tintHex = obj.optLong("tintHex", 0xFF38BDF8),
                    tintAlpha = obj.optDouble("tintAlpha", 0.25).toFloat().coerceIn(0.12f, 0.92f),
                    showLabel = obj.optBoolean("showLabel", true),
                    appPackages = obj.optString("appPackagesCsv").split(",").filter { it.isNotBlank() },
                    tapAsAppPackage = obj.optString("tapAsAppPackage").takeIf { it.isNotBlank() },
                    popupStyle = obj.optBoolean("popupStyle", true),
                    folderCols = obj.optInt("folderCols", 3).coerceIn(2, 5),
                )
                repo.upsertFolder(folder)
                restoredFolders++
            }
        }

        var restoredItems = 0
        root.optJSONArray("homeItems")?.let { arr ->
            db.homeItemDao().clearAll()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                val type = enumOr(obj.optString("itemType"), HomeItemType.APP)
                val item = HomeSlotItem(
                    id = id,
                    row = obj.optInt("row", 0).coerceIn(0, 7),
                    col = obj.optInt("col", 0).coerceIn(0, 6),
                    isDock = obj.optBoolean("isDock", false),
                    spanCols = obj.optInt("spanCols", 1).coerceIn(1, 6),
                    spanRows = obj.optInt("spanRows", 1).coerceIn(1, 6),
                    itemType = type,
                    packageName = obj.optString("packageName").takeIf { it.isNotBlank() },
                    folderId = obj.optString("folderId").takeIf { it.isNotBlank() },
                    page = obj.optInt("page", 0).coerceIn(0, 5),
                    offsetXFrac = obj.optDouble("offsetXFrac", 0.0).toFloat().coerceIn(-0.6f, 0.6f),
                    offsetYFrac = obj.optDouble("offsetYFrac", 0.0).toFloat().coerceIn(-0.6f, 0.6f),
                    stackGroupId = obj.optString("stackGroupId").takeIf { it.isNotBlank() },
                    appWidgetId = -1,
                    rotationZ = obj.optDouble("rotationZ", 0.0).toFloat(),
                    scale = obj.optDouble("scale", 1.0).toFloat(),
                    tiltX = obj.optDouble("tiltX", 0.0).toFloat(),
                    tiltY = obj.optDouble("tiltY", 0.0).toFloat(),
                    photoUri = obj.optString("photoUri").takeIf { it.isNotBlank() },
                    customConfigJson = obj.optString("customConfigJson").takeIf { it.isNotBlank() },
                )
                repo.upsertHomeItem(item, replaceOverlap = false)
                restoredItems++
            }
        }

        BackupImportResult(restoredItems = restoredItems, restoredFolders = restoredFolders)
    }

    private inline fun <reified T : Enum<T>> enumOr(raw: String?, default: T): T =
        raw?.takeIf { it.isNotBlank() }?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
}
