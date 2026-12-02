package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.catalog.LayoutCatalog
import com.example.data.local.PhotoboothRepository
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.CustomSlotPresets
import com.example.domain.model.FrameCategory
import com.example.domain.model.PersonalOverlayFrame
import com.example.domain.model.PngAlphaType
import com.example.domain.model.SlotAdjustment
import com.example.engine.CustomFrameRenderer
import com.example.engine.PngInspectionResult
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalFrameUploadScreen(
    viewModel: PhotoboothViewModel,
    onSaved: (PersonalOverlayFrame) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onClose)

    var pickedPngUri by remember { mutableStateOf<Uri?>(null) }
    var inspectionReport by remember { mutableStateOf<PhotoboothRepository.PersonalPngInspectionReport?>(null) }
    var pngPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isInspecting by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var testPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var compositePreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(FrameCategory.ARTISTIC) }
    var selectedFrameMode by remember { mutableStateOf(CustomFrameMode.OVERLAY_ONLY) }
    var initialSlotCount by remember { mutableStateOf(4) }
    var selectedOverlayLayoutId by remember { mutableStateOf<String?>(null) }

    // Preview viewport zoom (visual zoom only — never alters export dimensions)
    var previewZoom by remember { mutableFloatStateOf(1f) }
    // Underlying test photo adjustment (locked PNG overlay stays on top untouched)
    var testPhotoAdj by remember { mutableStateOf(SlotAdjustment(slotIndex = 0)) }
    var showTestPhotoAdjustments by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        testPhotoBitmap = withContext(Dispatchers.IO) {
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.img_studio_sample_portrait_1796086808672
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pngPreviewBitmap?.recycle()
            compositePreviewBitmap?.recycle()
        }
    }

    val pngPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            pickedPngUri = uri
            previewZoom = 1f
            testPhotoAdj = SlotAdjustment(0)
            scope.launch {
                isInspecting = true
                val report = viewModel.inspectCustomFrameUri(uri)
                inspectionReport = report
                if (report.inspection.isValid) {
                    if (nameInput.isBlank() && !report.suggestedName.isNullOrBlank()) {
                        nameInput = report.suggestedName
                    } else if (nameInput.isBlank()) {
                        nameInput = "Khung Cá Nhân ${report.inspection.format}"
                    }
                    if (!report.inspection.hasAlphaChannel) {
                        selectedFrameMode = CustomFrameMode.CUSTOM_SLOTS
                    }
                    val decodedPng = withContext(Dispatchers.IO) {
                        decodeSampledPngFromUri(context, uri, 1200)
                    }
                    pngPreviewBitmap?.recycle()
                    pngPreviewBitmap = decodedPng
                } else {
                    pngPreviewBitmap?.recycle()
                    pngPreviewBitmap = null
                }
                isInspecting = false
            }
        }
    )

    val testPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    decodeSampledPngFromUri(context, uri, 1200)
                }
                if (bmp != null) {
                    testPhotoBitmap = bmp
                    testPhotoAdj = SlotAdjustment(0)
                }
            }
        }
    )

    // Re-render live preview using exact unified CustomFrameRenderer.renderOverlayComposite pipeline
    LaunchedEffect(pngPreviewBitmap, testPhotoBitmap, testPhotoAdj, inspectionReport) {
        val frameBmp = pngPreviewBitmap
        val info = inspectionReport?.inspection
        if (frameBmp == null || info == null || !info.isValid) {
            compositePreviewBitmap = null
            return@LaunchedEffect
        }
        val rendered = withContext(Dispatchers.Default) {
            val ratio = (info.width.toFloat() / info.height.coerceAtLeast(1).toFloat()).coerceIn(0.15f, 6.0f)
            val longEdge = 960
            val outW: Int
            val outH: Int
            if (ratio >= 1f) {
                outW = longEdge
                outH = (longEdge / ratio).toInt().coerceAtLeast(100)
            } else {
                outH = longEdge
                outW = (longEdge * ratio).toInt().coerceAtLeast(100)
            }
            CustomFrameRenderer.renderOverlayComposite(
                frameBitmap = frameBmp,
                photoBitmap = testPhotoBitmap,
                photoAdjustment = testPhotoAdj,
                outputWidth = outW,
                outputHeight = outH
            )
        }
        compositePreviewBitmap = rendered
    }

    val inspection = inspectionReport?.inspection
    val duplicateOf = inspectionReport?.duplicateOf
    val canSave = pickedPngUri != null &&
        inspection?.isValid == true &&
        duplicateOf == null &&
        nameInput.trim().length >= 2 &&
        !isInspecting &&
        !isSaving

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("personal_upload_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                    Text(
                        text = "Tải khung cá nhân",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (selectedFrameMode == CustomFrameMode.OVERLAY_ONLY) "OVERLAY" else "CUSTOM SLOTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Scrollable Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Pick PNG/JPG/WebP Button Row
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { pngPicker.launch(arrayOf("image/png", "image/jpeg", "image/webp")) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pick_png_overlay_button")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedPngUri == null) "Chọn PNG / JPG / WebP" else "Đổi ảnh khung", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            testPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("change_test_photo_button")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Thay ảnh thử", maxLines = 1)
                    }
                }
            }

            // 2. Large Preview Area with Alpha Checkerboard + Underlying Test Photo + Preview Zoom
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Xem trước lớp phủ PNG",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { previewZoom = (previewZoom - 0.25f).coerceIn(0.5f, 3.0f) },
                                    modifier = Modifier.testTag("preview_zoom_out_button")
                                ) {
                                    Icon(Icons.Filled.ZoomOut, contentDescription = "Thu nhỏ preview")
                                }
                                TextButton(
                                    onClick = { previewZoom = 1f },
                                    modifier = Modifier.testTag("preview_zoom_reset_button")
                                ) {
                                    Text("${(previewZoom * 100).toInt()}%")
                                }
                                IconButton(
                                    onClick = { previewZoom = (previewZoom + 0.25f).coerceIn(0.5f, 3.0f) },
                                    modifier = Modifier.testTag("preview_zoom_in_button")
                                ) {
                                    Icon(Icons.Filled.ZoomIn, contentDescription = "Phóng to preview")
                                }
                            }
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 280.dp, max = 420.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clipToBounds()
                                .background(Color(0xFF14131D)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = compositePreviewBitmap
                            if (isInspecting) {
                                CircularProgressIndicator()
                            } else if (bmp != null && inspection != null && inspection.isValid) {
                                val origRatio = (inspection.width.toFloat() / inspection.height.coerceAtLeast(1).toFloat())
                                    .coerceIn(0.2f, 4.5f)
                                Box(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .aspectRatio(origRatio)
                                        .graphicsLayer(
                                            scaleX = previewZoom,
                                            scaleY = previewZoom
                                        )
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                val wPx = max(size.width, 1).toFloat()
                                                val hPx = max(size.height, 1).toFloat()
                                                testPhotoAdj = testPhotoAdj.copy(
                                                    slotOffsetX = (testPhotoAdj.slotOffsetX + dragAmount.x / wPx).coerceIn(-0.8f, 0.8f),
                                                    slotOffsetY = (testPhotoAdj.slotOffsetY + dragAmount.y / hPx).coerceIn(-0.8f, 0.8f)
                                                )
                                            }
                                        }
                                ) {
                                    // Alpha Checkerboard Pattern
                                    AlphaCheckerboard(modifier = Modifier.fillMaxSize())

                                    // Composite Preview (Layer 1 bg -> Layer 2 photo+adjustments -> Layer 3 PNG 1:1)
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Preview khung phủ PNG",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                // Empty / Invalid placeholder with checkerboard hint
                                AlphaCheckerboard(modifier = Modifier.fillMaxSize())
                                Surface(
                                    color = Color(0xCC161522),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (inspection != null && !inspection.isValid) Icons.Filled.ErrorOutline else Icons.Filled.Layers,
                                            contentDescription = null,
                                            tint = if (inspection != null && !inspection.isValid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = if (inspection != null && !inspection.isValid) {
                                                inspection.errorMessage ?: "Tệp PNG không hợp lệ"
                                            } else {
                                                "Chọn tệp PNG trong suốt để xem trước trên ảnh thử & nền caro alpha"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        if (inspection?.isValid == true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kéo ảnh thử bên dưới khung PNG • Khung PNG giữ cố định",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { showTestPhotoAdjustments = !showTestPhotoAdjustments }) {
                                    Text(if (showTestPhotoAdjustments) "Thu gọn" else "Chỉnh ảnh thử")
                                }
                            }

                            if (showTestPhotoAdjustments) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "Scale ảnh thử (${String.format(Locale.US, "%.2f", testPhotoAdj.scale)}×)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Slider(
                                        value = testPhotoAdj.scale,
                                        onValueChange = { v -> testPhotoAdj = testPhotoAdj.copy(scale = v) },
                                        valueRange = 0.4f..2.5f
                                    )
                                    val cropMargin = testPhotoAdj.cropLeft
                                    Text(
                                        "Crop ảnh thử (${(cropMargin * 100).toInt()}%)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Slider(
                                        value = cropMargin,
                                        onValueChange = { m ->
                                            val safe = m.coerceIn(0f, 0.35f)
                                            testPhotoAdj = testPhotoAdj.copy(
                                                cropLeft = safe,
                                                cropTop = safe,
                                                cropRight = 1f - safe,
                                                cropBottom = 1f - safe
                                            )
                                        },
                                        valueRange = 0f..0.35f
                                    )
                                    OutlinedButton(onClick = { testPhotoAdj = SlotAdjustment(0) }) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Đặt lại ảnh thử")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Inspection / Validation / Duplicate Status Card
            if (inspection != null) {
                item {
                    PngInspectionStatusCard(
                        inspection = inspection,
                        duplicateOf = duplicateOf
                    )
                }
            }

            // 4. Overlay Only Mode Card + Metadata Form
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Chọn chế độ sử dụng khung:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedFrameMode == CustomFrameMode.OVERLAY_ONLY,
                                onClick = { selectedFrameMode = CustomFrameMode.OVERLAY_ONLY },
                                label = { Text("Overlay Mode (Khung phủ)") },
                                modifier = Modifier.testTag("upload_mode_overlay_chip")
                            )
                            FilterChip(
                                selected = selectedFrameMode == CustomFrameMode.CUSTOM_SLOTS,
                                onClick = { selectedFrameMode = CustomFrameMode.CUSTOM_SLOTS },
                                label = { Text("Custom Slots (Tạo vùng ảnh)") },
                                modifier = Modifier.testTag("upload_mode_slots_chip")
                            )
                        }

                        if (selectedFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
                            Text("Số vùng ảnh khởi tạo:", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(1, 2, 3, 4, 6, 8)) { cnt ->
                                    FilterChip(
                                        selected = initialSlotCount == cnt,
                                        onClick = { initialSlotCount = cnt },
                                        label = { Text("$cnt vùng") }
                                    )
                                }
                            }
                        } else {
                            Text("Bố cục ảnh dưới lớp phủ (tùy chọn):", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedOverlayLayoutId == null,
                                        onClick = { selectedOverlayLayoutId = null },
                                        label = { Text("1 ảnh tự do") }
                                    )
                                }
                                items(LayoutCatalog.allLayouts.filter { it.slots.size >= 2 }) { lay ->
                                    FilterChip(
                                        selected = selectedOverlayLayoutId == lay.id,
                                        onClick = { selectedOverlayLayoutId = lay.id },
                                        label = { Text("${lay.nameVi} (${lay.slots.size})") }
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (selectedFrameMode == CustomFrameMode.OVERLAY_ONLY) {
                                        "Chế độ: Overlay Mode (Giữ alpha 100%)"
                                    } else {
                                        "Chế độ: Custom Slots ($initialSlotCount vùng độc lập)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (selectedFrameMode == CustomFrameMode.OVERLAY_ONLY) {
                                        "• Ảnh đặt bên dưới khung PNG, giữ nguyên alpha trong suốt.\n• Không tự suy đoán vùng ảnh từ độ trong suốt."
                                    } else {
                                        "• Tự thiết kế số lượng, vị trí X/Y, tỷ lệ và thay từng ảnh riêng biệt.\n• Tệp khung gốc giữ nguyên 100%, lưu riêng tư trên máy."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Tên khung") },
                            placeholder = { Text("Ví dụ: Khung Hoa Cưới PNG") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_upload_name_input")
                        )

                        OutlinedTextField(
                            value = descriptionInput,
                            onValueChange = { descriptionInput = it },
                            label = { Text("Mô tả ngắn (tùy chọn)") },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_upload_desc_input")
                        )

                        Text("Danh mục:", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FrameCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.labelVi, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Save / Cancel Bar (never overflows)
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
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("personal_upload_cancel_button")
                ) {
                    Text("Hủy", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val uri = pickedPngUri ?: return@OutlinedButton
                        val info = inspectionReport?.inspection
                        val frameRatio = if (info != null && info.width > 0 && info.height > 0) {
                            info.width.toFloat() / info.height.toFloat()
                        } else 2f / 3f
                        val generatedSlots = CustomSlotPresets.generateForCount(initialSlotCount, frameRatio)
                        isSaving = true
                        viewModel.saveCustomPersonalFrame(
                            uri = uri,
                            name = nameInput,
                            description = descriptionInput,
                            category = selectedCategory,
                            frameMode = CustomFrameMode.CUSTOM_SLOTS,
                            customSlots = generatedSlots,
                            overlayLayoutId = null,
                            openSlotDesignerAfterSave = true
                        ) { res ->
                            isSaving = false
                            if (res is PhotoboothRepository.SavePersonalFrameResult.Duplicate) {
                                inspectionReport = inspectionReport?.copy(duplicateOf = res.existingFrame)
                            }
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("personal_upload_design_slots_button")
                ) {
                    Text("Thiết kế vùng ảnh", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = {
                        val uri = pickedPngUri ?: return@Button
                        val info = inspectionReport?.inspection
                        val frameRatio = if (info != null && info.width > 0 && info.height > 0) {
                            info.width.toFloat() / info.height.toFloat()
                        } else 2f / 3f
                        val initialSlots = if (selectedFrameMode == CustomFrameMode.CUSTOM_SLOTS) {
                            CustomSlotPresets.generateForCount(initialSlotCount, frameRatio)
                        } else emptyList()
                        isSaving = true
                        viewModel.saveCustomPersonalFrame(
                            uri = uri,
                            name = nameInput,
                            description = descriptionInput,
                            category = selectedCategory,
                            frameMode = selectedFrameMode,
                            customSlots = initialSlots,
                            overlayLayoutId = if (selectedFrameMode == CustomFrameMode.OVERLAY_ONLY) selectedOverlayLayoutId else null,
                            openSlotDesignerAfterSave = false
                        ) { res ->
                            isSaving = false
                            when (res) {
                                is PhotoboothRepository.SavePersonalFrameResult.Success -> {
                                    viewModel.navigateTo(StudioDestination.STUDIO)
                                    onSaved(res.frame)
                                }
                                is PhotoboothRepository.SavePersonalFrameResult.Duplicate -> {
                                    inspectionReport = inspectionReport?.copy(duplicateOf = res.existingFrame)
                                }
                                is PhotoboothRepository.SavePersonalFrameResult.InvalidPng -> Unit
                            }
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("personal_upload_save_button")
                ) {
                    Text(if (isSaving) "Đang lưu..." else "Lưu và sử dụng", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PngInspectionStatusCard(
    inspection: PngInspectionResult,
    duplicateOf: PersonalOverlayFrame?
) {
    val containerColor = when {
        !inspection.isValid -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
        duplicateOf != null -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
        inspection.alphaType == PngAlphaType.NO_ALPHA -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!inspection.isValid) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(
                        text = inspection.errorMessage ?: "Tệp PNG không hợp lệ.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when {
                            duplicateOf != null -> Icons.Filled.ErrorOutline
                            inspection.alphaType == PngAlphaType.NO_ALPHA -> Icons.Filled.WarningAmber
                            else -> Icons.Filled.CheckCircle
                        },
                        contentDescription = null,
                        tint = when {
                            duplicateOf != null -> MaterialTheme.colorScheme.error
                            inspection.alphaType == PngAlphaType.NO_ALPHA -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                    Text(
                        text = if (duplicateOf != null) {
                            "Phát hiện file trùng lặp (SHA-256) với \"${duplicateOf.name}\""
                        } else {
                            "PNG hợp lệ • ${inspection.width}×${inspection.height} px • ${formatFileSize(inspection.fileSizeBytes)}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "Alpha: ${inspection.alphaType.labelVi}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (inspection.alphaType == PngAlphaType.NO_ALPHA) {
                    Text(
                        text = "Lưu ý: Tệp PNG này không có vùng trong suốt (alpha), ảnh bên dưới sẽ bị che kín khi phủ lên trên.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "SHA-256: ${inspection.sha256.take(16)}…${inspection.sha256.takeLast(8)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AlphaCheckerboard(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val tile = 14.dp.toPx()
        val cols = (size.width / tile).toInt() + 1
        val rows = (size.height / tile).toInt() + 1
        for (r in 0..rows) {
            for (c in 0..cols) {
                val isLight = (r + c) % 2 == 0
                drawRect(
                    color = if (isLight) Color(0xFF333142) else Color(0xFF23212E),
                    topLeft = Offset(c * tile, r * tile),
                    size = Size(tile, tile)
                )
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}

private fun decodeSampledPngFromUri(
    context: android.content.Context,
    uri: Uri,
    maxEdge: Int
): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val longest = max(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (longest / (sample * 2) >= maxEdge) sample *= 2
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(
            it,
            null,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    }
} catch (_: Exception) {
    null
}
