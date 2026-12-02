package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import com.example.catalog.StickerCatalog
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.CustomElementType
import com.example.domain.model.CustomFrameDesign
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOriginType
import com.example.domain.model.PlacedSticker
import com.example.domain.model.PlacedText
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.SlotFitMode
import com.example.domain.model.SlotShapeType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.math.max
import kotlin.math.min

object FrameCanvasRenderer {

    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }
    private val customDesignAdapter by lazy { moshi.adapter(CustomFrameDesign::class.java) }

    fun isUploadedCustomFrame(frame: BoothFrameTemplate): Boolean =
        frame.originType == FrameOriginType.CUSTOM_FRAME ||
            !frame.originalImagePath.isNullOrBlank() ||
            !frame.customImageBase64.isNullOrBlank()

    fun resolveCanvasAspectRatio(
        layout: CollageLayoutTemplate,
        frame: BoothFrameTemplate
    ): Float {
        if (isUploadedCustomFrame(frame)) {
            return CustomFrameRenderer.resolveOriginalAspectRatio(frame)
        }
        return (layout.aspectRatioW / layout.aspectRatioH).coerceIn(0.25f, 3.0f)
    }

    fun renderFrameBackdropOnly(
        canvas: Canvas,
        width: Float,
        height: Float,
        frame: BoothFrameTemplate,
        overrideBgHex: Long? = null,
        context: Context? = null,
        studioBrandName: String = "Locket beta",
        drawCustomOverlayInPreview: Boolean = false
    ) {
        if (frame.isCustom && !frame.customDesignJson.isNullOrBlank()) {
            val design = runCatching { customDesignAdapter.fromJson(frame.customDesignJson) }.getOrNull()
            if (design != null) {
                renderCustomFrameDesign(canvas, width, height, design, context)
                return
            }
        }

        if (isUploadedCustomFrame(frame)) {
            CustomFrameRenderer.renderCustomFramePreviewOnly(
                canvas = canvas,
                width = width,
                height = height,
                frame = frame,
                overrideBgHex = overrideBgHex
            )
            return
        }

        FrameOrnamentPainter.drawBackgroundAndPattern(canvas, width, height, frame, overrideBgHex)
        FrameOrnamentPainter.drawBorder(canvas, width, height, frame)
        FrameOrnamentPainter.drawOrnaments(canvas, width, height, frame)
        drawFrameTypography(canvas, width, height, frame, studioBrandName)
    }

    fun renderCustomFrameDesign(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: CustomFrameDesign,
        context: Context?,
        skipBackgroundFill: Boolean = false
    ) {
        if (!design.transparentBackground && !skipBackgroundFill) {
            canvas.drawColor(design.backgroundHex.toInt())
        }
        val m = min(width, height) * 0.025f
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = design.borderHex.toInt()
            strokeWidth = (design.borderWidthDp * (min(width, height) / 400f)).coerceAtLeast(2f)
        }
        canvas.drawRoundRect(m, m, width - m, height - m, 18f, 18f, borderPaint)

        design.elements.forEach { el ->
            val cx = el.normX * width
            val cy = el.normY * height
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(el.rotationDeg)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = el.colorHex.toInt() }
            when (el.type) {
                CustomElementType.TEXT -> {
                    paint.textSize = el.fontSizeSp * (width / 420f)
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText(el.text, 0f, paint.textSize * 0.35f, paint)
                }
                CustomElementType.SHAPE_RECT -> {
                    val rw = el.widthFrac * width * 0.5f
                    val rh = el.heightFrac * height * 0.5f
                    canvas.drawRoundRect(-rw, -rh, rw, rh, 12f, 12f, paint)
                }
                CustomElementType.SHAPE_CIRCLE -> {
                    val rad = el.widthFrac * min(width, height) * 0.35f
                    canvas.drawCircle(0f, 0f, rad, paint)
                }
                CustomElementType.ORNAMENT -> {
                    val rad = el.widthFrac * min(width, height) * 0.35f
                    canvas.drawCircle(0f, 0f, rad * 0.6f, paint)
                }
                CustomElementType.LOGO_IMAGE -> {
                    val bmp = el.imageUri?.let { loadBitmapSafe(context, it, 512) }
                    if (bmp != null) {
                        val rw = el.widthFrac * width * 0.5f
                        val rh = rw * (bmp.height.toFloat() / bmp.width.coerceAtLeast(1))
                        canvas.drawBitmap(bmp, null, RectF(-rw, -rh, rw, rh), Paint(Paint.FILTER_BITMAP_FLAG))
                        bmp.recycle()
                    }
                }
            }
            canvas.restore()
        }
    }

    private fun drawFrameTypography(
        canvas: Canvas,
        w: Float,
        h: Float,
        frame: BoothFrameTemplate,
        studioBrandName: String = "Locket beta"
    ) {
        val minDim = min(w, h)
        val typeface = when (frame.fontStyle) {
            FrameFontStyle.ROMANTIC_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            FrameFontStyle.MONO_TECH -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            else -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.palette.textHex.toInt()
            textSize = (minDim * 0.048f).coerceAtLeast(14f)
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.palette.accentHex.toInt()
            textSize = (minDim * 0.026f).coerceAtLeast(9f)
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Top header title
        canvas.drawText(frame.titleText, w * 0.5f, h * 0.072f, titlePaint)
        canvas.drawText(frame.subtitleText, w * 0.5f, h * 0.104f, subPaint)

        // Bottom studio footer badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.palette.textHex.toInt()
            alpha = 200
            textSize = (minDim * 0.023f).coerceAtLeast(8f)
            this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val brandUpper = studioBrandName.trim().ifBlank { "Locket beta" }.uppercase()
        canvas.drawText("${frame.badgeText}  •  $brandUpper", w * 0.5f, h * 0.945f, badgePaint)
    }

    fun renderCompositeCollage(
        context: Context,
        layout: CollageLayoutTemplate,
        frame: BoothFrameTemplate,
        slotBitmaps: List<Bitmap?>,
        slotAdjustments: Map<Int, SlotAdjustment>,
        placedStickers: List<PlacedSticker>,
        placedTexts: List<PlacedText> = emptyList(),
        beautyConfig: BeautyAndFxConfig,
        spacingDp: Float,
        cornerRadiusDp: Float,
        overrideBgHex: Long?,
        targetLongEdgePx: Int = 1800,
        studioBrandName: String = "Locket beta",
        showDateWatermark: Boolean = true,
        isExport: Boolean = false
    ): Bitmap {
        if (isUploadedCustomFrame(frame)) {
            return CustomFrameRenderer.renderCustomFrameComposite(
                context = context,
                frame = frame,
                slotBitmaps = slotBitmaps,
                slotAdjustments = slotAdjustments,
                placedStickers = placedStickers,
                placedTexts = placedTexts,
                beautyConfig = beautyConfig,
                cornerRadiusDp = cornerRadiusDp,
                overrideBgHex = overrideBgHex,
                isExport = isExport,
                targetPreviewLongEdgePx = targetLongEdgePx
            )
        }

        val ratio = (layout.aspectRatioW / layout.aspectRatioH).coerceIn(0.25f, 3.0f)
        val outW: Int
        val outH: Int
        if (ratio >= 1f) {
            outW = targetLongEdgePx
            outH = (targetLongEdgePx / ratio).toInt().coerceAtLeast(200)
        } else {
            outH = targetLongEdgePx
            outW = (targetLongEdgePx * ratio).toInt().coerceAtLeast(200)
        }

        val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val w = outW.toFloat()
        val h = outH.toFloat()

        val customDesign = if (frame.isCustom && !frame.customDesignJson.isNullOrBlank()) {
            runCatching { customDesignAdapter.fromJson(frame.customDesignJson) }.getOrNull()
        } else {
            null
        }

        // 1. Frame Backdrop & Ornaments
        if (customDesign != null && customDesign.transparentBackground) {
            canvas.drawColor((overrideBgHex ?: 0xFF1A1826L).toInt())
        } else {
            renderFrameBackdropOnly(canvas, w, h, frame, overrideBgHex, context, studioBrandName)
        }

        // 2. Behind-photo stickers
        placedStickers.filter { it.behindPhoto }.forEach { st ->
            drawPlacedSticker(context, canvas, st, w, h)
        }

        // 3. Layout Slots with processed photos
        val padPx = (spacingDp / 400f) * min(w, h) * 0.5f
        val cornerPx = (cornerRadiusDp / 400f) * min(w, h)
        val slotBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(40, 255, 255, 255) }
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        layout.slots.forEachIndexed { idx, slot ->
            val adj = slotAdjustments[slot.index] ?: SlotAdjustment(slot.index)
            val cx = (slot.leftFrac + slot.widthFrac * 0.5f + adj.slotOffsetX) * w
            val cy = (slot.topFrac + slot.heightFrac * 0.5f + adj.slotOffsetY) * h
            val sw = (slot.widthFrac * w * adj.sizeMultiplier * adj.widthScale - padPx * 2f).coerceAtLeast(20f)
            val sh = (slot.heightFrac * h * adj.sizeMultiplier * adj.heightScale - padPx * 2f).coerceAtLeast(20f)
            val rect = RectF(cx - sw * 0.5f, cy - sh * 0.5f, cx + sw * 0.5f, cy + sh * 0.5f)

            canvas.save()
            canvas.rotate(slot.rotationDeg + adj.rotationDeg, cx, cy)
            val clipPath = Path().apply {
                when (slot.shapeType) {
                    SlotShapeType.CIRCLE -> addOval(rect, Path.Direction.CW)
                    SlotShapeType.ARCH -> {
                        addRoundRect(
                            rect,
                            floatArrayOf(sw * 0.5f, sw * 0.5f, sw * 0.5f, sw * 0.5f, cornerPx, cornerPx, cornerPx, cornerPx),
                            Path.Direction.CW
                        )
                    }
                    SlotShapeType.RECT -> addRoundRect(rect, cornerPx, cornerPx, Path.Direction.CW)
                }
            }
            canvas.clipPath(clipPath)
            canvas.drawRect(rect, slotBgPaint)

            val rawBmp = slotBitmaps.getOrNull(idx)
            if (rawBmp != null) {
                val filtered = BitmapFilterEngine.applyFilterAndEffects(
                    source = rawBmp,
                    config = beautyConfig,
                    maxOutputDim = (max(sw, sh) * 1.25f).toInt().coerceIn(400, 1600)
                )
                val imgScale = when (slot.fitMode) {
                    SlotFitMode.COVER -> max(sw / filtered.width, sh / filtered.height) * adj.scale
                    SlotFitMode.CONTAIN -> min(sw / filtered.width, sh / filtered.height) * adj.scale
                }
                val drawW = filtered.width * imgScale
                val drawH = filtered.height * imgScale
                val dx = cx + adj.offsetX * sw * 0.5f - drawW * 0.5f
                val dy = cy + adj.offsetY * sh * 0.5f - drawH * 0.5f
                canvas.drawBitmap(filtered, null, RectF(dx, dy, dx + drawW, dy + drawH), imgPaint)
                filtered.recycle()
            }
            canvas.restore()
        }

        // 4. Overlay Frame layer (transparent PNG cutouts or transparent custom designs drawn over photos)
        if (customDesign != null && customDesign.transparentBackground) {
            renderCustomFrameDesign(canvas, w, h, customDesign, context, skipBackgroundFill = true)
        }
        val overlayBmp = frame.customImageBase64?.let { decodeBase64BitmapSafe(it) }
        if (overlayBmp != null && (frame.isOverlayFrame || hasRealTransparency(overlayBmp))) {
            val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(overlayBmp, null, RectF(0f, 0f, w, h), overlayPaint)
        }
        overlayBmp?.recycle()

        // 5. Front-photo stickers & user text overlays
        placedStickers.filter { !it.behindPhoto }.forEach { st ->
            drawPlacedSticker(context, canvas, st, w, h)
        }
        placedTexts.forEach { txt ->
            CustomFrameRenderer.drawUserText(canvas, txt, w, h)
        }

        // 6. Optional date stamp watermark
        if (showDateWatermark) {
            val stampText = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
                .format(java.util.Date())
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = frame.palette.textHex.toInt()
                alpha = 185
                textSize = (min(w, h) * 0.020f).coerceAtLeast(8f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(stampText, w * 0.94f, h * 0.972f, stampPaint)
        }

        return result
    }

    private fun drawPlacedSticker(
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
            val bmp = loadBitmapSafe(context, st.customImageUri, 512) ?: return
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
        val cloudBmp = asset.customImageBase64?.let { decodeBase64BitmapSafe(it) }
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

    fun decodeBase64BitmapSafe(base64: String): Bitmap? = try {
        val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }

    private fun decodeBase64BoundsSafe(base64: String): Pair<Int, Int>? = try {
        val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
    } catch (_: Exception) {
        null
    }

    fun hasRealTransparency(bitmap: Bitmap): Boolean {
        if (!bitmap.hasAlpha() || bitmap.width <= 0 || bitmap.height <= 0) return false
        val stepX = (bitmap.width / 20).coerceAtLeast(1)
        val stepY = (bitmap.height / 20).coerceAtLeast(1)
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

    fun loadBitmapSafe(context: Context?, pathOrUri: String, maxDim: Int): Bitmap? {
        if (context == null || pathOrUri.isBlank()) return null
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (pathOrUri.startsWith("content://") || pathOrUri.startsWith("file://")) {
                val uri = Uri.parse(pathOrUri)
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
                val sample = calculateInSampleSize(options, maxDim, maxDim)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                }
            } else {
                BitmapFactory.decodeFile(pathOrUri, options)
                val sample = calculateInSampleSize(options, maxDim, maxDim)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(pathOrUri, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
