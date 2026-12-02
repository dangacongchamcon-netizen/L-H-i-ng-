package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.domain.model.CustomElementType
import com.example.domain.model.CustomFrameDesign
import com.example.domain.model.CustomFrameElement
import com.example.engine.FrameCanvasRenderer
import com.example.ui.viewmodel.PhotoboothViewModel
import java.util.UUID
import kotlin.math.abs

@Composable
fun FrameDesignerScreen(
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var design by remember {
        mutableStateOf(
            CustomFrameDesign(
                id = "custom_${UUID.randomUUID().toString().take(6)}",
                name = "Khung Sự Kiện Riêng",
                transparentBackground = false,
                backgroundHex = 0xFF1A1826L,
                borderHex = 0xFFF5B749L,
                borderWidthDp = 8f,
                elements = listOf(
                    CustomFrameElement(
                        id = "el_title",
                        type = CustomElementType.TEXT,
                        text = "VIP EVENT 2026",
                        normX = 0.5f,
                        normY = 0.08f,
                        colorHex = 0xFFF5B749L,
                        fontSizeSp = 24f
                    )
                )
            )
        )
    }
    var selectedElementId by remember { mutableStateOf<String?>("el_title") }
    var newTextInput by remember { mutableStateOf("THANK YOU!") }
    var showImportJsonDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var canvasPx by remember { mutableStateOf(IntSize(1, 1)) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                val el = CustomFrameElement(
                    id = "el_${UUID.randomUUID().toString().take(6)}",
                    type = CustomElementType.LOGO_IMAGE,
                    imageUri = it.toString(),
                    normX = 0.5f,
                    normY = 0.90f,
                    widthFrac = 0.28f,
                    heightFrac = 0.14f
                )
                design = design.copy(elements = design.elements + el)
                selectedElementId = el.id
            }
        }
    )

    if (showImportJsonDialog) {
        AlertDialog(
            onDismissRequest = { showImportJsonDialog = false },
            title = { Text("Nhập mẫu khung JSON") },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    label = { Text("Dán nội dung JSON mẫu khung") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.importCustomFrameJson(importJsonText)
                    showImportJsonDialog = false
                }) { Text("Nhập mẫu") }
            },
            dismissButton = {
                TextButton(onClick = { showImportJsonDialog = false }) { Text("Hủy") }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (onClose != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("frame_designer_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại Kho khung"
                            )
                        }
                        Text(
                            text = "Tự thiết kế khung ảnh",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng trình thiết kế khung"
                        )
                    }
                }
            }
        }
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 760.dp
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DesignerCanvasCard(
                    design = design,
                    onSelectElement = { selectedElementId = it },
                    onDragElement = { dx, dy ->
                        val id = selectedElementId ?: return@DesignerCanvasCard
                        design = design.copy(
                            elements = design.elements.map { el ->
                                if (el.id == id) {
                                    el.copy(
                                        normX = (el.normX + dx).coerceIn(0.05f, 0.95f),
                                        normY = (el.normY + dy).coerceIn(0.05f, 0.95f)
                                    )
                                } else el
                            }
                        )
                    },
                    onSizeChanged = { canvasPx = it },
                    canvasPx = canvasPx,
                    context = context,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                DesignerToolboxCard(
                    design = design,
                    onDesignChange = { design = it },
                    selectedElementId = selectedElementId,
                    onSelectElement = { selectedElementId = it },
                    newTextInput = newTextInput,
                    onNewTextChange = { newTextInput = it },
                    onPickLogo = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onSaveFrame = { viewModel.saveCustomFrameDesign(design) },
                    onNewFrame = {
                        design = CustomFrameDesign(
                            id = "custom_${UUID.randomUUID().toString().take(6)}",
                            name = "Khung Mới ${UUID.randomUUID().toString().take(3).uppercase()}",
                            transparentBackground = false,
                            backgroundHex = 0xFF1A1826L,
                            borderHex = 0xFFF5B749L,
                            borderWidthDp = 8f
                        )
                        selectedElementId = null
                    },
                    onExportJson = { viewModel.exportCustomFrameJson(design) },
                    onOpenImportJson = { showImportJsonDialog = true },
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DesignerCanvasCard(
                    design = design,
                    onSelectElement = { selectedElementId = it },
                    onDragElement = { dx, dy ->
                        val id = selectedElementId ?: return@DesignerCanvasCard
                        design = design.copy(
                            elements = design.elements.map { el ->
                                if (el.id == id) {
                                    el.copy(
                                        normX = (el.normX + dx).coerceIn(0.05f, 0.95f),
                                        normY = (el.normY + dy).coerceIn(0.05f, 0.95f)
                                    )
                                } else el
                            }
                        )
                    },
                    onSizeChanged = { canvasPx = it },
                    canvasPx = canvasPx,
                    context = context,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f)
                )
                DesignerToolboxCard(
                    design = design,
                    onDesignChange = { design = it },
                    selectedElementId = selectedElementId,
                    onSelectElement = { selectedElementId = it },
                    newTextInput = newTextInput,
                    onNewTextChange = { newTextInput = it },
                    onPickLogo = {
                        logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onSaveFrame = { viewModel.saveCustomFrameDesign(design) },
                    onNewFrame = {
                        design = CustomFrameDesign(
                            id = "custom_${UUID.randomUUID().toString().take(6)}",
                            name = "Khung Mới ${UUID.randomUUID().toString().take(3).uppercase()}",
                            transparentBackground = false,
                            backgroundHex = 0xFF1A1826L,
                            borderHex = 0xFFF5B749L,
                            borderWidthDp = 8f
                        )
                        selectedElementId = null
                    },
                    onExportJson = { viewModel.exportCustomFrameJson(design) },
                    onOpenImportJson = { showImportJsonDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f)
                )
            }
        }
    }
    }
}

@Composable
private fun DesignerCanvasCard(
    design: CustomFrameDesign,
    onSelectElement: (String?) -> Unit,
    onDragElement: (Float, Float) -> Unit,
    onSizeChanged: (IntSize) -> Unit,
    canvasPx: IntSize,
    context: android.content.Context,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(design.widthPx.toFloat() / design.heightPx.coerceAtLeast(1))
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (design.transparentBackground) Color(0xFF2B2B2B) else Color.Transparent)
                    .onSizeChanged(onSizeChanged)
                    .pointerInput(design.elements) {
                        detectDragGestures(
                            onDragStart = { start ->
                                val nx = start.x / canvasPx.width.coerceAtLeast(1)
                                val ny = start.y / canvasPx.height.coerceAtLeast(1)
                                val hit = design.elements.minByOrNull { abs(it.normX - nx) + abs(it.normY - ny) }
                                if (hit != null && abs(hit.normX - nx) < 0.22f && abs(hit.normY - ny) < 0.22f) {
                                    onSelectElement(hit.id)
                                }
                            },
                            onDrag = { change, drag ->
                                change.consume()
                                onDragElement(
                                    drag.x / canvasPx.width.coerceAtLeast(1),
                                    drag.y / canvasPx.height.coerceAtLeast(1)
                                )
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        FrameCanvasRenderer.renderCustomFrameDesign(
                            canvas = canvas.nativeCanvas,
                            width = size.width,
                            height = size.height,
                            design = design,
                            context = context
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesignerToolboxCard(
    design: CustomFrameDesign,
    onDesignChange: (CustomFrameDesign) -> Unit,
    selectedElementId: String?,
    onSelectElement: (String?) -> Unit,
    newTextInput: String,
    onNewTextChange: (String) -> Unit,
    onPickLogo: () -> Unit,
    onSaveFrame: () -> Unit,
    onNewFrame: () -> Unit,
    onExportJson: () -> Unit,
    onOpenImportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedElement = design.elements.find { it.id == selectedElementId }
    val paletteColors = listOf(0xFF1A1826L, 0xFFFFFFFFL, 0xFFFFF0F3L, 0xFFF5B749L, 0xFFFF5C77L, 0xFF3FE0A8L, 0xFF4CC9F0L, 0xFF9E1946L)

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Trình thiết kế khung kéo-thả", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = design.name,
                    onValueChange = { onDesignChange(design.copy(name = it)) },
                    label = { Text("Tên mẫu khung") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nền trong suốt (PNG Overlay)")
                    Switch(
                        checked = design.transparentBackground,
                        onCheckedChange = { onDesignChange(design.copy(transparentBackground = it)) }
                    )
                }

                Text("Kích thước khung xuất (px)", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val sizes = listOf(
                        "10×15 (1200×1800)" to (1200 to 1800),
                        "5×15 Dải (600×1800)" to (600 to 1800),
                        "Vuông (1500×1500)" to (1500 to 1500),
                        "A4 (1654×2339)" to (1654 to 2339)
                    )
                    items(sizes) { (label, dims) ->
                        FilterChip(
                            selected = design.widthPx == dims.first && design.heightPx == dims.second,
                            onClick = { onDesignChange(design.copy(widthPx = dims.first, heightPx = dims.second)) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            item {
                Text("Màu nền & Màu viền", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(paletteColors) { hex ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(hex))
                                .border(2.dp, if (design.backgroundHex == hex) MaterialTheme.colorScheme.primary else Color.Gray, RoundedCornerShape(8.dp))
                                .clickable { onDesignChange(design.copy(backgroundHex = hex, transparentBackground = false)) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(paletteColors) { hex ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(hex))
                                .border(2.dp, if (design.borderHex == hex) Color.White else Color.Gray, RoundedCornerShape(50))
                                .clickable { onDesignChange(design.copy(borderHex = hex)) }
                        )
                    }
                }
                Slider(
                    value = design.borderWidthDp,
                    onValueChange = { onDesignChange(design.copy(borderWidthDp = it)) },
                    valueRange = 0f..24f
                )
            }

            item {
                Text("Thêm thành phần lên khung", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTextInput,
                        onValueChange = onNewTextChange,
                        label = { Text("Chữ mới") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        val el = CustomFrameElement(
                            id = "el_${UUID.randomUUID().toString().take(6)}",
                            type = CustomElementType.TEXT,
                            text = newTextInput.ifBlank { "STUDIO" },
                            colorHex = design.borderHex
                        )
                        onDesignChange(design.copy(elements = design.elements + el))
                        onSelectElement(el.id)
                    }) {
                        Icon(Icons.Filled.TextFields, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Chèn chữ")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onPickLogo) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Chèn Logo")
                    }
                    OutlinedButton(onClick = {
                        val el = CustomFrameElement(
                            id = "el_${UUID.randomUUID().toString().take(6)}",
                            type = CustomElementType.SHAPE_CIRCLE,
                            colorHex = design.borderHex
                        )
                        onDesignChange(design.copy(elements = design.elements + el))
                        onSelectElement(el.id)
                    }) {
                        Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Hình tròn")
                    }
                    OutlinedButton(onClick = {
                        val el = CustomFrameElement(
                            id = "el_${UUID.randomUUID().toString().take(6)}",
                            type = CustomElementType.SHAPE_RECT,
                            colorHex = design.borderHex
                        )
                        onDesignChange(design.copy(elements = design.elements + el))
                        onSelectElement(el.id)
                    }) {
                        Text("Khối chữ nhật")
                    }
                }
            }

            if (selectedElement != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sửa thành phần đang chọn", style = MaterialTheme.typography.labelLarge)
                                IconButton(onClick = {
                                    onDesignChange(design.copy(elements = design.elements.filterNot { it.id == selectedElement.id }))
                                    onSelectElement(null)
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Xóa thành phần")
                                }
                            }
                            Text("Xoay: ${selectedElement.rotationDeg.toInt()}°", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = selectedElement.rotationDeg,
                                onValueChange = { r ->
                                    onDesignChange(design.copy(elements = design.elements.map {
                                        if (it.id == selectedElement.id) it.copy(rotationDeg = r) else it
                                    }))
                                },
                                valueRange = -180f..180f
                            )
                            Text("Kích thước", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = selectedElement.widthFrac,
                                onValueChange = { s ->
                                    onDesignChange(design.copy(elements = design.elements.map {
                                        if (it.id == selectedElement.id) it.copy(widthFrac = s, fontSizeSp = 12f + s * 40f) else it
                                    }))
                                },
                                valueRange = 0.08f..0.75f
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSaveFrame,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_custom_frame_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Lưu vào Thư viện")
                    }
                    OutlinedButton(onClick = onNewFrame) {
                        Text("+ Tạo mới")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Xuất JSON")
                    }
                    OutlinedButton(onClick = onOpenImportJson, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Nhập JSON")
                    }
                }
            }
        }
    }
}
