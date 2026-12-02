package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.FrameBackgroundPattern
import com.example.domain.model.FrameBorderStyle
import com.example.domain.model.FrameOrnament
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object FrameOrnamentPainter {

    fun drawBackgroundAndPattern(canvas: Canvas, w: Float, h: Float, frame: BoothFrameTemplate, overrideBgHex: Long?) {
        val p1 = overrideBgHex?.toInt() ?: frame.palette.primaryBgHex.toInt()
        val p2 = frame.palette.secondaryBgHex.toInt()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w, h, p1, p2, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.palette.accentHex.toInt()
            alpha = 42
        }
        val minDim = min(w, h)

        when (frame.pattern) {
            FrameBackgroundPattern.COMIC_HALFTONE -> {
                val step = (minDim * 0.048f).coerceAtLeast(10f)
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        canvas.drawCircle(x, y, step * 0.16f, patternPaint)
                        x += step
                    }
                    y += step
                }
            }
            FrameBackgroundPattern.SPEED_LINES -> {
                val cx = w * 0.5f
                val cy = h * 0.5f
                patternPaint.strokeWidth = (minDim * 0.005f).coerceAtLeast(1.5f)
                patternPaint.alpha = 52
                for (i in 0 until 32) {
                    val ang = i * (2.0 * PI / 32.0)
                    val x1 = cx + (cos(ang) * minDim * 0.25f).toFloat()
                    val y1 = cy + (sin(ang) * minDim * 0.25f).toFloat()
                    val x2 = cx + (cos(ang) * maxOf(w, h)).toFloat()
                    val y2 = cy + (sin(ang) * maxOf(w, h)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, patternPaint)
                }
            }
            FrameBackgroundPattern.KAWAII_POLKA, FrameBackgroundPattern.CONFETTI_PARTY -> {
                val step = (minDim * 0.09f).coerceAtLeast(16f)
                val altPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.ornamentHex.toInt()
                    alpha = 68
                }
                var row = 0
                var y = step * 0.5f
                while (y < h) {
                    var col = 0
                    var x = step * 0.5f + if (row % 2 == 1) step * 0.4f else 0f
                    while (x < w) {
                        if (frame.pattern == FrameBackgroundPattern.CONFETTI_PARTY && (row + col) % 3 == 0) {
                            canvas.save()
                            canvas.translate(x, y)
                            canvas.rotate(32f)
                            canvas.drawRect(-step * 0.14f, -step * 0.06f, step * 0.14f, step * 0.06f, altPaint)
                            canvas.restore()
                        } else {
                            canvas.drawCircle(x, y, step * 0.12f, if ((row + col) % 2 == 0) patternPaint else altPaint)
                        }
                        x += step
                        col++
                    }
                    y += step
                    row++
                }
            }
            FrameBackgroundPattern.NEON_GRID, FrameBackgroundPattern.IMPERIAL_LATTICE -> {
                patternPaint.style = Paint.Style.STROKE
                patternPaint.strokeWidth = (minDim * 0.003f).coerceAtLeast(1f)
                val step = (minDim * 0.08f).coerceAtLeast(16f)
                var x = 0f
                while (x <= w) { canvas.drawLine(x, 0f, x, h, patternPaint); x += step }
                var y = 0f
                while (y <= h) { canvas.drawLine(0f, y, w, y, patternPaint); y += step }
            }
            FrameBackgroundPattern.LACE_ARCH, FrameBackgroundPattern.ZODIAC_MEDALLION -> {
                patternPaint.style = Paint.Style.STROKE
                patternPaint.strokeWidth = (minDim * 0.006f).coerceAtLeast(1.8f)
                canvas.drawCircle(w * 0.5f, h * 0.5f, minDim * 0.44f, patternPaint)
                canvas.drawCircle(w * 0.5f, h * 0.5f, minDim * 0.36f, patternPaint)
                if (frame.pattern == FrameBackgroundPattern.ZODIAC_MEDALLION) {
                    for (i in 0 until 12) {
                        val a = i * (2.0 * PI / 12.0)
                        val r1 = minDim * 0.36f
                        val r2 = minDim * 0.44f
                        canvas.drawLine(
                            w * 0.5f + (cos(a) * r1).toFloat(),
                            h * 0.5f + (sin(a) * r1).toFloat(),
                            w * 0.5f + (cos(a) * r2).toFloat(),
                            h * 0.5f + (sin(a) * r2).toFloat(),
                            patternPaint
                        )
                    }
                }
            }
            FrameBackgroundPattern.FILM_SPROCKETS -> {
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 240, 240, 240) }
                val holeW = w * 0.045f
                val holeH = (w * 0.032f).coerceAtLeast(3f)
                val step = (holeH * 2.1f).coerceAtLeast(8f)
                var y = step * 0.6f
                while (y < h - holeH) {
                    canvas.drawRoundRect(w * 0.03f, y, w * 0.03f + holeW, y + holeH, 3f, 3f, holePaint)
                    canvas.drawRoundRect(w - w * 0.03f - holeW, y, w - w * 0.03f, y + holeH, 3f, 3f, holePaint)
                    y += step
                }
            }
            FrameBackgroundPattern.CHALKBOARD_SLATE, FrameBackgroundPattern.NOTEBOOK_LINED -> {
                patternPaint.style = Paint.Style.STROKE
                patternPaint.strokeWidth = 1.4f
                val step = (h * 0.045f).coerceAtLeast(10f)
                var y = step
                while (y < h) { canvas.drawLine(w * 0.04f, y, w * 0.96f, y, patternPaint); y += step }
                if (frame.pattern == FrameBackgroundPattern.NOTEBOOK_LINED) {
                    val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = frame.palette.ornamentHex.toInt()
                        alpha = 90
                        strokeWidth = 2f
                    }
                    canvas.drawLine(w * 0.11f, h * 0.03f, w * 0.11f, h * 0.97f, marginPaint)
                }
            }
            FrameBackgroundPattern.NEWSPRINT_PAPER -> {
                val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.textHex.toInt()
                    alpha = 110
                    strokeWidth = (minDim * 0.005f).coerceAtLeast(1.2f)
                }
                canvas.drawLine(w * 0.06f, h * 0.125f, w * 0.94f, h * 0.125f, rulePaint)
                canvas.drawLine(w * 0.06f, h * 0.135f, w * 0.94f, h * 0.135f, rulePaint)
                canvas.drawLine(w * 0.50f, h * 0.62f, w * 0.50f, h * 0.89f, rulePaint)
                canvas.drawLine(w * 0.06f, h * 0.905f, w * 0.94f, h * 0.905f, rulePaint)
            }
            FrameBackgroundPattern.BOTANICAL_VINE -> {
                val vinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.ornamentHex.toInt()
                    alpha = 72
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.006f).coerceAtLeast(1.5f)
                }
                val vinePath = Path().apply {
                    moveTo(w * 0.04f, h * 0.16f)
                    quadTo(w * 0.14f, h * 0.06f, w * 0.28f, h * 0.04f)
                    moveTo(w * 0.96f, h * 0.84f)
                    quadTo(w * 0.86f, h * 0.94f, w * 0.72f, h * 0.96f)
                }
                canvas.drawPath(vinePath, vinePaint)
            }
            FrameBackgroundPattern.CHIBI_CLOUDS -> {
                val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    alpha = 52
                }
                val r = minDim * 0.07f
                canvas.drawCircle(w * 0.16f, h * 0.14f, r, cloudPaint)
                canvas.drawCircle(w * 0.24f, h * 0.13f, r * 1.15f, cloudPaint)
                canvas.drawCircle(w * 0.80f, h * 0.86f, r * 1.1f, cloudPaint)
                canvas.drawCircle(w * 0.72f, h * 0.87f, r * 0.9f, cloudPaint)
            }
            FrameBackgroundPattern.LANTERN_GLOW -> {
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 46
                }
                canvas.drawCircle(w * 0.15f, h * 0.14f, minDim * 0.16f, glow)
                canvas.drawCircle(w * 0.85f, h * 0.14f, minDim * 0.14f, glow)
            }
            FrameBackgroundPattern.SNOW_CRYSTAL -> {
                val snow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 95 }
                listOf(0.14f to 0.18f, 0.86f to 0.16f, 0.12f to 0.82f, 0.88f to 0.84f, 0.50f to 0.13f).forEach { (fx, fy) ->
                    canvas.drawCircle(w * fx, h * fy, minDim * 0.012f, snow)
                }
            }
            FrameBackgroundPattern.HALLOWEEN_WEB -> {
                val web = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 70
                    style = Paint.Style.STROKE
                    strokeWidth = 1.4f
                }
                for (i in 0..4) {
                    val a = i * (PI / 8.0)
                    canvas.drawLine(0f, 0f, (cos(a) * minDim * 0.28f).toFloat(), (sin(a) * minDim * 0.28f).toFloat(), web)
                }
                canvas.drawCircle(0f, 0f, minDim * 0.12f, web)
                canvas.drawCircle(0f, 0f, minDim * 0.22f, web)
            }
            FrameBackgroundPattern.RED_ENVELOPE_GOLD -> {
                val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 48
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.008f).coerceAtLeast(2f)
                }
                canvas.drawCircle(w * 0.5f, h * 0.5f, minDim * 0.36f, gold)
                canvas.drawRect(w * 0.06f, h * 0.115f, w * 0.94f, h * 0.12f, gold)
            }
            FrameBackgroundPattern.MAGAZINE_GLOSS -> {
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; alpha = 28 }
                val p = Path().apply {
                    moveTo(0f, h * 0.28f)
                    lineTo(w * 0.45f, 0f)
                    lineTo(w * 0.65f, 0f)
                    lineTo(0f, h * 0.45f)
                    close()
                }
                canvas.drawPath(p, sheen)
            }
            FrameBackgroundPattern.POLAROID_CREAM -> {
                val footerShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.secondaryBgHex.toInt()
                    alpha = 180
                }
                canvas.drawRect(0f, h * 0.84f, w, h, footerShade)
            }
            FrameBackgroundPattern.Y2K_CHROME_WAVE -> {
                val wave = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 70
                    style = Paint.Style.STROKE
                    strokeWidth = (minDim * 0.01f).coerceAtLeast(2.2f)
                }
                val path = Path().apply {
                    moveTo(0f, h * 0.13f)
                    cubicTo(w * 0.3f, h * 0.05f, w * 0.7f, h * 0.20f, w, h * 0.11f)
                    moveTo(0f, h * 0.88f)
                    cubicTo(w * 0.35f, h * 0.96f, w * 0.65f, h * 0.82f, w, h * 0.91f)
                }
                canvas.drawPath(path, wave)
            }
            FrameBackgroundPattern.STREET_GRAFFITI -> {
                val tag = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 48
                }
                canvas.save()
                canvas.rotate(-18f, w * 0.5f, h * 0.5f)
                canvas.drawRect(-w * 0.1f, h * 0.86f, w * 1.1f, h * 0.91f, tag)
                canvas.restore()
            }
            FrameBackgroundPattern.SILK_GRADIENT, FrameBackgroundPattern.SOLID_LUXE -> {
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = frame.palette.accentHex.toInt()
                    alpha = 26
                }
                canvas.drawCircle(w * 0.18f, h * 0.14f, minDim * 0.22f, glow)
                canvas.drawCircle(w * 0.82f, h * 0.86f, minDim * 0.26f, glow)
            }
        }
    }

    fun drawBorder(canvas: Canvas, w: Float, h: Float, frame: BoothFrameTemplate) {
        val m = min(w, h) * 0.026f
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = frame.palette.borderHex.toInt()
            strokeWidth = (min(w, h) * 0.008f).coerceAtLeast(2f)
        }
        when (frame.borderStyle) {
            FrameBorderStyle.DOUBLE_GOLD_FILIGREE, FrameBorderStyle.DIPLOMA_CREST -> {
                canvas.drawRect(m, m, w - m, h - m, borderPaint)
                borderPaint.strokeWidth *= 0.55f
                canvas.drawRect(m * 1.85f, m * 1.85f, w - m * 1.85f, h - m * 1.85f, borderPaint)
            }
            FrameBorderStyle.PEARL_BEADED, FrameBorderStyle.SCALLOPED_LACE -> {
                val pearlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = frame.palette.borderHex.toInt() }
                val step = (min(w, h) * 0.045f).coerceAtLeast(9f)
                val pr = if (frame.borderStyle == FrameBorderStyle.SCALLOPED_LACE) step * 0.34f else step * 0.22f
                var x = m
                while (x <= w - m) {
                    canvas.drawCircle(x, m, pr, pearlPaint)
                    canvas.drawCircle(x, h - m, pr, pearlPaint)
                    x += step
                }
                var y = m
                while (y <= h - m) {
                    canvas.drawCircle(m, y, pr, pearlPaint)
                    canvas.drawCircle(w - m, y, pr, pearlPaint)
                    y += step
                }
            }
            FrameBorderStyle.STITCHED_SCRAPBOOK, FrameBorderStyle.CHALK_DOUBLE, FrameBorderStyle.PARTY_STREAMER -> {
                borderPaint.pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
                canvas.drawRoundRect(m, m, w - m, h - m, 16f, 16f, borderPaint)
                if (frame.borderStyle == FrameBorderStyle.CHALK_DOUBLE) {
                    borderPaint.strokeWidth *= 0.6f
                    canvas.drawRoundRect(m * 1.8f, m * 1.8f, w - m * 1.8f, h - m * 1.8f, 12f, 12f, borderPaint)
                }
            }
            FrameBorderStyle.COMIC_INK_BURST, FrameBorderStyle.LIGHTNING_FRAME, FrameBorderStyle.MANGA_PANEL -> {
                borderPaint.strokeWidth *= 1.8f
                canvas.drawRect(m * 0.85f, m * 0.85f, w - m * 0.85f, h - m * 0.85f, borderPaint)
                if (frame.borderStyle == FrameBorderStyle.MANGA_PANEL) {
                    borderPaint.strokeWidth *= 0.45f
                    canvas.drawRect(m * 1.7f, m * 1.7f, w - m * 1.7f, h - m * 1.7f, borderPaint)
                }
            }
            FrameBorderStyle.POLAROID_CLASSIC -> {
                borderPaint.strokeWidth = (min(w, h) * 0.012f).coerceAtLeast(2.5f)
                canvas.drawRect(m * 0.9f, m * 0.9f, w - m * 0.9f, h - m * 0.9f, borderPaint)
                canvas.drawLine(m * 0.9f, h * 0.87f, w - m * 0.9f, h * 0.87f, borderPaint)
            }
            FrameBorderStyle.FILM_PERFORATED -> {
                borderPaint.strokeWidth = (min(w, h) * 0.012f).coerceAtLeast(2.2f)
                canvas.drawRect(w * 0.095f, m, w * 0.905f, h - m, borderPaint)
            }
            FrameBorderStyle.EDITORIAL_HAIRLINE -> {
                borderPaint.strokeWidth = (min(w, h) * 0.004f).coerceAtLeast(1.2f)
                canvas.drawRect(m * 1.2f, m * 1.2f, w - m * 1.2f, h - m * 1.2f, borderPaint)
            }
            FrameBorderStyle.Y2K_BEVEL_CHROME -> {
                borderPaint.strokeWidth *= 1.5f
                canvas.drawRoundRect(m, m, w - m, h - m, 24f, 24f, borderPaint)
                borderPaint.color = frame.palette.accentHex.toInt()
                borderPaint.strokeWidth *= 0.5f
                canvas.drawRoundRect(m * 1.8f, m * 1.8f, w - m * 1.8f, h - m * 1.8f, 18f, 18f, borderPaint)
            }
            FrameBorderStyle.KAWAII_BUBBLE -> {
                borderPaint.strokeWidth *= 1.4f
                canvas.drawRoundRect(m, m, w - m, h - m, 28f, 28f, borderPaint)
            }
            FrameBorderStyle.ZODIAC_SEAL, FrameBorderStyle.FESTIVAL_BANNER -> {
                canvas.drawRoundRect(m, m, w - m, h - m, 14f, 14f, borderPaint)
                val corner = m * 2.2f
                canvas.drawCircle(corner, corner, m * 0.55f, borderPaint)
                canvas.drawCircle(w - corner, corner, m * 0.55f, borderPaint)
                canvas.drawCircle(corner, h - corner, m * 0.55f, borderPaint)
                canvas.drawCircle(w - corner, h - corner, m * 0.55f, borderPaint)
            }
        }
    }

    fun drawOrnaments(canvas: Canvas, w: Float, h: Float, frame: BoothFrameTemplate) {
        val minDim = min(w, h)
        val unit = (minDim * 0.060f).coerceAtLeast(12f)
        val anchors = listOf(
            w * 0.095f to h * 0.065f,
            w * 0.905f to h * 0.065f,
            w * 0.095f to h * 0.935f,
            w * 0.905f to h * 0.935f
        )
        frame.ornaments.forEachIndexed { idx, orn ->
            val (ax, ay) = anchors[idx % anchors.size]
            drawSingleOrnament(canvas, orn, ax, ay, unit, frame)
            if (idx == 0) {
                val (mx, my) = anchors[3]
                drawSingleOrnament(canvas, orn, mx, my, unit * 0.92f, frame)
            }
        }
        frame.zodiacAnimal?.let { z ->
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = frame.palette.accentHex.toInt() }
            canvas.drawCircle(w * 0.88f, h * 0.078f, unit * 0.65f, badgePaint)
            val txtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = frame.palette.primaryBgHex.toInt()
                textSize = unit * 0.44f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(z, w * 0.88f, h * 0.078f + unit * 0.15f, txtPaint)
        }
    }

    private fun drawSingleOrnament(
        canvas: Canvas,
        orn: FrameOrnament,
        cx: Float,
        cy: Float,
        s: Float,
        frame: BoothFrameTemplate
    ) {
        val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = frame.palette.ornamentHex.toInt() }
        val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = frame.palette.accentHex.toInt() }
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = frame.palette.accentHex.toInt()
            style = Paint.Style.STROKE
            strokeWidth = (s * 0.12f).coerceAtLeast(1.8f)
        }
        when (orn) {
            FrameOrnament.ROSES, FrameOrnament.ORCHIDS, FrameOrnament.PEACH_BLOSSOM, FrameOrnament.PHOENIX_FLOWER -> {
                for (i in 0 until 5) {
                    val ang = i * (2.0 * PI / 5.0)
                    canvas.drawCircle(
                        cx + (cos(ang) * s * 0.36f).toFloat(),
                        cy + (sin(ang) * s * 0.36f).toFloat(),
                        s * 0.27f,
                        p1
                    )
                }
                canvas.drawCircle(cx, cy, s * 0.21f, p2)
            }
            FrameOrnament.LEAVES -> {
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(-28f)
                canvas.drawOval(RectF(-s * 0.48f, -s * 0.18f, s * 0.22f, s * 0.18f), p1)
                canvas.rotate(56f)
                canvas.drawOval(RectF(-s * 0.12f, -s * 0.16f, s * 0.48f, s * 0.16f), p2)
                canvas.restore()
            }
            FrameOrnament.WEDDING_RINGS -> {
                canvas.drawCircle(cx - s * 0.20f, cy, s * 0.30f, strokeP)
                canvas.drawCircle(cx + s * 0.20f, cy, s * 0.30f, strokeP)
            }
            FrameOrnament.HEARTS, FrameOrnament.LOVE_DOVES -> {
                val heart = Path().apply {
                    moveTo(cx, cy + s * 0.42f)
                    cubicTo(cx - s * 0.65f, cy, cx - s * 0.45f, cy - s * 0.50f, cx, cy - s * 0.14f)
                    cubicTo(cx + s * 0.45f, cy - s * 0.50f, cx + s * 0.65f, cy, cx, cy + s * 0.42f)
                    close()
                }
                canvas.drawPath(heart, p1)
            }
            FrameOrnament.RIBBON_BOW -> {
                val bow = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx - s * 0.50f, cy - s * 0.28f)
                    lineTo(cx - s * 0.50f, cy + s * 0.28f)
                    close()
                    moveTo(cx, cy)
                    lineTo(cx + s * 0.50f, cy - s * 0.28f)
                    lineTo(cx + s * 0.50f, cy + s * 0.28f)
                    close()
                }
                canvas.drawPath(bow, p1)
                canvas.drawCircle(cx, cy, s * 0.15f, p2)
            }
            FrameOrnament.PEARLS, FrameOrnament.GOLD_FLAKES, FrameOrnament.CONFETTI -> {
                canvas.drawCircle(cx - s * 0.28f, cy - s * 0.12f, s * 0.18f, p1)
                canvas.drawCircle(cx + s * 0.22f, cy - s * 0.22f, s * 0.14f, p2)
                canvas.drawCircle(cx + s * 0.08f, cy + s * 0.24f, s * 0.16f, p1)
            }
            FrameOrnament.LACE_CORNER -> {
                canvas.drawArc(RectF(cx - s * 0.45f, cy - s * 0.45f, cx + s * 0.45f, cy + s * 0.45f), 0f, 180f, false, strokeP)
                canvas.drawCircle(cx, cy, s * 0.16f, p2)
            }
            FrameOrnament.BALLOONS -> {
                canvas.drawOval(RectF(cx - s * 0.4f, cy - s * 0.55f, cx + s * 0.05f, cy + s * 0.1f), p1)
                canvas.drawOval(RectF(cx - s * 0.05f, cy - s * 0.45f, cx + s * 0.42f, cy + s * 0.2f), p2)
            }
            FrameOrnament.BIRTHDAY_CAKE -> {
                canvas.drawRoundRect(RectF(cx - s * 0.42f, cy - s * 0.10f, cx + s * 0.42f, cy + s * 0.40f), 4f, 4f, p1)
                canvas.drawRect(cx - s * 0.08f, cy - s * 0.42f, cx + s * 0.08f, cy - s * 0.10f, p2)
                canvas.drawCircle(cx, cy - s * 0.50f, s * 0.10f, p2)
            }
            FrameOrnament.CANDLES -> {
                canvas.drawRect(cx - s * 0.24f, cy - s * 0.15f, cx - s * 0.06f, cy + s * 0.42f, p1)
                canvas.drawRect(cx + s * 0.08f, cy - s * 0.25f, cx + s * 0.26f, cy + s * 0.42f, p1)
                canvas.drawCircle(cx - s * 0.15f, cy - s * 0.28f, s * 0.10f, p2)
                canvas.drawCircle(cx + s * 0.17f, cy - s * 0.38f, s * 0.10f, p2)
            }
            FrameOrnament.GIFT_BOX -> {
                canvas.drawRoundRect(RectF(cx - s * 0.38f, cy - s * 0.32f, cx + s * 0.38f, cy + s * 0.38f), 4f, 4f, p1)
                canvas.drawRect(cx - s * 0.08f, cy - s * 0.32f, cx + s * 0.08f, cy + s * 0.38f, p2)
                canvas.drawRect(cx - s * 0.38f, cy - s * 0.08f, cx + s * 0.38f, cy + s * 0.08f, p2)
            }
            FrameOrnament.CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - s * 0.48f, cy + s * 0.32f)
                    lineTo(cx - s * 0.48f, cy - s * 0.25f)
                    lineTo(cx - s * 0.18f, cy + s * 0.02f)
                    lineTo(cx, cy - s * 0.40f)
                    lineTo(cx + s * 0.18f, cy + s * 0.02f)
                    lineTo(cx + s * 0.48f, cy - s * 0.25f)
                    lineTo(cx + s * 0.48f, cy + s * 0.32f)
                    close()
                }
                canvas.drawPath(crown, p2)
            }
            FrameOrnament.STARS, FrameOrnament.KAWAII_SPARKLE, FrameOrnament.ZODIAC_CREST -> {
                val star = Path().apply {
                    for (i in 0 until 8) {
                        val r = if (i % 2 == 0) s * 0.50f else s * 0.20f
                        val ang = i * (PI / 4.0) - PI / 2.0
                        val px = cx + (cos(ang) * r).toFloat()
                        val py = cy + (sin(ang) * r).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                canvas.drawPath(star, p2)
            }
            FrameOrnament.LIGHTNING, FrameOrnament.COMIC_BOOM -> {
                val path = Path().apply {
                    moveTo(cx + s * 0.1f, cy - s * 0.6f)
                    lineTo(cx - s * 0.35f, cy + s * 0.05f)
                    lineTo(cx + s * 0.05f, cy + s * 0.05f)
                    lineTo(cx - s * 0.15f, cy + s * 0.6f)
                    lineTo(cx + s * 0.35f, cy - s * 0.05f)
                    lineTo(cx - s * 0.05f, cy - s * 0.05f)
                    close()
                }
                canvas.drawPath(path, p2)
            }
            FrameOrnament.HERO_SHIELD -> {
                val shield = Path().apply {
                    moveTo(cx - s * 0.40f, cy - s * 0.42f)
                    lineTo(cx + s * 0.40f, cy - s * 0.42f)
                    lineTo(cx + s * 0.36f, cy + s * 0.10f)
                    lineTo(cx, cy + s * 0.48f)
                    lineTo(cx - s * 0.36f, cy + s * 0.10f)
                    close()
                }
                canvas.drawPath(shield, p1)
                canvas.drawCircle(cx, cy - s * 0.06f, s * 0.16f, p2)
            }
            FrameOrnament.SPEECH_BUBBLE -> {
                canvas.drawOval(RectF(cx - s * 0.48f, cy - s * 0.34f, cx + s * 0.48f, cy + s * 0.26f), p1)
                val tail = Path().apply {
                    moveTo(cx - s * 0.15f, cy + s * 0.20f)
                    lineTo(cx - s * 0.34f, cy + s * 0.48f)
                    lineTo(cx + s * 0.05f, cy + s * 0.22f)
                    close()
                }
                canvas.drawPath(tail, p1)
            }
            FrameOrnament.MECHA_CAT_EARS -> {
                val earL = Path().apply {
                    moveTo(cx - s * 0.45f, cy + s * 0.25f)
                    lineTo(cx - s * 0.30f, cy - s * 0.42f)
                    lineTo(cx - s * 0.04f, cy + s * 0.12f)
                    close()
                }
                val earR = Path().apply {
                    moveTo(cx + s * 0.04f, cy + s * 0.12f)
                    lineTo(cx + s * 0.30f, cy - s * 0.42f)
                    lineTo(cx + s * 0.45f, cy + s * 0.25f)
                    close()
                }
                canvas.drawPath(earL, p1)
                canvas.drawPath(earR, p2)
            }
            FrameOrnament.CHIBI_CLOUD -> {
                canvas.drawCircle(cx - s * 0.22f, cy + s * 0.08f, s * 0.24f, p1)
                canvas.drawCircle(cx + s * 0.22f, cy + s * 0.08f, s * 0.24f, p1)
                canvas.drawCircle(cx, cy - s * 0.08f, s * 0.30f, p1)
            }
            FrameOrnament.PAW_PRINTS -> {
                canvas.drawOval(RectF(cx - s * 0.25f, cy - s * 0.05f, cx + s * 0.25f, cy + s * 0.36f), p1)
                canvas.drawCircle(cx - s * 0.32f, cy - s * 0.20f, s * 0.11f, p2)
                canvas.drawCircle(cx - s * 0.10f, cy - s * 0.32f, s * 0.11f, p2)
                canvas.drawCircle(cx + s * 0.12f, cy - s * 0.32f, s * 0.11f, p2)
                canvas.drawCircle(cx + s * 0.32f, cy - s * 0.20f, s * 0.11f, p2)
            }
            FrameOrnament.GRAD_CAP -> {
                val cap = Path().apply {
                    moveTo(cx, cy - s * 0.45f)
                    lineTo(cx + s * 0.65f, cy)
                    lineTo(cx, cy + s * 0.35f)
                    lineTo(cx - s * 0.65f, cy)
                    close()
                }
                canvas.drawPath(cap, p2)
                canvas.drawRect(cx - s * 0.3f, cy + s * 0.2f, cx + s * 0.3f, cy + s * 0.48f, p1)
            }
            FrameOrnament.BOOKS, FrameOrnament.DIPLOMA_SCROLL -> {
                canvas.drawRoundRect(RectF(cx - s * 0.44f, cy - s * 0.28f, cx + s * 0.44f, cy + s * 0.06f), 4f, 4f, p1)
                canvas.drawRoundRect(RectF(cx - s * 0.36f, cy + s * 0.04f, cx + s * 0.48f, cy + s * 0.34f), 4f, 4f, p2)
            }
            FrameOrnament.LANTERN -> {
                canvas.drawOval(RectF(cx - s * 0.36f, cy - s * 0.45f, cx + s * 0.36f, cy + s * 0.35f), p1)
                canvas.drawRect(cx - s * 0.18f, cy - s * 0.52f, cx + s * 0.18f, cy - s * 0.38f, p2)
                canvas.drawRect(cx - s * 0.18f, cy + s * 0.32f, cx + s * 0.18f, cy + s * 0.46f, p2)
            }
            FrameOrnament.SNOWFLAKE -> {
                p1.strokeWidth = (s * 0.10f).coerceAtLeast(2f)
                for (i in 0 until 3) {
                    val ang = i * (PI / 3.0)
                    val dx = (cos(ang) * s * 0.55f).toFloat()
                    val dy = (sin(ang) * s * 0.55f).toFloat()
                    canvas.drawLine(cx - dx, cy - dy, cx + dx, cy + dy, p1)
                }
            }
            FrameOrnament.HOLLY_BELL -> {
                val bell = Path().apply {
                    moveTo(cx, cy - s * 0.42f)
                    quadTo(cx + s * 0.45f, cy - s * 0.10f, cx + s * 0.42f, cy + s * 0.28f)
                    lineTo(cx - s * 0.42f, cy + s * 0.28f)
                    quadTo(cx - s * 0.45f, cy - s * 0.10f, cx, cy - s * 0.42f)
                    close()
                }
                canvas.drawPath(bell, p2)
                canvas.drawCircle(cx, cy + s * 0.36f, s * 0.12f, p1)
            }
            FrameOrnament.PUMPKIN -> {
                canvas.drawOval(RectF(cx - s * 0.44f, cy - s * 0.28f, cx + s * 0.44f, cy + s * 0.38f), p1)
                canvas.drawRect(cx - s * 0.08f, cy - s * 0.46f, cx + s * 0.08f, cy - s * 0.24f, p2)
            }
            FrameOrnament.LOTUS_MOON -> {
                canvas.drawCircle(cx, cy, s * 0.36f, p2)
                canvas.drawOval(RectF(cx - s * 0.45f, cy + s * 0.12f, cx + s * 0.45f, cy + s * 0.42f), p1)
            }
            FrameOrnament.WASHI_TAPE -> {
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(-22f)
                p1.alpha = 185
                canvas.drawRect(-s * 0.65f, -s * 0.22f, s * 0.65f, s * 0.22f, p1)
                canvas.restore()
            }
            FrameOrnament.BARCODE -> {
                var bx = cx - s * 0.55f
                for (i in 0 until 8) {
                    val bw = if (i % 2 == 0) s * 0.08f else s * 0.04f
                    canvas.drawRect(bx, cy - s * 0.3f, bx + bw, cy + s * 0.3f, p1)
                    bx += s * 0.14f
                }
            }
            FrameOrnament.CAMERA_ICON -> {
                canvas.drawRoundRect(RectF(cx - s * 0.45f, cy - s * 0.25f, cx + s * 0.45f, cy + s * 0.32f), 5f, 5f, p1)
                canvas.drawRect(cx - s * 0.18f, cy - s * 0.38f, cx + s * 0.18f, cy - s * 0.22f, p1)
                canvas.drawCircle(cx, cy + s * 0.03f, s * 0.18f, p2)
            }
            FrameOrnament.VINYL_DISC -> {
                canvas.drawCircle(cx, cy, s * 0.44f, p1)
                canvas.drawCircle(cx, cy, s * 0.28f, strokeP)
                canvas.drawCircle(cx, cy, s * 0.14f, p2)
            }
        }
    }
}
