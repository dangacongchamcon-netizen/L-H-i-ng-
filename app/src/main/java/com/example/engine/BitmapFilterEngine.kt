package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.catalog.FilterCatalog
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.DetectedFaceInfo
import com.example.domain.model.PhotoFilterPreset
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object BitmapFilterEngine {

    fun applyFilterAndEffects(
        source: Bitmap,
        config: BeautyAndFxConfig,
        faces: List<DetectedFaceInfo> = emptyList(),
        maxOutputDim: Int = 1600
    ): Bitmap {
        val scaled = scaleDownIfNeeded(source, maxOutputDim)
        val w = scaled.width
        val h = scaled.height
        val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        val preset = FilterCatalog.byId(config.filterId)
        val cm = buildColorMatrix(preset, config)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }

        // Optional background blur when faces are detected or user enables backgroundBlur
        if (config.backgroundBlur > 0.05f && w > 32 && h > 32) {
            val downScale = (1f / (1f + config.backgroundBlur * 10f)).coerceIn(0.08f, 0.5f)
            val tiny = Bitmap.createScaledBitmap(
                scaled,
                (w * downScale).toInt().coerceAtLeast(8),
                (h * downScale).toInt().coerceAtLeast(8),
                true
            )
            val blurred = Bitmap.createScaledBitmap(tiny, w, h, true)
            tiny.recycle()
            canvas.drawBitmap(blurred, 0f, 0f, paint)
            blurred.recycle()

            // Restore sharp subject/face oval regions without altering facial geometry
            val sharpLayer = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val sharpCanvas = Canvas(sharpLayer)
            sharpCanvas.drawBitmap(scaled, 0f, 0f, paint)

            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            if (faces.isNotEmpty()) {
                val maskBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val maskCanvas = Canvas(maskBmp)
                faces.forEach { f ->
                    val cx = ((f.leftNorm + f.rightNorm) * 0.5f) * w
                    val cy = ((f.topNorm + f.bottomNorm) * 0.52f) * h
                    val rx = ((f.rightNorm - f.leftNorm) * 0.95f) * w
                    val ry = ((f.bottomNorm - f.topNorm) * 1.15f) * h
                    val r = maxOf(rx, ry).coerceAtLeast(40f)
                    maskPaint.shader = RadialGradient(
                        cx, cy, r,
                        intArrayOf(Color.BLACK, Color.BLACK, Color.TRANSPARENT),
                        floatArrayOf(0f, 0.62f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    maskCanvas.drawCircle(cx, cy, r, maskPaint)
                }
                val xferPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                sharpCanvas.drawBitmap(maskBmp, 0f, 0f, xferPaint.apply {
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                })
                maskBmp.recycle()
                canvas.drawBitmap(sharpLayer, 0f, 0f, null)
            } else {
                // Center portrait focus fallback when no face metadata
                val cx = w * 0.5f
                val cy = h * 0.48f
                val r = min(w, h) * 0.45f
                val maskBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val maskCanvas = Canvas(maskBmp)
                maskPaint.shader = RadialGradient(
                    cx, cy, r,
                    intArrayOf(Color.BLACK, Color.BLACK, Color.TRANSPARENT),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                maskCanvas.drawCircle(cx, cy, r, maskPaint)
                sharpCanvas.drawBitmap(maskBmp, 0f, 0f, Paint().apply {
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                })
                maskBmp.recycle()
                canvas.drawBitmap(sharpLayer, 0f, 0f, null)
            }
            sharpLayer.recycle()
        } else {
            canvas.drawBitmap(scaled, 0f, 0f, paint)
        }

        // Controlled skin smoothing & light blemish softening (soft-focus high-frequency blend)
        val smoothStrength = (config.skinSmooth * 0.65f + config.blemishSoften * 0.35f).coerceIn(0f, 1f)
        if (smoothStrength > 0.04f && w > 40 && h > 40) {
            val tinyW = (w / 6).coerceAtLeast(16)
            val tinyH = (h / 6).coerceAtLeast(16)
            val tiny = Bitmap.createScaledBitmap(result, tinyW, tinyH, true)
            val soft = Bitmap.createScaledBitmap(tiny, w, h, true)
            tiny.recycle()
            val softPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                alpha = (smoothStrength * 95).toInt().coerceIn(0, 105)
            }
            canvas.drawBitmap(soft, 0f, 0f, softPaint)
            soft.recycle()
        }

        // Subtle non-distorting makeup (blush & lip tint) anchored to detected face proportions
        if ((config.blushIntensity > 0.02f || config.lipTintIntensity > 0.02f) && faces.isNotEmpty()) {
            faces.forEach { f ->
                val fw = (f.rightNorm - f.leftNorm) * w
                val fh = (f.bottomNorm - f.topNorm) * h
                if (fw > 12f && fh > 12f) {
                    if (config.blushIntensity > 0.02f) {
                        val leftCheekX = (f.leftNorm + (f.rightNorm - f.leftNorm) * 0.27f) * w
                        val rightCheekX = (f.leftNorm + (f.rightNorm - f.leftNorm) * 0.73f) * w
                        val cheekY = (f.topNorm + (f.bottomNorm - f.topNorm) * 0.60f) * h
                        val cheekR = (fw * 0.17f).coerceAtLeast(8f)
                        val blushAlpha = (config.blushIntensity * 72f).toInt().coerceIn(0, 85)
                        listOf(leftCheekX, rightCheekX).forEach { cx ->
                            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                shader = RadialGradient(
                                    cx, cheekY, cheekR,
                                    intArrayOf(Color.argb(blushAlpha, 255, 118, 145), Color.TRANSPARENT),
                                    floatArrayOf(0f, 1f),
                                    Shader.TileMode.CLAMP
                                )
                            }
                            canvas.drawCircle(cx, cheekY, cheekR, bp)
                        }
                    }
                    if (config.lipTintIntensity > 0.02f) {
                        val mouthCx = ((f.leftNorm + f.rightNorm) * 0.5f) * w
                        val mouthCy = (f.topNorm + (f.bottomNorm - f.topNorm) * 0.80f) * h
                        val mouthRx = (fw * 0.16f).coerceAtLeast(6f)
                        val mouthRy = (fh * 0.055f).coerceAtLeast(3f)
                        val lipCol = config.lipColorHex.toInt()
                        val lipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.argb(
                                (config.lipTintIntensity * 90f).toInt().coerceIn(0, 105),
                                Color.red(lipCol),
                                Color.green(lipCol),
                                Color.blue(lipCol)
                            )
                        }
                        canvas.drawOval(
                            RectF(mouthCx - mouthRx, mouthCy - mouthRy, mouthCx + mouthRx, mouthCy + mouthRy),
                            lipPaint
                        )
                    }
                }
            }
        }

        // Preset color tint overlay scaled by filterIntensity
        if (preset.tintAlpha > 0f && config.filterIntensity > 0f) {
            val tintPaint = Paint().apply {
                color = preset.tintHex.toInt()
                alpha = (preset.tintAlpha * config.filterIntensity * 255f).toInt().coerceIn(0, 180)
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), tintPaint)
        }

        // Photo whiten / brighten lift
        if (config.photoWhiten > 0.02f || config.faceBrightness > 0.02f) {
            val lift = (config.photoWhiten * 0.16f + config.faceBrightness * 0.14f).coerceIn(0f, 0.30f)
            val liftPaint = Paint().apply {
                color = Color.WHITE
                alpha = (lift * 255f).toInt()
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), liftPaint)
        }

        // Studio Flash center-weighted pop
        if (config.studioFlash > 0.02f) {
            val flashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.5f, h * 0.42f, maxOf(w, h) * 0.65f,
                    intArrayOf(
                        Color.argb((config.studioFlash * 115).toInt(), 255, 250, 240),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), flashPaint)
        }

        // Light Leak warm gradient
        if (config.lightLeak > 0.02f) {
            val leakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w * 0.65f, h * 0.7f,
                    intArrayOf(
                        Color.argb((config.lightLeak * 170).toInt(), 255, 92, 56),
                        Color.argb((config.lightLeak * 110).toInt(), 255, 196, 82),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), leakPaint)
        }

        // Bokeh orbs
        if (config.bokehOverlay > 0.02f) {
            val rng = Random(42)
            val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            repeat(18) { i ->
                val bx = rng.nextFloat() * w
                val by = rng.nextFloat() * h
                val br = (min(w, h) * (0.03f + rng.nextFloat() * 0.07f))
                val col = when (i % 3) {
                    0 -> Color.argb((config.bokehOverlay * 90).toInt(), 255, 224, 130)
                    1 -> Color.argb((config.bokehOverlay * 80).toInt(), 255, 160, 190)
                    else -> Color.argb((config.bokehOverlay * 80).toInt(), 160, 235, 255)
                }
                bokehPaint.color = col
                canvas.drawCircle(bx, by, br, bokehPaint)
            }
        }

        // Sparkle stars
        if (config.sparkleOverlay > 0.02f) {
            val rng = Random(99)
            val spPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb((config.sparkleOverlay * 220).toInt(), 255, 252, 230)
            }
            repeat(14) {
                val sx = rng.nextFloat() * w
                val sy = rng.nextFloat() * h
                val sr = min(w, h) * (0.015f + rng.nextFloat() * 0.025f)
                drawFourPointSparkle(canvas, sx, sy, sr, spPaint)
            }
        }

        // Film Grain
        if (config.filmGrain > 0.02f) {
            val rng = Random(7)
            val grainPaint = Paint().apply {
                strokeWidth = (w / 450f).coerceAtLeast(1.5f)
            }
            val count = ((w * h) / 140).coerceIn(250, 3200)
            val alpha = (config.filmGrain * 90).toInt().coerceIn(8, 110)
            repeat(count) { i ->
                grainPaint.color = if (i % 2 == 0) {
                    Color.argb(alpha, 255, 255, 255)
                } else {
                    Color.argb(alpha, 15, 15, 20)
                }
                canvas.drawPoint(rng.nextFloat() * w, rng.nextFloat() * h, grainPaint)
            }
        }

        // Vignette
        if (config.vignette > 0.02f) {
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.5f, h * 0.5f, maxOf(w, h) * 0.72f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                        Color.argb((config.vignette * 195).toInt(), 8, 6, 12)
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), vigPaint)
        }

        if (scaled !== source) {
            scaled.recycle()
        }
        return result
    }

    private fun drawFourPointSparkle(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val inner = r * 0.24f
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + r, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + r)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - r, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        canvas.drawPath(path, paint)
    }

    private fun buildColorMatrix(preset: PhotoFilterPreset, config: BeautyAndFxConfig): ColorMatrix {
        val intensity = config.filterIntensity.coerceIn(0f, 1f)
        val result = ColorMatrix()

        val sat = 1f + (preset.saturation - 1f) * intensity
        val satMatrix = ColorMatrix().apply { setSaturation(sat.coerceAtLeast(0f)) }
        result.postConcat(satMatrix)

        if (preset.isSepia && intensity > 0f) {
            val sepia = ColorMatrix(
                floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.postConcat(lerpMatrix(ColorMatrix(), sepia, intensity))
        }

        val contrast = 1f + (preset.contrast - 1f) * intensity
        val bright = (preset.brightness * intensity +
            config.faceBrightness * 0.18f +
            config.photoWhiten * 0.12f) * 255f
        val fade = preset.fadeShadow * intensity * 45f
        val translate = (-0.5f * contrast + 0.5f) * 255f + bright + fade

        val warmth = preset.warmth * intensity + config.skinWarmth * 0.25f
        val rShift = warmth * 34f
        val bShift = -warmth * 30f

        val toneMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate + rShift,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate + bShift,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(toneMatrix)
        return result
    }

    private fun lerpMatrix(a: ColorMatrix, b: ColorMatrix, t: Float): ColorMatrix {
        val out = FloatArray(20)
        val arrA = a.array
        val arrB = b.array
        for (i in 0 until 20) {
            out[i] = arrA[i] + (arrB[i] - arrA[i]) * t
        }
        return ColorMatrix(out)
    }

    fun scaleDownIfNeeded(bmp: Bitmap, maxDim: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return bmp
        val ratio = maxDim.toFloat() / longest
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, nw, nh, true)
    }
}
