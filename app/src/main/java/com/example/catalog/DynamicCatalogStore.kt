package com.example.catalog

import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.StickerAsset
import com.example.domain.model.StudioResourcePack

object DynamicCatalogStore {
    @Volatile
    private var packFrames: List<BoothFrameTemplate> = emptyList()

    @Volatile
    private var packLayouts: List<CollageLayoutTemplate> = emptyList()

    @Volatile
    private var packStickers: List<StickerAsset> = emptyList()

    @Volatile
    private var packFilters: List<PhotoFilterPreset> = emptyList()

    @Volatile
    private var cloudFrames: List<BoothFrameTemplate> = emptyList()

    @Volatile
    private var cloudLayouts: List<CollageLayoutTemplate> = emptyList()

    @Volatile
    private var cloudStickers: List<StickerAsset> = emptyList()

    @Volatile
    private var cloudFilters: List<PhotoFilterPreset> = emptyList()

    @Volatile
    var frames: List<BoothFrameTemplate> = emptyList()
        private set

    @Volatile
    var layouts: List<CollageLayoutTemplate> = emptyList()
        private set

    @Volatile
    var stickers: List<StickerAsset> = emptyList()
        private set

    @Volatile
    var filters: List<PhotoFilterPreset> = emptyList()
        private set

    fun updateFromPacks(packs: List<StudioResourcePack>) {
        packFrames = packs.flatMap { it.frames }
        packLayouts = packs.flatMap { it.layouts }
        packStickers = packs.flatMap { it.stickers }
        packFilters = packs.flatMap { it.filters }
        rebuildMerged()
    }

    fun updateFromCloudTemplates(
        personalFrames: List<BoothFrameTemplate>,
        personalLayouts: List<CollageLayoutTemplate>,
        personalStickers: List<StickerAsset>,
        personalFilters: List<PhotoFilterPreset>
    ) {
        cloudFrames = personalFrames
        cloudLayouts = personalLayouts
        cloudStickers = personalStickers
        cloudFilters = personalFilters
        rebuildMerged()
    }

    private fun rebuildMerged() {
        frames = (cloudFrames + packFrames).distinctBy { it.id }
        layouts = (cloudLayouts + packLayouts).distinctBy { it.id }
        stickers = (cloudStickers + packStickers).distinctBy { it.id }
        filters = (cloudFilters + packFilters).distinctBy { it.id }
    }
}
