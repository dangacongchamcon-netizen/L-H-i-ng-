package com.example.ui.screens

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.catalog.FrameCatalog
import com.example.catalog.LayoutCatalog
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.PersonalOverlayFrame
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.SlotFitMode
import com.example.domain.model.StickerAsset
import com.example.engine.FrameCanvasRenderer
import com.example.ui.components.LayoutDiagramPreview
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

enum class CanvasDragMode(val labelVi: String) {
    SLOT_BOX("Kéo ô ảnh"),
    PHOTO_PAN("Dịch ảnh trong ô"),
    DRAW_SLOT("Vẽ vùng mới"),
    STICKER("Kéo Sticker"),
    TEXT("Kéo Chữ")
}

@Composable
fun EditorStudioScreen(
    uiState: PhotoboothUiState,
    allFrames: List<BoothFrameTemplate>,
    allLayouts: List<CollageLayoutTemplate>,
    allStickers: List<StickerAsset>,
    allFilters: List<PhotoFilterPreset>,
    viewModel: PhotoboothViewModel,
    personalOverlayFrames: List<PersonalOverlayFrame> = emptyList(),
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var activeSlotIndex by remember { mutableIntStateOf(0) }
    var dragMode by remember { mutableStateOf(CanvasDragMode.SLOT_BOX) }
    val currentLayout = LayoutCatalog.byId(uiState.selectedLayoutId)
    val currentFrame = remember(uiState.selectedFrameId, personalOverlayFrames, allFrames) {
        personalOverlayFrames.find { it.id == uiState.selectedFrameId }?.toBoothFrameTemplate()
            ?: FrameCatalog.byId(uiState.selectedFrameId, allFrames)
    }
    val isUploadedCustomFrame = FrameCanvasRenderer.isUploadedCustomFrame(currentFrame)
    val maxSlotIdx = if (isUploadedCustomFrame) {
        when (currentFrame.customFrameMode) {
            CustomFrameMode.CUSTOM_SLOTS -> (currentFrame.customSlots.size - 1).coerceAtLeast(0)
            CustomFrameMode.OVERLAY_ONLY -> if (currentFrame.defaultLayoutId != "single_1") {
                (LayoutCatalog.byId(currentFrame.defaultLayoutId).slots.size - 1).coerceAtLeast(0)
            } else {
                (uiState.capturedPhotoPaths.size - 1).coerceAtLeast(0)
            }
        }
    } else {
        (currentLayout.slots.size - 1).coerceAtLeast(0)
    }
    val safeActiveSlot = activeSlotIndex.coerceIn(0, maxSlotIdx)
    val effectiveDragMode = if (
        dragMode == CanvasDragMode.DRAW_SLOT &&
        (!isUploadedCustomFrame || currentFrame.customFrameMode != CustomFrameMode.CUSTOM_SLOTS)
    ) {
        CanvasDragMode.SLOT_BOX
    } else {
        dragMode
    }

    val tabs = listOf(
        if (isUploadedCustomFrame) "Vùng ảnh" else "Bố cục (${allLayouts.size})",
        "Filter & Đẹp",
        "Sticker (${allStickers.size})",
        "Văn bản"
    )

    val onSelectTab: (Int) -> Unit = { idx ->
        activeTab = idx
        when (idx) {
            2 -> dragMode = CanvasDragMode.STICKER
            3 -> dragMode = CanvasDragMode.TEXT
            0 -> if (dragMode == CanvasDragMode.STICKER || dragMode == CanvasDragMode.TEXT) {
                dragMode = CanvasDragMode.SLOT_BOX
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 780.dp
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CompositeCanvasPane(
                    uiState = uiState,
                    currentFrame = currentFrame,
                    currentLayout = currentLayout,
                    activeSlotIndex = safeActiveSlot,
                    dragMode = effectiveDragMode,
                    onDragModeChange = { dragMode = it },
                    onSelectSlot = { activeSlotIndex = it },
                    viewModel = viewModel,
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                )
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                ) {
                    TabRow(selectedTabIndex = activeTab) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = activeTab == idx,
                                onClick = { onSelectTab(idx) },
                                text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    when (activeTab) {
                        0 -> LayoutsEditorTab(
                            uiState = uiState,
                            allLayouts = allLayouts,
                            currentFrame = currentFrame,
                            activeSlotIndex = safeActiveSlot,
                            onSelectSlot = { activeSlotIndex = it },
                            onDragModeChange = { dragMode = it },
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                        1 -> FiltersAndFxTab(uiState, allFilters, viewModel, Modifier.weight(1f))
                        2 -> StickersStudioTab(uiState, allStickers, viewModel, Modifier.weight(1f))
                        else -> TextOverlayTab(
                            uiState = uiState,
                            viewModel = viewModel,
                            onRequestTextDragMode = { dragMode = CanvasDragMode.TEXT },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositeCanvasPane(
                    uiState = uiState,
                    currentFrame = currentFrame,
                    currentLayout = currentLayout,
                    activeSlotIndex = safeActiveSlot,
                    dragMode = effectiveDragMode,
                    onDragModeChange = { dragMode = it },
                    onSelectSlot = { activeSlotIndex = it },
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f)
                )
                TabRow(selectedTabIndex = activeTab) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = activeTab == idx,
                            onClick = { onSelectTab(idx) },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
                when (activeTab) {
                    0 -> LayoutsEditorTab(
                        uiState = uiState,
                        allLayouts = allLayouts,
                        currentFrame = currentFrame,
                        activeSlotIndex = safeActiveSlot,
                        onSelectSlot = { activeSlotIndex = it },
                        onDragModeChange = { dragMode = it },
                        viewModel = viewModel,
                        modifier = Modifier.weight(1.1f)
                    )
                    1 -> FiltersAndFxTab(uiState, allFilters, viewModel, Modifier.weight(1.1f))
                    2 -> StickersStudioTab(uiState, allStickers, viewModel, Modifier.weight(1.1f))
                    else -> TextOverlayTab(
                        uiState = uiState,
                        viewModel = viewModel,
                        onRequestTextDragMode = { dragMode = CanvasDragMode.TEXT },
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompositeCanvasPane(
    uiState: PhotoboothUiState,
    currentFrame: BoothFrameTemplate,
    currentLayout: CollageLayoutTemplate,
    activeSlotIndex: Int,
    dragMode: CanvasDragMode,
    onDragModeChange: (CanvasDragMode) -> Unit,
    onSelectSlot: (Int) -> Unit,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    val isUploadedCustom = FrameCanvasRenderer.isUploadedCustomFrame(currentFrame)
    val canvasRatio = remember(
        currentLayout.id,
        currentFrame.id,
        currentFrame.customImageBase64,
        currentFrame.originalImagePath,
        currentFrame.originalWidthPx,
        currentFrame.originalHeightPx
    ) {
        FrameCanvasRenderer.resolveCanvasAspectRatio(currentLayout, currentFrame)
    }
    var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }
    var drawStartNorm by remember { mutableStateOf<Offset?>(null) }
    var drawCurrentNorm by remember { mutableStateOf<Offset?>(null) }

    val latestSlotIndex by rememberUpdatedState(activeSlotIndex)
    val latestDragMode by rememberUpdatedState(dragMode)
    val latestLayout by rememberUpdatedState(currentLayout)
    val latestFrame by rememberUpdatedState(currentFrame)
    val latestIsUploaded by rememberUpdatedState(isUploadedCustom)
    val latestAdjustments by rememberUpdatedState(uiState.slotAdjustments)
    val latestStickers by rememberUpdatedState(uiState.placedStickers)
    val latestTexts by rememberUpdatedState(uiState.placedTexts)
    val latestPhotoCount by rememberUpdatedState(uiState.capturedPhotoPaths.size)

    fun hitTestSlotIndex(nx: Float, ny: Float): Int {
        if (latestIsUploaded) {
            if (latestFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY) {
                val count = latestPhotoCount
                if (count <= 0) return 0
                val hitPhoto = (0 until count).firstOrNull { idx ->
                    val adj = latestAdjustments[idx] ?: SlotAdjustment(idx)
                    val cx = 0.5f + adj.slotOffsetX
                    val cy = 0.5f + adj.slotOffsetY
                    abs(cx - nx) <= 0.35f && abs(cy - ny) <= 0.35f
                }
                return hitPhoto ?: latestSlotIndex.coerceIn(0, count - 1)
            }
            val cSlots = latestFrame.customSlots
            if (cSlots.isEmpty()) return 0
            val containing = cSlots.firstOrNull { slot ->
                nx in slot.leftFrac..(slot.leftFrac + slot.widthFrac) &&
                    ny in slot.topFrac..(slot.topFrac + slot.heightFrac)
            }
            if (containing != null) return containing.index
            return cSlots.minByOrNull { slot ->
                val cx = slot.leftFrac + slot.widthFrac * 0.5f
                val cy = slot.topFrac + slot.heightFrac * 0.5f
                abs(cx - nx) + abs(cy - ny)
            }?.index ?: 0
        }

        val slots = latestLayout.slots
        if (slots.isEmpty()) return 0
        val containing = slots.firstOrNull { slot ->
            val adj = latestAdjustments[slot.index] ?: SlotAdjustment(slot.index)
            val cx = slot.leftFrac + slot.widthFrac * 0.5f + adj.slotOffsetX
            val cy = slot.topFrac + slot.heightFrac * 0.5f + adj.slotOffsetY
            val halfW = (slot.widthFrac * adj.sizeMultiplier * adj.widthScale) * 0.5f
            val halfH = (slot.heightFrac * adj.sizeMultiplier * adj.heightScale) * 0.5f
            nx in (cx - halfW)..(cx + halfW) && ny in (cy - halfH)..(cy + halfH)
        }
        if (containing != null) return containing.index
        return slots.minByOrNull { slot ->
            val adj = latestAdjustments[slot.index] ?: SlotAdjustment(slot.index)
            val cx = slot.leftFrac + slot.widthFrac * 0.5f + adj.slotOffsetX
            val cy = slot.topFrac + slot.heightFrac * 0.5f + adj.slotOffsetY
            abs(cx - nx) + abs(cy - ny)
        }?.index ?: 0
    }

    val visibleDragModes = remember(isUploadedCustom, currentFrame.customFrameMode) {
        if (isUploadedCustom && currentFrame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
            listOf(
                CanvasDragMode.SLOT_BOX,
                CanvasDragMode.DRAW_SLOT,
                CanvasDragMode.PHOTO_PAN,
                CanvasDragMode.STICKER,
                CanvasDragMode.TEXT
            )
        } else {
            listOf(
                CanvasDragMode.SLOT_BOX,
                CanvasDragMode.PHOTO_PAN,
                CanvasDragMode.STICKER,
                CanvasDragMode.TEXT
            )
        }
    }

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = currentFrame.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(
                        onClick = { viewModel.navigateTo(StudioDestination.FRAMES) },
                        modifier = Modifier.testTag("studio_change_frame_button")
                    ) {
                        Icon(Icons.Filled.Style, contentDescription = "Đổi khung", modifier = Modifier.size(18.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.undoStudioEdit() },
                        enabled = uiState.canUndo,
                        modifier = Modifier.testTag("studio_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Hoàn tác")
                    }
                    IconButton(
                        onClick = { viewModel.redoStudioEdit() },
                        enabled = uiState.canRedo,
                        modifier = Modifier.testTag("studio_redo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Làm lại")
                    }
                    if (isUploadedCustom && !uiState.settingsConfig.kioskModeEnabled) {
                        OutlinedButton(
                            onClick = { viewModel.openCustomSlotDesigner(currentFrame.id) },
                            modifier = Modifier.testTag("studio_open_slot_designer")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Thiết kế vùng ảnh")
                        }
                    } else if (uiState.capturedPhotoPaths.isEmpty()) {
                        OutlinedButton(onClick = { viewModel.loadStudioSampleSet() }) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mẫu")
                        }
                    }
                    Button(
                        onClick = { viewModel.navigateTo(StudioDestination.LIBRARY) },
                        modifier = Modifier.testTag("proceed_export_button")
                    ) {
                        Text("Xem trước kết quả")
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(visibleDragModes) { mode ->
                    FilterChip(
                        selected = dragMode == mode,
                        onClick = { onDragModeChange(mode) },
                        label = {
                            val text = when {
                                mode == CanvasDragMode.STICKER || mode == CanvasDragMode.TEXT || mode == CanvasDragMode.DRAW_SLOT -> mode.labelVi
                                isUploadedCustom && currentFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY ->
                                    if (mode == CanvasDragMode.SLOT_BOX) "Kéo ảnh (#${activeSlotIndex + 1})" else "Dịch ảnh (#${activeSlotIndex + 1})"
                                else -> "${mode.labelVi} (#${activeSlotIndex + 1})"
                            }
                            Text(text)
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val bmp = uiState.compositePreviewBitmap
                if (bmp != null) {
                    Box(
                        modifier = Modifier
                            .aspectRatio(canvasRatio)
                            .clip(RoundedCornerShape(10.dp))
                            .onSizeChanged { canvasPx = it }
                            .pointerInput(currentLayout.id, currentFrame.id, currentFrame.customFrameMode) {
                                detectTapGestures { offset ->
                                    val nx = offset.x / canvasPx.width.coerceAtLeast(1)
                                    val ny = offset.y / canvasPx.height.coerceAtLeast(1)
                                    when (latestDragMode) {
                                        CanvasDragMode.STICKER -> {
                                            val hit = latestStickers.minByOrNull { st ->
                                                abs(st.normX - nx) + abs(st.normY - ny)
                                            }
                                            if (hit != null && abs(hit.normX - nx) < 0.22f && abs(hit.normY - ny) < 0.22f) {
                                                viewModel.selectStickerInstance(hit.instanceId)
                                            }
                                        }
                                        CanvasDragMode.TEXT -> {
                                            val hit = latestTexts.minByOrNull { tx ->
                                                abs(tx.normX - nx) + abs(tx.normY - ny)
                                            }
                                            if (hit != null && abs(hit.normX - nx) < 0.28f && abs(hit.normY - ny) < 0.22f) {
                                                viewModel.selectPlacedText(hit.id)
                                            }
                                        }
                                        CanvasDragMode.DRAW_SLOT -> Unit
                                        CanvasDragMode.SLOT_BOX, CanvasDragMode.PHOTO_PAN -> {
                                            onSelectSlot(hitTestSlotIndex(nx, ny))
                                        }
                                    }
                                }
                            }
                            .pointerInput(currentLayout.id, currentFrame.id, currentFrame.customFrameMode) {
                                var draggingSlotIdx = latestSlotIndex
                                detectDragGestures(
                                    onDragStart = { startOffset ->
                                        val nx = (startOffset.x / canvasPx.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        val ny = (startOffset.y / canvasPx.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        when (latestDragMode) {
                                            CanvasDragMode.STICKER -> {
                                                val hit = latestStickers.minByOrNull { st ->
                                                    abs(st.normX - nx) + abs(st.normY - ny)
                                                }
                                                if (hit != null && abs(hit.normX - nx) < 0.22f && abs(hit.normY - ny) < 0.22f) {
                                                    viewModel.selectStickerInstance(hit.instanceId)
                                                }
                                            }
                                            CanvasDragMode.TEXT -> {
                                                val hit = latestTexts.minByOrNull { tx ->
                                                    abs(tx.normX - nx) + abs(tx.normY - ny)
                                                }
                                                if (hit != null && abs(hit.normX - nx) < 0.28f && abs(hit.normY - ny) < 0.22f) {
                                                    viewModel.selectPlacedText(hit.id)
                                                }
                                            }
                                            CanvasDragMode.DRAW_SLOT -> {
                                                drawStartNorm = Offset(nx, ny)
                                                drawCurrentNorm = Offset(nx, ny)
                                            }
                                            CanvasDragMode.SLOT_BOX, CanvasDragMode.PHOTO_PAN -> {
                                                draggingSlotIdx = hitTestSlotIndex(nx, ny)
                                                onSelectSlot(draggingSlotIdx)
                                            }
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val wPx = canvasPx.width.coerceAtLeast(1).toFloat()
                                        val hPx = canvasPx.height.coerceAtLeast(1).toFloat()
                                        val dx = dragAmount.x / wPx
                                        val dy = dragAmount.y / hPx
                                        when (latestDragMode) {
                                            CanvasDragMode.STICKER -> {
                                                viewModel.updateSelectedSticker { st ->
                                                    st.copy(
                                                        normX = (st.normX + dx).coerceIn(0.05f, 0.95f),
                                                        normY = (st.normY + dy).coerceIn(0.05f, 0.95f)
                                                    )
                                                }
                                            }
                                            CanvasDragMode.TEXT -> {
                                                viewModel.updateSelectedText("drag_text") { tx ->
                                                    tx.copy(
                                                        normX = (tx.normX + dx).coerceIn(0.05f, 0.95f),
                                                        normY = (tx.normY + dy).coerceIn(0.05f, 0.95f)
                                                    )
                                                }
                                            }
                                            CanvasDragMode.DRAW_SLOT -> {
                                                drawCurrentNorm = Offset(
                                                    x = (change.position.x / wPx).coerceIn(0f, 1f),
                                                    y = (change.position.y / hPx).coerceIn(0f, 1f)
                                                )
                                            }
                                            CanvasDragMode.SLOT_BOX -> {
                                                if (latestIsUploaded && latestFrame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
                                                    viewModel.updateCustomSlotGeometry(latestFrame.id, draggingSlotIdx) { slot ->
                                                        slot.copy(
                                                            leftFrac = (slot.leftFrac + dx).coerceIn(0f, 1f - slot.widthFrac),
                                                            topFrac = (slot.topFrac + dy).coerceIn(0f, 1f - slot.heightFrac)
                                                        )
                                                    }
                                                } else {
                                                    viewModel.updateSlotAdjustment(draggingSlotIdx) { adj ->
                                                        adj.copy(
                                                            slotOffsetX = (adj.slotOffsetX + dx).coerceIn(-0.55f, 0.55f),
                                                            slotOffsetY = (adj.slotOffsetY + dy).coerceIn(-0.55f, 0.55f)
                                                        )
                                                    }
                                                }
                                            }
                                            CanvasDragMode.PHOTO_PAN -> {
                                                viewModel.updateSlotAdjustment(draggingSlotIdx) { adj ->
                                                    adj.copy(
                                                        offsetX = (adj.offsetX + dx * 2f).coerceIn(-1.5f, 1.5f),
                                                        offsetY = (adj.offsetY + dy * 2f).coerceIn(-1.5f, 1.5f)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        if (latestDragMode == CanvasDragMode.DRAW_SLOT) {
                                            val start = drawStartNorm
                                            val end = drawCurrentNorm
                                            drawStartNorm = null
                                            drawCurrentNorm = null
                                            if (start != null && end != null && latestIsUploaded) {
                                                val left = min(start.x, end.x)
                                                val top = min(start.y, end.y)
                                                val width = abs(end.x - start.x)
                                                val height = abs(end.y - start.y)
                                                if (width >= 0.05f && height >= 0.05f) {
                                                    val nextIndex = latestFrame.customSlots.size
                                                    viewModel.addDrawnCustomSlot(latestFrame.id, left, top, width, height)
                                                    onSelectSlot(nextIndex)
                                                    onDragModeChange(CanvasDragMode.SLOT_BOX)
                                                }
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        drawStartNorm = null
                                        drawCurrentNorm = null
                                    }
                                )
                            }
                    ) {
                        if (isUploadedCustom && uiState.customBackgroundHex == null) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val tile = 16.dp.toPx()
                                val cols = (size.width / tile).toInt() + 1
                                val rows = (size.height / tile).toInt() + 1
                                for (r in 0..rows) {
                                    for (c in 0..cols) {
                                        val isLight = (r + c) % 2 == 0
                                        drawRect(
                                            color = if (isLight) Color(0xFF2B2938) else Color(0xFF201E2B),
                                            topLeft = Offset(c * tile, r * tile),
                                            size = Size(tile, tile)
                                        )
                                    }
                                }
                            }
                        }

                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Photobooth collage preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        if (dragMode != CanvasDragMode.STICKER && dragMode != CanvasDragMode.TEXT) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if (isUploadedCustom) {
                                    if (currentFrame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
                                        currentFrame.customSlots.forEach { slot ->
                                            val isSel = slot.index == activeSlotIndex
                                            val lx = slot.leftFrac * size.width
                                            val ty = slot.topFrac * size.height
                                            drawRoundRect(
                                                color = if (isSel) Color(0xFFF5B749) else Color.White.copy(alpha = 0.55f),
                                                topLeft = Offset(lx, ty),
                                                size = Size(slot.widthFrac * size.width, slot.heightFrac * size.height),
                                                cornerRadius = CornerRadius(8f, 8f),
                                                style = Stroke(width = if (isSel) 3.5f else 2f)
                                            )
                                            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                                color = if (isSel) 0xFFF5B749.toInt() else 0xCC1A1826.toInt()
                                            }
                                            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                                color = if (isSel) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                                                textSize = maxOf(20f, min(size.width, size.height) * 0.042f)
                                                textAlign = Paint.Align.CENTER
                                                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                                            }
                                            val bw = textPaint.textSize * 1.8f
                                            val bh = textPaint.textSize * 1.3f
                                            drawContext.canvas.nativeCanvas.drawRoundRect(
                                                RectF(lx + 4f, ty + 4f, lx + 4f + bw, ty + 4f + bh),
                                                8f,
                                                8f,
                                                badgePaint
                                            )
                                            drawContext.canvas.nativeCanvas.drawText(
                                                "#${slot.index + 1}",
                                                lx + 4f + bw * 0.5f,
                                                ty + 4f + bh * 0.72f,
                                                textPaint
                                            )
                                        }
                                        val ds = drawStartNorm
                                        val de = drawCurrentNorm
                                        if (ds != null && de != null) {
                                            val l = min(ds.x, de.x) * size.width
                                            val t = min(ds.y, de.y) * size.height
                                            val rw = abs(de.x - ds.x) * size.width
                                            val rh = abs(de.y - ds.y) * size.height
                                            drawRect(color = Color(0x443FE0A8), topLeft = Offset(l, t), size = Size(rw, rh))
                                            drawRect(color = Color(0xFF3FE0A8), topLeft = Offset(l, t), size = Size(rw, rh), style = Stroke(width = 3f))
                                        }
                                    }
                                } else {
                                    currentLayout.slots.forEach { slot ->
                                        val adj = uiState.slotAdjustments[slot.index] ?: SlotAdjustment(slot.index)
                                        val cx = (slot.leftFrac + slot.widthFrac * 0.5f + adj.slotOffsetX) * size.width
                                        val cy = (slot.topFrac + slot.heightFrac * 0.5f + adj.slotOffsetY) * size.height
                                        val sw = (slot.widthFrac * size.width * adj.sizeMultiplier * adj.widthScale).coerceAtLeast(12f)
                                        val sh = (slot.heightFrac * size.height * adj.sizeMultiplier * adj.heightScale).coerceAtLeast(12f)
                                        val isSel = slot.index == activeSlotIndex
                                        drawRoundRect(
                                            color = if (isSel) Color(0xFFF5B749) else Color.White.copy(alpha = 0.28f),
                                            topLeft = Offset(cx - sw * 0.5f, cy - sh * 0.5f),
                                            size = Size(sw, sh),
                                            cornerRadius = CornerRadius(8f, 8f),
                                            style = Stroke(width = if (isSel) 3.5f else 1.5f)
                                        )
                                    }
                                }
                            }
                        }

                        val pillText = when {
                            dragMode == CanvasDragMode.TEXT -> "Chạm hoặc kéo chữ trên ảnh"
                            dragMode == CanvasDragMode.STICKER -> "Chạm hoặc kéo Sticker trên ảnh"
                            isUploadedCustom && dragMode == CanvasDragMode.DRAW_SLOT ->
                                "Kéo trên khung để vẽ vùng ảnh mới"
                            isUploadedCustom && currentFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY ->
                                if (uiState.capturedPhotoPaths.isEmpty()) "Khung phủ gốc 100%"
                                else "Khung phủ gốc • Kéo ảnh #${activeSlotIndex + 1}"
                            isUploadedCustom ->
                                if (currentFrame.customSlots.isEmpty()) "Chưa có vùng ảnh • Nhấn 'Vẽ vùng mới'"
                                else "Vùng #${activeSlotIndex + 1}/${currentFrame.customSlots.size} • Kéo để dời"
                            else -> "Đang chọn Ô #${activeSlotIndex + 1} • Kéo trực tiếp"
                        }
                        Surface(
                            color = Color(0xCC1A1826),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = pillText,
                                color = Color(0xFFF5B749),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (uiState.isRenderingComposite) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LayoutsEditorTab(
    uiState: PhotoboothUiState,
    allLayouts: List<CollageLayoutTemplate>,
    currentFrame: BoothFrameTemplate,
    activeSlotIndex: Int,
    onSelectSlot: (Int) -> Unit,
    onDragModeChange: (CanvasDragMode) -> Unit,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    val isUploadedCustom = FrameCanvasRenderer.isUploadedCustomFrame(currentFrame)
    val singleSlotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) viewModel.replaceSlotPhoto(activeSlotIndex, uri)
        }
    )
    val multiSlotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
        onResult = { uris ->
            if (uris.isNotEmpty()) viewModel.replaceAllSlotPhotos(uris)
        }
    )

    if (isUploadedCustom) {
        val customSlots = currentFrame.customSlots
        val overlayLayoutSlots = if (currentFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY && currentFrame.defaultLayoutId != "single_1") {
            LayoutCatalog.byId(currentFrame.defaultLayoutId).slots.size
        } else 0
        val safeCustomIdx = activeSlotIndex.coerceIn(0, (customSlots.size - 1).coerceAtLeast(0))
        val selectedCustomSlot = customSlots.getOrNull(safeCustomIdx)
        val photoMaxIdx = maxOf(overlayLayoutSlots - 1, uiState.capturedPhotoPaths.size - 1).coerceAtLeast(0)
        val safePhotoIdx = activeSlotIndex.coerceIn(0, photoMaxIdx)
        val activeIdx = if (currentFrame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) safeCustomIdx else safePhotoIdx
        val slotAdj = uiState.slotAdjustments[activeIdx] ?: SlotAdjustment(activeIdx)

        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Khung Ảnh Cá Nhân", style = MaterialTheme.typography.titleMedium)
                        val dimSummary = if (currentFrame.originalWidthPx > 0 && currentFrame.originalHeightPx > 0) {
                            "${currentFrame.originalFormat ?: "Gốc"} • ${currentFrame.originalWidthPx}×${currentFrame.originalHeightPx} px"
                        } else {
                            "Giữ nguyên kích thước & tỷ lệ gốc 100%"
                        }
                        Text(dimSummary, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = currentFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY,
                                onClick = {
                                    viewModel.setCustomFrameMode(currentFrame.id, CustomFrameMode.OVERLAY_ONLY)
                                    onDragModeChange(CanvasDragMode.SLOT_BOX)
                                },
                                label = { Text(CustomFrameMode.OVERLAY_ONLY.labelVi) },
                                modifier = Modifier.testTag("mode_overlay_only_chip")
                            )
                            FilterChip(
                                selected = currentFrame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS,
                                onClick = { viewModel.setCustomFrameMode(currentFrame.id, CustomFrameMode.CUSTOM_SLOTS) },
                                label = { Text("${CustomFrameMode.CUSTOM_SLOTS.labelVi} (${customSlots.size})") },
                                modifier = Modifier.testTag("mode_custom_slots_chip")
                            )
                            Button(
                                onClick = { viewModel.openCustomSlotDesigner(currentFrame.id) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("open_slot_designer_btn")
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Thiết kế vùng ảnh")
                            }
                        }

                        // Slot photo replacement tools (single slot + replace all + sample)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    singleSlotPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("replace_single_slot_photo_btn")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Thay ảnh vùng #${activeIdx + 1}")
                            }
                            OutlinedButton(
                                onClick = {
                                    multiSlotPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("replace_all_slot_photos_btn")
                            ) {
                                Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Thay toàn bộ ảnh")
                            }
                            OutlinedButton(
                                onClick = { viewModel.loadStudioSampleSet() },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Nạp ảnh mẫu")
                            }
                        }
                    }
                }
            }

            if (currentFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Bố cục & chỉnh ảnh dưới khung phủ", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = currentFrame.defaultLayoutId == "single_1",
                                        onClick = {
                                            viewModel.savePersonalSlotConfiguration(
                                                frameId = currentFrame.id,
                                                frameMode = CustomFrameMode.OVERLAY_ONLY,
                                                customSlots = currentFrame.customSlots,
                                                overlayLayoutId = null
                                            )
                                        },
                                        label = { Text("1 ảnh tự do") }
                                    )
                                }
                                items(allLayouts.filter { it.slots.size >= 2 }, key = { it.id }) { lay ->
                                    FilterChip(
                                        selected = currentFrame.defaultLayoutId == lay.id,
                                        onClick = {
                                            viewModel.savePersonalSlotConfiguration(
                                                frameId = currentFrame.id,
                                                frameMode = CustomFrameMode.OVERLAY_ONLY,
                                                customSlots = currentFrame.customSlots,
                                                overlayLayoutId = lay.id
                                            )
                                        },
                                        label = { Text("${lay.nameVi} (${lay.slots.size})") }
                                    )
                                }
                            }
                            if (uiState.capturedPhotoPaths.none { it.isNotBlank() }) {
                                Text(
                                    "Chưa có ảnh nào. Nhấn \"Thay ảnh vùng #1\" hoặc \"Nạp ảnh mẫu\" để đặt ảnh dưới lớp phủ.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                val slotChipCount = maxOf(overlayLayoutSlots, uiState.capturedPhotoPaths.size).coerceAtLeast(1)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items((0 until slotChipCount).toList()) { idx ->
                                        FilterChip(
                                            selected = safePhotoIdx == idx,
                                            onClick = { onSelectSlot(idx) },
                                            label = { Text("Ảnh #${idx + 1}") }
                                        )
                                    }
                                }
                                Text("Vị trí ngang (${(slotAdj.slotOffsetX * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                Slider(
                                    value = slotAdj.slotOffsetX,
                                    onValueChange = { v -> viewModel.updateSlotAdjustment(safePhotoIdx) { it.copy(slotOffsetX = v) } },
                                    valueRange = -0.5f..0.5f
                                )
                                Text("Vị trí dọc (${(slotAdj.slotOffsetY * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                Slider(
                                    value = slotAdj.slotOffsetY,
                                    onValueChange = { v -> viewModel.updateSlotAdjustment(safePhotoIdx) { it.copy(slotOffsetY = v) } },
                                    valueRange = -0.5f..0.5f
                                )
                                Text(
                                    "Thu phóng ảnh (${String.format(Locale.US, "%.2f", slotAdj.scale)}×) • Xoay (${slotAdj.rotationDeg.toInt()}°)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Slider(
                                    value = slotAdj.scale,
                                    onValueChange = { v -> viewModel.updateSlotAdjustment(safePhotoIdx) { it.copy(scale = v) } },
                                    valueRange = 0.35f..2.5f
                                )
                                val cropMargin = slotAdj.cropLeft
                                Text("Cắt viền ảnh (Crop: ${(cropMargin * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                Slider(
                                    value = cropMargin,
                                    onValueChange = { m ->
                                        val safe = m.coerceIn(0f, 0.35f)
                                        viewModel.updateSlotAdjustment(safePhotoIdx) {
                                            it.copy(
                                                cropLeft = safe,
                                                cropTop = safe,
                                                cropRight = 1f - safe,
                                                cropBottom = 1f - safe
                                            )
                                        }
                                    },
                                    valueRange = 0f..0.35f
                                )
                                Slider(
                                    value = slotAdj.rotationDeg,
                                    onValueChange = { v -> viewModel.updateSlotAdjustment(safePhotoIdx) { it.copy(rotationDeg = v) } },
                                    valueRange = -45f..45f
                                )
                                OutlinedButton(onClick = { viewModel.resetSlotAdjustment(safePhotoIdx) }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Đặt lại Ảnh #${safePhotoIdx + 1}")
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Vùng đặt ảnh riêng (${customSlots.size} vùng)", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    Button(
                                        onClick = {
                                            val newIdx = customSlots.size
                                            viewModel.addDefaultCustomSlot(currentFrame.id)
                                            onSelectSlot(newIdx)
                                        },
                                        modifier = Modifier.testTag("add_custom_slot_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Thêm vùng ảnh")
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = { onDragModeChange(CanvasDragMode.DRAW_SLOT) },
                                        modifier = Modifier.testTag("draw_custom_slot_mode_button")
                                    ) {
                                        Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Vẽ trực tiếp")
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = { viewModel.saveCustomFrameConfigExplicitly(currentFrame.id) },
                                        modifier = Modifier.testTag("save_custom_slots_config_button")
                                    ) {
                                        Text("Lưu cấu hình")
                                    }
                                }
                            }

                            if (customSlots.isEmpty()) {
                                Text(
                                    "Chưa có vùng đặt ảnh nào. Hãy nhấn \"Thêm vùng ảnh\" hoặc \"Vẽ trực tiếp\" rồi kéo trên khung preview.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(customSlots, key = { it.index }) { s ->
                                        FilterChip(
                                            selected = safeCustomIdx == s.index,
                                            onClick = { onSelectSlot(s.index) },
                                            label = { Text("Vùng #${s.index + 1}") }
                                        )
                                    }
                                    item {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.deleteCustomSlot(currentFrame.id, safeCustomIdx)
                                                onSelectSlot((safeCustomIdx - 1).coerceAtLeast(0))
                                            },
                                            modifier = Modifier.testTag("delete_custom_slot_button")
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Xóa vùng #${safeCustomIdx + 1}")
                                        }
                                    }
                                }
                            }

                            if (selectedCustomSlot != null) {
                                Text("Chế độ vừa khung ảnh (Fit Mode):", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SlotFitMode.entries.forEach { fit ->
                                        FilterChip(
                                            selected = selectedCustomSlot.fitMode == fit,
                                            onClick = { viewModel.setCustomSlotFitMode(currentFrame.id, safeCustomIdx, fit) },
                                            label = { Text(fit.labelVi) }
                                        )
                                    }
                                }
                                Text(
                                    "Tọa độ Vùng #${safeCustomIdx + 1}: X=${(selectedCustomSlot.leftFrac * 100).toInt()}%, Y=${(selectedCustomSlot.topFrac * 100).toInt()}%, Rộng=${(selectedCustomSlot.widthFrac * 100).toInt()}%, Cao=${(selectedCustomSlot.heightFrac * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Vị trí X (${(selectedCustomSlot.leftFrac * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                        Slider(
                                            value = selectedCustomSlot.leftFrac,
                                            onValueChange = { v ->
                                                viewModel.updateCustomSlotGeometry(currentFrame.id, safeCustomIdx) { it.copy(leftFrac = v) }
                                            },
                                            valueRange = 0f..(1f - selectedCustomSlot.widthFrac).coerceAtLeast(0.01f)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Vị trí Y (${(selectedCustomSlot.topFrac * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                        Slider(
                                            value = selectedCustomSlot.topFrac,
                                            onValueChange = { v ->
                                                viewModel.updateCustomSlotGeometry(currentFrame.id, safeCustomIdx) { it.copy(topFrac = v) }
                                            },
                                            valueRange = 0f..(1f - selectedCustomSlot.heightFrac).coerceAtLeast(0.01f)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Chiều rộng (${(selectedCustomSlot.widthFrac * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                        Slider(
                                            value = selectedCustomSlot.widthFrac,
                                            onValueChange = { v ->
                                                viewModel.updateCustomSlotGeometry(currentFrame.id, safeCustomIdx) { it.copy(widthFrac = v) }
                                            },
                                            valueRange = 0.08f..1.0f
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Chiều cao (${(selectedCustomSlot.heightFrac * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                        Slider(
                                            value = selectedCustomSlot.heightFrac,
                                            onValueChange = { v ->
                                                viewModel.updateCustomSlotGeometry(currentFrame.id, safeCustomIdx) { it.copy(heightFrac = v) }
                                            },
                                            valueRange = 0.08f..1.0f
                                        )
                                    }
                                }
                                Text(
                                    "Zoom ảnh trong vùng (${String.format(Locale.US, "%.2f", slotAdj.scale)}×) • Bo góc (${uiState.cornerRadiusDp.toInt()} dp)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Slider(
                                    value = slotAdj.scale,
                                    onValueChange = { v -> viewModel.updateSlotAdjustment(safeCustomIdx) { it.copy(scale = v) } },
                                    valueRange = 0.5f..2.5f
                                )
                                Slider(
                                    value = uiState.cornerRadiusDp,
                                    onValueChange = { viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, it, uiState.customBackgroundHex) },
                                    valueRange = 0f..40f
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Nền phía sau khung (tùy chọn)", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.customBackgroundHex == null,
                            onClick = { viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, uiState.cornerRadiusDp, null) },
                            label = { Text("Trong suốt (Gốc)") }
                        )
                    }
                    val bgChoices = listOf(0xFFFFFFFFL, 0xFF0E0D14L, 0xFFFFF0F3L, 0xFFFFF8E7L)
                    items(bgChoices) { hex ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(hex))
                                .border(
                                    width = if (uiState.customBackgroundHex == hex) 3.dp else 1.dp,
                                    color = if (uiState.customBackgroundHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, uiState.cornerRadiusDp, hex)
                                }
                        )
                    }
                }
            }
        }
        return
    }

    val currentLayout = LayoutCatalog.byId(uiState.selectedLayoutId)
    val safeIndex = activeSlotIndex.coerceIn(0, (currentLayout.slots.size - 1).coerceAtLeast(0))
    val adj = uiState.slotAdjustments[safeIndex] ?: SlotAdjustment(safeIndex)

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text("${allLayouts.size} Bố cục ghép ảnh", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allLayouts, key = { it.id }) { lay ->
                    val selected = lay.id == uiState.selectedLayoutId
                    Card(
                        modifier = Modifier
                            .width(104.dp)
                            .clickable { viewModel.selectLayout(lay.id) }
                            .border(
                                width = if (selected) 2.dp else 0.5.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = MaterialTheme.shapes.medium
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LayoutDiagramPreview(
                                layout = lay,
                                isSelected = selected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(lay.nameVi, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item {
            Text("Khoảng cách ô (${uiState.cellSpacingDp.toInt()} dp) & Bo góc (${uiState.cornerRadiusDp.toInt()} dp)", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = uiState.cellSpacingDp,
                onValueChange = { viewModel.updateSpacingAndRadius(it, uiState.cornerRadiusDp, uiState.customBackgroundHex) },
                valueRange = 0f..32f
            )
            Slider(
                value = uiState.cornerRadiusDp,
                onValueChange = { viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, it, uiState.customBackgroundHex) },
                valueRange = 0f..40f
            )
        }

        item {
            Text("Màu nền tùy chọn", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.customBackgroundHex == null,
                        onClick = { viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, uiState.cornerRadiusDp, null) },
                        label = { Text("Mặc định khung") }
                    )
                }
                val bgChoices = listOf(0xFF0E0D14L, 0xFFFFFFFFL, 0xFFFFF0F3L, 0xFFFFF8E7L, 0xFF1D3557L, 0xFF9E1946L)
                items(bgChoices) { hex ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(hex))
                            .border(
                                width = if (uiState.customBackgroundHex == hex) 3.dp else 1.dp,
                                color = if (uiState.customBackgroundHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, uiState.cornerRadiusDp, hex)
                            }
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Căn chỉnh khớp khung (Ô #${safeIndex + 1})", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Mẹo: Chạm vào ô ảnh trên khung preview và kéo trực tiếp, hoặc chỉnh chính xác bằng thanh trượt bên dưới.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(currentLayout.slots.indices.toList()) { idx ->
                            FilterChip(
                                selected = safeIndex == idx,
                                onClick = { onSelectSlot(idx) },
                                label = { Text("Ô #${idx + 1}") }
                            )
                        }
                        if (currentLayout.slots.size >= 2) {
                            item {
                                OutlinedButton(onClick = {
                                    val next = (safeIndex + 1) % currentLayout.slots.size
                                    viewModel.swapPhotoSlots(safeIndex, next)
                                }) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Đổi với ô kế")
                                }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (currentLayout.slots.size >= 2) {
                            item {
                                OutlinedButton(onClick = { viewModel.applySlotSizeToAllSlots(safeIndex) }) {
                                    Text("Áp dụng cỡ cho mọi ô")
                                }
                            }
                        }
                        item {
                            OutlinedButton(onClick = { viewModel.resetSlotAdjustment(safeIndex) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Đặt lại ô #${safeIndex + 1}")
                            }
                        }
                        item {
                            TextButton(onClick = { viewModel.resetAllSlotAdjustments() }) {
                                Text("Đặt lại tất cả")
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vị trí ô ngang (${(adj.slotOffsetX * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.slotOffsetX,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(slotOffsetX = v) } },
                                valueRange = -0.48f..0.48f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vị trí ô dọc (${(adj.slotOffsetY * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.slotOffsetY,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(slotOffsetY = v) } },
                                valueRange = -0.48f..0.48f
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rộng ô (${String.format(Locale.US, "%.2f", adj.widthScale)}×)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.widthScale,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(widthScale = v) } },
                                valueRange = 0.25f..2.2f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cao ô (${String.format(Locale.US, "%.2f", adj.heightScale)}×)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.heightScale,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(heightScale = v) } },
                                valueRange = 0.25f..2.2f
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dịch ảnh ngang (${(adj.offsetX * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.offsetX,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(offsetX = v) } },
                                valueRange = -1.2f..1.2f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dịch ảnh dọc (${(adj.offsetY * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = adj.offsetY,
                                onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(offsetY = v) } },
                                valueRange = -1.2f..1.2f
                            )
                        }
                    }

                    Text(
                        "Tỷ lệ tổng thể (${String.format(Locale.US, "%.2f", adj.sizeMultiplier)}×) • Zoom ảnh (${String.format(Locale.US, "%.2f", adj.scale)}×) • Xoay (${adj.rotationDeg.toInt()}°)",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Slider(
                        value = adj.sizeMultiplier,
                        onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(sizeMultiplier = v) } },
                        valueRange = 0.4f..2.0f
                    )
                    Slider(
                        value = adj.scale,
                        onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(scale = v) } },
                        valueRange = 0.5f..2.5f
                    )
                    Slider(
                        value = adj.rotationDeg,
                        onValueChange = { v -> viewModel.updateSlotAdjustment(safeIndex) { it.copy(rotationDeg = v) } },
                        valueRange = -45f..45f
                    )
                }
            }
        }
    }
}
