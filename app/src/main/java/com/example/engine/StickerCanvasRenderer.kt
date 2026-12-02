package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerGraphicType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object StickerCanvasRenderer {

    fun drawSticker(
        canvas: Canvas,
        asset: StickerAsset,
        cx: Float,
        cy: Float,
        size: Float,
        rotationDeg: Float = 0f,
        alpha: Int = 255
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotationDeg)

        val pColor = applyAlpha(asset.primaryHex.toInt(), alpha)
        val sColor = applyAlpha(asset.secondaryHex.toInt(), alpha)
        val aColor = applyAlpha(asset.accentHex.toInt(), alpha)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = pColor }
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = sColor }
        val accPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = aColor }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (size * 0.055f).coerceAtLeast(1.5f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = sColor
        }

        val r = size * 0.45f

        when (asset.graphicType) {
            StickerGraphicType.HEART_CLASSIC -> drawHeart(canvas, 0f, 0f, r, fillPaint, accPaint)
            StickerGraphicType.HEART_DUAL -> {
                drawHeart(canvas, -r * 0.25f, r * 0.08f, r * 0.65f, secPaint, accPaint)
                drawHeart(canvas, r * 0.22f, -r * 0.08f, r * 0.72f, fillPaint, accPaint)
            }
            StickerGraphicType.HEART_WINGED -> {
                drawWing(canvas, -r * 0.4f, 0f, r * 0.65f, -1f, secPaint)
                drawWing(canvas, r * 0.4f, 0f, r * 0.65f, 1f, secPaint)
                drawHeart(canvas, 0f, 0f, r * 0.68f, fillPaint, accPaint)
            }
            StickerGraphicType.FLOWER_ROSE,
            StickerGraphicType.FLOWER_SAKURA,
            StickerGraphicType.FLOWER_LOTUS,
            StickerGraphicType.FLOWER_SUNFLOWER -> {
                val petals = when (asset.graphicType) {
                    StickerGraphicType.FLOWER_SAKURA -> 5
                    StickerGraphicType.FLOWER_SUNFLOWER -> 10
                    StickerGraphicType.FLOWER_LOTUS -> 7
                    else -> 6
                }
                for (i in 0 until petals) {
                    canvas.save()
                    canvas.rotate(i * (360f / petals))
                    val oval = RectF(-r * 0.28f, -r * 0.92f, r * 0.28f, -r * 0.12f)
                    canvas.drawOval(oval, fillPaint)
                    canvas.restore()
                }
                canvas.drawCircle(0f, 0f, r * 0.30f, secPaint)
                canvas.drawCircle(0f, 0f, r * 0.14f, accPaint)
            }
            StickerGraphicType.STAR_GOLD -> drawStar(canvas, 0f, 0f, r, r * 0.44f, 5, fillPaint)
            StickerGraphicType.STAR_SPARKLE -> {
                drawStar(canvas, 0f, 0f, r * 0.95f, r * 0.22f, 4, fillPaint)
                drawStar(canvas, r * 0.55f, -r * 0.50f, r * 0.34f, r * 0.10f, 4, accPaint)
                drawStar(canvas, -r * 0.55f, r * 0.48f, r * 0.28f, r * 0.09f, 4, secPaint)
            }
            StickerGraphicType.STAR_SHOOTING -> {
                val tail = Path().apply {
                    moveTo(-r * 0.9f, r * 0.5f)
                    quadTo(-r * 0.3f, 0f, r * 0.2f, -r * 0.25f)
                    lineTo(r * 0.3f, r * 0.12f)
                    close()
                }
                canvas.drawPath(tail, accPaint)
                drawStar(canvas, r * 0.3f, -r * 0.2f, r * 0.55f, r * 0.24f, 5, fillPaint)
            }
            StickerGraphicType.SMILEY_HAPPY,
            StickerGraphicType.SMILEY_WINK,
            StickerGraphicType.SMILEY_HEART_EYES,
            StickerGraphicType.SMILEY_COOL -> {
                canvas.drawCircle(0f, 0f, r * 0.88f, fillPaint)
                canvas.drawCircle(0f, 0f, r * 0.88f, strokePaint)
                when (asset.graphicType) {
                    StickerGraphicType.SMILEY_COOL -> {
                        canvas.drawRoundRect(-r * 0.58f, -r * 0.34f, -r * 0.05f, 0f, 6f, 6f, secPaint)
                        canvas.drawRoundRect(r * 0.05f, -r * 0.34f, r * 0.58f, 0f, 6f, 6f, secPaint)
                        canvas.drawLine(-r * 0.1f, -r * 0.22f, r * 0.1f, -r * 0.22f, strokePaint)
                    }
                    StickerGraphicType.SMILEY_HEART_EYES -> {
                        drawHeart(canvas, -r * 0.28f, -r * 0.18f, r * 0.22f, secPaint, accPaint)
                        drawHeart(canvas, r * 0.28f, -r * 0.18f, r * 0.22f, secPaint, accPaint)
                    }
                    StickerGraphicType.SMILEY_WINK -> {
                        canvas.drawCircle(-r * 0.28f, -r * 0.18f, r * 0.10f, secPaint)
                        canvas.drawArc(RectF(r * 0.14f, -r * 0.26f, r * 0.42f, -r * 0.04f), 190f, 160f, false, strokePaint)
                    }
                    else -> {
                        canvas.drawCircle(-r * 0.28f, -r * 0.18f, r * 0.10f, secPaint)
                        canvas.drawCircle(r * 0.28f, -r * 0.18f, r * 0.10f, secPaint)
                    }
                }
                canvas.drawCircle(-r * 0.45f, r * 0.08f, r * 0.12f, accPaint)
                canvas.drawCircle(r * 0.45f, r * 0.08f, r * 0.12f, accPaint)
                canvas.drawArc(RectF(-r * 0.42f, -r * 0.04f, r * 0.42f, r * 0.48f), 15f, 150f, false, strokePaint)
            }
            StickerGraphicType.HAT_PARTY -> {
                val cone = Path().apply {
                    moveTo(0f, -r * 0.9f)
                    lineTo(-r * 0.65f, r * 0.65f)
                    lineTo(r * 0.65f, r * 0.65f)
                    close()
                }
                canvas.drawPath(cone, fillPaint)
                canvas.drawCircle(-r * 0.15f, -r * 0.05f, r * 0.11f, secPaint)
                canvas.drawCircle(r * 0.2f, r * 0.3f, r * 0.12f, accPaint)
                canvas.drawCircle(0f, -r * 0.92f, r * 0.18f, secPaint)
            }
            StickerGraphicType.HAT_GRAD -> {
                val board = Path().apply {
                    moveTo(0f, -r * 0.55f)
                    lineTo(r * 0.95f, -r * 0.1f)
                    lineTo(0f, r * 0.35f)
                    lineTo(-r * 0.95f, -r * 0.1f)
                    close()
                }
                canvas.drawPath(board, fillPaint)
                canvas.drawRect(-r * 0.45f, r * 0.25f, r * 0.45f, r * 0.65f, fillPaint)
                strokePaint.color = sColor
                canvas.drawLine(r * 0.72f, -r * 0.02f, r * 0.72f, r * 0.58f, strokePaint)
                canvas.drawCircle(r * 0.72f, r * 0.62f, r * 0.11f, secPaint)
            }
            StickerGraphicType.HAT_SANTA -> {
                val cone = Path().apply {
                    moveTo(-r * 0.65f, r * 0.4f)
                    quadTo(0f, -r * 1.0f, r * 0.75f, -r * 0.25f)
                    lineTo(r * 0.5f, r * 0.4f)
                    close()
                }
                canvas.drawPath(cone, fillPaint)
                canvas.drawRoundRect(-r * 0.75f, r * 0.30f, r * 0.68f, r * 0.62f, r * 0.16f, r * 0.16f, secPaint)
                canvas.drawCircle(r * 0.75f, -r * 0.20f, r * 0.18f, secPaint)
            }
            StickerGraphicType.CAKE_TIER, StickerGraphicType.CUPCAKE -> {
                canvas.drawRoundRect(-r * 0.68f, r * 0.05f, r * 0.68f, r * 0.72f, 12f, 12f, fillPaint)
                canvas.drawRoundRect(-r * 0.48f, -r * 0.42f, r * 0.48f, r * 0.10f, 10f, 10f, secPaint)
                canvas.drawRect(-r * 0.06f, -r * 0.75f, r * 0.06f, -r * 0.42f, accPaint)
                canvas.drawCircle(0f, -r * 0.86f, r * 0.11f, accPaint)
            }
            StickerGraphicType.CANDLE_NUMBER -> {
                canvas.drawRoundRect(-r * 0.6f, -r * 0.55f, r * 0.6f, r * 0.75f, r * 0.2f, r * 0.2f, fillPaint)
                canvas.drawCircle(0f, -r * 0.78f, r * 0.14f, secPaint)
                drawCenteredText(canvas, asset.labelText ?: "18", 0f, r * 0.26f, size * 0.42f, aColor)
            }
            StickerGraphicType.BALLOON_BUNDLE -> {
                drawBalloon(canvas, -r * 0.36f, -r * 0.12f, r * 0.44f, secPaint, strokePaint)
                drawBalloon(canvas, r * 0.36f, -r * 0.06f, r * 0.44f, accPaint, strokePaint)
                drawBalloon(canvas, 0f, -r * 0.32f, r * 0.50f, fillPaint, strokePaint)
            }
            StickerGraphicType.BALLOON_HEART -> {
                drawHeart(canvas, 0f, -r * 0.15f, r * 0.72f, fillPaint, accPaint)
                canvas.drawLine(0f, r * 0.48f, 0f, r * 0.92f, strokePaint)
            }
            StickerGraphicType.CONFETTI_BURST -> {
                val colors = listOf(fillPaint, secPaint, accPaint)
                for (i in 0 until 12) {
                    val angle = i * (PI / 6.0)
                    val dist = r * (0.45f + (i % 3) * 0.2f)
                    val px = (cos(angle) * dist).toFloat()
                    val py = (sin(angle) * dist).toFloat()
                    canvas.drawCircle(px, py, r * 0.12f, colors[i % 3])
                }
            }
            StickerGraphicType.RIBBON_BOW -> {
                val leftWing = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(-r * 0.85f, -r * 0.5f)
                    lineTo(-r * 0.85f, r * 0.5f)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(r * 0.85f, -r * 0.5f)
                    lineTo(r * 0.85f, r * 0.5f)
                    close()
                }
                canvas.drawPath(leftWing, fillPaint)
                canvas.drawPath(rightWing, fillPaint)
                canvas.drawCircle(0f, 0f, r * 0.24f, secPaint)
            }
            StickerGraphicType.RIBBON_BANNER,
            StickerGraphicType.CALLOUT_BADGE_VI,
            StickerGraphicType.CALLOUT_BADGE_EN -> {
                val box = RectF(-r * 0.95f, -r * 0.38f, r * 0.95f, r * 0.38f)
                canvas.drawRoundRect(box, r * 0.22f, r * 0.22f, fillPaint)
                strokePaint.color = aColor
                canvas.drawRoundRect(box, r * 0.22f, r * 0.22f, strokePaint)
                drawCenteredText(canvas, asset.labelText ?: asset.name, 0f, r * 0.13f, size * 0.22f, sColor)
            }
            StickerGraphicType.CROWN_ROYAL, StickerGraphicType.TIARA_PEARL -> {
                val crown = Path().apply {
                    moveTo(-r * 0.82f, r * 0.45f)
                    lineTo(-r * 0.88f, -r * 0.45f)
                    lineTo(-r * 0.35f, 0f)
                    lineTo(0f, -r * 0.65f)
                    lineTo(r * 0.35f, 0f)
                    lineTo(r * 0.88f, -r * 0.45f)
                    lineTo(r * 0.82f, r * 0.45f)
                    close()
                }
                canvas.drawPath(crown, fillPaint)
                canvas.drawCircle(0f, -r * 0.65f, r * 0.11f, secPaint)
                canvas.drawCircle(-r * 0.86f, -r * 0.45f, r * 0.09f, accPaint)
                canvas.drawCircle(r * 0.86f, -r * 0.45f, r * 0.09f, accPaint)
            }
            StickerGraphicType.GLASSES_SUN, StickerGraphicType.GLASSES_CYBER -> {
                val leftLens = RectF(-r * 0.92f, -r * 0.32f, -r * 0.10f, r * 0.32f)
                val rightLens = RectF(r * 0.10f, -r * 0.32f, r * 0.92f, r * 0.32f)
                canvas.drawRoundRect(leftLens, r * 0.14f, r * 0.14f, fillPaint)
                canvas.drawRoundRect(rightLens, r * 0.14f, r * 0.14f, fillPaint)
                strokePaint.color = sColor
                canvas.drawRoundRect(leftLens, r * 0.14f, r * 0.14f, strokePaint)
                canvas.drawRoundRect(rightLens, r * 0.14f, r * 0.14f, strokePaint)
                canvas.drawLine(-r * 0.10f, -r * 0.08f, r * 0.10f, -r * 0.08f, strokePaint)
            }
            StickerGraphicType.GLASSES_HEART -> {
                drawHeart(canvas, -r * 0.48f, 0f, r * 0.46f, fillPaint, accPaint)
                drawHeart(canvas, r * 0.48f, 0f, r * 0.46f, fillPaint, accPaint)
                canvas.drawLine(-r * 0.12f, -r * 0.12f, r * 0.12f, -r * 0.12f, strokePaint)
            }
            StickerGraphicType.CAT_EARS_PROP -> {
                val lEar = Path().apply {
                    moveTo(-r * 0.85f, r * 0.4f)
                    lineTo(-r * 0.65f, -r * 0.7f)
                    lineTo(-r * 0.15f, r * 0.25f)
                    close()
                }
                val rEar = Path().apply {
                    moveTo(r * 0.85f, r * 0.4f)
                    lineTo(r * 0.65f, -r * 0.7f)
                    lineTo(r * 0.15f, r * 0.25f)
                    close()
                }
                canvas.drawPath(lEar, fillPaint)
                canvas.drawPath(rEar, fillPaint)
                canvas.drawCircle(-r * 0.56f, -r * 0.15f, r * 0.16f, secPaint)
                canvas.drawCircle(r * 0.56f, -r * 0.15f, r * 0.16f, secPaint)
            }
            StickerGraphicType.PET_CAT,
            StickerGraphicType.PET_DOG,
            StickerGraphicType.PET_BUNNY,
            StickerGraphicType.CARTOON_MECHA_CAT,
            StickerGraphicType.CARTOON_ASTRO_PUP,
            StickerGraphicType.CARTOON_CHIBI_STAR -> {
                // Original stylized mascot head with ears & kawaii face
                if (asset.graphicType == StickerGraphicType.PET_BUNNY) {
                    canvas.drawOval(RectF(-r * 0.45f, -r * 0.98f, -r * 0.12f, -r * 0.2f), fillPaint)
                    canvas.drawOval(RectF(r * 0.12f, -r * 0.98f, r * 0.45f, -r * 0.2f), fillPaint)
                } else {
                    val lEar = Path().apply { moveTo(-r * 0.6f, -r * 0.1f); lineTo(-r * 0.75f, -r * 0.85f); lineTo(-r * 0.15f, -r * 0.55f); close() }
                    val rEar = Path().apply { moveTo(r * 0.6f, -r * 0.1f); lineTo(r * 0.75f, -r * 0.85f); lineTo(r * 0.15f, -r * 0.55f); close() }
                    canvas.drawPath(lEar, fillPaint)
                    canvas.drawPath(rEar, fillPaint)
                }
                canvas.drawCircle(0f, r * 0.08f, r * 0.68f, fillPaint)
                canvas.drawCircle(0f, r * 0.18f, r * 0.48f, secPaint)
                canvas.drawCircle(-r * 0.24f, r * 0.04f, r * 0.08f, accPaint)
                canvas.drawCircle(r * 0.24f, r * 0.04f, r * 0.08f, accPaint)
                canvas.drawCircle(0f, r * 0.20f, r * 0.07f, accPaint)
            }
            StickerGraphicType.SPORTS_FOOTBALL -> {
                canvas.drawCircle(0f, 0f, r * 0.82f, fillPaint)
                canvas.drawCircle(0f, 0f, r * 0.82f, strokePaint)
                drawStar(canvas, 0f, 0f, r * 0.34f, r * 0.26f, 5, secPaint)
                drawStar(canvas, -r * 0.52f, -r * 0.3f, r * 0.2f, r * 0.16f, 5, secPaint)
                drawStar(canvas, r * 0.52f, r * 0.3f, r * 0.2f, r * 0.16f, 5, secPaint)
            }
            StickerGraphicType.SPORTS_TROPHY -> {
                canvas.drawRoundRect(-r * 0.52f, -r * 0.7f, r * 0.52f, r * 0.12f, 16f, 16f, fillPaint)
                canvas.drawRect(-r * 0.14f, r * 0.1f, r * 0.14f, r * 0.55f, fillPaint)
                canvas.drawRoundRect(-r * 0.42f, r * 0.50f, r * 0.42f, r * 0.78f, 8f, 8f, secPaint)
            }
            StickerGraphicType.SPORTS_WHISTLE -> {
                canvas.drawCircle(-r * 0.25f, r * 0.15f, r * 0.45f, fillPaint)
                canvas.drawRoundRect(-r * 0.1f, -r * 0.25f, r * 0.85f, r * 0.10f, 8f, 8f, fillPaint)
                canvas.drawCircle(-r * 0.25f, r * 0.15f, r * 0.16f, secPaint)
            }
            StickerGraphicType.SCHOOL_BOOK, StickerGraphicType.SCHOOL_DIPLOMA, StickerGraphicType.SCHOOL_CHALKBOARD -> {
                canvas.drawRoundRect(-r * 0.78f, -r * 0.52f, r * 0.78f, r * 0.52f, 12f, 12f, fillPaint)
                strokePaint.color = aColor
                canvas.drawRoundRect(-r * 0.78f, -r * 0.52f, r * 0.78f, r * 0.52f, 12f, 12f, strokePaint)
                drawCenteredText(canvas, asset.labelText ?: "EDU", 0f, r * 0.14f, size * 0.24f, sColor)
            }
            StickerGraphicType.EVENT_RINGS -> {
                strokePaint.color = pColor
                strokePaint.strokeWidth = (size * 0.08f).coerceAtLeast(3f)
                canvas.drawCircle(-r * 0.26f, 0f, r * 0.42f, strokePaint)
                strokePaint.color = sColor
                canvas.drawCircle(r * 0.26f, 0f, r * 0.42f, strokePaint)
                drawStar(canvas, 0f, -r * 0.52f, r * 0.25f, r * 0.08f, 4, accPaint)
            }
            StickerGraphicType.EVENT_LANTERN -> {
                canvas.drawLine(0f, -r * 0.9f, 0f, -r * 0.55f, strokePaint)
                canvas.drawOval(RectF(-r * 0.52f, -r * 0.58f, r * 0.52f, r * 0.48f), fillPaint)
                canvas.drawRect(-r * 0.24f, -r * 0.64f, r * 0.24f, -r * 0.48f, secPaint)
                canvas.drawRect(-r * 0.24f, r * 0.42f, r * 0.24f, r * 0.58f, secPaint)
                canvas.drawLine(0f, r * 0.58f, 0f, r * 0.92f, strokePaint)
            }
            StickerGraphicType.EVENT_CLAPPERBOARD -> {
                canvas.drawRoundRect(-r * 0.78f, -r * 0.45f, r * 0.78f, r * 0.65f, 10f, 10f, fillPaint)
                canvas.drawRect(-r * 0.78f, -r * 0.45f, r * 0.78f, -r * 0.15f, accPaint)
            }
            StickerGraphicType.MEME_SPEECH_BUBBLE -> {
                val bubble = RectF(-r * 0.9f, -r * 0.55f, r * 0.9f, r * 0.35f)
                canvas.drawRoundRect(bubble, r * 0.3f, r * 0.3f, fillPaint)
                val tail = Path().apply {
                    moveTo(-r * 0.2f, r * 0.32f)
                    lineTo(-r * 0.45f, r * 0.72f)
                    lineTo(r * 0.1f, r * 0.32f)
                    close()
                }
                canvas.drawPath(tail, fillPaint)
                strokePaint.color = sColor
                canvas.drawRoundRect(bubble, r * 0.3f, r * 0.3f, strokePaint)
                drawCenteredText(canvas, asset.labelText ?: "HI!", 0f, r * 0.04f, size * 0.22f, sColor)
            }
            StickerGraphicType.MEME_COMIC_POW -> {
                drawStar(canvas, 0f, 0f, r * 0.95f, r * 0.60f, 10, fillPaint)
                drawCenteredText(canvas, asset.labelText ?: "POW!", 0f, r * 0.12f, size * 0.23f, sColor)
            }
            StickerGraphicType.MEME_LIGHTNING -> {
                val bolt = Path().apply {
                    moveTo(r * 0.15f, -r * 0.9f)
                    lineTo(-r * 0.45f, r * 0.05f)
                    lineTo(r * 0.05f, r * 0.05f)
                    lineTo(-r * 0.20f, r * 0.9f)
                    lineTo(r * 0.48f, -r * 0.12f)
                    lineTo(-r * 0.02f, -r * 0.12f)
                    close()
                }
                canvas.drawPath(bolt, fillPaint)
                strokePaint.color = sColor
                canvas.drawPath(bolt, strokePaint)
            }
        }

        canvas.restore()
    }

    private fun drawHeart(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint, highlight: Paint) {
        val path = Path().apply {
            moveTo(cx, cy + r * 0.78f)
            cubicTo(cx - r * 1.1f, cy + r * 0.1f, cx - r * 0.85f, cy - r * 0.82f, cx, cy - r * 0.28f)
            cubicTo(cx + r * 0.85f, cy - r * 0.82f, cx + r * 1.1f, cy + r * 0.1f, cx, cy + r * 0.78f)
            close()
        }
        canvas.drawPath(path, paint)
        canvas.drawCircle(cx - r * 0.32f, cy - r * 0.25f, r * 0.11f, highlight)
    }

    private fun drawWing(canvas: Canvas, x: Float, y: Float, r: Float, dir: Float, paint: Paint) {
        val wing = Path().apply {
            moveTo(x, y)
            quadTo(x + dir * r * 0.9f, y - r * 0.7f, x + dir * r, y - r * 0.1f)
            quadTo(x + dir * r * 0.6f, y + r * 0.4f, x, y + r * 0.25f)
            close()
        }
        canvas.drawPath(wing, paint)
    }

    private fun drawBalloon(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint, linePaint: Paint) {
        canvas.drawLine(cx, cy + r * 0.95f, cx * 0.6f, cy + r * 1.85f, linePaint)
        canvas.drawOval(RectF(cx - r * 0.72f, cy - r * 0.92f, cx + r * 0.72f, cy + r * 0.92f), paint)
    }

    private fun drawStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        outerR: Float,
        innerR: Float,
        points: Int,
        paint: Paint
    ) {
        val path = Path()
        val step = PI / points
        var angle = -PI / 2.0
        for (i in 0 until points * 2) {
            val rad = if (i % 2 == 0) outerR else innerR
            val x = cx + (cos(angle) * rad).toFloat()
            val y = cy + (sin(angle) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            angle += step
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawCenteredText(canvas: Canvas, text: String, x: Float, y: Float, textSize: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            this.textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text, x, y, p)
    }

    private fun applyAlpha(color: Int, alpha: Int): Int {
        val a = (Color.alpha(color) * alpha / 255).coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
