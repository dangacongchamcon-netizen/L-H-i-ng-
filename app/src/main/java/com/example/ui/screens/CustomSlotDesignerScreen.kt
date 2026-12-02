package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.CustomSlotPresets
import com.example.domain.model.LayoutSlot
import com.example.domain.model.SlotAspectPreset
import com.example.domain.model.SlotFitMode
import com.example.domain.model.SlotShapeType
import com.example.engine.CustomFrameRenderer
import com.example.ui.viewmodel.PhotoboothViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private enum class CornerHandle { NONE, MOVE, TL, TR, BL, BR }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomSlotDesignerScreen(
    frame: BoothFrameTemplate,
    allLayouts: List<CollageLayoutTemplate>,
    viewModel: PhotoboothViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onClose)

    var selectedMode by remember(frame.id) { mutableStateOf(frame.customFrameMode) }
    var overlayLayoutId by remember(frame.id) {
        mutableStateOf(frame.defaultLayoutId.takeIf { it.isNotBlank() && it != "single_1" })
    }
    var slots by remember(frame.id) {
        mutableStateOf(
            if (frame.customSlots.isNotEmpty()) frame.customSlots
            else if (frame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS) CustomSlotPresets.generateForCount(4, CustomFrameRenderer.resolveOriginalAspectRatio(frame))
            else emptyList()
        )
    }
    var activeSlotIndex by remember(frame.id) { mutableIntStateOf(0) }
    var isDrawingNewSlot by remember { mutableStateOf(false) }
    var previewWithSamplePhoto by remember { mutableStateOf(true) }

    val undoHistory = remember(frame.id) { mutableStateListOf<List<LayoutSlot>>() }
    val redoHistory = remember(frame.id) { mutableStateListOf<List<LayoutSlot>>() }

    val frameRatio = remember(frame.id, frame.originalWidthPx, frame.originalHeightPx) {
        CustomFrameRenderer.resolveOriginalAspectRatio(frame)
    }

    var originalFrameBitmap by remember(frame.id) { mutableStateOf<Bitmap?>(null) }
    var samplePhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(frame.id, frame.originalImagePath, frame.customImageBase64) {
        val loaded = withContext(Dispatchers.IO) {
            CustomFrameRenderer.loadOriginalFrameBitmap(frame, maxPreviewDim = 1280)
        }
        originalFrameBitmap?.recycle()
        originalFrameBitmap = loaded
    }
    LaunchedEffect(Unit) {
        samplePhotoBitmap = withContext(Dispatchers.IO) {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_studio_sample_portrait_1796086808672)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            originalFrameBitmap?.recycle()
        }
    }

    fun pushSlotUndo(snapshot: List<LayoutSlot> = slots) {
        if (undoHistory.size >= 30) undoHistory.removeAt(0)
        undoHistory.add(snapshot)
        redoHistory.clear()
    }

    fun undoSlots() {
        if (undoHistory.isEmpty()) return
        redoHistory.add(slots)
        slots = undoHistory.removeAt(undoHistory.lastIndex)
        activeSlotIndex = activeSlotIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0))
    }

    fun redoSlots() {
        if (redoHistory.isEmpty()) return
        undoHistory.add(slots)
        slots = redoHistory.removeAt(redoHistory.lastIndex)
        activeSlotIndex = activeSlotIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0))
    }

    fun updateSlotsWithUndo(recordUndo: Boolean = true, next: (List<LayoutSlot>) -> List<LayoutSlot>) {
        if (recordUndo) pushSlotUndo()
        val updated = next(slots).mapIndexed { i, s -> s.copy(index = i) }
        slots = updated
        activeSlotIndex = activeSlotIndex.coerceIn(0, (updated.size - 1).coerceAtLeast(0))
    }

    fun updateSingleSlot(slotIdx: Int, recordUndo: Boolean = true, transform: (LayoutSlot) -> LayoutSlot) {
        updateSlotsWithUndo(recordUndo) { list ->
            list.mapIndexed { idx, s ->
                if (idx == slotIdx) {
                    val edited = transform(s)
                    val w = edited.widthFrac.coerceIn(0.08f, 1.0f)
                    val h = edited.heightFrac.coerceIn(0.08f, 1.0f)
                    edited.copy(
                        widthFrac = w,
                        heightFrac = h,
                        leftFrac = edited.leftFrac.coerceIn(0f, (1f - w).coerceAtLeast(0f)),
                        topFrac = edited.topFrac.coerceIn(0f, (1f - h).coerceAtLeast(0f))
                    )
                } else s
            }
        }
    }

    val safeActiveIdx = activeSlotIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0))
    val activeSlot = slots.getOrNull(safeActiveIdx)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("slot_designer_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                    Column {
                        Text(
                            text = "Thiết kế vùng ảnh",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${frame.name} • ${frame.originalWidthPx}×${frame.originalHeightPx}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { previewWithSamplePhoto = !previewWithSamplePhoto },
                        modifier = Modifier.testTag("slot_designer_toggle_sample")
                    ) {
                        Icon(
                            Icons.Filled.Visibility,
                            contentDescription = "Xem thử với ảnh",
                            tint = if (previewWithSamplePhoto) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { undoSlots() },
                        enabled = undoHistory.isNotEmpty(),
                        modifier = Modifier.testTag("slot_designer_undo")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Hoàn tác")
                    }
                    IconButton(
                        onClick = { redoSlots() },
                        enabled = redoHistory.isNotEmpty(),
                        modifier = Modifier.testTag("slot_designer_redo")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Làm lại")
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 760.dp

            val canvasPane: @Composable (Modifier) -> Unit = { paneMod ->
                SlotDesignerCanvasPane(
                    frameBitmap = originalFrameBitmap,
                    samplePhotoBitmap = if (previewWithSamplePhoto) samplePhotoBitmap else null,
                    frameRatio = frameRatio,
                    mode = selectedMode,
                    slots = if (selectedMode == CustomFrameMode.CUSTOM_SLOTS) {
                        slots
                    } else {
                        overlayLayoutId?.let { id -> allLayouts.find { it.id == id }?.slots }.orEmpty()
                    },
                    activeSlotIndex = safeActiveIdx,
                    isDrawingNewSlot = isDrawingNewSlot && selectedMode == CustomFrameMode.CUSTOM_SLOTS,
                    onSelectSlot = { activeSlotIndex = it },
                    onBeginDragTransaction = { pushSlotUndo() },
                    onUpdateSlotDirect = { idx, transformed ->
                        slots = slots.mapIndexed { i, s -> if (i == idx) transformed.copy(index = i) else s }
                    },
                    onCommitDrawnSlot = { left, top, w, h ->
                        val newIdx = slots.size
                        updateSlotsWithUndo { list ->
                            list + LayoutSlot(
                                index = newIdx,
                                leftFrac = left.coerceIn(0f, 0.92f),
                                topFrac = top.coerceIn(0f, 0.92f),
                                widthFrac = w.coerceIn(0.08f, 1f - left),
                                heightFrac = h.coerceIn(0.08f, 1f - top)
                            )
                        }
                        activeSlotIndex = newIdx
                        isDrawingNewSlot = false
                    },
                    modifier = paneMod
                )
            }

            val controlsPane: @Composable (Modifier) -> Unit = { paneMod ->
                LazyColumn(
                    modifier = paneMod,
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Mode Switch
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Chế độ khung cá nhân", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedMode == CustomFrameMode.OVERLAY_ONLY,
                                        onClick = {
                                            selectedMode = CustomFrameMode.OVERLAY_ONLY
                                            isDrawingNewSlot = false
                                        },
                                        label = { Text("Overlay Mode (Khung phủ)") },
                                        modifier = Modifier.testTag("designer_mode_overlay")
                                    )
                                    FilterChip(
                                        selected = selectedMode == CustomFrameMode.CUSTOM_SLOTS,
                                        onClick = {
                                            selectedMode = CustomFrameMode.CUSTOM_SLOTS
                                            if (slots.isEmpty()) {
                                                slots = CustomSlotPresets.generateForCount(4, frameRatio)
                                            }
                                        },
                                        label = { Text("Custom Slots (${slots.size} vùng)") },
                                        modifier = Modifier.testTag("designer_mode_slots")
                                    )
                                }
                            }
                        }
                    }

                    if (selectedMode == CustomFrameMode.OVERLAY_ONLY) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Bố cục ảnh dưới lớp phủ PNG", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Giữ nguyên 100% độ trong suốt của khung gốc. Không tự suy đoán vùng ảnh từ alpha.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = overlayLayoutId == null,
                                                onClick = { overlayLayoutId = null },
                                                label = { Text("1 ảnh tự do") }
                                            )
                                        }
                                        items(allLayouts.filter { it.slots.size >= 2 }, key = { it.id }) { lay ->
                                            FilterChip(
                                                selected = overlayLayoutId == lay.id,
                                                onClick = { overlayLayoutId = lay.id },
                                                label = { Text("${lay.nameVi} (${lay.slots.size})") }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Presets & Add/Draw/Delete tools
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Tạo nhanh số lượng vùng ảnh", style = MaterialTheme.typography.titleSmall)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(listOf(1, 2, 3, 4, 6, 8)) { count ->
                                            FilterChip(
                                                selected = slots.size == count,
                                                onClick = {
                                                    val preset = activeSlot?.aspectPresetName?.let { SlotAspectPreset.fromName(it) }
                                                        ?: SlotAspectPreset.FREE
                                                    updateSlotsWithUndo {
                                                        CustomSlotPresets.generateForCount(count, frameRatio, preset)
                                                    }
                                                },
                                                label = { Text("$count vùng") },
                                                modifier = Modifier.testTag("preset_slot_count_$count")
                                            )
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val offset = (slots.size % 4) * 0.05f
                                                val newIdx = slots.size
                                                updateSlotsWithUndo { list ->
                                                    list + LayoutSlot(
                                                        index = newIdx,
                                                        leftFrac = (0.18f + offset).coerceIn(0.04f, 0.55f),
                                                        topFrac = (0.18f + offset).coerceIn(0.04f, 0.55f),
                                                        widthFrac = 0.42f,
                                                        heightFrac = 0.42f
                                                    )
                                                }
                                                activeSlotIndex = newIdx
                                                isDrawingNewSlot = false
                                            },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("designer_add_slot_btn")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Thêm vùng")
                                        }
                                        OutlinedButton(
                                            onClick = { isDrawingNewSlot = !isDrawingNewSlot },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("designer_draw_mode_btn")
                                        ) {
                                            Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isDrawingNewSlot) "Đang vẽ..." else "Vẽ trên khung")
                                        }
                                        if (slots.isNotEmpty()) {
                                            OutlinedButton(
                                                onClick = {
                                                    updateSlotsWithUndo { list ->
                                                        list.filterIndexed { idx, _ -> idx != safeActiveIdx }
                                                    }
                                                },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("designer_delete_slot_btn")
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Xóa #${safeActiveIdx + 1}")
                                            }
                                        }
                                    }

                                    if (slots.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(slots, key = { it.index }) { s ->
                                                FilterChip(
                                                    selected = safeActiveIdx == s.index,
                                                    onClick = { activeSlotIndex = s.index },
                                                    label = { Text("#${s.index + 1}") },
                                                    modifier = Modifier.testTag("slot_selector_chip_${s.index}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Selected Slot Precision Editor (Numeric X, Y, W, H + Aspect Ratio + Fit Mode + Shape)
                        if (activeSlot != null) {
                            item {
                                SelectedSlotInspectorCard(
                                    slot = activeSlot,
                                    frameAspectRatio = frameRatio,
                                    onUpdateSlot = { recordUndo, transform ->
                                        updateSingleSlot(safeActiveIdx, recordUndo, transform)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    canvasPane(Modifier.weight(1.05f).fillMaxHeight())
                    controlsPane(Modifier.weight(1.1f).fillMaxHeight())
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    canvasPane(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp, max = 330.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    controlsPane(Modifier.weight(1f).fillMaxWidth())
                }
            }
        }

        // Bottom Bar
        HorizontalDivider()
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Hủy", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        viewModel.savePersonalSlotConfiguration(
                            frameId = frame.id,
                            frameMode = selectedMode,
                            customSlots = if (selectedMode == CustomFrameMode.CUSTOM_SLOTS) slots else frame.customSlots,
                            overlayLayoutId = if (selectedMode == CustomFrameMode.OVERLAY_ONLY) overlayLayoutId else null,
                            navigateToStudio = false
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("slot_designer_save_config_button")
                ) {
                    Text("Lưu cấu hình", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = {
                        viewModel.savePersonalSlotConfiguration(
                            frameId = frame.id,
                            frameMode = selectedMode,
                            customSlots = if (selectedMode == CustomFrameMode.CUSTOM_SLOTS) slots else frame.customSlots,
                            overlayLayoutId = if (selectedMode == CustomFrameMode.OVERLAY_ONLY) overlayLayoutId else null,
                            navigateToStudio = true
                        )
                    },
                    modifier = Modifier
                        .weight(1.15f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("slot_designer_save_and_use_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Lưu và sử dụng", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedSlotInspectorCard(
    slot: LayoutSlot,
    frameAspectRatio: Float,
    onUpdateSlot: (Boolean, (LayoutSlot) -> LayoutSlot) -> Unit
) {
    val fmt: (Float) -> String = { v -> String.format(Locale.US, "%.2f", v) }
    var xText by remember(slot.index, slot.leftFrac) { mutableStateOf(fmt(slot.leftFrac)) }
    var yText by remember(slot.index, slot.topFrac) { mutableStateOf(fmt(slot.topFrac)) }
    var wText by remember(slot.index, slot.widthFrac) { mutableStateOf(fmt(slot.widthFrac)) }
    var hText by remember(slot.index, slot.heightFrac) { mutableStateOf(fmt(slot.heightFrac)) }

    val activeAspect = SlotAspectPreset.fromName(slot.aspectPresetName)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Vùng #${slot.index + 1} • Tọa độ chuẩn hóa (0.00 – 1.00)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            // Direct numeric inputs X, Y, W, H
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = xText,
                    onValueChange = { raw ->
                        xText = raw
                        raw.toFloatOrNull()?.let { v ->
                            onUpdateSlot(true) { s -> s.copy(leftFrac = v.coerceIn(0f, 1f - s.widthFrac)) }
                        }
                    },
                    label = { Text("X (0–1)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).testTag("slot_input_x")
                )
                OutlinedTextField(
                    value = yText,
                    onValueChange = { raw ->
                        yText = raw
                        raw.toFloatOrNull()?.let { v ->
                            onUpdateSlot(true) { s -> s.copy(topFrac = v.coerceIn(0f, 1f - s.heightFrac)) }
                        }
                    },
                    label = { Text("Y (0–1)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).testTag("slot_input_y")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = wText,
                    onValueChange = { raw ->
                        wText = raw
                        raw.toFloatOrNull()?.let { v ->
                            onUpdateSlot(true) { s ->
                                val preset = SlotAspectPreset.fromName(s.aspectPresetName)
                                CustomSlotPresets.enforceAspectRatio(
                                    s.copy(widthFrac = v.coerceIn(0.08f, 1f)),
                                    preset,
                                    frameAspectRatio
                                )
                            }
                        }
                    },
                    label = { Text("Rộng (0–1)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).testTag("slot_input_w")
                )
                OutlinedTextField(
                    value = hText,
                    onValueChange = { raw ->
                        hText = raw
                        raw.toFloatOrNull()?.let { v ->
                            onUpdateSlot(true) { s -> s.copy(heightFrac = v.coerceIn(0.08f, 1f), aspectPresetName = null) }
                        }
                    },
                    label = { Text("Cao (0–1)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).testTag("slot_input_h")
                )
            }

            // Fine Sliders synced with numeric inputs
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Di chuyển nhanh X / Y", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = slot.leftFrac,
                    onValueChange = { v -> onUpdateSlot(false) { it.copy(leftFrac = v) } },
                    valueRange = 0f..(1f - slot.widthFrac).coerceAtLeast(0.01f)
                )
                Slider(
                    value = slot.topFrac,
                    onValueChange = { v -> onUpdateSlot(false) { it.copy(topFrac = v) } },
                    valueRange = 0f..(1f - slot.heightFrac).coerceAtLeast(0.01f)
                )
            }

            Text("Tỷ lệ khung vùng ảnh:", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SlotAspectPreset.entries) { preset ->
                    FilterChip(
                        selected = activeAspect == preset,
                        onClick = {
                            onUpdateSlot(true) { s ->
                                CustomSlotPresets.enforceAspectRatio(s, preset, frameAspectRatio)
                            }
                        },
                        label = { Text(preset.labelVi) },
                        modifier = Modifier.testTag("aspect_chip_${preset.name.lowercase()}")
                    )
                }
            }

            Text("Chế độ vừa ảnh & Hình dáng:", style = MaterialTheme.typography.labelMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SlotFitMode.entries.forEach { fit ->
                    FilterChip(
                        selected = slot.fitMode == fit,
                        onClick = { onUpdateSlot(true) { it.copy(fitMode = fit) } },
                        label = { Text(fit.labelVi) }
                    )
                }
                SlotShapeType.entries.forEach { shape ->
                    FilterChip(
                        selected = slot.shapeType == shape,
                        onClick = { onUpdateSlot(true) { it.copy(shapeType = shape) } },
                        label = {
                            Text(
                                when (shape) {
                                    SlotShapeType.RECT -> "Chữ nhật"
                                    SlotShapeType.ARCH -> "Vòm"
                                    SlotShapeType.CIRCLE -> "Tròn"
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotDesignerCanvasPane(
    frameBitmap: Bitmap?,
    samplePhotoBitmap: Bitmap?,
    frameRatio: Float,
    mode: CustomFrameMode,
    slots: List<LayoutSlot>,
    activeSlotIndex: Int,
    isDrawingNewSlot: Boolean,
    onSelectSlot: (Int) -> Unit,
    onBeginDragTransaction: () -> Unit,
    onUpdateSlotDirect: (Int, LayoutSlot) -> Unit,
    onCommitDrawnSlot: (Float, Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var boxSize by remember { mutableStateOf(IntSize(1, 1)) }
    var drawStart by remember { mutableStateOf<Offset?>(null) }
    var drawEnd by remember { mutableStateOf<Offset?>(null) }

    val latestSlots by rememberUpdatedState(slots)
    val latestActive by rememberUpdatedState(activeSlotIndex)
    val latestIsDrawing by rememberUpdatedState(isDrawingNewSlot)
    val latestMode by rememberUpdatedState(mode)

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val pillPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(frameRatio.coerceIn(0.25f, 3.2f))
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .onSizeChanged { boxSize = it }
                    .pointerInput(mode) {
                        detectTapGestures { pos ->
                            if (latestMode != CustomFrameMode.CUSTOM_SLOTS) return@detectTapGestures
                            val nx = pos.x / boxSize.width.coerceAtLeast(1)
                            val ny = pos.y / boxSize.height.coerceAtLeast(1)
                            val hit = latestSlots.lastOrNull { s ->
                                nx in s.leftFrac..(s.leftFrac + s.widthFrac) &&
                                    ny in s.topFrac..(s.topFrac + s.heightFrac)
                            }
                            if (hit != null) onSelectSlot(hit.index)
                        }
                    }
                    .pointerInput(mode, frameRatio) {
                        var activeHandle = CornerHandle.NONE
                        var draggingIdx = latestActive
                        detectDragGestures(
                            onDragStart = { start ->
                                if (latestMode != CustomFrameMode.CUSTOM_SLOTS) return@detectDragGestures
                                val wPx = boxSize.width.coerceAtLeast(1).toFloat()
                                val hPx = boxSize.height.coerceAtLeast(1).toFloat()
                                val nx = (start.x / wPx).coerceIn(0f, 1f)
                                val ny = (start.y / hPx).coerceIn(0f, 1f)

                                if (latestIsDrawing) {
                                    drawStart = Offset(nx, ny)
                                    drawEnd = Offset(nx, ny)
                                    activeHandle = CornerHandle.NONE
                                    return@detectDragGestures
                                }

                                val handleThresholdPx = 32.dp.toPx()
                                val cur = latestSlots.getOrNull(latestActive)
                                activeHandle = if (cur != null) {
                                    val l = cur.leftFrac * wPx
                                    val t = cur.topFrac * hPx
                                    val r = (cur.leftFrac + cur.widthFrac) * wPx
                                    val b = (cur.topFrac + cur.heightFrac) * hPx
                                    when {
                                        hypot(start.x - l, start.y - t) <= handleThresholdPx -> CornerHandle.TL
                                        hypot(start.x - r, start.y - t) <= handleThresholdPx -> CornerHandle.TR
                                        hypot(start.x - l, start.y - b) <= handleThresholdPx -> CornerHandle.BL
                                        hypot(start.x - r, start.y - b) <= handleThresholdPx -> CornerHandle.BR
                                        else -> CornerHandle.MOVE
                                    }
                                } else CornerHandle.NONE

                                if (activeHandle == CornerHandle.MOVE) {
                                    val hit = latestSlots.lastOrNull { s ->
                                        nx in s.leftFrac..(s.leftFrac + s.widthFrac) &&
                                            ny in s.topFrac..(s.topFrac + s.heightFrac)
                                    }
                                    if (hit != null) {
                                        draggingIdx = hit.index
                                        onSelectSlot(hit.index)
                                    } else {
                                        activeHandle = CornerHandle.NONE
                                    }
                                } else {
                                    draggingIdx = latestActive
                                }
                                if (activeHandle != CornerHandle.NONE) {
                                    onBeginDragTransaction()
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (latestMode != CustomFrameMode.CUSTOM_SLOTS) return@detectDragGestures
                                change.consume()
                                val wPx = boxSize.width.coerceAtLeast(1).toFloat()
                                val hPx = boxSize.height.coerceAtLeast(1).toFloat()
                                val dx = dragAmount.x / wPx
                                val dy = dragAmount.y / hPx

                                if (latestIsDrawing) {
                                    drawEnd = Offset(
                                        x = (change.position.x / wPx).coerceIn(0f, 1f),
                                        y = (change.position.y / hPx).coerceIn(0f, 1f)
                                    )
                                    return@detectDragGestures
                                }

                                val s = latestSlots.getOrNull(draggingIdx) ?: return@detectDragGestures
                                val minSize = 0.08f
                                val preset = SlotAspectPreset.fromName(s.aspectPresetName)
                                val updated: LayoutSlot = when (activeHandle) {
                                    CornerHandle.NONE -> s
                                    CornerHandle.MOVE -> s.copy(
                                        leftFrac = (s.leftFrac + dx).coerceIn(0f, (1f - s.widthFrac).coerceAtLeast(0f)),
                                        topFrac = (s.topFrac + dy).coerceIn(0f, (1f - s.heightFrac).coerceAtLeast(0f))
                                    )
                                    CornerHandle.BR -> {
                                        val nextW = (s.widthFrac + dx).coerceIn(minSize, 1f - s.leftFrac)
                                        val nextH = (s.heightFrac + dy).coerceIn(minSize, 1f - s.topFrac)
                                        CustomSlotPresets.enforceAspectRatio(
                                            s.copy(widthFrac = nextW, heightFrac = nextH),
                                            preset,
                                            frameRatio
                                        )
                                    }
                                    CornerHandle.TL -> {
                                        val right = s.leftFrac + s.widthFrac
                                        val bottom = s.topFrac + s.heightFrac
                                        val newL = (s.leftFrac + dx).coerceIn(0f, right - minSize)
                                        val newT = (s.topFrac + dy).coerceIn(0f, bottom - minSize)
                                        CustomSlotPresets.enforceAspectRatio(
                                            s.copy(
                                                leftFrac = newL,
                                                topFrac = newT,
                                                widthFrac = right - newL,
                                                heightFrac = bottom - newT
                                            ),
                                            preset,
                                            frameRatio
                                        )
                                    }
                                    CornerHandle.TR -> {
                                        val bottom = s.topFrac + s.heightFrac
                                        val newT = (s.topFrac + dy).coerceIn(0f, bottom - minSize)
                                        val newW = (s.widthFrac + dx).coerceIn(minSize, 1f - s.leftFrac)
                                        CustomSlotPresets.enforceAspectRatio(
                                            s.copy(topFrac = newT, widthFrac = newW, heightFrac = bottom - newT),
                                            preset,
                                            frameRatio
                                        )
                                    }
                                    CornerHandle.BL -> {
                                        val right = s.leftFrac + s.widthFrac
                                        val newL = (s.leftFrac + dx).coerceIn(0f, right - minSize)
                                        val newH = (s.heightFrac + dy).coerceIn(minSize, 1f - s.topFrac)
                                        CustomSlotPresets.enforceAspectRatio(
                                            s.copy(leftFrac = newL, widthFrac = right - newL, heightFrac = newH),
                                            preset,
                                            frameRatio
                                        )
                                    }
                                }
                                onUpdateSlotDirect(draggingIdx, updated)
                            },
                            onDragEnd = {
                                if (latestIsDrawing) {
                                    val s = drawStart
                                    val e = drawEnd
                                    drawStart = null
                                    drawEnd = null
                                    if (s != null && e != null) {
                                        val left = min(s.x, e.x)
                                        val top = min(s.y, e.y)
                                        val rw = abs(e.x - s.x)
                                        val rh = abs(e.y - s.y)
                                        if (rw >= 0.06f && rh >= 0.06f) {
                                            onCommitDrawnSlot(left, top, rw, rh)
                                        }
                                    }
                                }
                                activeHandle = CornerHandle.NONE
                            },
                            onDragCancel = {
                                drawStart = null
                                drawEnd = null
                                activeHandle = CornerHandle.NONE
                            }
                        )
                    }
            ) {
                AlphaCheckerboard(modifier = Modifier.fillMaxSize())

                if (samplePhotoBitmap != null && mode == CustomFrameMode.OVERLAY_ONLY && slots.isEmpty()) {
                    Image(
                        bitmap = samplePhotoBitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (frameBitmap != null) {
                    Image(
                        bitmap = frameBitmap.asImageBitmap(),
                        contentDescription = "Khung gốc",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Slot overlays with sample tint, corner resize handles & numbered badges
                Canvas(modifier = Modifier.fillMaxSize()) {
                    slots.forEach { s ->
                        val isSel = mode == CustomFrameMode.CUSTOM_SLOTS && s.index == activeSlotIndex
                        val left = s.leftFrac * size.width
                        val top = s.topFrac * size.height
                        val rw = s.widthFrac * size.width
                        val rh = s.heightFrac * size.height

                        drawRoundRect(
                            color = if (samplePhotoBitmap != null) {
                                if (isSel) Color(0x44F5B749) else Color(0x333FE0A8)
                            } else {
                                Color(0x28FFFFFF)
                            },
                            topLeft = Offset(left, top),
                            size = Size(rw, rh),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = if (isSel) Color(0xFFF5B749) else Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(left, top),
                            size = Size(rw, rh),
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(width = if (isSel) 4f else 2f)
                        )

                        // Numbered badge pill (#1, #2, ...)
                        pillPaint.color = if (isSel) 0xFFF5B749.toInt() else 0xEE1A1826.toInt()
                        labelPaint.color = if (isSel) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                        labelPaint.textSize = max(18f, min(size.width, size.height) * 0.042f)
                        val badgeW = labelPaint.textSize * 1.9f
                        val badgeH = labelPaint.textSize * 1.35f
                        val bx = (left + 6f).coerceAtMost(size.width - badgeW - 4f)
                        val by = (top + 6f).coerceAtMost(size.height - badgeH - 4f)
                        drawContext.canvas.nativeCanvas.drawRoundRect(
                            RectF(bx, by, bx + badgeW, by + badgeH),
                            10f,
                            10f,
                            pillPaint
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            "#${s.index + 1}",
                            bx + badgeW * 0.5f,
                            by + badgeH * 0.72f,
                            labelPaint
                        )

                        // 4 Corner Resize Handles for active slot
                        if (isSel) {
                            val handleR = 8.dp.toPx()
                            val corners = listOf(
                                Offset(left, top),
                                Offset(left + rw, top),
                                Offset(left, top + rh),
                                Offset(left + rw, top + rh)
                            )
                            corners.forEach { pt ->
                                drawCircle(color = Color(0xFF1A1826), radius = handleR + 2f, center = pt)
                                drawCircle(color = Color(0xFFF5B749), radius = handleR, center = pt)
                            }
                        }
                    }

                    val ds = drawStart
                    val de = drawEnd
                    if (ds != null && de != null) {
                        val l = min(ds.x, de.x) * size.width
                        val t = min(ds.y, de.y) * size.height
                        val rw = abs(de.x - ds.x) * size.width
                        val rh = abs(de.y - ds.y) * size.height
                        drawRect(color = Color(0x443FE0A8), topLeft = Offset(l, t), size = Size(rw, rh))
                        drawRect(color = Color(0xFF3FE0A8), topLeft = Offset(l, t), size = Size(rw, rh), style = Stroke(width = 3.5f))
                    }
                }
            }
        }
    }
}
