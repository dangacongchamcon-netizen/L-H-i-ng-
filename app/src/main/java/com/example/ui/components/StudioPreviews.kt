package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.FrameOriginType
import com.example.domain.model.StickerAsset
import com.example.engine.CustomFrameRenderer
import com.example.engine.FrameCanvasRenderer
import com.example.engine.StickerCanvasRenderer
import kotlin.math.min

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.catalog.LayoutCatalog
import com.example.domain.model.SlotShapeType

@Composable
fun FrameThumbnailPreview(
    frame: BoothFrameTemplate,
    modifier: Modifier = Modifier
) {
    val isUploaded = frame.originType == FrameOriginType.CUSTOM_FRAME ||
        !frame.originalImagePath.isNullOrBlank() ||
        !frame.customImageBase64.isNullOrBlank()
    val layout = LayoutCatalog.byId(frame.defaultLayoutId)

    Canvas(modifier = modifier.fillMaxSize()) {
        drawIntoCanvas { canvas ->
            if (isUploaded) {
                CustomFrameRenderer.renderCustomFramePreviewOnly(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    frame = frame
                )
            } else {
                FrameCanvasRenderer.renderFrameBackdropOnly(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    frame = frame
                )
            }
        }
        if (!isUploaded) {
            val slotFill = Color.White.copy(alpha = 0.26f)
            val slotInnerTint = Color(frame.palette.accentHex).copy(alpha = 0.12f)
            val strokeColor = Color(frame.palette.borderHex).copy(alpha = 0.82f)
            layout.slots.forEach { slot ->
                val sx = slot.leftFrac * size.width
                val sy = slot.topFrac * size.height
                val sw = slot.widthFrac * size.width
                val sh = slot.heightFrac * size.height
                val cx = sx + sw * 0.5f
                val cy = sy + sh * 0.5f

                rotate(degrees = slot.rotationDeg, pivot = Offset(cx, cy)) {
                    when (slot.shapeType) {
                        SlotShapeType.CIRCLE -> {
                            drawOval(color = slotFill, topLeft = Offset(sx, sy), size = Size(sw, sh))
                            drawOval(color = strokeColor, topLeft = Offset(sx, sy), size = Size(sw, sh), style = Stroke(width = 1.6f))
                        }
                        SlotShapeType.ARCH -> {
                            val archPath = Path().apply {
                                val r = sw * 0.5f
                                moveTo(sx, sy + sh)
                                lineTo(sx, sy + r.coerceAtMost(sh * 0.55f))
                                cubicTo(sx, sy, sx + sw, sy, sx + sw, sy + r.coerceAtMost(sh * 0.55f))
                                lineTo(sx + sw, sy + sh)
                                close()
                            }
                            drawPath(path = archPath, color = slotFill)
                            drawPath(path = archPath, color = strokeColor, style = Stroke(width = 1.6f))
                        }
                        SlotShapeType.RECT -> {
                            drawRoundRect(
                                color = slotFill,
                                topLeft = Offset(sx, sy),
                                size = Size(sw, sh),
                                cornerRadius = CornerRadius(5f, 5f)
                            )
                            drawRoundRect(
                                color = slotInnerTint,
                                topLeft = Offset(sx + 2f, sy + 2f),
                                size = Size((sw - 4f).coerceAtLeast(1f), (sh - 4f).coerceAtLeast(1f)),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            drawRoundRect(
                                color = strokeColor,
                                topLeft = Offset(sx, sy),
                                size = Size(sw, sh),
                                cornerRadius = CornerRadius(5f, 5f),
                                style = Stroke(width = 1.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickerThumbnail(
    asset: StickerAsset,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val dim = min(size.width, size.height) * 0.86f
        drawIntoCanvas { canvas ->
            StickerCanvasRenderer.drawSticker(
                canvas = canvas.nativeCanvas,
                asset = asset,
                cx = size.width * 0.5f,
                cy = size.height * 0.5f,
                size = dim,
                rotationDeg = 0f,
                alpha = 255
            )
        }
    }
}

@Composable
fun LayoutDiagramPreview(
    layout: CollageLayoutTemplate,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val slotColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }

    Canvas(modifier = modifier) {
        val ratio = layout.aspectRatioW / layout.aspectRatioH
        val boxW: Float
        val boxH: Float
        if (size.width / size.height > ratio) {
            boxH = size.height * 0.88f
            boxW = boxH * ratio
        } else {
            boxW = size.width * 0.88f
            boxH = boxW / ratio
        }
        val ox = (size.width - boxW) * 0.5f
        val oy = (size.height - boxH) * 0.5f

        drawRoundRect(
            color = bgColor,
            topLeft = Offset(ox, oy),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(8f, 8f)
        )
        layout.slots.forEach { slot ->
            drawRoundRect(
                color = slotColor,
                topLeft = Offset(ox + slot.leftFrac * boxW, oy + slot.topFrac * boxH),
                size = Size(slot.widthFrac * boxW, slot.heightFrac * boxH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}
