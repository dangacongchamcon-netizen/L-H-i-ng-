package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.catalog.FrameCatalog
import com.example.catalog.LayoutCatalog
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.PersonalOverlayFrame
import com.example.engine.FrameCanvasRenderer
import com.example.ui.components.FrameThumbnailPreview
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FramesGalleryScreen(
    uiState: PhotoboothUiState,
    allFrames: List<BoothFrameTemplate>,
    personalOverlayFrames: List<PersonalOverlayFrame> = emptyList(),
    forcePersonalFilterSignal: Boolean = false,
    onConsumePersonalFilterSignal: () -> Unit = {},
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(FrameCatalog.FrameLibraryFilter.ALL) }
    var previewFrame by remember { mutableStateOf<BoothFrameTemplate?>(null) }
    var previewPersonalMeta by remember { mutableStateOf<PersonalOverlayFrame?>(null) }
    var pendingDeletePersonal by remember { mutableStateOf<PersonalOverlayFrame?>(null) }
    var showBulkImportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(forcePersonalFilterSignal) {
        if (forcePersonalFilterSignal) {
            activeFilter = FrameCatalog.FrameLibraryFilter.PERSONAL
            onConsumePersonalFilterSignal()
        }
    }

    pendingDeletePersonal?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeletePersonal = null },
            title = { Text("Xóa khung cá nhân?") },
            text = {
                Text("Khung \"${toDelete.name}\" và bản sao PNG nội bộ sẽ bị xóa khỏi thiết bị. File gốc ngoài máy của bạn không bị ảnh hưởng.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePersonalOverlayFrame(toDelete.id)
                        if (previewPersonalMeta?.id == toDelete.id) {
                            previewPersonalMeta = null
                            previewFrame = null
                        }
                        pendingDeletePersonal = null
                    },
                    modifier = Modifier.testTag("confirm_delete_personal_frame")
                ) {
                    Text("Xóa khung")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePersonal = null }) { Text("Hủy") }
            }
        )
    }

    if (showBulkImportDialog) {
        BulkImportDialog(
            isImporting = uiState.isBulkImporting,
            lastSummary = uiState.lastBulkImportSummary,
            onDismiss = { showBulkImportDialog = false },
            onImportZip = { uri, asStickers, allowDup -> viewModel.bulkImportFromZipUri(uri, asStickers, allowDup) },
            onImportCsv = { csv, allowDup -> viewModel.bulkImportFromCsvText(csv, allowDup) },
            onImportUrl = { url, title, asSticker, allowDup -> viewModel.bulkImportFromHttpsUrl(url, title, asSticker, allowDup) }
        )
    }

    previewFrame?.let { frame ->
        val personalMeta = previewPersonalMeta
        val isCustom = FrameCanvasRenderer.isUploadedCustomFrame(frame) || personalMeta != null
        val layout = LayoutCatalog.byId(frame.defaultLayoutId)
        val ratio = FrameCanvasRenderer.resolveCanvasAspectRatio(layout, frame)
        val isFav = personalMeta?.isFavorite ?: (frame.id in uiState.favoriteFrameIds)
        val slotDesc = when {
            isCustom && frame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS ->
                "${frame.customSlots.size} vùng ảnh tự thiết lập"
            isCustom && frame.defaultLayoutId != "single_1" ->
                "OVERLAY (${LayoutCatalog.byId(frame.defaultLayoutId).slots.size} ảnh)"
            personalMeta != null || isCustom ->
                "OVERLAY_ONLY (Khung phủ)"
            else -> "${layout.slots.size} ô ảnh (${layout.nameVi})"
        }
        val ratioDesc = if (isCustom && frame.originalWidthPx > 0 && frame.originalHeightPx > 0) {
            "${frame.originalFormat ?: "PNG"} • ${frame.originalWidthPx}×${frame.originalHeightPx} px"
        } else {
            "${layout.aspectRatioW.roundToInt()}:${layout.aspectRatioH.roundToInt()}"
        }

        AlertDialog(
            onDismissRequest = {
                previewFrame = null
                previewPersonalMeta = null
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = frame.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        viewModel.toggleFavoriteFrame(frame.id)
                        if (personalMeta != null) {
                            previewPersonalMeta = personalMeta.copy(isFavorite = !personalMeta.isFavorite)
                        }
                    }) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Yêu thích khung",
                            tint = if (isFav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF151420)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(10.dp)
                                .aspectRatio(ratio.coerceIn(0.32f, 2.2f))
                        ) {
                            if (personalMeta != null) {
                                AlphaCheckerboard(modifier = Modifier.fillMaxSize())
                            }
                            FrameThumbnailPreview(frame = frame)
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Danh mục: ${frame.category.labelVi}", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = if (personalMeta != null) {
                                    "Lưu cục bộ riêng tư (Không chia sẻ công khai) • Giữ 100% file PNG gốc"
                                } else if (isCustom) {
                                    "Trạng thái: Khung cá nhân (Giữ nguyên tệp gốc 100%)"
                                } else {
                                    "Trạng thái: Đã tải sẵn Offline"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text("Chế độ: $slotDesc • Kích thước: $ratioDesc", style = MaterialTheme.typography.bodySmall)
                            if (personalMeta != null) {
                                if (personalMeta.description.isNotBlank()) {
                                    Text("Mô tả: ${personalMeta.description}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = "SHA-256: ${personalMeta.sha256.take(12)}… • Nhập: ${formatShortDate(personalMeta.createdAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCustom && !uiState.settingsConfig.kioskModeEnabled) {
                        OutlinedButton(
                            onClick = {
                                previewFrame = null
                                previewPersonalMeta = null
                                viewModel.openCustomSlotDesigner(frame.id)
                            },
                            modifier = Modifier.testTag("preview_edit_slots_button")
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Chỉnh sửa khung")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.selectFrame(frame.id)
                            previewFrame = null
                            previewPersonalMeta = null
                            viewModel.navigateTo(StudioDestination.CAMERA)
                        },
                        modifier = Modifier.testTag("preview_use_camera_button")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Dùng & Chụp")
                    }
                    Button(
                        onClick = {
                            viewModel.selectFrame(frame.id)
                            previewFrame = null
                            previewPersonalMeta = null
                            viewModel.navigateTo(StudioDestination.STUDIO)
                        },
                        modifier = Modifier.testTag("preview_open_studio_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mở Studio")
                    }
                }
            },
            dismissButton = {
                Row {
                    if (personalMeta != null) {
                        TextButton(onClick = { pendingDeletePersonal = personalMeta }) {
                            Text("Xóa", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = {
                        previewFrame = null
                        previewPersonalMeta = null
                    }) { Text("Đóng") }
                }
            }
        )
    }

    val personalById = remember(personalOverlayFrames) {
        personalOverlayFrames.associateBy { it.id }
    }

    val filteredFrames = remember(allFrames, personalOverlayFrames, activeFilter, searchQuery, uiState.favoriteFrameIds) {
        val q = searchQuery.trim()
        val sourcePool: List<BoothFrameTemplate> = when (activeFilter) {
            FrameCatalog.FrameLibraryFilter.PERSONAL -> {
                // Separate Personal Frames pool (does NOT mix with System Frames)
                personalOverlayFrames.map { it.toBoothFrameTemplate() } +
                    allFrames.filter { FrameCatalog.matchesFilter(it, FrameCatalog.FrameLibraryFilter.PERSONAL, uiState.favoriteFrameIds) }
            }
            FrameCatalog.FrameLibraryFilter.FAVORITES -> {
                personalOverlayFrames.filter { it.isFavorite || it.id in uiState.favoriteFrameIds }.map { it.toBoothFrameTemplate() } +
                    allFrames.filter { FrameCatalog.matchesFilter(it, FrameCatalog.FrameLibraryFilter.FAVORITES, uiState.favoriteFrameIds) }
            }
            else -> {
                // System frames & pack frames remain strictly isolated from Personal Overlays
                allFrames.filter { frame ->
                    FrameCatalog.matchesFilter(frame, activeFilter, uiState.favoriteFrameIds)
                }
            }
        }.distinctBy { it.id }

        if (q.isBlank()) {
            sourcePool
        } else {
            sourcePool.filter { frame ->
                val isPersonal = personalById.containsKey(frame.id)
                val isCustom = isPersonal || FrameCanvasRenderer.isUploadedCustomFrame(frame)
                val layout = LayoutCatalog.byId(frame.defaultLayoutId)
                val slotCount = if (isCustom) frame.customSlots.size else layout.slots.size
                val slotKeywords = if (isCustom && frame.customFrameMode == CustomFrameMode.OVERLAY_ONLY) {
                    "khung phu overlay overlay_only"
                } else {
                    "$slotCount ô $slotCount ảnh $slotCount"
                }

                frame.name.contains(q, ignoreCase = true) ||
                    frame.titleText.contains(q, ignoreCase = true) ||
                    frame.subtitleText.contains(q, ignoreCase = true) ||
                    frame.badgeText.contains(q, ignoreCase = true) ||
                    frame.category.labelVi.contains(q, ignoreCase = true) ||
                    frame.category.labelEn.contains(q, ignoreCase = true) ||
                    layout.nameVi.contains(q, ignoreCase = true) ||
                    slotKeywords.contains(q, ignoreCase = true)
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridCols = if (maxWidth < 600.dp) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 184.dp)

        LazyVerticalGrid(
            columns = gridCols,
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("frames_gallery_grid")
        ) {
            // 1. Search Bar
            item(span = { GridItemSpan(maxLineSpan) }, key = "gallery_search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Tìm tên, chủ đề, số ô (vd: 3 ô, Vintage)...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Tìm kiếm khung"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("frame_gallery_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Xóa từ khóa tìm kiếm"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frame_gallery_search_input")
                )
            }

            // 2. Action Buttons Row (FlowRow prevents horizontal clipping on narrow screens)
            if (!uiState.settingsConfig.kioskModeEnabled) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "gallery_action_buttons") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.openPersonalFrameUpload(true) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("gallery_upload_custom_frame_button")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tải khung cá nhân", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { viewModel.openFrameDesigner(true) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("gallery_open_designer_button")
                        ) {
                            Icon(Icons.Filled.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tự thiết kế khung", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showBulkImportDialog = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("gallery_update_pack_button")
                        ) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cập nhật gói", maxLines = 1)
                        }
                    }
                }
            }

            // 3. Category Filter Chips
            item(span = { GridItemSpan(maxLineSpan) }, key = "gallery_filter_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(FrameCatalog.FrameLibraryFilter.entries) { filter ->
                        val count = remember(allFrames, personalOverlayFrames, filter, uiState.favoriteFrameIds) {
                            when (filter) {
                                FrameCatalog.FrameLibraryFilter.ALL -> allFrames.size
                                FrameCatalog.FrameLibraryFilter.PERSONAL -> {
                                    personalOverlayFrames.size +
                                        allFrames.count { FrameCatalog.matchesFilter(it, filter, uiState.favoriteFrameIds) }
                                }
                                FrameCatalog.FrameLibraryFilter.FAVORITES -> {
                                    personalOverlayFrames.count { it.isFavorite || it.id in uiState.favoriteFrameIds } +
                                        allFrames.count { FrameCatalog.matchesFilter(it, filter, uiState.favoriteFrameIds) }
                                }
                                else -> allFrames.count { FrameCatalog.matchesFilter(it, filter, uiState.favoriteFrameIds) }
                            }
                        }
                        FilterChip(
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            label = {
                                Text(
                                    text = "${filter.labelVi} ($count)",
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // 4. Empty Search / Filter State
            if (filteredFrames.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "gallery_empty_state") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isPersonalEmpty = activeFilter == FrameCatalog.FrameLibraryFilter.PERSONAL && searchQuery.isBlank()
                            Icon(
                                imageVector = if (isPersonalEmpty) Icons.Filled.Layers else Icons.Filled.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (isPersonalEmpty) "Chưa có khung cá nhân nào" else "Không tìm thấy khung phù hợp",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (isPersonalEmpty) {
                                    "Tải lên tệp khung PNG trong suốt từ máy của bạn để dùng làm lớp phủ OVERLAY_ONLY riêng tư."
                                } else {
                                    "Hãy thử từ khóa khác (ví dụ: 3 ô, Vintage, Polaroid, Tết) hoặc đặt lại bộ lọc."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isPersonalEmpty && !uiState.settingsConfig.kioskModeEnabled) {
                                Button(
                                    onClick = { viewModel.openPersonalFrameUpload(true) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tải khung PNG cá nhân")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        searchQuery = ""
                                        activeFilter = FrameCatalog.FrameLibraryFilter.ALL
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Xóa tìm kiếm & bộ lọc")
                                }
                            }
                        }
                    }
                }
            } else {
                // 5. Redesigned 2-Column / Adaptive Frame Grid (Zero overlapping badges on artwork!)
                items(filteredFrames, key = { it.id }) { frame ->
                    val personalMeta = personalById[frame.id]
                    val isSelected = uiState.selectedFrameId == frame.id
                    val isFav = personalMeta?.isFavorite ?: (frame.id in uiState.favoriteFrameIds)
                    val isCustom = personalMeta != null || FrameCanvasRenderer.isUploadedCustomFrame(frame)
                    val layout = LayoutCatalog.byId(frame.defaultLayoutId)
                    val slotBadge = when {
                        isCustom && frame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS -> "${frame.customSlots.size} vùng"
                        isCustom && frame.defaultLayoutId != "single_1" -> "OVERLAY (${layout.slots.size})"
                        personalMeta != null || isCustom -> "OVERLAY"
                        else -> "${layout.slots.size} ô"
                    }
                    val ratioBadge = if (isCustom && frame.originalWidthPx > 0 && frame.originalHeightPx > 0) {
                        "${frame.originalWidthPx}×${frame.originalHeightPx}"
                    } else {
                        "${layout.aspectRatioW.roundToInt()}:${layout.aspectRatioH.roundToInt()}"
                    }
                    val aspect = FrameCanvasRenderer.resolveCanvasAspectRatio(layout, frame)
                        .coerceIn(0.32f, 2.2f)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                previewFrame = frame
                                previewPersonalMeta = personalMeta
                            }
                            .border(
                                width = if (isSelected) 2.5.dp else 0.75.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                            .testTag("frame_card_${frame.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Unobstructed Frame Preview Area
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.78f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF151420))
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.aspectRatio(aspect)) {
                                    if (personalMeta != null) {
                                        AlphaCheckerboard(modifier = Modifier.fillMaxSize())
                                    }
                                    FrameThumbnailPreview(frame = frame)
                                }
                            }

                            // Title + Standalone Favorite Button (zero overlap with preview)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = frame.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.toggleFavoriteFrame(frame.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("fav_frame_${frame.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Yêu thích khung ${frame.name}",
                                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Category + Compact Status / Delete Icon
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = frame.category.labelVi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (personalMeta != null) {
                                    IconButton(
                                        onClick = { pendingDeletePersonal = personalMeta },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("delete_personal_${personalMeta.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Xóa khung ${frame.name}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    imageVector = when {
                                        isSelected -> Icons.Filled.CheckCircle
                                        isCustom -> Icons.Filled.Verified
                                        else -> Icons.Filled.DownloadDone
                                    },
                                    contentDescription = when {
                                        isSelected -> "Đang chọn"
                                        isCustom -> "Khung cá nhân giữ nguyên file gốc"
                                        else -> "Đã tải sẵn Offline"
                                    },
                                    tint = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isCustom -> MaterialTheme.colorScheme.secondary
                                        else -> Color(0xFF3FE0A8)
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Slot count & Aspect Ratio
                            Text(
                                text = "$slotBadge • $ratioBadge",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatShortDate(millis: Long): String = try {
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
} catch (_: Exception) {
    ""
}
