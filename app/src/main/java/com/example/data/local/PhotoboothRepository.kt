package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.PersonalOverlayFrame
import com.example.domain.model.PngAlphaType
import com.example.engine.PngInspectionResult
import com.example.engine.PngOverlayInspector
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.catalog.DynamicCatalogStore
import com.example.catalog.FilterCatalog
import com.example.catalog.FrameCatalog
import com.example.catalog.LayoutCatalog
import com.example.catalog.StickerCatalog
import com.example.domain.model.AppThemeMode
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CustomFrameDesign
import com.example.domain.model.ExportImageFormat
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette
import com.example.domain.model.LayoutSlot
import com.example.domain.model.PlacedSticker
import com.example.domain.model.PlacedText
import com.example.domain.model.SavedCustomFrameOverride
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.StorageStats
import com.example.domain.model.StudioResourcePack
import com.example.domain.model.StudioSettingsConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.studioDataStore by preferencesDataStore(name = "photobooth_studio_prefs")

class PhotoboothRepository(private val context: Context) {

    private val db = PhotoboothDatabase.getInstance(context)
    private val eventDao = db.eventDao()
    private val sessionDao = db.sessionDao()
    private val customFrameDao = db.customFrameDao()
    private val versionDao = db.appVersionDao()
    private val resourcePackDao = db.resourcePackDao()
    private val personalFrameDao = db.personalFrameDao()

    private val brandNameKey = stringPreferencesKey("studio_brand_name")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val showGridKey = booleanPreferencesKey("show_camera_grid")
    private val mirrorFrontKey = booleanPreferencesKey("mirror_front_camera")
    private val shutterSoundKey = booleanPreferencesKey("shutter_sound_enabled")
    private val countdownBeepKey = booleanPreferencesKey("countdown_beep_enabled")
    private val followSystemAudioKey = booleanPreferencesKey("follow_system_audio")
    private val autoWatermarkKey = booleanPreferencesKey("auto_date_watermark")
    private val exportQualityKey = intPreferencesKey("export_quality")
    private val defaultTimerKey = intPreferencesKey("default_timer_seconds")
    private val defaultBurstKey = intPreferencesKey("default_burst_count")
    private val kioskEnabledKey = booleanPreferencesKey("kiosk_mode_enabled")
    private val kioskPinHashKey = stringPreferencesKey("kiosk_pin_sha256")
    private val importedHashesKey = stringSetPreferencesKey("bulk_imported_sha256")
    private val favoriteFramesKey = stringSetPreferencesKey("favorite_frame_ids")
    private val favoriteStickersKey = stringSetPreferencesKey("favorite_sticker_ids")
    private val favoriteSessionsKey = stringSetPreferencesKey("favorite_session_ids")

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val stickerListAdapter = moshi.adapter<List<PlacedSticker>>(
        Types.newParameterizedType(List::class.java, PlacedSticker::class.java)
    )
    private val placedTextListAdapter = moshi.adapter<List<PlacedText>>(
        Types.newParameterizedType(List::class.java, PlacedText::class.java)
    )
    private val slotAdjListAdapter = moshi.adapter<List<SlotAdjustment>>(
        Types.newParameterizedType(List::class.java, SlotAdjustment::class.java)
    )
    private val beautyAdapter = moshi.adapter(BeautyAndFxConfig::class.java)
    private val customDesignAdapter = moshi.adapter(CustomFrameDesign::class.java)
    private val resourcePackAdapter = moshi.adapter(StudioResourcePack::class.java)
    private val customOverrideListAdapter = moshi.adapter<List<SavedCustomFrameOverride>>(
        Types.newParameterizedType(List::class.java, SavedCustomFrameOverride::class.java)
    )
    private val layoutSlotListAdapter = moshi.adapter<List<LayoutSlot>>(
        Types.newParameterizedType(List::class.java, LayoutSlot::class.java)
    )

    val studioBrandName: Flow<String> = context.studioDataStore.data.map { prefs ->
        prefs[brandNameKey]?.takeIf { it.isNotBlank() } ?: "Locket beta"
    }

    val settingsConfig: Flow<StudioSettingsConfig> = context.studioDataStore.data.map { prefs ->
        val theme = prefs[themeModeKey]?.let {
            runCatching { AppThemeMode.valueOf(it) }.getOrNull()
        } ?: AppThemeMode.DARK
        StudioSettingsConfig(
            themeMode = theme,
            showCameraGrid = prefs[showGridKey] ?: true,
            mirrorFrontCamera = prefs[mirrorFrontKey] ?: true,
            shutterSoundEnabled = prefs[shutterSoundKey] ?: true,
            countdownBeepEnabled = prefs[countdownBeepKey] ?: true,
            followSystemAudio = prefs[followSystemAudioKey] ?: true,
            autoDateWatermark = prefs[autoWatermarkKey] ?: true,
            exportQuality = (prefs[exportQualityKey] ?: 95).coerceIn(60, 100),
            defaultTimerSeconds = prefs[defaultTimerKey] ?: 3,
            defaultBurstCount = prefs[defaultBurstKey] ?: 4,
            kioskModeEnabled = prefs[kioskEnabledKey] ?: false,
            kioskPinSha256 = prefs[kioskPinHashKey].orEmpty()
        )
    }

    val importedHashes: Flow<Set<String>> = context.studioDataStore.data.map { prefs ->
        prefs[importedHashesKey].orEmpty()
    }
    val favoriteFrameIds: Flow<Set<String>> = context.studioDataStore.data.map { prefs ->
        prefs[favoriteFramesKey].orEmpty()
    }
    val favoriteStickerIds: Flow<Set<String>> = context.studioDataStore.data.map { prefs ->
        prefs[favoriteStickersKey].orEmpty()
    }
    val favoriteSessionIds: Flow<Set<String>> = context.studioDataStore.data.map { prefs ->
        prefs[favoriteSessionsKey].orEmpty()
    }

    val events: Flow<List<EventEntity>> = eventDao.observeAllEvents()
    val allSessions: Flow<List<PhotoSessionEntity>> = sessionDao.observeAllSessions()
    val versions: Flow<List<AppVersionEntity>> = versionDao.observeVersions()

    val installedPacks: Flow<List<StudioResourcePack>> = resourcePackDao.observeInstalledPacks().map { entities ->
        val packs = entities.mapNotNull { ent ->
            runCatching { resourcePackAdapter.fromJson(ent.packJson) }.getOrNull()
        }
        DynamicCatalogStore.updateFromPacks(packs)
        packs
    }

    val personalOverlayFrames: Flow<List<PersonalOverlayFrame>> =
        personalFrameDao.observePersonalFrames().map { entities ->
            entities.map { it.toDomain() }
        }

    val customFrames: Flow<List<BoothFrameTemplate>> = customFrameDao.observeCustomFrames().map { list ->
        list.map { entity ->
            val design = runCatching { customDesignAdapter.fromJson(entity.designJson) }.getOrNull()
            BoothFrameTemplate(
                id = entity.id,
                name = entity.name,
                category = FrameCategory.ARTISTIC,
                titleText = entity.name.uppercase(Locale.getDefault()),
                subtitleText = "Custom User Design",
                badgeText = "CUSTOM STUDIO",
                pattern = FrameBackgroundPattern.SOLID_LUXE,
                borderStyle = FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(FrameOrnament.STARS),
                palette = FramePalette(
                    primaryBgHex = design?.backgroundHex ?: 0xFF1A1826L,
                    secondaryBgHex = design?.backgroundHex ?: 0xFF2B283BL,
                    accentHex = design?.borderHex ?: 0xFFF5B749L,
                    borderHex = design?.borderHex ?: 0xFFF5B749L,
                    textHex = 0xFFFFFFFFL,
                    ornamentHex = design?.borderHex ?: 0xFFF5B749L
                ),
                fontStyle = FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = "grid_2x2",
                isCustom = true,
                customDesignJson = entity.designJson
            )
        }
    }

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        val currentEvents = eventDao.observeAllEvents().first()
        if (currentEvents.isEmpty()) {
            val defaults = listOf(
                EventEntity(
                    id = "evt_wedding_demo",
                    name = "Tiệc Cưới Minh & Thảo",
                    eventDate = "2026-12-12",
                    location = "Gem Center Studio",
                    folderName = "wedding_minh_thao",
                    dedicatedFrameCategory = FrameCategory.WEDDING.name,
                    defaultFrameId = "wed_1",
                    defaultLayoutId = "grid_2x2"
                ),
                EventEntity(
                    id = "evt_bday_demo",
                    name = "Sinh Nhật Sweet 18",
                    eventDate = "2026-12-20",
                    location = "Skyline Lounge",
                    folderName = "birthday_sweet_18",
                    dedicatedFrameCategory = FrameCategory.BIRTHDAY.name,
                    defaultFrameId = "bday_3",
                    defaultLayoutId = "strip_4_v"
                ),
                EventEntity(
                    id = "evt_grad_demo",
                    name = "Lễ Tốt Nghiệp 2026",
                    eventDate = "2026-06-15",
                    location = "Campus Main Hall",
                    folderName = "graduation_2026",
                    dedicatedFrameCategory = FrameCategory.EDUCATION.name,
                    defaultFrameId = "edu_1",
                    defaultLayoutId = "yearbook_4"
                )
            )
            defaults.forEach {
                getEventDirectory(it.folderName)
                eventDao.upsertEvent(it)
            }
        }

        val currentVersions = versionDao.observeVersions().first()
        if (currentVersions.isEmpty()) {
            val releases = listOf(
                AppVersionEntity("2.1", "Studio Core 2.1", "CameraX trực tiếp, 100 khung nền tảng, bộ lọc cơ bản & in 10×15.", 100, 120, 18, 12, System.currentTimeMillis() - 300_000L, false),
                AppVersionEntity("2.2", "Artisan Pack 2.2", "Bổ sung 12 Con Giáp, Trường học, Sticker Tiếng Việt & QR.", 150, 220, 24, 16, System.currentTimeMillis() - 200_000L, false),
                AppVersionEntity("2.3", "Pro Designer 2.3", "Trình thiết kế khung kéo-thả, ML Kit nhận diện khuôn mặt & AR.", 185, 280, 28, 20, System.currentTimeMillis() - 100_000L, false),
                AppVersionEntity(
                    versionCode = "3.0",
                    title = "Photobooth Pro 3.0",
                    releaseNotes = "216 khung nghệ thuật, 22 bố cục, 324 sticker, 32 filter, in đa khổ & phục hồi phiên.",
                    framesCount = FrameCatalog.builtInFrames.size,
                    stickersCount = StickerCatalog.allStickers.size,
                    filtersCount = FilterCatalog.allFilters.size,
                    layoutsCount = LayoutCatalog.allLayouts.size,
                    installedAtMillis = System.currentTimeMillis(),
                    isCurrent = true
                )
            )
            releases.forEach { versionDao.upsertVersion(it) }
        }
    }

    fun getEventDirectory(folderName: String): File {
        val dir = File(context.filesDir, "events/$folderName")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getLocalShareDirectory(): File {
        val dir = File(context.filesDir, "exports/shared")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun saveBitmapToEventFolder(
        folderName: String,
        bitmap: Bitmap,
        prefix: String,
        asPng: Boolean = false,
        quality: Int = 95
    ): File = saveBitmapToEventFolderWithFormat(
        folderName = folderName,
        bitmap = bitmap,
        prefix = prefix,
        format = if (asPng) ExportImageFormat.PNG else ExportImageFormat.JPG,
        quality = quality
    )

    suspend fun saveBitmapToEventFolderWithFormat(
        folderName: String,
        bitmap: Bitmap,
        prefix: String,
        format: ExportImageFormat,
        quality: Int = 95
    ): File = withContext(Dispatchers.IO) {
        val dir = getEventDirectory(folderName)
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        val file = File(dir, "${prefix}_$ts.${format.ext}")
        FileOutputStream(file).use { out ->
            bitmap.compress(compressFormatFor(format), quality.coerceIn(60, 100), out)
        }
        file
    }

    suspend fun saveBitmapToDeviceGallery(
        bitmap: Bitmap,
        displayName: String,
        format: ExportImageFormat,
        quality: Int = 95
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.${format.ext}")
                put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LocketPhotobooth")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext null
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(compressFormatFor(format), quality.coerceIn(60, 100), out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (_: Exception) {
            null
        }
    }

    private fun compressFormatFor(format: ExportImageFormat): Bitmap.CompressFormat = when (format) {
        ExportImageFormat.PNG -> Bitmap.CompressFormat.PNG
        ExportImageFormat.JPG -> Bitmap.CompressFormat.JPEG
        ExportImageFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
    }

    suspend fun copyUriToEventFolder(folderName: String, uri: Uri, prefix: String): File? =
        withContext(Dispatchers.IO) {
            try {
                val bmp = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                } ?: return@withContext null
                val saved = saveBitmapToEventFolder(folderName, bmp, prefix, asPng = false, quality = 94)
                bmp.recycle()
                saved
            } catch (_: Exception) {
                null
            }
        }

    suspend fun createSamplePhotoInEvent(folderName: String, index: Int): File =
        withContext(Dispatchers.IO) {
            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_studio_sample_portrait_1796086808672)
            val saved = saveBitmapToEventFolder(folderName, bmp, "sample_${index + 1}", asPng = false, quality = 92)
            bmp.recycle()
            saved
        }

    suspend fun createEvent(
        name: String,
        date: String,
        location: String,
        category: FrameCategory,
        logoUri: String?
    ): EventEntity = withContext(Dispatchers.IO) {
        val id = "evt_${UUID.randomUUID().toString().take(8)}"
        val safeFolder = name.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "event" } + "_" + id.takeLast(4)
        val defaultFrame = FrameCatalog.byCategory(category).firstOrNull()?.id ?: "wed_1"
        val entity = EventEntity(
            id = id,
            name = name.trim(),
            eventDate = date.trim(),
            location = location.trim(),
            logoUri = logoUri,
            folderName = safeFolder,
            dedicatedFrameCategory = category.name,
            defaultFrameId = defaultFrame,
            defaultLayoutId = FrameCatalog.byId(defaultFrame).defaultLayoutId
        )
        getEventDirectory(safeFolder)
        eventDao.upsertEvent(entity)
        entity
    }

    suspend fun deleteEvent(eventId: String) = eventDao.deleteEvent(eventId)

    suspend fun saveSessionSnapshot(
        sessionId: String,
        eventId: String,
        layoutId: String,
        frameId: String,
        photoPaths: List<String>,
        beautyConfig: BeautyAndFxConfig,
        placedStickers: List<PlacedSticker>,
        slotAdjustments: Map<Int, SlotAdjustment>,
        spacingDp: Float,
        cornerRadiusDp: Float,
        customBgHex: Long?,
        exportedPngPath: String?,
        exportedJpgPath: String?,
        shareLink: String?,
        isDraft: Boolean
    ) {
        val entity = PhotoSessionEntity(
            id = sessionId,
            eventId = eventId,
            layoutId = layoutId,
            frameId = frameId,
            filterId = beautyConfig.filterId,
            capturedPhotoPathsJson = stringListAdapter.toJson(photoPaths),
            beautyConfigJson = beautyAdapter.toJson(beautyConfig),
            placedStickersJson = stickerListAdapter.toJson(placedStickers),
            slotAdjustmentsJson = slotAdjListAdapter.toJson(slotAdjustments.values.toList()),
            spacingDp = spacingDp,
            cornerRadiusDp = cornerRadiusDp,
            customBgHex = customBgHex,
            exportedPngPath = exportedPngPath,
            exportedJpgPath = exportedJpgPath,
            shareLink = shareLink,
            isDraft = isDraft,
            updatedAtMillis = System.currentTimeMillis()
        )
        sessionDao.upsertSession(entity)
    }

    suspend fun getRecoverableDraft(): PhotoSessionEntity? = sessionDao.getLatestDraftSession()

    fun parsePhotoPaths(json: String): List<String> =
        runCatching { stringListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun parseBeautyConfig(json: String): BeautyAndFxConfig =
        runCatching { beautyAdapter.fromJson(json) }.getOrNull() ?: BeautyAndFxConfig()

    fun parsePlacedStickers(json: String): List<PlacedSticker> =
        runCatching { stickerListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun parseSlotAdjustments(json: String): Map<Int, SlotAdjustment> =
        runCatching { slotAdjListAdapter.fromJson(json) }.getOrNull().orEmpty().associateBy { it.slotIndex }

    suspend fun saveCustomFrame(design: CustomFrameDesign, previewBitmap: Bitmap?): CustomFrameEntity =
        withContext(Dispatchers.IO) {
            val previewPath = previewBitmap?.let {
                val dir = File(context.filesDir, "custom_frames")
                if (!dir.exists()) dir.mkdirs()
                val f = File(dir, "${design.id}.png")
                FileOutputStream(f).use { out -> it.compress(Bitmap.CompressFormat.PNG, 95, out) }
                f.absolutePath
            }
            val entity = CustomFrameEntity(
                id = design.id,
                name = design.name,
                designJson = customDesignAdapter.toJson(design),
                previewPath = previewPath
            )
            customFrameDao.upsertCustomFrame(entity)
            entity
        }

    fun serializeCustomDesign(design: CustomFrameDesign): String = customDesignAdapter.toJson(design)

    fun deserializeCustomDesign(json: String): CustomFrameDesign? =
        runCatching { customDesignAdapter.fromJson(json) }.getOrNull()

    suspend fun setStudioBrandName(newName: String) {
        val cleaned = newName.trim().ifBlank { "Locket beta" }
        context.studioDataStore.edit { prefs ->
            prefs[brandNameKey] = cleaned
        }
    }

    fun serializeResourcePack(pack: StudioResourcePack): String = resourcePackAdapter.toJson(pack)

    fun deserializeResourcePack(json: String): StudioResourcePack? =
        runCatching { resourcePackAdapter.fromJson(json) }.getOrNull()

    suspend fun installResourcePack(pack: StudioResourcePack) = withContext(Dispatchers.IO) {
        val json = resourcePackAdapter.toJson(pack)
        resourcePackDao.upsertPack(
            InstalledResourcePackEntity(
                packId = pack.packId,
                packVersion = pack.packVersion,
                title = pack.title,
                releaseNotes = pack.releaseNotes,
                packJson = json
            )
        )
        val currentPacks = resourcePackDao.observeInstalledPacks().first()
            .mapNotNull { runCatching { resourcePackAdapter.fromJson(it.packJson) }.getOrNull() }
        DynamicCatalogStore.updateFromPacks(currentPacks)

        versionDao.clearCurrentFlags()
        versionDao.upsertVersion(
            AppVersionEntity(
                versionCode = pack.packVersion,
                title = pack.title,
                releaseNotes = pack.releaseNotes,
                framesCount = FrameCatalog.builtInFrames.size + DynamicCatalogStore.frames.size,
                stickersCount = StickerCatalog.allStickers.size + DynamicCatalogStore.stickers.size,
                filtersCount = FilterCatalog.allFilters.size + DynamicCatalogStore.filters.size,
                layoutsCount = LayoutCatalog.allLayouts.size + DynamicCatalogStore.layouts.size,
                installedAtMillis = System.currentTimeMillis(),
                isCurrent = true
            )
        )
    }

    suspend fun uninstallResourcePack(packId: String) = withContext(Dispatchers.IO) {
        resourcePackDao.deletePack(packId)
        val remaining = resourcePackDao.observeInstalledPacks().first()
            .mapNotNull { runCatching { resourcePackAdapter.fromJson(it.packJson) }.getOrNull() }
        DynamicCatalogStore.updateFromPacks(remaining)
    }

    suspend fun getPackById(packId: String): StudioResourcePack? = withContext(Dispatchers.IO) {
        resourcePackDao.observeInstalledPacks().first()
            .find { it.packId == packId }
            ?.let { runCatching { resourcePackAdapter.fromJson(it.packJson) }.getOrNull() }
    }

    suspend fun exportResourcePackJson(pack: StudioResourcePack): File = withContext(Dispatchers.IO) {
        val dir = getLocalShareDirectory()
        val safeId = pack.packId.replace(Regex("[^a-zA-Z0-9_-]+"), "_")
        val file = File(dir, "${safeId}_v${pack.packVersion}.pack.json")
        file.writeText(resourcePackAdapter.toJson(pack))
        file
    }

    suspend fun applyPackUpdate(versionCode: String, title: String, notes: String) {
        versionDao.clearCurrentFlags()
        versionDao.upsertVersion(
            AppVersionEntity(
                versionCode = versionCode,
                title = title,
                releaseNotes = notes,
                framesCount = FrameCatalog.builtInFrames.size + DynamicCatalogStore.frames.size,
                stickersCount = StickerCatalog.allStickers.size + DynamicCatalogStore.stickers.size,
                filtersCount = FilterCatalog.allFilters.size + DynamicCatalogStore.filters.size,
                layoutsCount = LayoutCatalog.allLayouts.size + DynamicCatalogStore.layouts.size,
                installedAtMillis = System.currentTimeMillis(),
                isCurrent = true
            )
        )
    }

    suspend fun exportBackupJson(): File = withContext(Dispatchers.IO) {
        val evts = eventDao.observeAllEvents().first()
        val customs = customFrameDao.observeCustomFrames().first()
        val sessions = sessionDao.observeAllSessions().first()
        val packs = resourcePackDao.observeInstalledPacks().first()
        val rawPayload = customs.joinToString("|") { it.designJson } + "|" + packs.joinToString("|") { it.packId }
        val checksum = MessageDigest.getInstance("SHA-256")
            .digest(rawPayload.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val backupMap = mapOf(
            "appVersion" to "3.1",
            "exportedAt" to System.currentTimeMillis(),
            "sha256Checksum" to checksum,
            "eventsCount" to evts.size,
            "customFramesCount" to customs.size,
            "installedPacksCount" to packs.size,
            "sessionsCount" to sessions.size,
            "customFrames" to customs.map { it.designJson }
        )
        val json = moshi.adapter(Map::class.java).toJson(backupMap)
        val outDir = getLocalShareDirectory()
        val file = File(outDir, "photobooth_backup_${System.currentTimeMillis()}.json")
        file.writeText(json)
        file
    }

    suspend fun saveSettingsConfig(config: StudioSettingsConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[themeModeKey] = config.themeMode.name
            prefs[showGridKey] = config.showCameraGrid
            prefs[mirrorFrontKey] = config.mirrorFrontCamera
            prefs[shutterSoundKey] = config.shutterSoundEnabled
            prefs[countdownBeepKey] = config.countdownBeepEnabled
            prefs[followSystemAudioKey] = config.followSystemAudio
            prefs[autoWatermarkKey] = config.autoDateWatermark
            prefs[exportQualityKey] = config.exportQuality.coerceIn(60, 100)
            prefs[defaultTimerKey] = config.defaultTimerSeconds
            prefs[defaultBurstKey] = config.defaultBurstCount
            prefs[kioskEnabledKey] = config.kioskModeEnabled
            prefs[kioskPinHashKey] = config.kioskPinSha256
        }
    }

    suspend fun recordImportedHashes(newHashes: Set<String>) {
        if (newHashes.isEmpty()) return
        context.studioDataStore.edit { prefs ->
            val current = prefs[importedHashesKey].orEmpty()
            prefs[importedHashesKey] = (current + newHashes).take(500).toSet()
        }
    }

    suspend fun toggleFavoriteFrame(frameId: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[favoriteFramesKey].orEmpty().toMutableSet()
            if (!current.add(frameId)) current.remove(frameId)
            prefs[favoriteFramesKey] = current
        }
    }

    suspend fun toggleFavoriteSticker(stickerId: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[favoriteStickersKey].orEmpty().toMutableSet()
            if (!current.add(stickerId)) current.remove(stickerId)
            prefs[favoriteStickersKey] = current
        }
    }

    suspend fun toggleFavoriteSession(sessionId: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[favoriteSessionsKey].orEmpty().toMutableSet()
            if (!current.add(sessionId)) current.remove(sessionId)
            prefs[favoriteSessionsKey] = current
        }
    }

    suspend fun saveSessionPlacedTexts(sessionId: String, texts: List<PlacedText>) = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "session_texts")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "$sessionId.json")
        if (texts.isEmpty()) {
            if (file.exists()) file.delete()
        } else {
            file.writeText(placedTextListAdapter.toJson(texts))
        }
    }

    suspend fun loadSessionPlacedTexts(sessionId: String): List<PlacedText> = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "session_texts/$sessionId.json")
        if (!file.exists()) return@withContext emptyList()
        runCatching { placedTextListAdapter.fromJson(file.readText()) }.getOrNull().orEmpty()
    }

    suspend fun computeStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        val eventsDir = File(context.filesDir, "events")
        var photoCount = 0
        var totalEventBytes = 0L
        if (eventsDir.exists()) {
            eventsDir.walkTopDown().filter { it.isFile }.forEach { f ->
                photoCount++
                totalEventBytes += f.length()
            }
        }
        val cacheBytes = context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        StorageStats(
            eventPhotosCount = photoCount,
            totalEventBytes = totalEventBytes,
            cacheBytes = cacheBytes
        )
    }

    suspend fun clearCacheDirectory(): Long = withContext(Dispatchers.IO) {
        var cleared = 0L
        context.cacheDir.walkTopDown().filter { it.isFile }.forEach { f ->
            val len = f.length()
            if (f.delete()) cleared += len
        }
        cleared
    }

    suspend fun deleteSession(sessionId: String) = sessionDao.deleteSession(sessionId)

    suspend fun copyUriToInternalCustomAsset(uri: Uri, prefix: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val bmp = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                } ?: return@withContext null
                val dir = File(context.filesDir, "custom_frame_assets")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.png")
                FileOutputStream(file).use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                bmp.recycle()
                file.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    data class OriginalUploadedFrameAsset(
        val originalFilePath: String,
        val originalFormat: String,
        val widthPx: Int,
        val heightPx: Int,
        val hasTransparency: Boolean,
        val cloudBase64: String?
    )

    suspend fun importOriginalUploadedFrameFile(
        uri: Uri,
        frameId: String
    ): OriginalUploadedFrameAsset? = withContext(Dispatchers.IO) {
        try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            if (rawBytes.isEmpty()) return@withContext null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            val format = detectImageFormat(rawBytes, context.contentResolver.getType(uri))
            val ext = when (format) {
                "PNG" -> "png"
                "WEBP" -> "webp"
                else -> "jpg"
            }

            val dir = File(context.filesDir, "custom_uploaded_frames")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "${frameId}.$ext")
            FileOutputStream(outFile).use { it.write(rawBytes) }

            val longEdge = kotlin.math.max(bounds.outWidth, bounds.outHeight)
            var sample = 1
            while (longEdge / sample > 640) sample *= 2
            val sampled = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            val hasTransparency = sampled?.let {
                val alpha = com.example.engine.CustomFrameRenderer.hasRealTransparency(it)
                it.recycle()
                alpha
            } ?: false

            val cloudBase64 = if (rawBytes.size <= 175_000) {
                android.util.Base64.encodeToString(rawBytes, android.util.Base64.NO_WRAP)
            } else {
                encodeUriToCompactFrameImage(uri)?.first
            }

            OriginalUploadedFrameAsset(
                originalFilePath = outFile.absolutePath,
                originalFormat = format,
                widthPx = bounds.outWidth,
                heightPx = bounds.outHeight,
                hasTransparency = hasTransparency,
                cloudBase64 = cloudBase64
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun detectImageFormat(bytes: ByteArray, mimeType: String?): String {
        if (bytes.size >= 8 &&
            bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()
        ) return "PNG"
        if (bytes.size >= 12 &&
            bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() &&
            bytes[2] == 0x46.toByte() && bytes[3] == 0x46.toByte() &&
            bytes[8] == 0x57.toByte() && bytes[9] == 0x45.toByte() &&
            bytes[10] == 0x42.toByte() && bytes[11] == 0x50.toByte()
        ) return "WEBP"
        if (bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
        ) return "JPG"
        return when {
            mimeType?.contains("png", ignoreCase = true) == true -> "PNG"
            mimeType?.contains("webp", ignoreCase = true) == true -> "WEBP"
            else -> "JPG"
        }
    }

    suspend fun loadCustomFrameOverrides(): Map<String, SavedCustomFrameOverride> =
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, "custom_frame_configs.json")
            if (!file.exists()) return@withContext emptyMap()
            val list = runCatching { customOverrideListAdapter.fromJson(file.readText()) }.getOrNull().orEmpty()
            list.associateBy { it.frameId }
        }

    suspend fun saveCustomFrameOverride(override: SavedCustomFrameOverride): Map<String, SavedCustomFrameOverride> =
        withContext(Dispatchers.IO) {
            val current = loadCustomFrameOverrides().toMutableMap()
            current[override.frameId] = override
            val file = File(context.filesDir, "custom_frame_configs.json")
            file.writeText(customOverrideListAdapter.toJson(current.values.toList()))
            current
        }

    suspend fun encodeUriToCompactFrameImage(uri: Uri): Pair<String, Boolean>? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
                val maxDim = 480
                var sample = 1
                while (kotlin.math.max(bounds.outWidth, bounds.outHeight) / sample > maxDim * 2) {
                    sample *= 2
                }
                val decoded = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                } ?: return@withContext null

                val longEdge = kotlin.math.max(decoded.width, decoded.height).coerceAtLeast(1)
                val scale = if (longEdge > maxDim) maxDim.toFloat() / longEdge else 1f
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * scale).toInt().coerceAtLeast(1),
                        (decoded.height * scale).toInt().coerceAtLeast(1),
                        true
                    ).also { if (it !== decoded) decoded.recycle() }
                } else decoded

                val isOverlay = com.example.engine.FrameCanvasRenderer.hasRealTransparency(scaled)
                var quality = 82
                var current = scaled
                var encodedBytes: ByteArray
                while (true) {
                    val out = java.io.ByteArrayOutputStream()
                    if (isOverlay) {
                        val fmt = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                            Bitmap.CompressFormat.WEBP_LOSSY
                        } else {
                            @Suppress("DEPRECATION")
                            Bitmap.CompressFormat.WEBP
                        }
                        current.compress(fmt, quality, out)
                    } else {
                        current.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    }
                    encodedBytes = out.toByteArray()
                    if (encodedBytes.size <= 95_000) break
                    if (quality > 44) {
                        quality -= 14
                    } else if (kotlin.math.max(current.width, current.height) > 140) {
                        val resized = Bitmap.createScaledBitmap(
                            current,
                            (current.width * 0.75f).toInt().coerceAtLeast(1),
                            (current.height * 0.75f).toInt().coerceAtLeast(1),
                            true
                        )
                        if (current !== resized) current.recycle()
                        current = resized
                    } else {
                        break
                    }
                }
                if (current !== scaled) current.recycle() else scaled.recycle()
                android.util.Base64.encodeToString(encodedBytes, android.util.Base64.NO_WRAP) to isOverlay
            } catch (_: Exception) {
                null
            }
        }

    data class PersonalPngInspectionReport(
        val inspection: PngInspectionResult,
        val duplicateOf: PersonalOverlayFrame? = null,
        val suggestedName: String? = null
    )

    sealed interface SavePersonalFrameResult {
        data class Success(val frame: PersonalOverlayFrame) : SavePersonalFrameResult
        data class Duplicate(val existingFrame: PersonalOverlayFrame) : SavePersonalFrameResult
        data class InvalidPng(val reason: String) : SavePersonalFrameResult
    }

    suspend fun inspectPersonalPngUri(uri: Uri): PersonalPngInspectionReport = withContext(Dispatchers.IO) {
        val rawBytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } ?: return@withContext PersonalPngInspectionReport(
            inspection = PngInspectionResult(
                isValid = false,
                errorMessage = "Không thể mở và đọc dữ liệu tệp từ ContentResolver."
            )
        )
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val displayName = resolveDisplayName(uri)?.removeSuffix(".png")?.removeSuffix(".PNG")?.trim()
        inspectPersonalPngBytes(rawBytes, mime, displayName)
    }

    suspend fun inspectCustomFrameUri(uri: Uri): PersonalPngInspectionReport = withContext(Dispatchers.IO) {
        val rawBytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } ?: return@withContext PersonalPngInspectionReport(
            inspection = PngInspectionResult(
                isValid = false,
                errorMessage = "Không thể mở và đọc dữ liệu tệp từ ContentResolver."
            )
        )
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val displayName = resolveDisplayName(uri)
            ?.replace(Regex("\\.(png|jpg|jpeg|webp)$", RegexOption.IGNORE_CASE), "")
            ?.trim()
        inspectCustomFrameBytes(rawBytes, mime, displayName)
    }

    suspend fun inspectCustomFrameBytes(
        rawBytes: ByteArray,
        mimeType: String? = null,
        suggestedName: String? = null
    ): PersonalPngInspectionReport = withContext(Dispatchers.IO) {
        val inspection = PngOverlayInspector.inspectCustomFrameBytes(rawBytes, mimeType)
        val dup = if (inspection.isValid && inspection.sha256.isNotBlank()) {
            personalFrameDao.findBySha256(inspection.sha256)?.toDomain()
        } else {
            null
        }
        PersonalPngInspectionReport(
            inspection = inspection,
            duplicateOf = dup,
            suggestedName = suggestedName?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun inspectPersonalPngBytes(
        rawBytes: ByteArray,
        mimeType: String? = "image/png",
        suggestedName: String? = null
    ): PersonalPngInspectionReport = withContext(Dispatchers.IO) {
        val inspection = PngOverlayInspector.inspectPngBytes(rawBytes, mimeType)
        val dup = if (inspection.isValid && inspection.sha256.isNotBlank()) {
            personalFrameDao.findBySha256(inspection.sha256)?.toDomain()
        } else {
            null
        }
        PersonalPngInspectionReport(
            inspection = inspection,
            duplicateOf = dup,
            suggestedName = suggestedName?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun savePersonalOverlayFrameFromUri(
        uri: Uri,
        name: String,
        description: String,
        category: FrameCategory
    ): SavePersonalFrameResult = withContext(Dispatchers.IO) {
        val rawBytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } ?: return@withContext SavePersonalFrameResult.InvalidPng("Không thể đọc tệp PNG đã chọn.")
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        savePersonalOverlayFrameFromBytes(
            rawBytes = rawBytes,
            mimeType = mime,
            name = name,
            description = description,
            category = category
        )
    }

    suspend fun saveCustomPersonalFrameFromUri(
        uri: Uri,
        name: String,
        description: String,
        category: FrameCategory,
        frameMode: CustomFrameMode,
        customSlots: List<LayoutSlot> = emptyList(),
        overlayLayoutId: String? = null
    ): SavePersonalFrameResult = withContext(Dispatchers.IO) {
        val rawBytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        } ?: return@withContext SavePersonalFrameResult.InvalidPng("Không thể đọc tệp ảnh khung đã chọn.")
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        saveCustomPersonalFrameFromBytes(
            rawBytes = rawBytes,
            mimeType = mime,
            name = name,
            description = description,
            category = category,
            frameMode = frameMode,
            customSlots = customSlots,
            overlayLayoutId = overlayLayoutId
        )
    }

    /**
     * Strict PNG-only entry point kept compatible with OVERLAY_ONLY rules & tests.
     */
    suspend fun savePersonalOverlayFrameFromBytes(
        rawBytes: ByteArray,
        mimeType: String? = "image/png",
        name: String,
        description: String,
        category: FrameCategory
    ): SavePersonalFrameResult = withContext(Dispatchers.IO) {
        val inspection = PngOverlayInspector.inspectPngBytes(rawBytes, mimeType)
        if (!inspection.isValid) {
            return@withContext SavePersonalFrameResult.InvalidPng(
                inspection.errorMessage ?: "Tệp PNG không hợp lệ."
            )
        }
        persistValidatedPersonalFrame(
            rawBytes = rawBytes,
            inspection = inspection,
            name = name,
            description = description,
            category = category,
            frameMode = CustomFrameMode.OVERLAY_ONLY,
            customSlots = emptyList(),
            overlayLayoutId = null
        )
    }

    /**
     * Multi-format (PNG/JPG/WebP) entry point supporting both OVERLAY_ONLY and CUSTOM_SLOTS.
     * Copies raw bytes 1:1 into files/personal_frames/<id>_orig.<ext>, generates separate thumbnail,
     * checks SHA-256 duplicates, and saves configuration in local Room database.
     */
    suspend fun saveCustomPersonalFrameFromBytes(
        rawBytes: ByteArray,
        mimeType: String? = null,
        name: String,
        description: String,
        category: FrameCategory,
        frameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY,
        customSlots: List<LayoutSlot> = emptyList(),
        overlayLayoutId: String? = null
    ): SavePersonalFrameResult = withContext(Dispatchers.IO) {
        val inspection = PngOverlayInspector.inspectCustomFrameBytes(rawBytes, mimeType)
        if (!inspection.isValid) {
            return@withContext SavePersonalFrameResult.InvalidPng(
                inspection.errorMessage ?: "Tệp ảnh khung không hợp lệ."
            )
        }
        persistValidatedPersonalFrame(
            rawBytes = rawBytes,
            inspection = inspection,
            name = name,
            description = description,
            category = category,
            frameMode = frameMode,
            customSlots = customSlots,
            overlayLayoutId = overlayLayoutId
        )
    }

    private suspend fun persistValidatedPersonalFrame(
        rawBytes: ByteArray,
        inspection: PngInspectionResult,
        name: String,
        description: String,
        category: FrameCategory,
        frameMode: CustomFrameMode,
        customSlots: List<LayoutSlot>,
        overlayLayoutId: String?
    ): SavePersonalFrameResult {
        val existing = personalFrameDao.findBySha256(inspection.sha256)
        if (existing != null) {
            return SavePersonalFrameResult.Duplicate(existing.toDomain())
        }

        val frameId = "pers_frm_${UUID.randomUUID().toString().take(8)}"
        val originalDir = File(context.filesDir, "personal_frames")
        if (!originalDir.exists()) originalDir.mkdirs()
        val ext = when (inspection.format.uppercase()) {
            "JPG", "JPEG" -> "jpg"
            "WEBP" -> "webp"
            else -> "png"
        }
        val originalFile = File(originalDir, "${frameId}_orig.$ext")
        FileOutputStream(originalFile).use { out ->
            out.write(rawBytes)
            out.flush()
        }

        // Separate thumbnail resource (never overwrites or alters the original file)
        val thumbPath = createSeparateThumbnail(originalFile, frameId, inspection.width, inspection.height)

        val normalizedSlots = customSlots.mapIndexed { idx, slot -> slot.copy(index = idx) }
        val slotsJson = runCatching { layoutSlotListAdapter.toJson(normalizedSlots) }.getOrDefault("[]")
        val now = System.currentTimeMillis()
        val entity = PersonalFrameEntity(
            id = frameId,
            name = name.trim().ifBlank { "Khung cá nhân ${inspection.format}" },
            description = description.trim(),
            category = category.name,
            originalFilePath = originalFile.absolutePath,
            thumbnailPath = thumbPath,
            width = inspection.width,
            height = inspection.height,
            fileSizeBytes = inspection.fileSizeBytes,
            sha256 = inspection.sha256,
            frameMode = frameMode.name,
            hasAlphaChannel = inspection.hasAlphaChannel,
            alphaType = inspection.alphaType.name,
            createdAtMillis = now,
            isFavorite = false,
            originalFormat = inspection.format,
            customSlotsJson = slotsJson,
            overlayLayoutId = overlayLayoutId?.takeIf { it.isNotBlank() }
        )
        personalFrameDao.upsertPersonalFrame(entity)
        return SavePersonalFrameResult.Success(entity.toDomain())
    }

    suspend fun updatePersonalFrameConfiguration(
        frameId: String,
        frameMode: CustomFrameMode,
        customSlots: List<LayoutSlot>,
        overlayLayoutId: String? = null,
        name: String? = null,
        description: String? = null,
        category: FrameCategory? = null
    ): PersonalOverlayFrame? = withContext(Dispatchers.IO) {
        val existing = personalFrameDao.findById(frameId) ?: return@withContext null
        val normalizedSlots = customSlots.mapIndexed { idx, slot -> slot.copy(index = idx) }
        val slotsJson = runCatching { layoutSlotListAdapter.toJson(normalizedSlots) }.getOrDefault("[]")
        val cleanName = name?.trim()?.takeIf { it.isNotBlank() }
        val cleanDesc = description?.trim()
        personalFrameDao.updateFrameConfiguration(
            frameId = frameId,
            frameMode = frameMode.name,
            customSlotsJson = slotsJson,
            overlayLayoutId = overlayLayoutId?.takeIf { it.isNotBlank() },
            name = cleanName,
            description = cleanDesc,
            category = category?.name
        )
        personalFrameDao.findById(frameId)?.toDomain() ?: existing.toDomain()
    }

    suspend fun togglePersonalFrameFavorite(frameId: String): Boolean = withContext(Dispatchers.IO) {
        val existing = personalFrameDao.findById(frameId) ?: return@withContext false
        val nextFav = !existing.isFavorite
        personalFrameDao.updateFavorite(frameId, nextFav)
        context.studioDataStore.edit { prefs ->
            val current = prefs[favoriteFramesKey].orEmpty().toMutableSet()
            if (nextFav) current.add(frameId) else current.remove(frameId)
            prefs[favoriteFramesKey] = current
        }
        nextFav
    }

    suspend fun deletePersonalOverlayFrame(frameId: String) = withContext(Dispatchers.IO) {
        val existing = personalFrameDao.findById(frameId)
        if (existing != null) {
            runCatching { File(existing.originalFilePath).delete() }
            existing.thumbnailPath?.let { p -> runCatching { File(p).delete() } }
            personalFrameDao.deletePersonalFrame(frameId)
            context.studioDataStore.edit { prefs ->
                val current = prefs[favoriteFramesKey].orEmpty().toMutableSet()
                current.remove(frameId)
                prefs[favoriteFramesKey] = current
            }
        }
    }

    suspend fun getAllPersonalOverlayFramesOnce(): List<PersonalOverlayFrame> = withContext(Dispatchers.IO) {
        personalFrameDao.getAllPersonalFramesOnce().map { it.toDomain() }
    }

    private fun createSeparateThumbnail(
        originalFile: File,
        frameId: String,
        origWidth: Int,
        origHeight: Int
    ): String? = try {
        val thumbDir = File(context.filesDir, "personal_frames/thumbs")
        if (!thumbDir.exists()) thumbDir.mkdirs()
        val maxThumbDim = 480
        val longEdge = kotlin.math.max(origWidth, origHeight).coerceAtLeast(1)
        var sample = 1
        while (longEdge / (sample * 2) >= maxThumbDim) sample *= 2

        val decoded = BitmapFactory.decodeFile(
            originalFile.absolutePath,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null

        val scale = if (kotlin.math.max(decoded.width, decoded.height) > maxThumbDim) {
            maxThumbDim.toFloat() / kotlin.math.max(decoded.width, decoded.height)
        } else 1f

        val thumbBmp = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            ).also { if (it !== decoded) decoded.recycle() }
        } else decoded

        val thumbFile = File(thumbDir, "${frameId}_thumb.png")
        FileOutputStream(thumbFile).use { out ->
            thumbBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        thumbBmp.recycle()
        thumbFile.absolutePath
    } catch (_: Exception) {
        null
    }

    private fun resolveDisplayName(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        }
    } catch (_: Exception) {
        uri.lastPathSegment
    }

    private fun PersonalFrameEntity.toDomain(): PersonalOverlayFrame {
        val parsedSlots = runCatching { layoutSlotListAdapter.fromJson(customSlotsJson) }
            .getOrNull()
            .orEmpty()
            .mapIndexed { idx, slot -> slot.copy(index = idx) }
        return PersonalOverlayFrame(
            id = id,
            name = name,
            description = description,
            category = runCatching { FrameCategory.valueOf(category) }.getOrDefault(FrameCategory.ARTISTIC),
            originalFilePath = originalFilePath,
            thumbnailPath = thumbnailPath,
            width = width,
            height = height,
            fileSizeBytes = fileSizeBytes,
            sha256 = sha256,
            frameMode = runCatching { CustomFrameMode.valueOf(frameMode) }.getOrDefault(CustomFrameMode.OVERLAY_ONLY),
            hasAlphaChannel = hasAlphaChannel,
            alphaType = runCatching { PngAlphaType.valueOf(alphaType) }.getOrDefault(PngAlphaType.FULL_TRANSPARENCY),
            createdAtMillis = createdAtMillis,
            isFavorite = isFavorite,
            originalFormat = originalFormat.ifBlank { "PNG" },
            customSlots = parsedSlots,
            overlayLayoutId = overlayLayoutId?.takeIf { it.isNotBlank() }
        )
    }

    companion object {
        fun hashPinSha256(pin: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest("locket_kiosk:$pin".toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
