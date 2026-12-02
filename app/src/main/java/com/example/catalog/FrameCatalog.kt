package com.example.catalog

import com.example.catalog.frames.FestivalArtisticFrames
import com.example.catalog.frames.HeroCartoonFrames
import com.example.catalog.frames.WeddingBirthdayFrames
import com.example.catalog.frames.ZodiacEducationFrames
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameCategory
import com.example.engine.FrameCanvasRenderer

object FrameCatalog {
    val builtInFrames: List<BoothFrameTemplate> by lazy {
        buildList {
            addAll(WeddingBirthdayFrames.weddingFrames)      // 27
            addAll(WeddingBirthdayFrames.birthdayFrames)     // 27
            addAll(HeroCartoonFrames.superheroFrames)        // 27
            addAll(HeroCartoonFrames.cartoonFrames)          // 27
            addAll(ZodiacEducationFrames.zodiacFrames)       // 24 (all 12 zodiacs x 2 styles)
            addAll(ZodiacEducationFrames.educationFrames)    // 28
            addAll(FestivalArtisticFrames.festivalFrames)    // 28
            addAll(FestivalArtisticFrames.artisticFrames)    // 28
        } // Total = 216 distinct artistic frames
    }

    fun byId(id: String, customFrames: List<BoothFrameTemplate> = emptyList()): BoothFrameTemplate =
        customFrames.find { it.id == id }
            ?: DynamicCatalogStore.frames.find { it.id == id }
            ?: builtInFrames.find { it.id == id }
            ?: builtInFrames.first()

    fun byCategory(
        category: FrameCategory,
        customFrames: List<BoothFrameTemplate> = emptyList()
    ): List<BoothFrameTemplate> =
        (customFrames + DynamicCatalogStore.frames + builtInFrames)
            .distinctBy { it.id }
            .filter { it.category == category }

    enum class FrameLibraryFilter(val labelVi: String) {
        ALL("Tất cả"),
        FAVORITES("Yêu thích"),
        PERSONAL("Khung của tôi"),
        RECENT_UPDATES("Mới cập nhật"),
        DOWNLOADED("Đã tải"),
        SCRAPBOOK("Scrapbook"),
        VINTAGE("Vintage"),
        RETRO("Retro"),
        FILM("Film"),
        CUTE("Cute"),
        FLOWERS("Hoa lá"),
        YEARBOOK("Kỷ yếu"),
        BIRTHDAY("Sinh nhật"),
        EVENT("Sự kiện"),
        TET("Tết"),
        TEACHER_DAY("20/11"),
        GRADUATION("Tốt nghiệp"),
        TRAVEL("Du lịch"),
        CONCERT("Concert"),
        WEDDING("Đám cưới"),
        ZODIAC("12 Con Giáp")
    }

    fun matchesFilter(
        frame: BoothFrameTemplate,
        filter: FrameLibraryFilter,
        favoriteIds: Set<String>
    ): Boolean = when (filter) {
        FrameLibraryFilter.ALL -> true
        FrameLibraryFilter.FAVORITES -> frame.id in favoriteIds
        FrameLibraryFilter.PERSONAL -> FrameCanvasRenderer.isUploadedCustomFrame(frame) || frame.isCustom
        FrameLibraryFilter.RECENT_UPDATES -> frame.id.startsWith("pack") || frame.id.startsWith("zip_") || frame.id.startsWith("url_") || frame.id.startsWith("cloud_") || frame.id.startsWith("usr_")
        FrameLibraryFilter.DOWNLOADED -> true
        FrameLibraryFilter.SCRAPBOOK -> frame.name.contains("Scrapbook", true) || frame.borderStyle.name.contains("SCRAPBOOK") || frame.defaultLayoutId.contains("scrapbook")
        FrameLibraryFilter.VINTAGE -> frame.name.contains("Vintage", true) || frame.name.contains("Antique", true) || frame.name.contains("Indochine", true) || frame.name.contains("Newspaper", true) || frame.defaultLayoutId == "newspaper_front_3" || frame.defaultLayoutId == "vintage_postcard_2"
        FrameLibraryFilter.RETRO -> frame.name.contains("Retro", true) || frame.name.contains("Y2K", true) || frame.name.contains("Cassette", true) || frame.name.contains("Vinyl", true)
        FrameLibraryFilter.FILM -> frame.name.contains("Film", true) || frame.name.contains("Kodak", true) || frame.name.contains("Polaroid", true) || frame.name.contains("Leica", true) || frame.name.contains("Cinema", true) || frame.name.contains("Contact", true) || frame.defaultLayoutId.contains("film") || frame.defaultLayoutId.contains("polaroid") || frame.defaultLayoutId == "contact_sheet_6"
        FrameLibraryFilter.CUTE -> frame.category == FrameCategory.CARTOON || frame.name.contains("Cute", true) || frame.name.contains("Kawaii", true) || frame.name.contains("Chibi", true)
        FrameLibraryFilter.FLOWERS -> frame.name.contains("Hoa", true) || frame.name.contains("Blossom", true) || frame.name.contains("Rose", true) || frame.name.contains("Botanical", true) || frame.name.contains("Sakura", true) || frame.name.contains("Phượng", true) || frame.defaultLayoutId == "botanical_hero_1"
        FrameLibraryFilter.YEARBOOK -> frame.name.contains("Kỷ yếu", true) || frame.name.contains("Yearbook", true) || frame.name.contains("Họp lớp", true) || frame.name.contains("Campus", true)
        FrameLibraryFilter.BIRTHDAY -> frame.category == FrameCategory.BIRTHDAY
        FrameLibraryFilter.EVENT -> frame.category == FrameCategory.FESTIVAL || frame.defaultLayoutId == "stage_hero_1" || frame.name.contains("Gala", true)
        FrameLibraryFilter.TET -> frame.name.contains("Tết", true) || frame.category == FrameCategory.ZODIAC_12
        FrameLibraryFilter.TEACHER_DAY -> frame.name.contains("20/11", true) || frame.name.contains("Nhà Giáo", true)
        FrameLibraryFilter.GRADUATION -> frame.name.contains("Tốt nghiệp", true) || frame.name.contains("Graduation", true) || frame.name.contains("Valedictorian", true)
        FrameLibraryFilter.TRAVEL -> frame.name.contains("Summer", true) || frame.name.contains("Tokyo", true) || frame.name.contains("Riviera", true) || frame.name.contains("Global", true)
        FrameLibraryFilter.CONCERT -> frame.name.contains("Festival", true) || frame.name.contains("Music", true) || frame.name.contains("Neon", true) || frame.name.contains("Stage", true)
        FrameLibraryFilter.WEDDING -> frame.category == FrameCategory.WEDDING
        FrameLibraryFilter.ZODIAC -> frame.category == FrameCategory.ZODIAC_12
    }
}

