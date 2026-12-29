package com.example.data

import android.content.Context
import android.graphics.Bitmap
import com.example.models.ClockConfig
import com.example.models.CompanionConfig
import com.example.models.DrawerConfig
import com.example.models.FolderOpenLayout
import com.example.models.FolderPageStyle
import com.example.models.GlyphSerializer
import com.example.models.GlyphStroke
import com.example.models.HomeItemType
import com.example.models.HomeSlotItem
import com.example.models.IconShapeType
import com.example.models.InstalledApp
import com.example.models.LauncherFolder
import com.example.models.LockScreenConfig
import com.example.models.MoodTheme
import com.example.models.SplitAppPair
import com.example.models.WidgetBgConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.UUID

class LauncherRepository(
    private val context: Context,
    private val db: LauncherDatabase,
    val preferences: LauncherPreferences,
    val appsRepo: InstalledAppsRepository,
) {
    private val aiIconsDir: File by lazy {
        File(context.filesDir, "ai_icons").apply { mkdirs() }
    }

    val moodTheme: Flow<MoodTheme> = preferences.moodTheme
    val drawerConfig: Flow<DrawerConfig> = preferences.drawerConfig
    val widgetBgConfig: Flow<WidgetBgConfig> = preferences.widgetBgConfig
    val clockConfig: Flow<ClockConfig> = preferences.clockConfig
    val lockScreenConfig: Flow<LockScreenConfig> = preferences.lockScreenConfig
    val companionConfig: Flow<CompanionConfig> = preferences.companionConfig
    val homeUpConfig: Flow<com.example.models.HomeUpConfig> = preferences.homeUpConfig
    val edgeLightingConfig: Flow<com.example.models.EdgeLightingConfig> = preferences.edgeLightingConfig
    val interactiveWidgetsConfig: Flow<com.example.models.InteractiveWidgetsConfig> = preferences.interactiveWidgetsConfig
    val monetPalette: Flow<com.example.models.CustomMonetPalette> = preferences.monetPalette

    val usageFlow: Flow<List<AppUsageEntity>> = db.appUsageDao().observeAll()
    val customIconsFlow: Flow<List<CustomIconEntity>> = db.customIconDao().observeAll()
    val savedClocksFlow: Flow<List<SavedClockEntity>> = db.savedClockDao().observeAll()

    val splitPairsFlow: Flow<List<SplitAppPair>> = db.splitPairDao().observeAll().map { list ->
        list.map { SplitAppPair(it.id, it.title, it.firstPackage, it.secondPackage) }
    }

    val handwritingGlyphsFlow: Flow<Map<Char, List<GlyphStroke>>> = db.glyphDao().observeAll().map { entities ->
        entities.mapNotNull { e ->
            val ch = e.charKey.firstOrNull() ?: return@mapNotNull null
            ch to GlyphSerializer.decode(e.strokesJson)
        }.toMap()
    }

    val foldersFlow: Flow<List<LauncherFolder>> = db.folderDao().observeAll().map { entities ->
        entities.map { e ->
            LauncherFolder(
                id = e.id,
                name = e.name,
                openLayout = runCatching { FolderOpenLayout.valueOf(e.openLayout) }.getOrDefault(FolderOpenLayout.RING),
                pageStyle = runCatching { FolderPageStyle.valueOf(e.pageStyle) }.getOrDefault(FolderPageStyle.MINI_GRID),
                iconShape = runCatching { IconShapeType.valueOf(e.iconShape) }.getOrDefault(IconShapeType.SQUIRCLE),
                tintHex = e.tintHex,
                tintAlpha = e.tintAlpha,
                showLabel = e.showLabel,
                appPackages = e.appPackagesCsv.split(",").filter { it.isNotBlank() },
                tapAsAppPackage = e.tapAsAppPackage,
                popupStyle = e.popupStyle,
                folderCols = e.folderCols.coerceIn(2, 5),
            )
        }
    }

    val homeItemsFlow: Flow<List<HomeSlotItem>> = db.homeItemDao().observeAll().map { entities ->
        entities.map { e ->
            HomeSlotItem(
                id = e.id,
                row = e.row,
                col = e.col,
                isDock = e.isDock,
                spanCols = e.spanCols,
                spanRows = e.spanRows.coerceAtLeast(1),
                itemType = runCatching { HomeItemType.valueOf(e.itemType) }.getOrDefault(HomeItemType.APP),
                packageName = e.packageName,
                folderId = e.folderId,
                page = e.page.coerceAtLeast(0),
                offsetXFrac = e.offsetXFrac.coerceIn(-0.6f, 0.6f),
                offsetYFrac = e.offsetYFrac.coerceIn(-0.6f, 0.6f),
                stackGroupId = e.stackGroupId,
                appWidgetId = e.appWidgetId,
                rotationZ = e.rotationZ,
                scale = e.scale.coerceIn(0.5f, 2f),
                tiltX = e.tiltX.coerceIn(-45f, 45f),
                tiltY = e.tiltY.coerceIn(-45f, 45f),
                photoUri = e.photoUri,
                customConfigJson = e.customConfigJson,
            )
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        val dao = db.appUsageDao()
        val current = dao.get(packageName) ?: AppUsageEntity(packageName = packageName)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val updated = current.copy(
            launchCount = current.launchCount + 1,
            lastLaunchedMillis = System.currentTimeMillis(),
            morningCount = current.morningCount + if (hour in 5..11) 1 else 0,
            afternoonCount = current.afternoonCount + if (hour in 12..16) 1 else 0,
            eveningCount = current.eveningCount + if (hour in 17..21) 1 else 0,
            nightCount = current.nightCount + if (hour >= 22 || hour < 5) 1 else 0,
        )
        dao.upsert(updated)
    }

    suspend fun toggleHidden(packageName: String) {
        val dao = db.appUsageDao()
        val current = dao.get(packageName) ?: AppUsageEntity(packageName = packageName)
        dao.upsert(current.copy(isHidden = !current.isHidden))
    }

    suspend fun toggleLocked(packageName: String) {
        val dao = db.appUsageDao()
        val current = dao.get(packageName) ?: AppUsageEntity(packageName = packageName)
        dao.upsert(current.copy(isLocked = !current.isLocked))
    }

    suspend fun clearUsageHistory() {
        db.appUsageDao().clearAll()
    }

    /**
     * Time-of-day weighted smart ranking learned strictly from real on-device app launches.
     */
    fun rankSuggestedApps(
        apps: List<InstalledApp>,
        usageList: List<AppUsageEntity>,
        limit: Int = 8,
    ): List<InstalledApp> {
        val usageMap = usageList.associateBy { it.packageName }
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val now = System.currentTimeMillis()

        val scored = apps.filter { !it.isHidden }.map { app ->
            val u = usageMap[app.packageName]
            val bucketScore = if (u == null) 0 else when (hour) {
                in 5..11 -> u.morningCount * 4
                in 12..16 -> u.afternoonCount * 4
                in 17..21 -> u.eveningCount * 4
                else -> u.nightCount * 4
            }
            val recencyBonus = if (u != null && u.lastLaunchedMillis > 0L) {
                val hoursAgo = ((now - u.lastLaunchedMillis).coerceAtLeast(0L)) / 3_600_000.0
                (12.0 / (1.0 + hoursAgo)).toInt()
            } else 0
            val totalScore = (u?.launchCount ?: 0) * 2 + bucketScore + recencyBonus
            app to totalScore
        }

        val usedFirst = scored
            .sortedWith(compareByDescending<Pair<InstalledApp, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }
        return usedFirst.take(limit)
    }

    suspend fun saveGeneratedIcon(
        bitmap: Bitmap,
        label: String,
        prompt: String,
        style: String,
        assignPackage: String?,
    ): CustomIconEntity = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val file = File(aiIconsDir, "icon_$id.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (!assignPackage.isNullOrBlank()) {
            db.customIconDao().unassignPackage(assignPackage)
        }
        val entity = CustomIconEntity(
            id = id,
            label = label.ifBlank { "AI Icon" },
            prompt = prompt,
            style = style,
            filePath = file.absolutePath,
            assignedPackage = assignPackage,
            createdAtMillis = System.currentTimeMillis(),
        )
        db.customIconDao().upsert(entity)
        entity
    }

    suspend fun assignIconToPackage(iconId: String, packageName: String?) {
        if (!packageName.isNullOrBlank()) {
            db.customIconDao().unassignPackage(packageName)
        }
        db.customIconDao().assignToPackage(iconId, packageName)
    }

    suspend fun deleteCustomIcon(icon: CustomIconEntity) = withContext(Dispatchers.IO) {
        runCatching { File(icon.filePath).delete() }
        db.customIconDao().deleteById(icon.id)
    }

    suspend fun saveGlyph(ch: Char, strokes: List<GlyphStroke>) {
        if (strokes.isEmpty()) {
            db.glyphDao().delete(ch.toString())
        } else {
            db.glyphDao().upsert(
                GlyphEntity(
                    charKey = ch.toString(),
                    strokesJson = GlyphSerializer.encode(strokes),
                    updatedAtMillis = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun clearAllGlyphs() {
        db.glyphDao().clearAll()
    }

    suspend fun addSplitPair(title: String, firstPkg: String, secondPkg: String) {
        db.splitPairDao().insert(
            SplitPairEntity(title = title, firstPackage = firstPkg, secondPackage = secondPkg)
        )
    }

    suspend fun deleteSplitPair(id: Long) {
        db.splitPairDao().deleteById(id)
    }

    suspend fun saveClockPreset(name: String, config: ClockConfig) {
        db.savedClockDao().insert(
            SavedClockEntity(
                name = name.ifBlank { "My Clock" },
                style = config.style.name,
                font = config.font.name,
                animation = config.animation.name,
                message = config.customMessage,
                colorHex = config.customColorHex,
                showSeconds = config.showSeconds,
                showDate = config.showDate,
            )
        )
    }

    suspend fun deleteClockPreset(id: Long) {
        db.savedClockDao().deleteById(id)
    }

    suspend fun upsertHomeItem(item: HomeSlotItem, replaceOverlap: Boolean = true) {
        val safeSpanCols = item.spanCols.coerceAtLeast(1)
        val safeSpanRows = item.spanRows.coerceAtLeast(1)
        if (replaceOverlap && item.stackGroupId == null) {
            db.homeItemDao().deleteOverlapping(
                isDock = item.isDock,
                page = item.page,
                startRow = item.row,
                endRow = item.row + safeSpanRows,
                startCol = item.col,
                endCol = item.col + safeSpanCols
            )
        }
        db.homeItemDao().upsert(
            HomeItemEntity(
                id = item.id,
                row = item.row,
                col = item.col,
                isDock = item.isDock,
                spanCols = safeSpanCols,
                spanRows = safeSpanRows,
                itemType = item.itemType.name,
                packageName = item.packageName,
                folderId = item.folderId,
                page = item.page.coerceAtLeast(0),
                offsetXFrac = item.offsetXFrac.coerceIn(-0.6f, 0.6f),
                offsetYFrac = item.offsetYFrac.coerceIn(-0.6f, 0.6f),
                stackGroupId = item.stackGroupId,
                appWidgetId = item.appWidgetId,
                rotationZ = item.rotationZ,
                scale = item.scale.coerceIn(0.5f, 2f),
                tiltX = item.tiltX.coerceIn(-45f, 45f),
                tiltY = item.tiltY.coerceIn(-45f, 45f),
                photoUri = item.photoUri,
                customConfigJson = item.customConfigJson,
            )
        )
    }

    suspend fun removeHomeItem(id: String) {
        db.homeItemDao().deleteById(id)
    }

    suspend fun clearHomeLayout() {
        db.homeItemDao().clearAll()
    }

    suspend fun upsertFolder(folder: LauncherFolder) {
        db.folderDao().upsert(
            FolderEntity(
                id = folder.id,
                name = folder.name,
                openLayout = folder.openLayout.name,
                pageStyle = folder.pageStyle.name,
                iconShape = folder.iconShape.name,
                tintHex = folder.tintHex,
                tintAlpha = folder.tintAlpha,
                showLabel = folder.showLabel,
                appPackagesCsv = folder.appPackages.distinct().joinToString(","),
                tapAsAppPackage = folder.tapAsAppPackage,
                popupStyle = folder.popupStyle,
                folderCols = folder.folderCols.coerceIn(2, 5),
            )
        )
    }

    suspend fun deleteFolder(folderId: String) {
        db.homeItemDao().deleteByFolderId(folderId)
        db.folderDao().deleteById(folderId)
    }
}
