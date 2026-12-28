package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val packageName: String,
    val launchCount: Int = 0,
    val lastLaunchedMillis: Long = 0L,
    val morningCount: Int = 0,
    val afternoonCount: Int = 0,
    val eveningCount: Int = 0,
    val nightCount: Int = 0,
    val isHidden: Boolean = false,
)

@Entity(tableName = "custom_icons")
data class CustomIconEntity(
    @PrimaryKey val id: String,
    val label: String,
    val prompt: String,
    val style: String,
    val filePath: String,
    val assignedPackage: String?,
    val createdAtMillis: Long,
)

@Entity(tableName = "handwriting_glyphs")
data class GlyphEntity(
    @PrimaryKey val charKey: String,
    val strokesJson: String,
    val updatedAtMillis: Long,
)

@Entity(tableName = "split_pairs")
data class SplitPairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val firstPackage: String,
    val secondPackage: String,
)

@Entity(tableName = "saved_clocks")
data class SavedClockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val style: String,
    val font: String,
    val animation: String,
    val message: String,
    val colorHex: Long,
    val showSeconds: Boolean,
    val showDate: Boolean,
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val openLayout: String,
    val pageStyle: String,
    val iconShape: String,
    val tintHex: Long,
    val tintAlpha: Float,
    val showLabel: Boolean,
    val appPackagesCsv: String,
)

@Entity(tableName = "home_items")
data class HomeItemEntity(
    @PrimaryKey val id: String,
    val row: Int,
    val col: Int,
    val isDock: Boolean,
    val spanCols: Int,
    val spanRows: Int = 1,
    val itemType: String,
    val packageName: String?,
    val folderId: String?,
)

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage")
    fun observeAll(): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE packageName = :pkg LIMIT 1")
    suspend fun get(pkg: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppUsageEntity)

    @Query("DELETE FROM app_usage")
    suspend fun clearAll()
}

@Dao
interface CustomIconDao {
    @Query("SELECT * FROM custom_icons ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CustomIconEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomIconEntity)

    @Query("UPDATE custom_icons SET assignedPackage = NULL WHERE assignedPackage = :pkg")
    suspend fun unassignPackage(pkg: String)

    @Query("UPDATE custom_icons SET assignedPackage = :pkg WHERE id = :iconId")
    suspend fun assignToPackage(iconId: String, pkg: String?)

    @Query("DELETE FROM custom_icons WHERE id = :iconId")
    suspend fun deleteById(iconId: String)
}

@Dao
interface GlyphDao {
    @Query("SELECT * FROM handwriting_glyphs")
    fun observeAll(): Flow<List<GlyphEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: GlyphEntity)

    @Query("DELETE FROM handwriting_glyphs WHERE charKey = :charKey")
    suspend fun delete(charKey: String)

    @Query("DELETE FROM handwriting_glyphs")
    suspend fun clearAll()
}

@Dao
interface SplitPairDao {
    @Query("SELECT * FROM split_pairs ORDER BY id DESC")
    fun observeAll(): Flow<List<SplitPairEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SplitPairEntity)

    @Query("DELETE FROM split_pairs WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavedClockDao {
    @Query("SELECT * FROM saved_clocks ORDER BY id DESC")
    fun observeAll(): Flow<List<SavedClockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedClockEntity)

    @Query("DELETE FROM saved_clocks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders")
    fun observeAll(): Flow<List<FolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface HomeItemDao {
    @Query("SELECT * FROM home_items")
    fun observeAll(): Flow<List<HomeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: HomeItemEntity)

    @Query("DELETE FROM home_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM home_items WHERE isDock = :isDock AND row = :row AND col = :col")
    suspend fun deleteAt(isDock: Boolean, row: Int, col: Int)

    @Query(
        "DELETE FROM home_items WHERE isDock = :isDock " +
            "AND row < :endRow AND (row + spanRows) > :startRow " +
            "AND col < :endCol AND (col + spanCols) > :startCol"
    )
    suspend fun deleteOverlapping(
        isDock: Boolean,
        startRow: Int,
        endRow: Int,
        startCol: Int,
        endCol: Int,
    )

    @Query("DELETE FROM home_items WHERE folderId = :folderId")
    suspend fun deleteByFolderId(folderId: String)

    @Query("DELETE FROM home_items")
    suspend fun clearAll()
}

@Database(
    entities = [
        AppUsageEntity::class,
        CustomIconEntity::class,
        GlyphEntity::class,
        SplitPairEntity::class,
        SavedClockEntity::class,
        FolderEntity::class,
        HomeItemEntity::class,
    ],
    version = 3,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun appUsageDao(): AppUsageDao
    abstract fun customIconDao(): CustomIconDao
    abstract fun glyphDao(): GlyphDao
    abstract fun splitPairDao(): SplitPairDao
    abstract fun savedClockDao(): SavedClockDao
    abstract fun folderDao(): FolderDao
    abstract fun homeItemDao(): HomeItemDao

    companion object {
        @Volatile
        private var INSTANCE: LauncherDatabase? = null

        fun getInstance(context: Context): LauncherDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LauncherDatabase::class.java,
                    "prismlock.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}
