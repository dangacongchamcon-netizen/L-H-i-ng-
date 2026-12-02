package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PhotoboothDatabase
import com.example.data.local.PhotoboothRepository
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.CustomSlotPresets
import com.example.domain.model.FrameCategory
import com.example.domain.model.LayoutSlot
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.SlotAspectPreset
import com.example.domain.model.SlotFitMode
import com.example.domain.model.SlotShapeType
import com.example.engine.CustomFrameRenderer
import com.example.engine.PngOverlayInspector
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CustomFrameSystemTest {

    private lateinit var context: Context
    private lateinit var repo: PhotoboothRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        cleanupPersonalFiles()
        PhotoboothDatabase.resetInstanceForTesting()
        repo = PhotoboothRepository(context)
    }

    @After
    fun tearDown() {
        PhotoboothDatabase.resetInstanceForTesting()
        cleanupPersonalFiles()
    }

    private fun cleanupPersonalFiles() {
        File(context.filesDir, "personal_frames").deleteRecursively()
        File(context.filesDir, "photobooth_pro.db").delete()
        context.getDatabasePath("photobooth_pro.db").delete()
    }

    private fun encodeImage(
        width: Int,
        height: Int,
        format: Bitmap.CompressFormat,
        quality: Int = 100,
        pixelProvider: (x: Int, y: Int) -> Int
    ): ByteArray {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                pixels[y * width + x] = pixelProvider(x, y)
            }
        }
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        val out = ByteArrayOutputStream()
        bmp.compress(format, quality, out)
        bmp.recycle()
        return out.toByteArray()
    }

    private fun webpLosslessOrLegacy(): Bitmap.CompressFormat =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSLESS
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }

    private fun makeSolidBitmap(width: Int, height: Int, color: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(color)
        return bmp
    }

    private fun makeFramedStripeBitmap(width: Int, height: Int, centerColor: Int, edgeColor: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val isCenter = x in (width / 4) until (3 * width / 4) && y in (height / 4) until (3 * height / 4)
                bmp.setPixel(x, y, if (isCenter) centerColor else edgeColor)
            }
        }
        return bmp
    }

    /** Case 1: Hỗ trợ PNG, JPG và WebP — kiểm tra định dạng, bảo toàn byte-for-byte và không lỗi */
    @Test
    fun test01_multiFormatSupport_pngJpgWebp_preservesOriginalBytesAndMetadata() = runBlocking {
        val pngBytes = encodeImage(320, 480, Bitmap.CompressFormat.PNG) { x, y ->
            if (x in 30..289 && y in 40..439) Color.TRANSPARENT else Color.argb(255, 220, 50, 120)
        }
        val jpgBytes = encodeImage(640, 480, Bitmap.CompressFormat.JPEG, 95) { _, _ ->
            Color.rgb(35, 45, 70)
        }
        val webpBytes = encodeImage(400, 400, webpLosslessOrLegacy(), 100) { x, y ->
            if (x in 40..359 && y in 40..359) Color.TRANSPARENT else Color.argb(255, 25, 180, 150)
        }

        val pngReport = repo.inspectCustomFrameBytes(pngBytes, "image/png", "FramePNG")
        val jpgReport = repo.inspectCustomFrameBytes(jpgBytes, "image/jpeg", "FrameJPG")
        val webpReport = repo.inspectCustomFrameBytes(webpBytes, "image/webp", "FrameWebP")

        assertTrue(pngReport.inspection.isValid)
        assertEquals("PNG", pngReport.inspection.format)
        assertTrue(pngReport.inspection.hasAlphaChannel)

        assertTrue(jpgReport.inspection.isValid)
        assertEquals("JPG", jpgReport.inspection.format)
        assertFalse(jpgReport.inspection.hasAlphaChannel)

        assertTrue(webpReport.inspection.isValid)
        assertEquals("WEBP", webpReport.inspection.format)

        val savedPng = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = pngBytes,
            mimeType = "image/png",
            name = "My PNG",
            description = "",
            category = FrameCategory.ARTISTIC,
            frameMode = CustomFrameMode.OVERLAY_ONLY
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        val savedJpg = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = jpgBytes,
            mimeType = "image/jpeg",
            name = "My JPG",
            description = "",
            category = FrameCategory.BIRTHDAY,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = CustomSlotPresets.generateForCount(4, 640f / 480f)
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        val savedWebp = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = webpBytes,
            mimeType = "image/webp",
            name = "My WebP",
            description = "",
            category = FrameCategory.FESTIVAL,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = CustomSlotPresets.generateForCount(2, 1f)
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        assertTrue(savedPng.originalFilePath.endsWith("_orig.png"))
        assertTrue(savedJpg.originalFilePath.endsWith("_orig.jpg"))
        assertTrue(savedWebp.originalFilePath.endsWith("_orig.webp"))

        assertArrayEquals(pngBytes, File(savedPng.originalFilePath).readBytes())
        assertArrayEquals(jpgBytes, File(savedJpg.originalFilePath).readBytes())
        assertArrayEquals(webpBytes, File(savedWebp.originalFilePath).readBytes())
        assertEquals(CustomFrameMode.OVERLAY_ONLY, savedPng.frameMode)
        assertEquals(CustomFrameMode.CUSTOM_SLOTS, savedJpg.frameMode)
        assertEquals(4, savedJpg.customSlots.size)
        assertEquals(2, savedWebp.customSlots.size)
    }

    /** Case 2: Khung 1, 2, 3, 4, 6, 8 vùng ảnh độc lập render chính xác từng ô */
    @Test
    fun test02_customSlotCounts_1_2_3_4_6_8_renderDistinctPhotosIntoEachSlot() = runBlocking {
        val counts = listOf(1, 2, 3, 4, 6, 8)
        val distinctColors = listOf(
            Color.rgb(220, 30, 30),
            Color.rgb(30, 190, 60),
            Color.rgb(40, 90, 230),
            Color.rgb(230, 200, 20),
            Color.rgb(200, 50, 210),
            Color.rgb(20, 200, 210),
            Color.rgb(240, 110, 30),
            Color.rgb(120, 40, 180)
        )

        // Opaque JPG base frame (600x900 portrait) so slots sit cleanly on top with zero overlap ambiguity
        val frameBytes = encodeImage(600, 900, Bitmap.CompressFormat.JPEG, 95) { _, _ ->
            Color.rgb(15, 18, 28)
        }

        for (count in counts) {
            val slots = CustomSlotPresets.generateForCount(count, frameAspectRatio = 600f / 900f)
            assertEquals(count, slots.size)

            val saved = (repo.saveCustomPersonalFrameFromBytes(
                rawBytes = frameBytes + byteArrayOf(count.toByte()), // won't break JPEG EOI marker, unique SHA
                mimeType = "image/jpeg",
                name = "Slot Count $count",
                description = "",
                category = FrameCategory.ARTISTIC,
                frameMode = CustomFrameMode.CUSTOM_SLOTS,
                customSlots = slots
            ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

            val bitmaps = (0 until count).map { idx ->
                makeSolidBitmap(300, 300, distinctColors[idx])
            }
            val output = CustomFrameRenderer.renderCustomFrameComposite(
                context = context,
                frame = saved.toBoothFrameTemplate(),
                slotBitmaps = bitmaps,
                slotAdjustments = emptyMap(),
                placedStickers = emptyList(),
                beautyConfig = BeautyAndFxConfig(),
                cornerRadiusDp = 0f,
                overrideBgHex = null,
                isExport = true
            )

            assertEquals(600, output.width)
            assertEquals(900, output.height)

            slots.forEachIndexed { idx, slot ->
                val cx = ((slot.leftFrac + slot.widthFrac * 0.5f) * output.width).toInt()
                val cy = ((slot.topFrac + slot.heightFrac * 0.5f) * output.height).toInt()
                val sampled = output.getPixel(cx, cy)
                val expected = distinctColors[idx]
                assertTrue(
                    "Count=$count slot=$idx color mismatch: expected=${Color.red(expected)},${Color.green(expected)},${Color.blue(expected)} got=${Color.red(sampled)},${Color.green(sampled)},${Color.blue(sampled)}",
                    abs(Color.red(sampled) - Color.red(expected)) <= 12 &&
                        abs(Color.green(sampled) - Color.green(expected)) <= 12 &&
                        abs(Color.blue(sampled) - Color.blue(expected)) <= 12
                )
            }

            bitmaps.forEach { it.recycle() }
            output.recycle()
        }
    }

    /** Case 3: Khung dọc (900x1500), khung ngang (1600x900) và khung vuông (1000x1000) */
    @Test
    fun test03_frameOrientations_portraitLandscapeSquare_preserveExactAspectAndExportSize() = runBlocking {
        val cases = listOf(
            Triple(900, 1500, "Khung Dọc"),
            Triple(1600, 900, "Khung Ngang"),
            Triple(1000, 1000, "Khung Vuông")
        )

        for ((w, h, label) in cases) {
            val pngBytes = encodeImage(w, h, Bitmap.CompressFormat.PNG) { x, y ->
                val inHole = x in (w / 10) until (w * 9 / 10) && y in (h / 10) until (h * 9 / 10)
                if (inHole) Color.TRANSPARENT else Color.argb(255, 240, 180, 50)
            }
            val slots = CustomSlotPresets.generateForCount(4, w.toFloat() / h.toFloat())
            val saved = (repo.saveCustomPersonalFrameFromBytes(
                rawBytes = pngBytes,
                mimeType = "image/png",
                name = label,
                description = "",
                category = FrameCategory.FESTIVAL,
                frameMode = CustomFrameMode.CUSTOM_SLOTS,
                customSlots = slots
            ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

            val template = saved.toBoothFrameTemplate()
            val expectedRatio = w.toFloat() / h.toFloat()
            val resolvedRatio = CustomFrameRenderer.resolveOriginalAspectRatio(template)
            assertTrue(abs(resolvedRatio - expectedRatio) < 0.002f)

            val photos = List(4) { makeSolidBitmap(500, 500, Color.CYAN) }
            val preview = CustomFrameRenderer.renderCustomFrameComposite(
                context = context,
                frame = template,
                slotBitmaps = photos,
                slotAdjustments = emptyMap(),
                placedStickers = emptyList(),
                beautyConfig = BeautyAndFxConfig(),
                cornerRadiusDp = 0f,
                overrideBgHex = null,
                isExport = false,
                targetPreviewLongEdgePx = 1000
            )
            val export = CustomFrameRenderer.renderCustomFrameComposite(
                context = context,
                frame = template,
                slotBitmaps = photos,
                slotAdjustments = emptyMap(),
                placedStickers = emptyList(),
                beautyConfig = BeautyAndFxConfig(),
                cornerRadiusDp = 0f,
                overrideBgHex = null,
                isExport = true
            )

            assertEquals(w, export.width)
            assertEquals(h, export.height)
            val previewRatio = preview.width.toFloat() / preview.height.toFloat()
            assertTrue("Preview ratio drift for $label", abs(previewRatio - expectedRatio) < 0.01f)

            // Corner pixel retains opaque frame color, never overwritten by photo
            assertEquals(240, Color.red(export.getPixel(4, 4)))
            assertEquals(180, Color.green(export.getPixel(4, 4)))

            photos.forEach { it.recycle() }
            preview.recycle()
            export.recycle()
        }
    }

    /** Case 4: Ảnh dọc (400x800), ảnh ngang (800x400), ảnh vuông (600x600) không méo hình ở cả COVER & CONTAIN */
    @Test
    fun test04_photoOrientations_portraitLandscapeSquare_coverAndContainWithoutDistortion() = runBlocking {
        // 1000x1000 square opaque frame with a wide rectangular slot (0.1..0.9 width, 0.25..0.75 height -> 800x500 px)
        val frameBytes = encodeImage(1000, 1000, Bitmap.CompressFormat.JPEG, 95) { _, _ ->
            Color.rgb(20, 20, 20)
        }
        val portraitPhoto = makeFramedStripeBitmap(400, 800, centerColor = Color.GREEN, edgeColor = Color.MAGENTA)
        val landscapePhoto = makeFramedStripeBitmap(800, 400, centerColor = Color.BLUE, edgeColor = Color.YELLOW)
        val squarePhoto = makeFramedStripeBitmap(600, 600, centerColor = Color.RED, edgeColor = Color.WHITE)

        // Slot 0: 800x500 CONTAIN portrait photo -> left/right edges inside slot stay transparent/frame bg (no stretch!)
        val containSlot = LayoutSlot(
            index = 0,
            leftFrac = 0.1f,
            topFrac = 0.2f,
            widthFrac = 0.8f,
            heightFrac = 0.3f, // 800x300 px wide slot
            fitMode = SlotFitMode.CONTAIN
        )
        // Slot 1: 800x300 COVER portrait photo -> center fills slot cleanly without squashing center stripe
        val coverSlot = LayoutSlot(
            index = 1,
            leftFrac = 0.1f,
            topFrac = 0.6f,
            widthFrac = 0.8f,
            heightFrac = 0.3f,
            fitMode = SlotFitMode.COVER
        )
        val saved = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = frameBytes,
            mimeType = "image/jpeg",
            name = "Aspect Integrity Test",
            description = "",
            category = FrameCategory.ARTISTIC,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = listOf(containSlot, coverSlot)
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        val rendered = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = saved.toBoothFrameTemplate(),
            slotBitmaps = listOf(portraitPhoto, landscapePhoto),
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        // In Slot 0 (800x300 wide slot, CONTAIN 400x800 portrait photo):
        // Scaled height = 300 -> scaled width = 150 centered at x=500 -> photo spans x=425..575.
        // Thus x=180, y=350 (inside slot, outside letterboxed portrait photo) must remain frame bg (20,20,20)!
        val letterboxPx = rendered.getPixel(180, 350)
        assertTrue(
            "Expected unstretched letterbox dark frame bg at (180,350), got RGB(${Color.red(letterboxPx)},${Color.green(letterboxPx)},${Color.blue(letterboxPx)})",
            Color.red(letterboxPx) < 40 && Color.green(letterboxPx) < 40 && Color.blue(letterboxPx) < 40
        )
        // Center of Slot 0 (500, 350) must show center green stripe of portrait photo
        val containCenterPx = rendered.getPixel(500, 350)
        assertTrue(Color.green(containCenterPx) > 180)

        // Center of Slot 1 (500, 750) with landscapePhoto must show blue center stripe
        val coverCenterPx = rendered.getPixel(500, 750)
        assertTrue(Color.blue(coverCenterPx) > 180)

        // Verify square photo in SlotAspectPreset.RATIO_1_1 enforcement on 900x1500 portrait frame
        val adjusted = CustomSlotPresets.enforceAspectRatio(
            slot = LayoutSlot(0, 0.1f, 0.1f, 0.5f, 0.5f),
            preset = SlotAspectPreset.RATIO_1_1,
            frameAspectRatio = 900f / 1500f
        )
        val pixelW = adjusted.widthFrac * 900f
        val pixelH = adjusted.heightFrac * 1500f
        assertTrue("1:1 slot must produce equal pixel width & height", abs(pixelW - pixelH) < 2f)

        portraitPhoto.recycle()
        landscapePhoto.recycle()
        squarePhoto.recycle()
        rendered.recycle()
    }

    /** Case 5: Thay ảnh của 1 vùng riêng lẻ & thay toàn bộ ảnh không làm thay đổi thiết kế khung */
    @Test
    fun test05_replaceSingleSlotPhotoAndReplaceAllPhotos_preservesOtherSlotsAndFrameArtwork() = runBlocking {
        val frameBytes = encodeImage(800, 1200, Bitmap.CompressFormat.PNG) { x, y ->
            if (x in 60..739 && y in 80..1119) Color.TRANSPARENT else Color.argb(255, 250, 100, 50)
        }
        val slots = CustomSlotPresets.generateForCount(4, 800f / 1200f)
        val saved = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = frameBytes,
            mimeType = "image/png",
            name = "Replace Slot Test",
            description = "",
            category = FrameCategory.EDUCATION,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = slots
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame
        val template = saved.toBoothFrameTemplate()

        val pRed = makeSolidBitmap(300, 300, Color.rgb(230, 20, 20))
        val pGreen = makeSolidBitmap(300, 300, Color.rgb(20, 220, 40))
        val pBlue = makeSolidBitmap(300, 300, Color.rgb(20, 60, 230))
        val pYellow = makeSolidBitmap(300, 300, Color.rgb(240, 220, 20))

        // Initial 4 photos: [Red, Green, Blue, Yellow]
        val initialSlots = mutableListOf<Bitmap?>(pRed, pGreen, pBlue, pYellow)
        val initialOut = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = initialSlots,
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        // Replace ONLY slot #3 (index 2: Blue -> Cyan) while keeping slots #1, #2, #4 untouched
        val pCyan = makeSolidBitmap(300, 300, Color.rgb(20, 220, 230))
        val singleReplacedSlots = initialSlots.toMutableList().apply { set(2, pCyan) }
        val singleReplacedOut = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = singleReplacedSlots,
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        fun sampleSlotCenter(bmp: Bitmap, slot: LayoutSlot): Int {
            val sx = ((slot.leftFrac + slot.widthFrac * 0.5f) * bmp.width).toInt()
            val sy = ((slot.topFrac + slot.heightFrac * 0.5f) * bmp.height).toInt()
            return bmp.getPixel(sx, sy)
        }

        // Slots 0, 1, 3 must remain identical to initialOut
        assertEquals(sampleSlotCenter(initialOut, slots[0]), sampleSlotCenter(singleReplacedOut, slots[0]))
        assertEquals(sampleSlotCenter(initialOut, slots[1]), sampleSlotCenter(singleReplacedOut, slots[1]))
        assertEquals(sampleSlotCenter(initialOut, slots[3]), sampleSlotCenter(singleReplacedOut, slots[3]))
        // Slot 2 changed from Blue to Cyan
        val newSlot2Px = sampleSlotCenter(singleReplacedOut, slots[2])
        assertTrue(Color.green(newSlot2Px) > 190 && Color.blue(newSlot2Px) > 190 && Color.red(newSlot2Px) < 40)

        // Replace ALL 4 slots at once with Magenta, White, Orange, Teal
        val pMagenta = makeSolidBitmap(300, 300, Color.rgb(220, 30, 200))
        val pWhite = makeSolidBitmap(300, 300, Color.rgb(245, 245, 245))
        val pOrange = makeSolidBitmap(300, 300, Color.rgb(245, 130, 20))
        val pTeal = makeSolidBitmap(300, 300, Color.rgb(20, 140, 140))

        val replaceAllOut = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = listOf(pMagenta, pWhite, pOrange, pTeal),
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        assertTrue(Color.red(sampleSlotCenter(replaceAllOut, slots[0])) > 190 && Color.blue(sampleSlotCenter(replaceAllOut, slots[0])) > 170)
        assertTrue(Color.red(sampleSlotCenter(replaceAllOut, slots[1])) > 220 && Color.green(sampleSlotCenter(replaceAllOut, slots[1])) > 220)
        assertTrue(Color.red(sampleSlotCenter(replaceAllOut, slots[2])) > 220 && Color.green(sampleSlotCenter(replaceAllOut, slots[2])) in 100..160)
        assertTrue(Color.green(sampleSlotCenter(replaceAllOut, slots[3])) in 110..170 && Color.blue(sampleSlotCenter(replaceAllOut, slots[3])) in 110..170)

        // Frame border artwork at (10, 10) unchanged throughout
        assertEquals(Color.argb(255, 250, 100, 50), replaceAllOut.getPixel(10, 10))

        listOf(pRed, pGreen, pBlue, pYellow, pCyan, pMagenta, pWhite, pOrange, pTeal).forEach { it.recycle() }
        initialOut.recycle()
        singleReplacedOut.recycle()
        replaceAllOut.recycle()
    }

    /** Case 6: Đóng app và mở lại vẫn giữ nguyên cấu hình CUSTOM_SLOTS & OVERLAY_ONLY */
    @Test
    fun test06_persistenceAcrossRestart_savesAndUpdatesSlotsModeAndOverlayLayout() = runBlocking {
        val frameBytes = encodeImage(1000, 1500, Bitmap.CompressFormat.PNG) { x, y ->
            if (x in 100..899 && y in 150..1349) Color.TRANSPARENT else Color.argb(255, 30, 140, 250)
        }
        val initialSlots = listOf(
            LayoutSlot(0, 0.12f, 0.10f, 0.76f, 0.36f, shapeType = SlotShapeType.ARCH, fitMode = SlotFitMode.CONTAIN, aspectPresetName = SlotAspectPreset.RATIO_3_2.name),
            LayoutSlot(1, 0.12f, 0.52f, 0.76f, 0.36f, shapeType = SlotShapeType.RECT, fitMode = SlotFitMode.COVER, aspectPresetName = SlotAspectPreset.RATIO_3_2.name)
        )

        val saved = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = frameBytes,
            mimeType = "image/png",
            name = "Custom Restart Test",
            description = "2 slots custom",
            category = FrameCategory.WEDDING,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = initialSlots
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        // Simulate app close & cold reopen
        PhotoboothDatabase.resetInstanceForTesting()
        val reopenedRepo = PhotoboothRepository(context)
        val reloaded = reopenedRepo.getAllPersonalOverlayFramesOnce().single { it.id == saved.id }

        assertEquals(CustomFrameMode.CUSTOM_SLOTS, reloaded.frameMode)
        assertEquals("PNG", reloaded.originalFormat)
        assertEquals(2, reloaded.customSlots.size)
        assertEquals(0.12f, reloaded.customSlots[0].leftFrac, 0.0001f)
        assertEquals(SlotShapeType.ARCH, reloaded.customSlots[0].shapeType)
        assertEquals(SlotFitMode.CONTAIN, reloaded.customSlots[0].fitMode)
        assertEquals(SlotAspectPreset.RATIO_3_2.name, reloaded.customSlots[0].aspectPresetName)

        // Update configuration to OVERLAY_ONLY with overlayLayoutId = "grid_2x2" + 4 slots saved for switching back later
        val updatedSlots = CustomSlotPresets.generateForCount(4, 1000f / 1500f)
        reopenedRepo.updatePersonalFrameConfiguration(
            frameId = saved.id,
            frameMode = CustomFrameMode.OVERLAY_ONLY,
            customSlots = updatedSlots,
            overlayLayoutId = "grid_2x2"
        )

        // Reopen again and verify update persisted cleanly
        PhotoboothDatabase.resetInstanceForTesting()
        val thirdRepo = PhotoboothRepository(context)
        val afterUpdate = thirdRepo.getAllPersonalOverlayFramesOnce().single { it.id == saved.id }
        assertEquals(CustomFrameMode.OVERLAY_ONLY, afterUpdate.frameMode)
        assertEquals("grid_2x2", afterUpdate.overlayLayoutId)
        assertEquals(4, afterUpdate.customSlots.size)
        assertArrayEquals(frameBytes, File(afterUpdate.originalFilePath).readBytes())
    }

    /** Case 7: Xem trước khớp với ảnh xuất cuối cùng trên cùng khung custom 6 vùng */
    @Test
    fun test07_previewMatchesFinalExport_normalizedSlotCoordinatesAndColors() = runBlocking {
        val frameBytes = encodeImage(1200, 1800, Bitmap.CompressFormat.PNG) { x, y ->
            if (x in 80..1119 && y in 120..1679) Color.TRANSPARENT else Color.argb(255, 245, 210, 80)
        }
        val slots = CustomSlotPresets.generateForCount(6, 1200f / 1800f)
        val saved = (repo.saveCustomPersonalFrameFromBytes(
            rawBytes = frameBytes,
            mimeType = "image/png",
            name = "Preview Export Sync 6 Slots",
            description = "",
            category = FrameCategory.BIRTHDAY,
            frameMode = CustomFrameMode.CUSTOM_SLOTS,
            customSlots = slots
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame
        val template = saved.toBoothFrameTemplate()

        val photos = listOf(
            Color.rgb(200, 40, 40),
            Color.rgb(40, 200, 40),
            Color.rgb(40, 40, 200),
            Color.rgb(200, 200, 40),
            Color.rgb(200, 40, 200),
            Color.rgb(40, 200, 200)
        ).map { makeSolidBitmap(400, 400, it) }

        val preview = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = photos,
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = false,
            targetPreviewLongEdgePx = 900
        )
        val export = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = photos,
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        assertEquals(600, preview.width)
        assertEquals(900, preview.height)
        assertEquals(1200, export.width)
        assertEquals(1800, export.height)

        // Compare frame border + every single slot center between Preview and Export
        val checkPoints = listOf(0.03f to 0.03f) + slots.map {
            (it.leftFrac + it.widthFrac * 0.5f) to (it.topFrac + it.heightFrac * 0.5f)
        }
        for ((nx, ny) in checkPoints) {
            val pPx = preview.getPixel((nx * preview.width).toInt(), (ny * preview.height).toInt())
            val ePx = export.getPixel((nx * export.width).toInt(), (ny * export.height).toInt())
            assertTrue(abs(Color.alpha(pPx) - Color.alpha(ePx)) <= 4)
            assertTrue(abs(Color.red(pPx) - Color.red(ePx)) <= 6)
            assertTrue(abs(Color.green(pPx) - Color.green(ePx)) <= 6)
            assertTrue(abs(Color.blue(pPx) - Color.blue(ePx)) <= 6)
        }

        photos.forEach { it.recycle() }
        preview.recycle()
        export.recycle()
    }
}
