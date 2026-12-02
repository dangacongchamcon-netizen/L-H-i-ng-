package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val eventDate: String,
    val location: String = "",
    val logoUri: String? = null,
    val folderName: String,
    val dedicatedFrameCategory: String = "WEDDING",
    val defaultFrameId: String = "wed_01",
    val defaultLayoutId: String = "grid_2x2",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "photo_sessions")
data class PhotoSessionEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val layoutId: String,
    val frameId: String,
    val filterId: String,
    val capturedPhotoPathsJson: String,
    val beautyConfigJson: String,
    val placedStickersJson: String,
    val slotAdjustmentsJson: String,
    val spacingDp: Float = 14f,
    val cornerRadiusDp: Float = 10f,
    val customBgHex: Long? = null,
    val exportedPngPath: String? = null,
    val exportedJpgPath: String? = null,
    val shareLink: String? = null,
    val isDraft: Boolean = true,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_frames")
data class CustomFrameEntity(
    @PrimaryKey val id: String,
    val name: String,
    val designJson: String,
    val previewPath: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "version_history")
data class AppVersionEntity(
    @PrimaryKey val versionCode: String,
    val title: String,
    val releaseNotes: String,
    val framesCount: Int,
    val stickersCount: Int,
    val filtersCount: Int,
    val layoutsCount: Int,
    val installedAtMillis: Long = System.currentTimeMillis(),
    val isCurrent: Boolean = false
)

@Entity(tableName = "installed_resource_packs")
data class InstalledResourcePackEntity(
    @PrimaryKey val packId: String,
    val packVersion: String,
    val title: String,
    val releaseNotes: String,
    val packJson: String,
    val installedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "personal_frames")
data class PersonalFrameEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val category: String = "ARTISTIC",
    val originalFilePath: String,
    val thumbnailPath: String? = null,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val sha256: String,
    val frameMode: String = "OVERLAY_ONLY",
    val hasAlphaChannel: Boolean = true,
    val alphaType: String = "FULL_TRANSPARENCY",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val originalFormat: String = "PNG",
    val customSlotsJson: String = "[]",
    val overlayLayoutId: String? = null
)


