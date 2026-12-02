package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PhotoboothDatabase
import com.example.data.local.PhotoboothRepository
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameOriginType
import com.example.domain.model.PngAlphaType
import com.example.domain.model.SlotAdjustment
import com.example.engine.CustomFrameRenderer
import com.example.engine.PngOverlayInspector
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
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
class PersonalOverlayUploadTest {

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

    private fun encodePng(width: Int, height: Int, pixelProvider: (x: Int, y: Int) -> Int): ByteArray {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                pixels[y * width + x] = pixelProvider(x, y)
            }
        }
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        return out.toByteArray()
    }

    private fun encodeSolidPhoto(width: Int, height: Int, color: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(color)
        return bmp
    }

    /** Case 1: PNG có vùng trong suốt hoàn chỉnh (alpha = 0) */
    @Test
    fun case01_fullTransparencyCutoutPng_isDetectedAndRevealsPhotoUnderneath() {
        val pngBytes = encodePng(200, 300) { x, y ->
            val inCutout = x in 40..159 && y in 50..249
            if (inCutout) Color.argb(0, 0, 0, 0) else Color.argb(255, 220, 40, 90)
        }

        val info = PngOverlayInspector.inspectPngBytes(pngBytes, "image/png")
        assertTrue(info.isValid)
        assertEquals(200, info.width)
        assertEquals(300, info.height)
        assertTrue(info.hasAlphaChannel)
        assertEquals(PngAlphaType.FULL_TRANSPARENCY, info.alphaType)
        assertTrue(info.transparentPixelPercent > 30f)

        val frameBmp = android.graphics.BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
        val photoBmp = encodeSolidPhoto(200, 300, Color.argb(255, 20, 180, 240))
        val composite = CustomFrameRenderer.renderOverlayComposite(
            frameBitmap = frameBmp,
            photoBitmap = photoBmp,
            outputWidth = 200,
            outputHeight = 300
        )

        // Border covered by opaque frame pixel, cutout shows photo color
        val borderPixel = composite.getPixel(10, 10)
        val cutoutPixel = composite.getPixel(100, 150)
        assertEquals(220, Color.red(borderPixel))
        assertEquals(20, Color.red(cutoutPixel))
        assertEquals(180, Color.green(cutoutPixel))
        assertEquals(240, Color.blue(cutoutPixel))

        frameBmp.recycle()
        photoBmp.recycle()
        composite.recycle()
    }

    /** Case 2: PNG có độ trong suốt một phần (alpha 1..254) */
    @Test
    fun case02_partialAlphaPng_isDetectedAndBlendsOverPhoto() {
        val pngBytes = encodePng(160, 160) { x, y ->
            val inCenter = x in 20..139 && y in 20..139
            if (inCenter) Color.argb(128, 255, 0, 0) else Color.argb(255, 255, 255, 255)
        }

        val info = PngOverlayInspector.inspectPngBytes(pngBytes, "image/png")
        assertTrue(info.isValid)
        assertTrue(info.hasAlphaChannel)
        assertEquals(PngAlphaType.PARTIAL_ALPHA, info.alphaType)
        assertTrue(info.semiTransparentPixelPercent > 40f)

        val frameBmp = android.graphics.BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
        val photoBmp = encodeSolidPhoto(160, 160, Color.argb(255, 0, 0, 255))
        val composite = CustomFrameRenderer.renderOverlayComposite(
            frameBitmap = frameBmp,
            photoBitmap = photoBmp,
            outputWidth = 160,
            outputHeight = 160
        )
        val centerPx = composite.getPixel(80, 80)
        // Red semi-transparent overlay (a=128) over pure blue photo -> blended purple (R>90, B>90)
        assertTrue("Expected red channel blended > 90, got ${Color.red(centerPx)}", Color.red(centerPx) > 90)
        assertTrue("Expected blue channel blended > 90, got ${Color.blue(centerPx)}", Color.blue(centerPx) > 90)

        frameBmp.recycle()
        photoBmp.recycle()
        composite.recycle()
    }

    /** Case 3: PNG không có vùng trong suốt (NO_ALPHA) */
    @Test
    fun case03_noAlphaOpaquePng_isDetectedAsNoAlpha() {
        val bmp = Bitmap.createBitmap(120, 180, Bitmap.Config.RGB_565)
        bmp.eraseColor(Color.rgb(35, 70, 110))
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        val pngBytes = out.toByteArray()

        val info = PngOverlayInspector.inspectPngBytes(pngBytes, "image/png")
        assertTrue(info.isValid)
        assertEquals(PngAlphaType.NO_ALPHA, info.alphaType)
        assertFalse(info.hasAlphaChannel)
    }

    /** Case 4: PNG kích thước lớn (2400x3200) */
    @Test
    fun case04_largePng2400x3200_inspectsSavesAndExportsAtFullResolution() = runBlocking {
        val largeBytes = encodePng(2400, 3200) { x, y ->
            if (x in 200..2199 && y in 200..2999) Color.TRANSPARENT else Color.argb(255, 255, 200, 60)
        }

        val info = PngOverlayInspector.inspectPngBytes(largeBytes, "image/png")
        assertTrue(info.isValid)
        assertEquals(2400, info.width)
        assertEquals(3200, info.height)
        assertEquals(PngAlphaType.FULL_TRANSPARENCY, info.alphaType)

        val saveRes = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = largeBytes,
            mimeType = "image/png",
            name = "Large Portrait Overlay",
            description = "2400x3200 test",
            category = FrameCategory.FESTIVAL
        )
        assertTrue(saveRes is PhotoboothRepository.SavePersonalFrameResult.Success)
        val saved = (saveRes as PhotoboothRepository.SavePersonalFrameResult.Success).frame
        assertEquals(2400, saved.width)
        assertEquals(3200, saved.height)

        val photo = encodeSolidPhoto(600, 800, Color.GREEN)
        val exported = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = saved.toBoothFrameTemplate(),
            slotBitmaps = listOf(photo),
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = com.example.domain.model.BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )
        assertEquals(2400, exported.width)
        assertEquals(3200, exported.height)
        photo.recycle()
        exported.recycle()
    }

    /** Case 5: PNG dọc (Portrait) giữ đúng tỷ lệ */
    @Test
    fun case05_portraitPng_preservesExactPortraitAspectRatio() = runBlocking {
        val portraitBytes = encodePng(900, 1500) { x, y ->
            if (x in 90..809 && y in 150..1349) Color.TRANSPARENT else Color.argb(255, 180, 90, 220)
        }
        val res = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = portraitBytes,
            name = "Khung Dọc 3:5",
            description = "",
            category = FrameCategory.WEDDING
        ) as PhotoboothRepository.SavePersonalFrameResult.Success

        val boothFrame = res.frame.toBoothFrameTemplate()
        val ratio = CustomFrameRenderer.resolveOriginalAspectRatio(boothFrame)
        assertTrue(abs(ratio - (900f / 1500f)) < 0.001f)

        val preview = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = boothFrame,
            slotBitmaps = emptyList(),
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = com.example.domain.model.BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = false,
            targetPreviewLongEdgePx = 1000
        )
        assertEquals(600, preview.width)
        assertEquals(1000, preview.height)
        preview.recycle()
    }

    /** Case 6: PNG ngang (Landscape) giữ đúng tỷ lệ */
    @Test
    fun case06_landscapePng_preservesExactLandscapeAspectRatio() = runBlocking {
        val landscapeBytes = encodePng(1600, 900) { x, y ->
            if (x in 160..1439 && y in 90..809) Color.TRANSPARENT else Color.argb(255, 25, 130, 190)
        }
        val res = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = landscapeBytes,
            name = "Khung Ngang 16:9",
            description = "",
            category = FrameCategory.BIRTHDAY
        ) as PhotoboothRepository.SavePersonalFrameResult.Success

        val boothFrame = res.frame.toBoothFrameTemplate()
        val ratio = CustomFrameRenderer.resolveOriginalAspectRatio(boothFrame)
        assertTrue(abs(ratio - (1600f / 900f)) < 0.001f)

        val export = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = boothFrame,
            slotBitmaps = emptyList(),
            slotAdjustments = emptyMap(),
            placedStickers = emptyList(),
            beautyConfig = com.example.domain.model.BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )
        assertEquals(1600, export.width)
        assertEquals(900, export.height)
        export.recycle()
    }

    /** Case 7: PNG lỗi / hỏng / sai chữ ký / cắt cụt / sai MIME bị từ chối rõ ràng */
    @Test
    fun case07_corruptedAndInvalidPngs_areRejectedCleanly() = runBlocking {
        // 7a. Empty bytes
        assertFalse(PngOverlayInspector.inspectPngBytes(ByteArray(0)).isValid)

        // 7b. JPEG signature disguised as PNG
        val jpegFake = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10)
        assertFalse(PngOverlayInspector.inspectPngBytes(jpegFake).isValid)

        // 7c. Wrong MIME type even with valid PNG bytes
        val validPng = encodePng(64, 64) { _, _ -> Color.TRANSPARENT }
        assertFalse(PngOverlayInspector.inspectPngBytes(validPng, "image/jpeg").isValid)

        // 7d. Truncated PNG missing IEND
        val truncated = validPng.copyOf(validPng.size / 2)
        assertFalse(PngOverlayInspector.inspectPngBytes(truncated, "image/png").isValid)

        // 7e. Corrupted byte inside IHDR/IDAT causing CRC mismatch
        val crcBroken = validPng.copyOf()
        crcBroken[20] = (crcBroken[20].toInt() xor 0xFF).toByte()
        assertFalse(PngOverlayInspector.inspectPngBytes(crcBroken, "image/png").isValid)

        // 7f. Repository refuses to save corrupted PNG and leaves DB empty
        val saveAttempt = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = crcBroken,
            mimeType = "image/png",
            name = "Hỏng",
            description = "",
            category = FrameCategory.ARTISTIC
        )
        assertTrue(saveAttempt is PhotoboothRepository.SavePersonalFrameResult.InvalidPng)
        assertTrue(repo.getAllPersonalOverlayFramesOnce().isEmpty())
    }

    /** Case 8: PNG trùng lặp SHA-256 bị phát hiện và không lưu trùng */
    @Test
    fun case08_duplicatePngBySha256_isDetectedAndNotDuplicated() = runBlocking {
        val pngBytes = encodePng(120, 160) { x, y ->
            if (x in 20..99 && y in 20..139) Color.TRANSPARENT else Color.RED
        }
        val first = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = pngBytes,
            name = "Frame Một",
            description = "Gốc",
            category = FrameCategory.ARTISTIC
        )
        assertTrue(first is PhotoboothRepository.SavePersonalFrameResult.Success)

        val second = repo.savePersonalOverlayFrameFromBytes(
            rawBytes = pngBytes.copyOf(),
            name = "Frame Hai (Trùng)",
            description = "Thử nạp lại",
            category = FrameCategory.FESTIVAL
        )
        assertTrue(second is PhotoboothRepository.SavePersonalFrameResult.Duplicate)
        val dup = second as PhotoboothRepository.SavePersonalFrameResult.Duplicate
        assertEquals("Frame Một", dup.existingFrame.name)
        assertEquals(1, repo.getAllPersonalOverlayFramesOnce().size)
    }

    /** Case 9: Đóng app và mở lại vẫn còn khung trong danh sách cá nhân */
    @Test
    fun case09_persistenceAcrossAppRestart_retainsMetadataAndFileOnDisk() = runBlocking {
        val pngBytes = encodePng(300, 450) { x, y ->
            if (x in 30..269 && y in 45..404) Color.TRANSPARENT else Color.argb(255, 250, 120, 40)
        }
        val saved = (repo.savePersonalOverlayFrameFromBytes(
            rawBytes = pngBytes,
            name = "Khung Bền Vững",
            description = "Lưu nội bộ",
            category = FrameCategory.EDUCATION
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        // Simulate app close & cold reopen by wiping Room singleton and creating a fresh Repository
        PhotoboothDatabase.resetInstanceForTesting()
        val reopenedRepo = PhotoboothRepository(context)
        val loadedList = reopenedRepo.getAllPersonalOverlayFramesOnce()

        assertEquals(1, loadedList.size)
        val restored = loadedList.first()
        assertEquals(saved.id, restored.id)
        assertEquals("Khung Bền Vững", restored.name)
        assertEquals("Lưu nội bộ", restored.description)
        assertEquals(FrameCategory.EDUCATION, restored.category)
        assertEquals(CustomFrameMode.OVERLAY_ONLY, restored.frameMode)
        assertEquals(300, restored.width)
        assertEquals(450, restored.height)
        assertEquals(saved.sha256, restored.sha256)
        assertTrue(File(restored.originalFilePath).exists())
    }

    /** Case 10: Xuất ảnh khớp với preview (cùng hệ tọa độ chuẩn hóa, thứ tự lớp và giữ RGBA) */
    @Test
    fun case10_exportMatchesPreview_normalizedCoordinatesLayerOrderAndRgba() = runBlocking {
        val pngBytes = encodePng(600, 900) { x, y ->
            if (x in 60..539 && y in 90..809) Color.argb(0, 0, 0, 0) else Color.argb(255, 240, 210, 60)
        }
        val saved = (repo.savePersonalOverlayFrameFromBytes(
            rawBytes = pngBytes,
            name = "Sync Preview Export",
            description = "",
            category = FrameCategory.ARTISTIC
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame
        val template = saved.toBoothFrameTemplate()

        // Must enforce pure CUSTOM_FRAME / OVERLAY_ONLY with zero default slots or text
        assertEquals(FrameOriginType.CUSTOM_FRAME, template.originType)
        assertEquals(CustomFrameMode.OVERLAY_ONLY, template.customFrameMode)
        assertTrue(template.customSlots.isEmpty())
        assertEquals("", template.titleText)
        assertEquals("", template.subtitleText)
        assertEquals("", template.badgeText)

        // Photo with top half magenta, bottom half cyan so shift/crop is visually verifiable
        val testPhoto = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        for (y in 0 until 400) {
            for (x in 0 until 400) {
                testPhoto.setPixel(x, y, if (y < 200) Color.MAGENTA else Color.CYAN)
            }
        }
        val frameBmp = android.graphics.BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
        val adj = SlotAdjustment(slotIndex = 0, scale = 1.2f, slotOffsetY = 0.1f)

        val preview = CustomFrameRenderer.renderOverlayComposite(
            frameBitmap = frameBmp,
            photoBitmap = testPhoto,
            photoAdjustment = adj,
            outputWidth = 300,
            outputHeight = 450
        )
        val export = CustomFrameRenderer.renderCustomFrameComposite(
            context = context,
            frame = template,
            slotBitmaps = listOf(testPhoto),
            slotAdjustments = mapOf(0 to adj),
            placedStickers = emptyList(),
            beautyConfig = com.example.domain.model.BeautyAndFxConfig(),
            cornerRadiusDp = 0f,
            overrideBgHex = null,
            isExport = true
        )

        assertEquals(300, preview.width)
        assertEquals(450, preview.height)
        assertEquals(600, export.width)
        assertEquals(900, export.height)

        // Sample matching normalized coordinates across border & cutout
        val normSamplePoints = listOf(0.05f to 0.05f, 0.50f to 0.30f, 0.50f to 0.80f)
        for ((nx, ny) in normSamplePoints) {
            val pColor = preview.getPixel((nx * preview.width).toInt(), (ny * preview.height).toInt())
            val eColor = export.getPixel((nx * export.width).toInt(), (ny * export.height).toInt())
            assertTrue(abs(Color.alpha(pColor) - Color.alpha(eColor)) <= 2)
            assertTrue(abs(Color.red(pColor) - Color.red(eColor)) <= 4)
            assertTrue(abs(Color.green(pColor) - Color.green(eColor)) <= 4)
            assertTrue(abs(Color.blue(pColor) - Color.blue(eColor)) <= 4)
        }

        // Verify RGBA alpha preserved when no photo is provided behind cutout
        val transparentExport = CustomFrameRenderer.renderOverlayComposite(
            frameBitmap = frameBmp,
            photoBitmap = null,
            outputWidth = 600,
            outputHeight = 900
        )
        assertEquals(0, Color.alpha(transparentExport.getPixel(300, 450)))
        assertEquals(255, Color.alpha(transparentExport.getPixel(10, 10)))

        frameBmp.recycle()
        testPhoto.recycle()
        preview.recycle()
        export.recycle()
        transparentExport.recycle()
    }

    /** Case 11: File gốc PNG được bảo toàn byte-for-byte, không ghi đè hay tái mã hóa */
    @Test
    fun case11_originalPngFile_isPreservedByteForByteSeparatelyFromThumbnail() = runBlocking {
        val originalBytes = encodePng(1080, 1350) { x, y ->
            if (x in 120..959 && y in 150..1199) Color.TRANSPARENT else Color.argb(255, 16, 185, 129)
        }
        val expectedSha = PngOverlayInspector.computeSha256(originalBytes)

        val saved = (repo.savePersonalOverlayFrameFromBytes(
            rawBytes = originalBytes,
            name = "Bảo Toàn Gốc",
            description = "100% original bytes",
            category = FrameCategory.ARTISTIC
        ) as PhotoboothRepository.SavePersonalFrameResult.Success).frame

        val storedFile = File(saved.originalFilePath)
        assertTrue(storedFile.exists())
        val storedBytes = storedFile.readBytes()

        assertEquals(originalBytes.size.toLong(), saved.fileSizeBytes)
        assertEquals(expectedSha, saved.sha256)
        assertEquals(expectedSha, PngOverlayInspector.computeSha256(storedBytes))
        assertArrayEquals("Stored file bytes must match original byte-for-byte", originalBytes, storedBytes)

        // Thumbnail must be a separate file, never overwriting originalFilePath
        assertNotNull(saved.thumbnailPath)
        assertNotEquals(saved.originalFilePath, saved.thumbnailPath)
        assertTrue(File(saved.thumbnailPath!!).exists())
    }
}
