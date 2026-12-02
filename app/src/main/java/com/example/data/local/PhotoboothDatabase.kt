package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY createdAtMillis DESC")
    fun observeAllEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteEvent(eventId: String)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM photo_sessions WHERE eventId = :eventId ORDER BY updatedAtMillis DESC")
    fun observeSessionsForEvent(eventId: String): Flow<List<PhotoSessionEntity>>

    @Query("SELECT * FROM photo_sessions ORDER BY updatedAtMillis DESC")
    fun observeAllSessions(): Flow<List<PhotoSessionEntity>>

    @Query("SELECT * FROM photo_sessions WHERE isDraft = 1 ORDER BY updatedAtMillis DESC LIMIT 1")
    suspend fun getLatestDraftSession(): PhotoSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: PhotoSessionEntity)

    @Query("DELETE FROM photo_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

@Dao
interface CustomFrameDao {
    @Query("SELECT * FROM custom_frames ORDER BY createdAtMillis DESC")
    fun observeCustomFrames(): Flow<List<CustomFrameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFrame(frame: CustomFrameEntity)

    @Query("DELETE FROM custom_frames WHERE id = :frameId")
    suspend fun deleteCustomFrame(frameId: String)
}

@Dao
interface AppVersionDao {
    @Query("SELECT * FROM version_history ORDER BY installedAtMillis DESC")
    fun observeVersions(): Flow<List<AppVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVersion(version: AppVersionEntity)

    @Query("UPDATE version_history SET isCurrent = 0")
    suspend fun clearCurrentFlags()
}

@Dao
interface ResourcePackDao {
    @Query("SELECT * FROM installed_resource_packs ORDER BY installedAtMillis DESC")
    fun observeInstalledPacks(): Flow<List<InstalledResourcePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPack(pack: InstalledResourcePackEntity)

    @Query("DELETE FROM installed_resource_packs WHERE packId = :packId")
    suspend fun deletePack(packId: String)
}

@Dao
interface PersonalFrameDao {
    @Query("SELECT * FROM personal_frames ORDER BY createdAtMillis DESC")
    fun observePersonalFrames(): Flow<List<PersonalFrameEntity>>

    @Query("SELECT * FROM personal_frames ORDER BY createdAtMillis DESC")
    suspend fun getAllPersonalFramesOnce(): List<PersonalFrameEntity>

    @Query("SELECT * FROM personal_frames WHERE sha256 = :sha256 LIMIT 1")
    suspend fun findBySha256(sha256: String): PersonalFrameEntity?

    @Query("SELECT * FROM personal_frames WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): PersonalFrameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalFrame(frame: PersonalFrameEntity)

    @Query("UPDATE personal_frames SET isFavorite = :isFavorite WHERE id = :frameId")
    suspend fun updateFavorite(frameId: String, isFavorite: Boolean)

    @Query(
        """
        UPDATE personal_frames
        SET frameMode = :frameMode,
            customSlotsJson = :customSlotsJson,
            overlayLayoutId = :overlayLayoutId,
            name = COALESCE(:name, name),
            description = COALESCE(:description, description),
            category = COALESCE(:category, category)
        WHERE id = :frameId
        """
    )
    suspend fun updateFrameConfiguration(
        frameId: String,
        frameMode: String,
        customSlotsJson: String,
        overlayLayoutId: String?,
        name: String? = null,
        description: String? = null,
        category: String? = null
    )

    @Query("DELETE FROM personal_frames WHERE id = :frameId")
    suspend fun deletePersonalFrame(frameId: String)
}

@Database(
    entities = [
        EventEntity::class,
        PhotoSessionEntity::class,
        CustomFrameEntity::class,
        AppVersionEntity::class,
        InstalledResourcePackEntity::class,
        PersonalFrameEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PhotoboothDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun sessionDao(): SessionDao
    abstract fun customFrameDao(): CustomFrameDao
    abstract fun appVersionDao(): AppVersionDao
    abstract fun resourcePackDao(): ResourcePackDao
    abstract fun personalFrameDao(): PersonalFrameDao

    companion object {
        @Volatile
        private var INSTANCE: PhotoboothDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `installed_resource_packs` (
                        `packId` TEXT NOT NULL,
                        `packVersion` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `releaseNotes` TEXT NOT NULL,
                        `packJson` TEXT NOT NULL,
                        `installedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`packId`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_frames` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `originalFilePath` TEXT NOT NULL,
                        `thumbnailPath` TEXT,
                        `width` INTEGER NOT NULL,
                        `height` INTEGER NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `sha256` TEXT NOT NULL,
                        `frameMode` TEXT NOT NULL,
                        `hasAlphaChannel` INTEGER NOT NULL,
                        `alphaType` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE personal_frames ADD COLUMN `originalFormat` TEXT NOT NULL DEFAULT 'PNG'")
                db.execSQL("ALTER TABLE personal_frames ADD COLUMN `customSlotsJson` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE personal_frames ADD COLUMN `overlayLayoutId` TEXT")
            }
        }

        fun getInstance(context: Context): PhotoboothDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PhotoboothDatabase::class.java,
                    "photobooth_pro.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun resetInstanceForTesting() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}


