package com.example

import com.example.catalog.DynamicCatalogStore
import com.example.catalog.FilterCatalog
import com.example.catalog.FrameCatalog
import com.example.catalog.LayoutCatalog
import com.example.catalog.ResourcePackCatalog
import com.example.catalog.StickerCatalog
import com.example.domain.model.FrameCategory
import com.example.domain.model.StickerCategory
import com.example.domain.model.StudioResourcePack
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoboothCatalogAndEngineTest {

    @After
    fun tearDownDynamicStore() {
        DynamicCatalogStore.updateFromPacks(emptyList())
    }

    @Test
    fun frameCatalog_hasAtLeast200DistinctFramesAcrossAll8Categories() {
        val frames = FrameCatalog.builtInFrames
        assertTrue("Expected >= 200 frames, got ${frames.size}", frames.size >= 200)
        assertEquals(frames.size, frames.map { it.id }.toSet().size)
        assertEquals(frames.size, frames.map { it.name }.toSet().size)

        FrameCategory.entries.forEach { cat ->
            val catCount = frames.count { it.category == cat }
            assertTrue("Category $cat should have >= 20 frames, got $catCount", catCount >= 20)
        }

        val zodiacCodes = frames.mapNotNull { it.zodiacAnimal }.toSet()
        assertEquals("All 12 Zodiac animals must be present", 12, zodiacCodes.size)
    }

    @Test
    fun layoutCatalog_hasAtLeast20DistinctLayouts() {
        val layouts = LayoutCatalog.allLayouts
        assertTrue("Expected >= 20 layouts, got ${layouts.size}", layouts.size >= 20)
        assertEquals(layouts.size, layouts.map { it.id }.toSet().size)
        assertEquals(layouts.size, layouts.map { it.name }.toSet().size)
    }

    @Test
    fun stickerCatalog_hasAtLeast300DistinctStickersAcrossAllCategories() {
        val stickers = StickerCatalog.allStickers
        assertTrue("Expected >= 300 stickers, got ${stickers.size}", stickers.size >= 300)
        assertEquals(stickers.size, stickers.map { it.id }.toSet().size)
        StickerCategory.entries.forEach { cat ->
            assertTrue("Category $cat must have stickers", stickers.any { it.category == cat })
        }
    }

    @Test
    fun filterCatalog_hasAtLeast30DistinctFilters() {
        val filters = FilterCatalog.allFilters
        assertTrue("Expected >= 30 filters, got ${filters.size}", filters.size >= 30)
        assertEquals(filters.size, filters.map { it.id }.toSet().size)
    }

    @Test
    fun resourcePacks_serializeAndResolveDynamicallyAcrossCatalogs() {
        val packs = ResourcePackCatalog.expansionPacks
        assertEquals(3, packs.size)

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(StudioResourcePack::class.java)
        val roundTripped = packs.map { pack ->
            val json = adapter.toJson(pack)
            val decoded = adapter.fromJson(json)
            assertNotNull("Decoded pack should not be null for ${pack.packId}", decoded)
            decoded!!
        }

        DynamicCatalogStore.updateFromPacks(roundTripped)

        assertTrue(DynamicCatalogStore.frames.size >= 20)
        assertTrue(DynamicCatalogStore.layouts.size >= 6)
        assertTrue(DynamicCatalogStore.stickers.size >= 30)
        assertTrue(DynamicCatalogStore.filters.size >= 10)

        assertEquals("Gala Champagne Gold", FrameCatalog.byId("pack31_gala_champagne").name)
        assertEquals("Cinema Đôi 16:9", LayoutCatalog.byId("cinema_duo_h").nameVi)
        assertEquals("Chúc Mừng Năm Mới", StickerCatalog.byId("p32_st_1")?.name)
        assertEquals("Vogue Editorial B&W", FilterCatalog.byId("vogue_bw").name)
    }

    @Test
    fun personalTemplateDoc_convertsToCatalogAssetsAndMatchesRulesKeys() {
        val frameDoc = com.example.data.remote.PersonalTemplateDoc(
            id = "tpl_abc123",
            userId = "user_1",
            title = "Khung Cưới Tuấn Vy",
            templateType = com.example.data.remote.PersonalTemplateType.FRAME.name,
            category = FrameCategory.WEDDING.name,
            requestNote = "Tone vàng đồng",
            titleText = "TUẤN & VY",
            subtitleText = "20.11.2026"
        )
        val createMap = frameDoc.toCreateMap()
        assertTrue(!createMap.containsKey("id"))
        assertTrue(!createMap.containsKey("imageBase64"))
        assertEquals("user_1", createMap["userId"])

        val boothFrame = frameDoc.toBoothFrameOrNull()
        assertNotNull(boothFrame)

        val layoutDoc = com.example.data.remote.PersonalTemplateDoc(
            id = "tpl_lay1",
            userId = "user_1",
            title = "Lưới 3x2 Cá Nhân",
            templateType = com.example.data.remote.PersonalTemplateType.LAYOUT.name,
            rows = 3,
            cols = 2
        )
        val collageLayout = layoutDoc.toCollageLayoutOrNull()
        assertNotNull(collageLayout)
        assertEquals(6, collageLayout!!.slots.size)

        DynamicCatalogStore.updateFromCloudTemplates(
            personalFrames = listOf(boothFrame!!),
            personalLayouts = listOf(collageLayout),
            personalStickers = emptyList(),
            personalFilters = emptyList()
        )
        assertEquals("Khung Cưới Tuấn Vy", FrameCatalog.byId("cloud_frm_tpl_abc123").name)
        assertEquals("Lưới 3x2 Cá Nhân", LayoutCatalog.byId("cloud_lay_tpl_lay1").nameVi)

        DynamicCatalogStore.updateFromCloudTemplates(emptyList(), emptyList(), emptyList(), emptyList())
    }

    @Test
    fun bulkImportCsv_parsesResourcesAndDeduplicatesBySha256() {
        val csv = """
            type,name,category,titleText,subtitleText,primaryHex,accentHex
            FRAME,Khung Gala Đêm Tiệc,PARTY,GALA NIGHT,VIP 2026,#1B1628,#F5B749
            STICKER,Nhãn VIP Đêm Tiệc,TEXT_VI,ĐÊM HỘI VIP,,#D81B60,#FFD54F
            FILTER,Film Hoàng Hôn,Retro,#,#,#FF9800,#FFCC80
        """.trimIndent()

        val firstRun = com.example.engine.BulkImportEngine.parseCsv(
            csvText = csv,
            existingHashes = emptySet(),
            allowDuplicates = false
        )
        assertEquals(3, firstRun.totalFound)
        assertEquals(3, firstRun.importedCount)
        assertEquals(0, firstRun.skippedDuplicates)
        assertEquals(0, firstRun.failedCount)
        assertEquals(1, firstRun.pack.frames.size)
        assertEquals(1, firstRun.pack.stickers.size)
        assertEquals(1, firstRun.pack.filters.size)
        assertEquals(3, firstRun.newHashes.size)

        val secondRun = com.example.engine.BulkImportEngine.parseCsv(
            csvText = csv,
            existingHashes = firstRun.newHashes,
            allowDuplicates = false
        )
        assertEquals(0, secondRun.importedCount)
        assertEquals(3, secondRun.skippedDuplicates)

        val overwriteRun = com.example.engine.BulkImportEngine.parseCsv(
            csvText = csv,
            existingHashes = firstRun.newHashes,
            allowDuplicates = true
        )
        assertEquals(3, overwriteRun.importedCount)
        assertEquals(0, overwriteRun.skippedDuplicates)
    }

    @Test
    fun kioskPinSha256_isDeterministicAndSaltedNotPlaintext() {
        val pin = "2026"
        val h1 = com.example.data.local.PhotoboothRepository.hashPinSha256(pin)
        val h2 = com.example.data.local.PhotoboothRepository.hashPinSha256(pin)
        val hDifferent = com.example.data.local.PhotoboothRepository.hashPinSha256("9999")

        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertTrue(h1 != hDifferent)
        assertTrue(!h1.contains(pin))
    }

    @Test
    fun studioSettingsConfig_defaultsAreValid() {
        val defaults = com.example.domain.model.StudioSettingsConfig()
        assertEquals(com.example.domain.model.AppThemeMode.DARK, defaults.themeMode)
        assertTrue(defaults.exportQuality in 60..100)
        assertTrue(!defaults.kioskModeEnabled)
        assertTrue(defaults.autoDateWatermark)
    }

    @Test
    fun customAndQuickFrames_resolveByIdAndPreserveOverlayFlag() {
        val custom = com.example.domain.model.BoothFrameTemplate(
            id = "usr_frm_test1",
            name = "Khung PNG Overlay",
            category = FrameCategory.WEDDING,
            titleText = "MINH & VY",
            subtitleText = "2026",
            badgeText = "CUSTOM FRAME",
            pattern = com.example.domain.model.FrameBackgroundPattern.SILK_GRADIENT,
            borderStyle = com.example.domain.model.FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
            ornaments = listOf(com.example.domain.model.FrameOrnament.STARS),
            palette = com.example.domain.model.FramePalette(
                primaryBgHex = 0xFF1A1826L,
                secondaryBgHex = 0xFF1A1826L,
                accentHex = 0xFFF5B749L,
                borderHex = 0xFFF5B749L,
                textHex = 0xFFFFFFFFL,
                ornamentHex = 0xFFF5B749L
            ),
            fontStyle = com.example.domain.model.FrameFontStyle.EDITORIAL_BOLD,
            defaultLayoutId = "grid_2x2",
            isOverlayFrame = true
        )
        val pack = StudioResourcePack(
            packId = "user_custom_pack",
            packVersion = "3.x-Custom",
            title = "Gói Tùy Chỉnh",
            releaseNotes = "Test",
            frames = listOf(custom)
        )
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(StudioResourcePack::class.java)
        val decoded = adapter.fromJson(adapter.toJson(pack))!!
        DynamicCatalogStore.updateFromPacks(listOf(decoded))

        val resolved = FrameCatalog.byId("usr_frm_test1")
        assertEquals("Khung PNG Overlay", resolved.name)
        assertTrue(resolved.isOverlayFrame)

        val directCustom = custom.copy(id = "custom_direct_1", isCustom = true)
        val resolvedDirect = FrameCatalog.byId("custom_direct_1", listOf(directCustom))
        assertEquals("custom_direct_1", resolvedDirect.id)
    }

    @Test
    fun systemAudioController_respectsRingerModeAndMute() {
        val normalHalf = com.example.domain.model.SystemAudioState(
            currentVolume = 8,
            minVolume = 0,
            maxVolume = 16,
            ringerMode = 2,
            isMuted = false
        )
        assertEquals(50, normalHalf.volumePercent)
        assertEquals("Bình thường", normalHalf.ringerLabelVi)
        assertTrue(com.example.engine.SystemAudioController.shouldPlaySound(true, normalHalf))

        val silentPhone = normalHalf.copy(ringerMode = 0)
        assertEquals("Im lặng", silentPhone.ringerLabelVi)
        assertTrue(!com.example.engine.SystemAudioController.shouldPlaySound(true, silentPhone))
        assertTrue(com.example.engine.SystemAudioController.shouldPlaySound(false, silentPhone))

        val muted = normalHalf.copy(currentVolume = 0, isMuted = true)
        assertTrue(!com.example.engine.SystemAudioController.shouldPlaySound(false, muted))
    }

    @Test
    fun customFrameUpload_distinguishesOriginAndPreservesOverrideSeparately() {
        val systemFrame = FrameCatalog.byId("wed_1")
        assertEquals(com.example.domain.model.FrameOriginType.SYSTEM_FRAME, systemFrame.originType)
        assertTrue(!com.example.engine.FrameCanvasRenderer.isUploadedCustomFrame(systemFrame))

        val uploadedCustom = systemFrame.copy(
            id = "usr_frm_png_1",
            name = "Khung PNG Trong Suốt",
            titleText = "",
            subtitleText = "",
            badgeText = "",
            ornaments = emptyList(),
            originType = com.example.domain.model.FrameOriginType.CUSTOM_FRAME,
            originalImagePath = "/data/user/0/com.example/files/custom_uploaded_frames/usr_frm_png_1.png",
            originalFormat = "PNG",
            originalWidthPx = 1800,
            originalHeightPx = 1200,
            ownerUserId = "uid_owner_1",
            customFrameMode = com.example.domain.model.CustomFrameMode.OVERLAY_ONLY,
            customSlots = emptyList()
        )
        assertTrue(com.example.engine.FrameCanvasRenderer.isUploadedCustomFrame(uploadedCustom))
        assertEquals("", uploadedCustom.titleText)
        assertEquals("", uploadedCustom.subtitleText)
        assertEquals("", uploadedCustom.badgeText)
        assertTrue(uploadedCustom.ornaments.isEmpty())

        val override = com.example.domain.model.SavedCustomFrameOverride(
            frameId = "usr_frm_png_1",
            originalImagePath = "/data/user/0/com.example/files/custom_uploaded_frames/usr_frm_png_1.png",
            originalFormat = "PNG",
            originalWidthPx = 1800,
            originalHeightPx = 1200,
            ownerUserId = "uid_owner_1",
            customFrameMode = com.example.domain.model.CustomFrameMode.CUSTOM_SLOTS,
            customSlots = listOf(
                com.example.domain.model.LayoutSlot(0, 0.1f, 0.15f, 0.35f, 0.7f),
                com.example.domain.model.LayoutSlot(1, 0.55f, 0.15f, 0.35f, 0.7f)
            )
        )
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(com.example.domain.model.SavedCustomFrameOverride::class.java)
        val restored = adapter.fromJson(adapter.toJson(override))!!
        assertEquals("PNG", restored.originalFormat)
        assertEquals(1800, restored.originalWidthPx)
        assertEquals(1200, restored.originalHeightPx)
        assertEquals(com.example.domain.model.CustomFrameMode.CUSTOM_SLOTS, restored.customFrameMode)
        assertEquals(2, restored.customSlots.size)
        assertEquals(0.35f, restored.customSlots[0].widthFrac, 0.001f)
    }

    @Test
    fun personalTemplateDoc_withUploadedImageMapsToPureCustomFrameWithoutDefaultDecorations() {
        val uploadedDoc = com.example.data.remote.PersonalTemplateDoc(
            id = "tpl_custom_png",
            userId = "user_1",
            title = "Khung Hoa PNG",
            templateType = com.example.data.remote.PersonalTemplateType.FRAME.name,
            titleText = "SHOULD_BE_IGNORED",
            subtitleText = "SHOULD_BE_IGNORED",
            imageBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII="
        )
        val frame = uploadedDoc.toBoothFrameOrNull()!!
        assertEquals(com.example.domain.model.FrameOriginType.CUSTOM_FRAME, frame.originType)
        assertEquals(com.example.domain.model.CustomFrameMode.OVERLAY_ONLY, frame.customFrameMode)
        assertEquals("", frame.titleText)
        assertEquals("", frame.subtitleText)
        assertEquals("", frame.badgeText)
        assertTrue(frame.ornaments.isEmpty())
        assertTrue(frame.customSlots.isEmpty())
        assertTrue(com.example.engine.FrameCanvasRenderer.isUploadedCustomFrame(frame))
    }

    @Test
    fun slotAdjustment_preservesBackwardsCompatibleMoshiDeserialization() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(com.example.domain.model.SlotAdjustment::class.java)
        val legacyJson = """{"slotIndex":1,"scale":1.2,"offsetX":0.1,"offsetY":-0.2,"rotationDeg":5.0,"sizeMultiplier":1.05}"""
        val decodedLegacy = adapter.fromJson(legacyJson)!!
        assertEquals(1, decodedLegacy.slotIndex)
        assertEquals(0f, decodedLegacy.slotOffsetX, 0.001f)
        assertEquals(0f, decodedLegacy.slotOffsetY, 0.001f)
        assertEquals(1f, decodedLegacy.widthScale, 0.001f)
        assertEquals(1f, decodedLegacy.heightScale, 0.001f)

        val updated = decodedLegacy.copy(slotOffsetX = 0.08f, slotOffsetY = -0.05f, widthScale = 0.85f, heightScale = 1.25f)
        val roundTripped = adapter.fromJson(adapter.toJson(updated))!!
        assertEquals(0.08f, roundTripped.slotOffsetX, 0.001f)
        assertEquals(-0.05f, roundTripped.slotOffsetY, 0.001f)
        assertEquals(0.85f, roundTripped.widthScale, 0.001f)
        assertEquals(1.25f, roundTripped.heightScale, 0.001f)
    }

    @Test
    fun personalTemplateDoc_resolvesCustomGridRowsAndCols() {
        val singleDoc = com.example.data.remote.PersonalTemplateDoc(
            id = "tpl_s1",
            title = "Khung đơn",
            rows = 1,
            cols = 1
        )
        assertEquals("single_1", singleDoc.resolveDefaultLayoutId())
        assertEquals(1, LayoutCatalog.byId("single_1").slots.size)

        val customGridDoc = com.example.data.remote.PersonalTemplateDoc(
            id = "tpl_g23",
            title = "Khung 2x3 ngang",
            rows = 2,
            cols = 3
        )
        assertEquals("cloud_frm_lay_tpl_g23", customGridDoc.resolveDefaultLayoutId())
        val companion = customGridDoc.toCompanionFrameLayoutOrNull()
        assertNotNull(companion)
        assertEquals(6, companion!!.slots.size)
    }

    @Test
    fun layoutCatalog_includesAll15RequiredArchetypesWithValidNormalizedSlots() {
        val layouts = LayoutCatalog.allLayouts
        val requiredIds = listOf(
            "single_1", "duo_vertical_2x3", "duo_horizontal_4x3", "scrapbook_trio_asym",
            "film_strip_3", "asym_4_editorial", "album_4_classic", "strip_6_v",
            "free_collage_4", "botanical_hero_1", "stage_hero_1", "scrapbook_layered_5",
            "polaroid_single", "contact_sheet_6", "newspaper_front_3", "vintage_postcard_2"
        )
        requiredIds.forEach { id ->
            assertNotNull("Required layout $id missing", layouts.find { it.id == id })
        }

        val usedLayouts = FrameCatalog.builtInFrames.map { it.defaultLayoutId }.toSet()
        assertTrue("Expected built-in frames to span >= 18 distinct layouts, got ${usedLayouts.size}", usedLayouts.size >= 18)

        layouts.forEach { layout ->
            assertTrue("Layout ${layout.id} must have >= 1 slot", layout.slots.isNotEmpty())
            layout.slots.forEach { slot ->
                assertTrue(slot.leftFrac in 0f..1f)
                assertTrue(slot.topFrac in 0f..1f)
                assertTrue(slot.widthFrac > 0f && slot.leftFrac + slot.widthFrac <= 1.001f)
                assertTrue(slot.heightFrac > 0f && slot.topFrac + slot.heightFrac <= 1.001f)
            }
        }
    }

    @Test
    fun frameLibraryFilter_supportsAll21FiltersIncludingDownloadedAndPersonalFrames() {
        assertEquals(21, FrameCatalog.FrameLibraryFilter.entries.size)
        val builtIn = FrameCatalog.builtInFrames
        val wedFrame = FrameCatalog.byId("wed_1")
        val zodiacFrame = builtIn.first { it.category == FrameCategory.ZODIAC_12 }

        assertTrue(FrameCatalog.matchesFilter(wedFrame, FrameCatalog.FrameLibraryFilter.DOWNLOADED, emptySet()))
        assertTrue(FrameCatalog.matchesFilter(wedFrame, FrameCatalog.FrameLibraryFilter.WEDDING, emptySet()))
        assertTrue(!FrameCatalog.matchesFilter(wedFrame, FrameCatalog.FrameLibraryFilter.ZODIAC, emptySet()))
        assertTrue(FrameCatalog.matchesFilter(zodiacFrame, FrameCatalog.FrameLibraryFilter.ZODIAC, emptySet()))
        assertTrue(FrameCatalog.matchesFilter(zodiacFrame, FrameCatalog.FrameLibraryFilter.TET, emptySet()))

        assertTrue(FrameCatalog.matchesFilter(wedFrame, FrameCatalog.FrameLibraryFilter.FAVORITES, setOf(wedFrame.id)))
        assertTrue(!FrameCatalog.matchesFilter(wedFrame, FrameCatalog.FrameLibraryFilter.FAVORITES, emptySet()))

        val personalFrame = wedFrame.copy(
            id = "usr_custom_1",
            originType = com.example.domain.model.FrameOriginType.CUSTOM_FRAME,
            isCustom = true
        )
        assertTrue(FrameCatalog.matchesFilter(personalFrame, FrameCatalog.FrameLibraryFilter.PERSONAL, emptySet()))
    }

    @Test
    fun placedTextAndSlotFitModeAndMakeupConfig_roundTripViaMoshi() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val textAdapter = moshi.adapter(com.example.domain.model.PlacedText::class.java)
        val slotAdapter = moshi.adapter(com.example.domain.model.LayoutSlot::class.java)
        val fxAdapter = moshi.adapter(com.example.domain.model.BeautyAndFxConfig::class.java)

        val placed = com.example.domain.model.PlacedText(
            id = "txt_1",
            text = "Kỷ Niệm 2026",
            normX = 0.42f,
            normY = 0.88f,
            colorHex = 0xFFF5B749L,
            fontSizeSp = 28f,
            rotationDeg = -6f,
            fontStyle = com.example.domain.model.FrameFontStyle.ROMANTIC_SERIF
        )
        val restoredText = textAdapter.fromJson(textAdapter.toJson(placed))!!
        assertEquals("Kỷ Niệm 2026", restoredText.text)
        assertEquals(0.42f, restoredText.normX, 0.001f)
        assertEquals(com.example.domain.model.FrameFontStyle.ROMANTIC_SERIF, restoredText.fontStyle)

        val containSlot = com.example.domain.model.LayoutSlot(
            index = 0,
            leftFrac = 0.1f,
            topFrac = 0.1f,
            widthFrac = 0.8f,
            heightFrac = 0.8f,
            fitMode = com.example.domain.model.SlotFitMode.CONTAIN
        )
        val restoredSlot = slotAdapter.fromJson(slotAdapter.toJson(containSlot))!!
        assertEquals(com.example.domain.model.SlotFitMode.CONTAIN, restoredSlot.fitMode)

        val fx = com.example.domain.model.BeautyAndFxConfig(
            blushIntensity = 0.45f,
            lipTintIntensity = 0.35f,
            lipColorHex = 0xFFD94F70L
        )
        val restoredFx = fxAdapter.fromJson(fxAdapter.toJson(fx))!!
        assertEquals(0.45f, restoredFx.blushIntensity, 0.001f)
        assertEquals(0.35f, restoredFx.lipTintIntensity, 0.001f)
        assertEquals(0xFFD94F70L, restoredFx.lipColorHex)
    }
}
