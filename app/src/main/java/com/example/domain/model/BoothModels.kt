package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class FrameCategory(val labelVi: String, val labelEn: String) {
    WEDDING("Đám cưới", "Wedding"),
    BIRTHDAY("Sinh nhật", "Birthday"),
    SUPERHERO("Siêu nhân", "Superhero"),
    CARTOON("Hoạt hình", "Cartoon"),
    ZODIAC_12("12 Con Giáp", "12 Zodiac"),
    EDUCATION("Trường học", "Education"),
    FESTIVAL("Lễ hội", "Festival"),
    ARTISTIC("Nghệ thuật", "Artistic")
}

enum class FrameBackgroundPattern {
    SOLID_LUXE,
    SILK_GRADIENT,
    LACE_ARCH,
    BOTANICAL_VINE,
    CONFETTI_PARTY,
    NEON_GRID,
    COMIC_HALFTONE,
    SPEED_LINES,
    KAWAII_POLKA,
    CHIBI_CLOUDS,
    ZODIAC_MEDALLION,
    IMPERIAL_LATTICE,
    CHALKBOARD_SLATE,
    NOTEBOOK_LINED,
    RED_ENVELOPE_GOLD,
    LANTERN_GLOW,
    SNOW_CRYSTAL,
    HALLOWEEN_WEB,
    NEWSPRINT_PAPER,
    MAGAZINE_GLOSS,
    FILM_SPROCKETS,
    POLAROID_CREAM,
    Y2K_CHROME_WAVE,
    STREET_GRAFFITI
}

enum class FrameBorderStyle {
    DOUBLE_GOLD_FILIGREE,
    SCALLOPED_LACE,
    PEARL_BEADED,
    PARTY_STREAMER,
    COMIC_INK_BURST,
    LIGHTNING_FRAME,
    KAWAII_BUBBLE,
    MANGA_PANEL,
    ZODIAC_SEAL,
    CHALK_DOUBLE,
    DIPLOMA_CREST,
    FESTIVAL_BANNER,
    POLAROID_CLASSIC,
    FILM_PERFORATED,
    EDITORIAL_HAIRLINE,
    Y2K_BEVEL_CHROME,
    STITCHED_SCRAPBOOK
}

enum class FrameOrnament {
    ROSES,
    ORCHIDS,
    LEAVES,
    WEDDING_RINGS,
    LOVE_DOVES,
    HEARTS,
    RIBBON_BOW,
    LACE_CORNER,
    PEARLS,
    GOLD_FLAKES,
    BALLOONS,
    BIRTHDAY_CAKE,
    CANDLES,
    CONFETTI,
    GIFT_BOX,
    STARS,
    CROWN,
    LIGHTNING,
    COMIC_BOOM,
    SPEECH_BUBBLE,
    HERO_SHIELD,
    MECHA_CAT_EARS,
    KAWAII_SPARKLE,
    CHIBI_CLOUD,
    PAW_PRINTS,
    ZODIAC_CREST,
    BOOKS,
    GRAD_CAP,
    DIPLOMA_SCROLL,
    PHOENIX_FLOWER,
    LANTERN,
    PEACH_BLOSSOM,
    SNOWFLAKE,
    HOLLY_BELL,
    PUMPKIN,
    LOTUS_MOON,
    BARCODE,
    WASHI_TAPE,
    CAMERA_ICON,
    VINYL_DISC
}

enum class FrameFontStyle {
    ROMANTIC_SERIF,
    PLAYFUL_ROUNDED,
    COMIC_IMPACT,
    MONO_TECH,
    EDITORIAL_BOLD
}

@Immutable
data class FramePalette(
    val primaryBgHex: Long,
    val secondaryBgHex: Long,
    val accentHex: Long,
    val borderHex: Long,
    val textHex: Long,
    val ornamentHex: Long
)

enum class FrameOriginType {
    SYSTEM_FRAME,
    CUSTOM_FRAME
}

enum class CustomFrameMode(val labelVi: String) {
    OVERLAY_ONLY("Sử dụng khung phủ"),
    CUSTOM_SLOTS("Tạo vùng đặt ảnh")
}

@Immutable
data class SavedCustomFrameOverride(
    val frameId: String,
    val originalImagePath: String? = null,
    val originalFormat: String? = null,
    val originalWidthPx: Int = 0,
    val originalHeightPx: Int = 0,
    val ownerUserId: String? = null,
    val customFrameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY,
    val customSlots: List<LayoutSlot> = emptyList()
)

@Immutable
data class BoothFrameTemplate(
    val id: String,
    val name: String,
    val category: FrameCategory,
    val titleText: String,
    val subtitleText: String,
    val badgeText: String,
    val pattern: FrameBackgroundPattern,
    val borderStyle: FrameBorderStyle,
    val ornaments: List<FrameOrnament>,
    val palette: FramePalette,
    val fontStyle: FrameFontStyle,
    val defaultLayoutId: String,
    val suggestedStickerIds: List<String> = emptyList(),
    val zodiacAnimal: String? = null,
    val isCustom: Boolean = false,
    val customDesignJson: String? = null,
    val customImageBase64: String? = null,
    val isOverlayFrame: Boolean = false,
    val originType: FrameOriginType = FrameOriginType.SYSTEM_FRAME,
    val originalImagePath: String? = null,
    val originalFormat: String? = null,
    val originalWidthPx: Int = 0,
    val originalHeightPx: Int = 0,
    val ownerUserId: String? = null,
    val customFrameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY,
    val customSlots: List<LayoutSlot> = emptyList()
)

enum class PngAlphaType(val labelVi: String) {
    FULL_TRANSPARENCY("Có vùng trong suốt hoàn chỉnh (Alpha = 0)"),
    PARTIAL_ALPHA("Có độ trong suốt một phần (Alpha 1–254)"),
    NO_ALPHA("Không có kênh alpha trong suốt (Ảnh đục)")
}

enum class SlotAspectPreset(val labelVi: String, val ratioOrNull: Float?) {
    FREE("Tự do", null),
    RATIO_1_1("1:1", 1f),
    RATIO_3_4("3:4", 3f / 4f),
    RATIO_4_3("4:3", 4f / 3f),
    RATIO_2_3("2:3", 2f / 3f),
    RATIO_3_2("3:2", 3f / 2f),
    RATIO_9_16("9:16", 9f / 16f),
    RATIO_16_9("16:9", 16f / 9f);

    companion object {
        fun fromName(name: String?): SlotAspectPreset =
            entries.find { it.name == name } ?: FREE
    }
}

object CustomSlotPresets {
    fun generateForCount(
        count: Int,
        frameAspectRatio: Float = 2f / 3f,
        aspectPreset: SlotAspectPreset = SlotAspectPreset.FREE
    ): List<LayoutSlot> {
        val safeCount = count.coerceIn(1, 12)
        val rawSlots: List<LayoutSlot> = when (safeCount) {
            1 -> listOf(
                LayoutSlot(0, 0.10f, 0.10f, 0.80f, 0.80f)
            )
            2 -> if (frameAspectRatio >= 1.05f) {
                listOf(
                    LayoutSlot(0, 0.06f, 0.12f, 0.42f, 0.76f),
                    LayoutSlot(1, 0.52f, 0.12f, 0.42f, 0.76f)
                )
            } else {
                listOf(
                    LayoutSlot(0, 0.09f, 0.08f, 0.82f, 0.40f),
                    LayoutSlot(1, 0.09f, 0.52f, 0.82f, 0.40f)
                )
            }
            3 -> if (frameAspectRatio >= 1.15f) {
                listOf(
                    LayoutSlot(0, 0.05f, 0.14f, 0.28f, 0.72f),
                    LayoutSlot(1, 0.36f, 0.14f, 0.28f, 0.72f),
                    LayoutSlot(2, 0.67f, 0.14f, 0.28f, 0.72f)
                )
            } else {
                listOf(
                    LayoutSlot(0, 0.09f, 0.07f, 0.82f, 0.27f),
                    LayoutSlot(1, 0.09f, 0.365f, 0.82f, 0.27f),
                    LayoutSlot(2, 0.09f, 0.66f, 0.82f, 0.27f)
                )
            }
            4 -> if (frameAspectRatio >= 1.25f) {
                listOf(
                    LayoutSlot(0, 0.06f, 0.10f, 0.42f, 0.38f),
                    LayoutSlot(1, 0.52f, 0.10f, 0.42f, 0.38f),
                    LayoutSlot(2, 0.06f, 0.52f, 0.42f, 0.38f),
                    LayoutSlot(3, 0.52f, 0.52f, 0.42f, 0.38f)
                )
            } else {
                listOf(
                    LayoutSlot(0, 0.07f, 0.08f, 0.41f, 0.40f),
                    LayoutSlot(1, 0.52f, 0.08f, 0.41f, 0.40f),
                    LayoutSlot(2, 0.07f, 0.52f, 0.41f, 0.40f),
                    LayoutSlot(3, 0.52f, 0.52f, 0.41f, 0.40f)
                )
            }
            6 -> {
                val cols = if (frameAspectRatio >= 1.05f) 3 else 2
                val rows = 6 / cols
                gridSlots(rows = rows, cols = cols, total = 6)
            }
            8 -> {
                val cols = if (frameAspectRatio >= 1.05f) 4 else 2
                val rows = 8 / cols
                gridSlots(rows = rows, cols = cols, total = 8)
            }
            else -> {
                val cols = kotlin.math.ceil(kotlin.math.sqrt(safeCount.toDouble())).toInt().coerceIn(1, 4)
                val rows = kotlin.math.ceil(safeCount.toDouble() / cols).toInt().coerceIn(1, 4)
                gridSlots(rows = rows, cols = cols, total = safeCount)
            }
        }
        return if (aspectPreset == SlotAspectPreset.FREE) {
            rawSlots
        } else {
            rawSlots.map { enforceAspectRatio(it, aspectPreset, frameAspectRatio) }
        }
    }

    private fun gridSlots(rows: Int, cols: Int, total: Int): List<LayoutSlot> {
        val marginX = 0.06f
        val marginY = 0.07f
        val gapX = 0.03f
        val gapY = 0.03f
        val cellW = ((1f - marginX * 2f - gapX * (cols - 1)) / cols).coerceAtLeast(0.08f)
        val cellH = ((1f - marginY * 2f - gapY * (rows - 1)) / rows).coerceAtLeast(0.08f)
        return (0 until total).map { idx ->
            val r = idx / cols
            val c = idx % cols
            LayoutSlot(
                index = idx,
                leftFrac = (marginX + c * (cellW + gapX)).coerceIn(0f, 1f - cellW),
                topFrac = (marginY + r * (cellH + gapY)).coerceIn(0f, 1f - cellH),
                widthFrac = cellW,
                heightFrac = cellH
            )
        }
    }

    fun enforceAspectRatio(
        slot: LayoutSlot,
        preset: SlotAspectPreset,
        frameAspectRatio: Float
    ): LayoutSlot {
        val targetVisualRatio = preset.ratioOrNull ?: return slot.copy(aspectPresetName = null)
        val safeFrameRatio = frameAspectRatio.coerceIn(0.15f, 6.0f)
        // Visual pixel ratio = (widthFrac * frameW) / (heightFrac * frameH) = (widthFrac / heightFrac) * frameAspectRatio
        var nextW = slot.widthFrac.coerceIn(0.08f, 1.0f)
        var nextH = (nextW * safeFrameRatio / targetVisualRatio).coerceIn(0.08f, 1.0f)
        if (slot.topFrac + nextH > 1.0f) {
            nextH = (1.0f - slot.topFrac).coerceAtLeast(0.08f)
            nextW = (nextH * targetVisualRatio / safeFrameRatio).coerceIn(0.08f, 1.0f - slot.leftFrac)
        }
        if (slot.leftFrac + nextW > 1.0f) {
            nextW = (1.0f - slot.leftFrac).coerceAtLeast(0.08f)
            nextH = (nextW * safeFrameRatio / targetVisualRatio).coerceIn(0.08f, 1.0f - slot.topFrac)
        }
        return slot.copy(
            widthFrac = nextW,
            heightFrac = nextH,
            leftFrac = slot.leftFrac.coerceIn(0f, (1f - nextW).coerceAtLeast(0f)),
            topFrac = slot.topFrac.coerceIn(0f, (1f - nextH).coerceAtLeast(0f)),
            aspectPresetName = preset.name
        )
    }
}

@Immutable
data class PersonalOverlayFrame(
    val id: String,
    val name: String,
    val description: String = "",
    val category: FrameCategory = FrameCategory.ARTISTIC,
    val originalFilePath: String,
    val thumbnailPath: String? = null,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val sha256: String,
    val frameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY,
    val hasAlphaChannel: Boolean = true,
    val alphaType: PngAlphaType = PngAlphaType.FULL_TRANSPARENCY,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val originalFormat: String = "PNG",
    val customSlots: List<LayoutSlot> = emptyList(),
    val overlayLayoutId: String? = null
) {
    fun toBoothFrameTemplate(): BoothFrameTemplate = BoothFrameTemplate(
        id = id,
        name = name,
        category = category,
        titleText = "",
        subtitleText = "",
        badgeText = "",
        pattern = FrameBackgroundPattern.SOLID_LUXE,
        borderStyle = FrameBorderStyle.EDITORIAL_HAIRLINE,
        ornaments = emptyList(),
        palette = FramePalette(
            primaryBgHex = 0xFF1A1826L,
            secondaryBgHex = 0xFF1A1826L,
            accentHex = 0xFFF5B749L,
            borderHex = 0xFFF5B749L,
            textHex = 0xFFFFFFFFL,
            ornamentHex = 0xFFF5B749L
        ),
        fontStyle = FrameFontStyle.EDITORIAL_BOLD,
        defaultLayoutId = overlayLayoutId?.takeIf { it.isNotBlank() } ?: "single_1",
        isCustom = true,
        isOverlayFrame = frameMode == CustomFrameMode.OVERLAY_ONLY || hasAlphaChannel,
        originType = FrameOriginType.CUSTOM_FRAME,
        originalImagePath = originalFilePath,
        originalFormat = originalFormat,
        originalWidthPx = width,
        originalHeightPx = height,
        ownerUserId = null,
        customFrameMode = frameMode,
        customSlots = customSlots
    )
}

enum class SlotFitMode(val labelVi: String) {
    COVER("Phủ kín"),
    CONTAIN("Vừa trọn")
}

@Immutable
data class LayoutSlot(
    val index: Int,
    val leftFrac: Float,
    val topFrac: Float,
    val widthFrac: Float,
    val heightFrac: Float,
    val rotationDeg: Float = 0f,
    val shapeType: SlotShapeType = SlotShapeType.RECT,
    val fitMode: SlotFitMode = SlotFitMode.COVER,
    val aspectPresetName: String? = null
)

enum class SlotShapeType { RECT, ARCH, CIRCLE }

@Immutable
data class CollageLayoutTemplate(
    val id: String,
    val name: String,
    val nameVi: String,
    val aspectRatioW: Float,
    val aspectRatioH: Float,
    val slots: List<LayoutSlot>,
    val isStrip: Boolean = false,
    val defaultSpacingDp: Float = 14f,
    val defaultCornerRadiusDp: Float = 10f
)

@Immutable
data class SlotAdjustment(
    val slotIndex: Int,
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationDeg: Float = 0f,
    val sizeMultiplier: Float = 1f,
    val slotOffsetX: Float = 0f,
    val slotOffsetY: Float = 0f,
    val widthScale: Float = 1f,
    val heightScale: Float = 1f,
    val cropLeft: Float = 0f,
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f
)

enum class StickerCategory(val labelVi: String) {
    HEARTS("Trái tim"),
    FLOWERS("Hoa lá"),
    STARS("Ngôi sao"),
    SMILEYS("Mặt cười"),
    PARTY_HATS("Mũ sinh nhật"),
    CAKES("Bánh kem"),
    BALLOONS("Bóng bay"),
    RIBBONS("Ruy băng"),
    CROWNS("Vương miện"),
    GLASSES("Kính & AR"),
    CUTE_PETS("Thú dễ thương"),
    CARTOON_CHARS("Hoạt hình"),
    FOOTBALL("Bóng đá"),
    SCHOOL("Trường học"),
    EVENT("Sự kiện"),
    TEXT_VI("Chữ tiếng Việt"),
    TEXT_EN("Chữ tiếng Anh"),
    MEME("Meme & Thoại")
}

enum class StickerGraphicType {
    HEART_CLASSIC, HEART_DUAL, HEART_WINGED,
    FLOWER_ROSE, FLOWER_SAKURA, FLOWER_LOTUS, FLOWER_SUNFLOWER,
    STAR_GOLD, STAR_SPARKLE, STAR_SHOOTING,
    SMILEY_HAPPY, SMILEY_WINK, SMILEY_HEART_EYES, SMILEY_COOL,
    HAT_PARTY, HAT_GRAD, HAT_SANTA,
    CAKE_TIER, CUPCAKE, CANDLE_NUMBER,
    BALLOON_BUNDLE, BALLOON_HEART, CONFETTI_BURST,
    RIBBON_BOW, RIBBON_BANNER,
    CROWN_ROYAL, TIARA_PEARL,
    GLASSES_SUN, GLASSES_HEART, GLASSES_CYBER, CAT_EARS_PROP,
    PET_CAT, PET_DOG, PET_BUNNY,
    CARTOON_MECHA_CAT, CARTOON_ASTRO_PUP, CARTOON_CHIBI_STAR,
    SPORTS_FOOTBALL, SPORTS_TROPHY, SPORTS_WHISTLE,
    SCHOOL_BOOK, SCHOOL_DIPLOMA, SCHOOL_CHALKBOARD,
    EVENT_RINGS, EVENT_LANTERN, EVENT_CLAPPERBOARD,
    CALLOUT_BADGE_VI, CALLOUT_BADGE_EN,
    MEME_SPEECH_BUBBLE, MEME_COMIC_POW, MEME_LIGHTNING
}

@Immutable
data class StickerAsset(
    val id: String,
    val name: String,
    val category: StickerCategory,
    val graphicType: StickerGraphicType,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val labelText: String? = null,
    val isFaceAccessory: Boolean = false,
    val customImageBase64: String? = null
)

@Immutable
data class PlacedSticker(
    val instanceId: String,
    val stickerId: String,
    val customImageUri: String? = null,
    val normX: Float = 0.5f,
    val normY: Float = 0.5f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val behindPhoto: Boolean = false,
    val anchorToFaceIndex: Int? = null
)

@Immutable
data class PlacedText(
    val id: String,
    val text: String,
    val normX: Float = 0.5f,
    val normY: Float = 0.85f,
    val colorHex: Long = 0xFFFFFFFFL,
    val fontSizeSp: Float = 22f,
    val rotationDeg: Float = 0f,
    val fontStyle: FrameFontStyle = FrameFontStyle.EDITORIAL_BOLD
)

@Immutable
data class PhotoFilterPreset(
    val id: String,
    val name: String,
    val group: String,
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    val brightness: Float = 0f,
    val warmth: Float = 0f,
    val tintHex: Long = 0x00000000L,
    val tintAlpha: Float = 0f,
    val fadeShadow: Float = 0f,
    val isSepia: Boolean = false,
    val isMonochrome: Boolean = false
)

@Immutable
data class BeautyAndFxConfig(
    val filterId: String = "natural",
    val filterIntensity: Float = 1f,
    val faceBrightness: Float = 0f,
    val skinSmooth: Float = 0f,
    val skinWarmth: Float = 0f,
    val blemishSoften: Float = 0f,
    val photoWhiten: Float = 0f,
    val blushIntensity: Float = 0f,
    val lipTintIntensity: Float = 0f,
    val lipColorHex: Long = 0xFFE63946L,
    val backgroundBlur: Float = 0f,
    val filmGrain: Float = 0f,
    val lightLeak: Float = 0f,
    val bokehOverlay: Float = 0f,
    val sparkleOverlay: Float = 0f,
    val studioFlash: Float = 0f,
    val vignette: Float = 0f
)

enum class PrintPaperSize(
    val label: String,
    val widthMm: Float,
    val heightMm: Float
) {
    STRIP_5X15("5×15 cm (Dải)", 50f, 150f),
    POSTCARD_10X15("10×15 cm (4×6\")", 100f, 150f),
    PORTRAIT_13X18("13×18 cm (5×7\")", 130f, 180f),
    A4("A4 (21×29.7 cm)", 210f, 297f),
    CUSTOM("Tùy chỉnh", 100f, 150f)
}

@Immutable
data class PrintJobConfig(
    val paperSize: PrintPaperSize = PrintPaperSize.POSTCARD_10X15,
    val customWidthMm: Float = 100f,
    val customHeightMm: Float = 150f,
    val marginMm: Float = 4f,
    val dpi: Int = 300,
    val copies: Int = 1,
    val autoCutMark: Boolean = true
)

@Immutable
data class DetectedFaceInfo(
    val leftNorm: Float,
    val topNorm: Float,
    val rightNorm: Float,
    val bottomNorm: Float,
    val leftEyeXNorm: Float?,
    val leftEyeYNorm: Float?,
    val rightEyeXNorm: Float?,
    val rightEyeYNorm: Float?,
    val headEulerZ: Float,
    val smilingProbability: Float
)

@Immutable
data class CustomFrameElement(
    val id: String,
    val type: CustomElementType,
    val text: String = "",
    val imageUri: String? = null,
    val ornament: FrameOrnament? = null,
    val normX: Float = 0.5f,
    val normY: Float = 0.5f,
    val widthFrac: Float = 0.3f,
    val heightFrac: Float = 0.1f,
    val colorHex: Long = 0xFFFFFFFFL,
    val rotationDeg: Float = 0f,
    val fontSizeSp: Float = 24f
)

enum class CustomElementType { TEXT, SHAPE_RECT, SHAPE_CIRCLE, ORNAMENT, LOGO_IMAGE }

@Immutable
data class CustomFrameDesign(
    val id: String,
    val name: String,
    val transparentBackground: Boolean = false,
    val backgroundHex: Long = 0xFF1A1826L,
    val borderHex: Long = 0xFFF5B749L,
    val borderWidthDp: Float = 8f,
    val widthPx: Int = 1200,
    val heightPx: Int = 1800,
    val elements: List<CustomFrameElement> = emptyList()
)

@Immutable
data class StudioResourcePack(
    val packId: String,
    val packVersion: String,
    val title: String,
    val releaseNotes: String,
    val frames: List<BoothFrameTemplate> = emptyList(),
    val layouts: List<CollageLayoutTemplate> = emptyList(),
    val stickers: List<StickerAsset> = emptyList(),
    val filters: List<PhotoFilterPreset> = emptyList()
)

enum class ExportImageFormat(val ext: String, val mimeType: String, val label: String) {
    PNG("png", "image/png", "PNG (Không nén)"),
    JPG("jpg", "image/jpeg", "JPG (Nhẹ, phổ biến)"),
    WEBP("webp", "image/webp", "WebP (Tối ưu dung lượng)")
}

enum class AppThemeMode(val labelVi: String) {
    DARK("Tối Studio"),
    LIGHT("Sáng"),
    SYSTEM("Theo hệ thống")
}

@Immutable
data class StudioSettingsConfig(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val showCameraGrid: Boolean = true,
    val mirrorFrontCamera: Boolean = true,
    val shutterSoundEnabled: Boolean = true,
    val countdownBeepEnabled: Boolean = true,
    val followSystemAudio: Boolean = true,
    val autoDateWatermark: Boolean = true,
    val exportQuality: Int = 95,
    val defaultTimerSeconds: Int = 3,
    val defaultBurstCount: Int = 4,
    val kioskModeEnabled: Boolean = false,
    val kioskPinSha256: String = ""
)

@Immutable
data class SystemAudioState(
    val currentVolume: Int = 8,
    val minVolume: Int = 0,
    val maxVolume: Int = 15,
    val ringerMode: Int = 2,
    val isMuted: Boolean = false
) {
    val volumePercent: Int
        get() {
            val span = (maxVolume - minVolume).coerceAtLeast(1)
            return (((currentVolume - minVolume).toFloat() / span) * 100f).toInt().coerceIn(0, 100)
        }

    val ringerLabelVi: String
        get() = when (ringerMode) {
            0 -> "Im lặng"
            1 -> "Rung"
            else -> "Bình thường"
        }
}

@Immutable
data class StorageStats(
    val eventPhotosCount: Int = 0,
    val totalEventBytes: Long = 0L,
    val cacheBytes: Long = 0L
)



