package com.example.data

import android.content.Context
import android.graphics.Bitmap
import com.example.models.ClockConfig
import com.example.models.CompanionConfig
import com.example.models.DrawerConfig
import com.example.models.GlyphSerializer
import com.example.models.GlyphStroke
import com.example.models.InstalledApp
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
}
