package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.util.Base64
import com.example.catalog.LayoutCatalog
import com.example.catalog.StickerCatalog
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.LayoutSlot
import com.example.domain.model.PlacedSticker
import com.example.domain.model.PlacedText
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.SlotFitMode
import com.example.domain.model.SlotShapeType
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * Dedicated rendering pipeline exclusively for CUSTOM_FRAME uploaded by users.
 * Strictly renders the original uploaded image 1:1 without adding any default logos,
 * watermarks, dates, borders, ornaments, text, backgrounds, or auto-guessed slots.
 */
object CustomFrameRenderer {

    fun resolveOriginalDimensions(frame: BoothFrameTemplate): Pair<Int, Int>? {
        if (frame.originalWidthPx > 0 && frame.originalHeightPx > 0) {
            return frame.originalWidthPx to frame.originalHeightPx
        }
        val path = frame.originalImagePath
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists()) {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    return opts.outWidth to opts.outHeight
                }
            }
        }
        val base64 = frame.customImageBase64
        if (!base64.isNullOrBlank()) {
            val bounds = decodeBase64BoundsSafe(base64)
            if (bounds != null) return bounds
        }
        return null
    }

    fun resolveOriginalAspectRatio(frame: BoothFrameTemplate): Float {
        val dims = resolveOriginalDimensions(frame) ?: return 2f / 3f
        return (dims.first.toFloat() / dims.second.coerceAtLeast(1).toFloat()).coerceIn(0.15f, 6.0f)
    }

    fun loadOriginalFrameBitmap(
        frame: BoothFrameTemplate,
        maxPreviewDim: Int? = null
    ): Bitmap? {
        val path = frame.originalImagePath
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists()) {
                val decoded = decodeFilePreservingOriginal(file.absolutePath, maxPreviewDim)
                if (decoded != null) return decoded
            }
        }
        val base64 = frame.customImageBase64
        if (!base64.isNullOrBlank()) {
            return decodeBase64PreservingOriginal(base64, maxPreviewDim)
        }
        return null
    }

    /**
     * Pure frame preview (used for Frame Library thumbnails and raw original frame inspection).
     * Never draws default borders, text, ornaments, or fake placeholder slots.
     */
    fun renderCustomFramePreviewOnly(
        canvas: Canvas,
        width: Float,
        height: Float,
        frame: BoothFrameTemplate,
        overrideBgHex: Long? = null
    ) {
        if (overrideBgHex != null) {
            canvas.drawColor(overrideBgHex.toInt())
        }
        val bmp = loadOriginalFrameBitmap(frame, maxPreviewDim = 720) ?: return
        val fitScale = min(
            width / bmp.width.coerceAtLeast(1),
            height / bmp.height.coerceAtLeast(1)
        )
        val dw = bmp.width * fitScale
        val dh = bmp.height * fitScale
        val dx = (width - dw) * 0.5f
        val dy = (height - dh) * 0.5f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), paint)
        bmp.recycle()
    }

    /**
     * Unified OVERLAY_ONLY rendering function shared by Personal Frame Upload Preview,
     * Studio Preview, and high-res Export. Guarantees identical normalized coordinates
     * and layer order:
     *   1. Background (transparent by default to preserve RGBA alpha)
     *   2. Photo + photo adjustments (crop, scale, position, beauty/filter)
     *   3. Original PNG overlay drawn 1:1 on top without crop/move/watermark
     */
    fun renderOverlayComposite(
        frameBitmap: Bitmap,
        photoBitmap: Bitmap?,
        photoAdjustment: SlotAdjustment = SlotAdjustment(0),
        beautyConfig: BeautyAndFxConfig = BeautyAndFxConfig(),
        overrideBgHex: Long? = null,
        outputWidth: Int,
        outputHeight: Int
    ): Bitmap {
        val outW = outputWidth.coerceAtLeast(1)
        val outH = outputHeight.coerceAtLeast(1)
        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val w = outW.toFloat()
        val h = outH.toFloat()

        // Layer 1: Background (transparent preserves PNG alpha)
        if (overrideBgHex != null) {
            canvas.drawColor(overrideBgHex.toInt())
        } else {
            canvas.drawColor(Color.TRANSPARENT)
        }

        // Layer 2: Photo + adjustments clipped inside frame bounds
        if (photoBitmap != null) {
            drawPhotoUnderOverlay(
                canvas = canvas,
                rawBmp = photoBitmap,
                adj = photoAdjustment,
                beautyConfig = beautyConfig,
                w = w,
                h = h
            )
        }

        // Layer 3: Original PNG overlay drawn strictly 1:1 at (0, 0, w, h)
        val framePaint = Paint(Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(frameBitmap, null, RectF(0f, 0f, w, h), framePaint)
        return result
    }

    /**
     * Renders the composite image for a CUSTOM_FRAME.
     * - Preserves original image aspect ratio, dimensions (1:1 on export), colors, and alpha.
     * - Never injects default text, logos, date watermarks, borders, ornaments, or backgrounds.
     * - In OVERLAY_ONLY mode: no forced slot boxes; user photos sit freely underneath the PNG overlay.
     * - In CUSTOM_SLOTS mode: renders ONLY the user-defined customSlots (no auto-guessed slots).
     */
    fun renderCustomFrameComposite(
        context: Context,
        frame: BoothFrameTemplate,
        slotBitmaps: List<Bitmap?>,
        slotAdjustments: Map<Int, SlotAdjustment>,
        placedStickers: List<PlacedSticker>,
        placedTexts: List<PlacedText> = emptyList(),
        beautyConfig: BeautyAndFxConfig,
        cornerRadiusDp: Float,
        overrideBgHex: Long?,
        isExport: Boolean,
        targetPreviewLongEdgePx: Int = 1200
    ): Bitmap {
        val originalDims = resolveOriginalDimensions(frame)
        val outW: Int
        val outH: Int
        if (isExport && originalDims != null) {
            val maxExportEdge = 4096
            val longEdge = max(originalDims.first, originalDims.second).coerceAtLeast(1)
            val scale = if (longEdge > maxExportEdge) maxExportEdge.toFloat() / longEdge else 1f
            outW = (originalDims.first * scale).toInt().coerceAtLeast(1)
            outH = (originalDims.second * scale).toInt().coerceAtLeast(1)
        } else {
            val ratio = resolveOriginalAspectRatio(frame)
            if (ratio >= 1f) {
                outW = targetPreviewLongEdgePx
                outH = (targetPreviewLongEdgePx / ratio).toInt().coerceAtLeast(100)
            } else {
                outH = targetPreviewLongEdgePx
                outW = (targetPreviewLongEdgePx * ratio).toInt().coerceAtLeast(100)
            }
        }

        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val w = outW.toFloat()
        val h = outH.toFloat()

        // Layer 1: Preserve full transparency unless user explicitly chose a background color
        if (overrideBgHex != null) {
            canvas.drawColor(overrideBgHex.toInt())
        } else {
            canvas.drawColor(Color.TRANSPARENT)
        }

        val frameBmp = loadOriginalFrameBitmap(
            frame = frame,
            maxPreviewDim = if (isExport) null else 1440
        )
        val hasAlphaInFrame = frameBmp != null && hasRealTransparency(frameBmp)
        val drawFrameOnTop = when (frame.customFrameMode) {
            CustomFrameMode.OVERLAY_ONLY -> true
            CustomFrameMode.CUSTOM_SLOTS -> hasAlphaInFrame
        }

        // Behind-photo user stickers (only stickers explicitly added by user)
        placedStickers.filter { it.behindPhoto }.forEach { st ->
            drawUserSticker(context, canvas, st, w, h)
        }

        val framePaint = Paint(Paint.FILTER_BITMAP_FLAG)

        if (!drawFrameOnTop && frame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
            // Opaque uploaded frame (e.g. JPG/opaque WebP) sits as base layer; user-drawn slots sit clipped on top
            if (frameBmp != null) {
                canvas.drawBitmap(frameBmp, null, RectF(0f, 0f, w, h), framePaint)
            }
            drawUserCustomSlots(
                canvas = canvas,
                slots = frame.customSlots,
                slotBitmaps = slotBitmaps,
                slotAdjustments = slotAdjustments,
                beautyConfig = beautyConfig,
                cornerRadiusDp = cornerRadiusDp,
                isExport = isExport,
                w = w,
                h = h
            )
        } else {
            // Layer 2: Photos + adjustments underneath the original transparent PNG/WebP overlay
            when (frame.customFrameMode) {
                CustomFrameMode.OVERLAY_ONLY -> {
                    val chosenOverlayLayout = frame.defaultLayoutId
                        .takeIf { it.isNotBlank() && it != "single_1" }
                        ?.let { LayoutCatalog.allLayouts.find { l -> l.id == it } }
                    if (chosenOverlayLayout != null && chosenOverlayLayout.slots.isNotEmpty()) {
                        drawUserCustomSlots(
                            canvas = canvas,
                            slots = chosenOverlayLayout.slots,
                            slotBitmaps = slotBitmaps,
                            slotAdjustments = slotAdjustments,
                            beautyConfig = beautyConfig,
                            cornerRadiusDp = cornerRadiusDp,
                            isExport = isExport,
                            w = w,
                            h = h
                        )
                    } else {
                        drawFreeformOverlayPhotos(
                            canvas = canvas,
                            slotBitmaps = slotBitmaps,
                            slotAdjustments = slotAdjustments,
                            beautyConfig = beautyConfig,
                            w = w,
                            h = h
                        )
                    }
                }
                CustomFrameMode.CUSTOM_SLOTS -> {
                    drawUserCustomSlots(
                        canvas = canvas,
                        slots = frame.customSlots,
                        slotBitmaps = slotBitmaps,
                        slotAdjustments = slotAdjustments,
                        beautyConfig = beautyConfig,
                        cornerRadiusDp = cornerRadiusDp,
                        isExport = isExport,
                        w = w,
                        h = h
                    )
                }
            }
            // Layer 3: Original frame overlay drawn strictly 1:1 on top (frame decorations never covered)
            if (frameBmp != null) {
                canvas.drawBitmap(frameBmp, null, RectF(0f, 0f, w, h), framePaint)
            }
        }
        frameBmp?.recycle()

        // Front-photo stickers & texts (only elements explicitly added by user)
        placedStickers.filter { !it.behindPhoto }.forEach { st ->
            drawUserSticker(context, canvas, st, w, h)
        }
        placedTexts.forEach { txt ->
            drawUserText(canvas, txt, w, h)
        }

        return result
    }

    /**
     * In OVERLAY_ONLY mode, there are NO forced grid boxes or placeholder rectangles.
     * Actual captured/selected user photos are placed freely underneath the transparent PNG frame
     * and can be scaled, cropped, moved, and rotated within preview/export bounds.
     */
    private fun drawFreeformOverlayPhotos(
        canvas: Canvas,
        slotBitmaps: List<Bitmap?>,
        slotAdjustments: Map<Int, SlotAdjustment>,
        beautyConfig: BeautyAndFxConfig,
        w: Float,
        h: Float
    ) {
        slotBitmaps.forEachIndexed { idx, rawBmp ->
            if (rawBmp == null) return@forEachIndexed
            val adj = slotAdjustments[idx] ?: SlotAdjustment(idx)
            drawPhotoUnderOverlay(
                canvas = canvas,
                rawBmp = rawBmp,
                adj = adj,
                beautyConfig = beautyConfig,
                w = w,
                h = h
            )
        }
    }

    /**
     * Resolution-independent normalized coordinate photo renderer used identically by
     * both Preview and Export in OVERLAY_ONLY mode.
     */
    fun drawPhotoUnderOverlay(
        canvas: Canvas,
        rawBmp: Bitmap,
        adj: SlotAdjustment,
        beautyConfig: BeautyAndFxConfig,
        w: Float,
        h: Float
    ) {
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val filtered = BitmapFilterEngine.applyFilterAndEffects(
            source = rawBmp,
            config = beautyConfig,
            maxOutputDim = max(w, h).toInt().coerceIn(400, 2400)
        )

        val cropL = adj.cropLeft.coerceIn(0f, 0.90f)
        val cropT = adj.cropTop.coerceIn(0f, 0.90f)
        val cropR = adj.cropRight.coerceIn(cropL + 0.05f, 1f)
        val cropB = adj.cropBottom.coerceIn(cropT + 0.05f, 1f)

        val srcL = (cropL * filtered.width).toInt().coerceIn(0, (filtered.width - 1).coerceAtLeast(0))
        val srcT = (cropT * filtered.height).toInt().coerceIn(0, (filtered.height - 1).coerceAtLeast(0))
        val srcR = (cropR * filtered.width).toInt().coerceIn(srcL + 1, filtered.width.coerceAtLeast(1))
        val srcB = (cropB * filtered.height).toInt().coerceIn(srcT + 1, filtered.height.coerceAtLeast(1))
        val srcRect = android.graphics.Rect(srcL, srcT, srcR, srcB)

        val croppedW = (srcR - srcL).coerceAtLeast(1).toFloat()
        val croppedH = (srcB - srcT).coerceAtLeast(1).toFloat()
        val photoAspect = croppedW / croppedH
        val canvasAspect = w / h.coerceAtLeast(1f)

        val baseNormW: Float
        val baseNormH: Float
        if (photoAspect >= canvasAspect) {
            baseNormH = 1f
            baseNormW = photoAspect / canvasAspect
        } else {
            baseNormW = 1f
            baseNormH = canvasAspect / photoAspect
        }

        val drawW = (baseNormW * adj.scale * adj.sizeMultiplier * adj.widthScale * w).coerceAtLeast(16f)
        val drawH = (baseNormH * adj.scale * adj.sizeMultiplier * adj.heightScale * h).coerceAtLeast(16f)
        val cx = (0.5f + adj.slotOffsetX + adj.offsetX * 0.5f) * w
        val cy = (0.5f + adj.slotOffsetY + adj.offsetY * 0.5f) * h

        canvas.save()
        canvas.clipRect(0f, 0f, w, h)
        canvas.rotate(adj.rotationDeg, cx, cy)
        canvas.drawBitmap(
            filtered,
            srcRect,
            RectF(cx - drawW * 0.5f, cy - drawH * 0.5f, cx + drawW * 0.5f, cy + drawH * 0.5f),
            imgPaint
        )
        canvas.restore()
        filtered.recycle()
    }

    private fun drawUserCustomSlots(
        canvas: Canvas,
        slots: List<LayoutSlot>,
        slotBitmaps: List<Bitmap?>,
        slotAdjustments: Map<Int, SlotAdjustment>,
        beautyConfig: BeautyAndFxConfig,
        cornerRadiusDp: Float,
        isExport: Boolean,
        w: Float,
        h: Float
    ) {
        if (slots.isEmpty()) return
        val cornerPx = (cornerRadiusDp / 400f) * min(w, h)
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val emptySlotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }

        slots.forEachIndexed { idx, slot ->
            val rawBmp = slotBitmaps.getOrNull(idx)
            if (rawBmp == null && isExport) return@forEachIndexed
            val adj = slotAdjustments[slot.index] ?: SlotAdjustment(slot.index)
            val cx = (slot.leftFrac + slot.widthFrac * 0.5f) * w
            val cy = (slot.topFrac + slot.heightFrac * 0.5f) * h
            val sw = (slot.widthFrac * w).coerceAtLeast(16f)
            val sh = (slot.heightFrac * h).coerceAtLeast(16f)
            val rect = RectF(cx - sw * 0.5f, cy - sh * 0.5f, cx + sw * 0.5f, cy + sh * 0.5f)

            canvas.save()
            canvas.rotate(slot.rotationDeg + adj.rotationDeg, cx, cy)
            val clipPath = Path().apply {
                when (slot.shapeType) {
                    SlotShapeType.CIRCLE -> addOval(rect, Path.Direction.CW)
                    SlotShapeType.ARCH -> addRoundRect(
                        rect,
                        floatArrayOf(sw * 0.5f, sw * 0.5f, sw * 0.5f, sw * 0.5f, cornerPx, cornerPx, cornerPx, cornerPx),
                        Path.Direction.CW
                    )
                    SlotShapeType.RECT -> addRoundRect(rect, cornerPx, cornerPx, Path.Direction.CW)
                }
            }
            canvas.clipPath(clipPath)

            if (rawBmp == null) {
                // Subtle empty-slot hint in Preview only
                canvas.drawRect(rect, emptySlotPaint)
                canvas.restore()
                return@forEachIndexed
            }

            val filtered = BitmapFilterEngine.applyFilterAndEffects(
                source = rawBmp,
                config = beautyConfig,
                maxOutputDim = (max(sw, sh) * 1.25f).toInt().coerceIn(400, 2200)
            )
            val cropL = adj.cropLeft.coerceIn(0f, 0.90f)
            val cropT = adj.cropTop.coerceIn(0f, 0.90f)
            val cropR = adj.cropRight.coerceIn(cropL + 0.05f, 1f)
            val cropB = adj.cropBottom.coerceIn(cropT + 0.05f, 1f)

            val srcL = (cropL * filtered.width).toInt().coerceIn(0, (filtered.width - 1).coerceAtLeast(0))
            val srcT = (cropT * filtered.height).toInt().coerceIn(0, (filtered.height - 1).coerceAtLeast(0))
            val srcR = (cropR * filtered.width).toInt().coerceIn(srcL + 1, filtered.width.coerceAtLeast(1))
            val srcB = (cropB * filtered.height).toInt().coerceIn(srcT + 1, filtered.height.coerceAtLeast(1))
            val srcRect = Rect(srcL, srcT, srcR, srcB)

            val croppedW = (srcR - srcL).coerceAtLeast(1).toFloat()
            val croppedH = (srcB - srcT).coerceAtLeast(1).toFloat()

            // Uniform scale preserves photo aspect ratio (zero stretching!)
            val imgScale = when (slot.fitMode) {
                SlotFitMode.COVER -> max(sw / croppedW, sh / croppedH) * adj.scale
                SlotFitMode.CONTAIN -> min(sw / croppedW, sh / croppedH) * adj.scale
            }
            val drawW = croppedW * imgScale
            val drawH = croppedH * imgScale
            val dx = cx + adj.offsetX * sw * 0.5f - drawW * 0.5f
            val dy = cy + adj.offsetY * sh * 0.5f - drawH * 0.5f
            canvas.drawBitmap(filtered, srcRect, RectF(dx, dy, dx + drawW, dy + drawH), imgPaint)
            filtered.recycle()
            canvas.restore()
        }
    }

    fun drawUserText(canvas: Canvas, txt: PlacedText, w: Float, h: Float) {
        if (txt.text.isBlank()) return
        val cx = txt.normX * w
        val cy = txt.normY * h
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = txt.colorHex.toInt()
            textSize = (txt.fontSizeSp * (w / 420f)).coerceAtLeast(12f)
            textAlign = Paint.Align.CENTER
            typeface = when (txt.fontStyle) {
                FrameFontStyle.ROMANTIC_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                FrameFontStyle.MONO_TECH -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                else -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            setShadowLayer(4f, 0f, 2f, Color.argb(120, 0, 0, 0))
        }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(txt.rotationDeg)
        canvas.drawText(txt.text, 0f, paint.textSize * 0.35f, paint)
        canvas.restore()
    }

    private fun drawUserSticker(
        context: Context,
        canvas: Canvas,
        st: PlacedSticker,
        w: Float,
        h: Float
    ) {
        val stickerSize = min(w, h) * 0.18f * st.scale
        val cx = st.normX * w
        val cy = st.normY * h
        val alpha = (st.opacity * 255f).toInt().coerceIn(0, 255)
        if (!st.customImageUri.isNullOrBlank()) {
            val bmp = FrameCanvasRenderer.loadBitmapSafe(context, st.customImageUri, 512) ?: return
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(st.rotationDeg)
            val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
            val half = stickerSize * 0.5f
            canvas.drawBitmap(bmp, null, RectF(-half, -half, half, half), p)
            bmp.recycle()
            canvas.restore()
            return
        }
        val asset = StickerCatalog.byId(st.stickerId) ?: return
        val cloudBmp = asset.customImageBase64?.let { decodeBase64PreservingOriginal(it, 512) }
        if (cloudBmp != null) {
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(st.rotationDeg)
            val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
            val half = stickerSize * 0.5f
            canvas.drawBitmap(cloudBmp, null, RectF(-half, -half, half, half), p)
            cloudBmp.recycle()
            canvas.restore()
            return
        }
        StickerCanvasRenderer.drawSticker(canvas, asset, cx, cy, stickerSize, st.rotationDeg, alpha)
    }

    fun hasRealTransparency(bitmap: Bitmap): Boolean {
        if (!bitmap.hasAlpha() || bitmap.width <= 0 || bitmap.height <= 0) return false
        val stepX = (bitmap.width / 24).coerceAtLeast(1)
        val stepY = (bitmap.height / 24).coerceAtLeast(1)
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                if (Color.alpha(bitmap.getPixel(x, y)) < 245) return true
                x += stepX
            }
            y += stepY
        }
        return false
    }

    private fun decodeFilePreservingOriginal(path: String, maxPreviewDim: Int?): Bitmap? = try {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
            if (maxPreviewDim != null) {
                inJustDecodeBounds = true
                BitmapFactory.decodeFile(path, this)
                inJustDecodeBounds = false
                inSampleSize = calculateInSampleSize(outWidth, outHeight, maxPreviewDim)
            }
        }
        BitmapFactory.decodeFile(path, opts)
    } catch (_: Exception) {
        null
    }

    private fun decodeBase64PreservingOriginal(base64: String, maxPreviewDim: Int?): Bitmap? = try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
            if (maxPreviewDim != null) {
                inJustDecodeBounds = true
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, this)
                inJustDecodeBounds = false
                inSampleSize = calculateInSampleSize(outWidth, outHeight, maxPreviewDim)
            }
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    } catch (_: Exception) {
        null
    }

    private fun decodeBase64BoundsSafe(base64: String): Pair<Int, Int>? = try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
    } catch (_: Exception) {
        null
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val longEdge = max(width, height)
        while (longEdge / (sample * 2) >= maxDim) {
            sample *= 2
        }
        return sample
    }
}
