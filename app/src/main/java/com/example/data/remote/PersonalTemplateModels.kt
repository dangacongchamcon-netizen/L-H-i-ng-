package com.example.data.remote

import androidx.annotation.Keep
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOriginType
import com.example.domain.model.FrameOrnament
import com.example.domain.model.FramePalette
import com.example.domain.model.LayoutSlot
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.SlotShapeType
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.domain.model.StickerGraphicType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PersonalTemplateType(val labelVi: String) {
    FRAME("Khung ảnh cá nhân"),
    LAYOUT("Bố cục cá nhân"),
    STICKER("Nhãn dán cá nhân"),
    FILTER("Bộ lọc cá nhân"),
    REQUEST_BRIEF("Yêu cầu thiết kế riêng")
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "Studio User",
    val email: String = "",
    val photoUrl: String? = null,
    val studioBrandName: String = "Locket beta",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("uid", uid)
        put("displayName", displayName.take(80).ifBlank { "Studio User" })
        put("email", email.take(120))
        photoUrl?.take(500)?.let { put("photoUrl", it) }
        put("studioBrandName", studioBrandName.take(60).ifBlank { "Locket beta" })
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class PersonalTemplateDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val templateType: String = PersonalTemplateType.FRAME.name,
    val category: String = FrameCategory.WEDDING.name,
    val requestNote: String = "",
    val titleText: String = "",
    val subtitleText: String = "",
    val primaryHex: Long = 0xFF1A1826L,
    val accentHex: Long = 0xFFF5B749L,
    val textHex: Long = 0xFFFFFFFFL,
    val rows: Long = 2L,
    val cols: Long = 2L,
    val slotShape: String = SlotShapeType.RECT.name,
    val saturation: Double = 1.0,
    val contrast: Double = 1.0,
    val warmth: Double = 0.0,
    val isFaceAccessory: Boolean = false,
    val imageBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: PersonalTemplateType
        get() = runCatching { PersonalTemplateType.valueOf(templateType) }
            .getOrDefault(PersonalTemplateType.FRAME)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("title", title.trim().take(80))
        put("templateType", templateType)
        put("category", category.trim().take(40).ifBlank { "ARTISTIC" })
        put("requestNote", requestNote.trim().take(400))
        put("titleText", titleText.trim().take(80))
        put("subtitleText", subtitleText.trim().take(80))
        put("primaryHex", primaryHex.coerceIn(0L, 4294967295L))
        put("accentHex", accentHex.coerceIn(0L, 4294967295L))
        put("textHex", textHex.coerceIn(0L, 4294967295L))
        put("rows", rows.coerceIn(1L, 4L))
        put("cols", cols.coerceIn(1L, 4L))
        put("slotShape", slotShape)
        put("saturation", saturation.coerceIn(0.0, 2.0))
        put("contrast", contrast.coerceIn(0.5, 2.0))
        put("warmth", warmth.coerceIn(-1.0, 1.0))
        put("isFaceAccessory", isFaceAccessory)
        if (!imageBase64.isNullOrBlank()) {
            put("imageBase64", imageBase64.take(240000))
        }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun toUpdateMap(): Map<String, Any> = buildMap {
        put("title", title.trim().take(80))
        put("templateType", templateType)
        put("category", category.trim().take(40).ifBlank { "ARTISTIC" })
        put("requestNote", requestNote.trim().take(400))
        put("titleText", titleText.trim().take(80))
        put("subtitleText", subtitleText.trim().take(80))
        put("primaryHex", primaryHex.coerceIn(0L, 4294967295L))
        put("accentHex", accentHex.coerceIn(0L, 4294967295L))
        put("textHex", textHex.coerceIn(0L, 4294967295L))
        put("rows", rows.coerceIn(1L, 4L))
        put("cols", cols.coerceIn(1L, 4L))
        put("slotShape", slotShape)
        put("saturation", saturation.coerceIn(0.0, 2.0))
        put("contrast", contrast.coerceIn(0.5, 2.0))
        put("warmth", warmth.coerceIn(-1.0, 1.0))
        put("isFaceAccessory", isFaceAccessory)
        if (!imageBase64.isNullOrBlank()) {
            put("imageBase64", imageBase64.take(240000))
        }
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun resolveDefaultLayoutId(): String {
        return when {
            rows == 1L && cols == 1L -> "single_1"
            rows == 2L && cols == 1L -> "strip_2_v"
            rows == 3L && cols == 1L -> "strip_3_v"
            rows == 4L && cols == 1L -> "strip_4_v"
            rows == 1L && cols == 2L -> "duo_wide"
            rows == 1L && cols == 3L -> "strip_3_h"
            rows == 1L && cols == 4L -> "strip_4_h"
            rows == 2L && cols == 2L -> "grid_2x2"
            rows == 3L && cols == 2L -> "grid_2x3"
            rows == 3L && cols == 3L -> "grid_3x3"
            else -> "cloud_frm_lay_$id"
        }
    }

    fun toCompanionFrameLayoutOrNull(): CollageLayoutTemplate? {
        if (parsedType != PersonalTemplateType.FRAME && parsedType != PersonalTemplateType.REQUEST_BRIEF) {
            return null
        }
        val targetId = resolveDefaultLayoutId()
        if (!targetId.startsWith("cloud_frm_lay_")) return null
        val shape = runCatching { SlotShapeType.valueOf(slotShape) }.getOrDefault(SlotShapeType.RECT)
        return com.example.catalog.LayoutCatalog.createGridLayout(
            id = targetId,
            name = "$title (${rows}×${cols})",
            rows = rows.toInt(),
            cols = cols.toInt(),
            shape = shape
        )
    }

    fun toBoothFrameOrNull(): BoothFrameTemplate? {
        if (parsedType != PersonalTemplateType.FRAME && parsedType != PersonalTemplateType.REQUEST_BRIEF) {
            return null
        }
        val frameCat = runCatching { FrameCategory.valueOf(category) }.getOrDefault(FrameCategory.ARTISTIC)
        val layoutId = resolveDefaultLayoutId()
        val hasUploadedFile = !imageBase64.isNullOrBlank()
        return BoothFrameTemplate(
            id = "cloud_frm_$id",
            name = title,
            category = frameCat,
            titleText = if (hasUploadedFile) "" else titleText.ifBlank { title.uppercase() },
            subtitleText = if (hasUploadedFile) "" else subtitleText.ifBlank { requestNote.take(40).ifBlank { "Mẫu cá nhân trên Cloud" } },
            badgeText = if (hasUploadedFile) "" else "PERSONAL CLOUD",
            pattern = when (frameCat) {
                FrameCategory.WEDDING -> FrameBackgroundPattern.LACE_ARCH
                FrameCategory.BIRTHDAY -> FrameBackgroundPattern.CONFETTI_PARTY
                FrameCategory.FESTIVAL -> FrameBackgroundPattern.LANTERN_GLOW
                FrameCategory.SUPERHERO -> FrameBackgroundPattern.COMIC_HALFTONE
                else -> FrameBackgroundPattern.SILK_GRADIENT
            },
            borderStyle = when (frameCat) {
                FrameCategory.WEDDING -> FrameBorderStyle.DOUBLE_GOLD_FILIGREE
                FrameCategory.BIRTHDAY -> FrameBorderStyle.PARTY_STREAMER
                else -> FrameBorderStyle.EDITORIAL_HAIRLINE
            },
            ornaments = if (hasUploadedFile) emptyList() else listOf(FrameOrnament.STARS, FrameOrnament.HEARTS),
            palette = FramePalette(
                primaryBgHex = primaryHex,
                secondaryBgHex = primaryHex,
                accentHex = accentHex,
                borderHex = accentHex,
                textHex = textHex,
                ornamentHex = accentHex
            ),
            fontStyle = if (frameCat == FrameCategory.WEDDING) FrameFontStyle.ROMANTIC_SERIF else FrameFontStyle.EDITORIAL_BOLD,
            defaultLayoutId = layoutId,
            customImageBase64 = imageBase64,
            originType = if (hasUploadedFile) FrameOriginType.CUSTOM_FRAME else FrameOriginType.SYSTEM_FRAME,
            ownerUserId = userId.ifBlank { null },
            customFrameMode = CustomFrameMode.OVERLAY_ONLY,
            customSlots = emptyList()
        )
    }

    fun toCollageLayoutOrNull(): CollageLayoutTemplate? {
        if (parsedType != PersonalTemplateType.LAYOUT) return null
        val shape = runCatching { SlotShapeType.valueOf(slotShape) }.getOrDefault(SlotShapeType.RECT)
        return com.example.catalog.LayoutCatalog.createGridLayout(
            id = "cloud_lay_$id",
            name = title,
            rows = rows.toInt(),
            cols = cols.toInt(),
            shape = shape
        )
    }

    fun toStickerAssetOrNull(): StickerAsset? {
        if (parsedType != PersonalTemplateType.STICKER) return null
        val stCat = runCatching { StickerCategory.valueOf(category) }.getOrDefault(StickerCategory.TEXT_VI)
        val graphic = when {
            isFaceAccessory -> StickerGraphicType.GLASSES_HEART
            titleText.isNotBlank() -> StickerGraphicType.CALLOUT_BADGE_VI
            else -> StickerGraphicType.STAR_SPARKLE
        }
        return StickerAsset(
            id = "cloud_st_$id",
            name = title,
            category = stCat,
            graphicType = graphic,
            primaryHex = primaryHex,
            secondaryHex = textHex,
            accentHex = accentHex,
            labelText = titleText.ifBlank { null },
            isFaceAccessory = isFaceAccessory,
            customImageBase64 = imageBase64
        )
    }

    fun toPhotoFilterOrNull(): PhotoFilterPreset? {
        if (parsedType != PersonalTemplateType.FILTER) return null
        return PhotoFilterPreset(
            id = "cloud_flt_$id",
            name = title,
            group = "Cá nhân (Cloud)",
            saturation = saturation.toFloat(),
            contrast = contrast.toFloat(),
            warmth = warmth.toFloat(),
            tintHex = accentHex,
            tintAlpha = 0.12f
        )
    }
}
