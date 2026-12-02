package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.local.EventEntity
import com.example.data.local.PhotoSessionEntity
import com.example.engine.FrameCanvasRenderer
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SessionHistoryFilter(val labelVi: String) {
    ALL("Tất cả"),
    ACTIVE_EVENT("Sự kiện hiện tại"),
    FAVORITES("Yêu thích")
}

@Composable
fun LibraryAndExportScreen(
    uiState: PhotoboothUiState,
    sessions: List<PhotoSessionEntity>,
    events: List<EventEntity>,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedSubTab) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                modifier = Modifier.testTag("library_tab_photos"),
                text = {
                    Text(
                        text = "Ảnh phiên (${uiState.capturedPhotoPaths.size})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                modifier = Modifier.testTag("library_tab_history"),
                text = {
                    Text(
                        text = "Lịch sử (${sessions.size})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                modifier = Modifier.testTag("library_tab_export"),
                text = {
                    Text(
                        text = "Xuất, In & QR",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSubTab) {
                0 -> SessionPhotosSubTab(
                    uiState = uiState,
                    viewModel = viewModel,
                    onGoToExport = { selectedSubTab = 2 }
                )
                1 -> SessionHistorySubTab(
                    uiState = uiState,
                    sessions = sessions,
                    events = events,
                    viewModel = viewModel
                )
                else -> ExportPrintScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun SessionPhotosSubTab(
    uiState: PhotoboothUiState,
    viewModel: PhotoboothViewModel,
    onGoToExport: () -> Unit
) {
    val context = LocalContext.current
    var pendingReplaceIndex by remember { mutableStateOf<Int?>(null) }
    var swapSourceIndex by remember { mutableStateOf<Int?>(null) }

    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            val targetIdx = pendingReplaceIndex
            pendingReplaceIndex = null
            if (uri != null) {
                viewModel.importPhotoFromPicker(uri, replaceSlotIndex = targetIdx)
            }
        }
    )

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
        onResult = { uris ->
            uris.forEach { uri -> viewModel.importPhotoFromPicker(uri) }
        }
    )

    fun sharePhotoFile(path: String) {
        val file = File(path)
        if (!file.exists()) {
            viewModel.reportError("Tệp ảnh không tồn tại trên thiết bị.")
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ ảnh ${uiState.studioBrandName}"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Action toolbar
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Button(
                    onClick = {
                        multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("library_pick_photos_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Thêm ảnh từ máy")
                }
            }
            if (uiState.capturedPhotoPaths.isNotEmpty()) {
                item {
                    OutlinedButton(
                        onClick = { viewModel.navigateTo(StudioDestination.STUDIO) },
                        modifier = Modifier.testTag("library_open_studio_button")
                    ) {
                        Icon(Icons.Filled.PhotoFilter, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ghép & Sửa ở Studio")
                    }
                }
                item {
                    OutlinedButton(onClick = onGoToExport) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Xuất / In ngay")
                    }
                }
                item {
                    TextButton(onClick = {
                        swapSourceIndex = null
                        viewModel.clearSessionPhotos()
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Làm mới phiên")
                    }
                }
            }
        }

        if (swapSourceIndex != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Đang chọn Ô #${swapSourceIndex!! + 1} — Chạm nút Đổi vị trí ở ô đích để hoán đổi.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { swapSourceIndex = null }) {
                        Text("Hủy")
                    }
                }
            }
        }

        if (uiState.capturedPhotoPaths.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Chưa có ảnh nào trong phiên chụp hiện tại",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Hãy chuyển sang tab Chụp ảnh để bắt đầu phiên Photobooth hoặc chọn ảnh có sẵn từ thư viện máy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { viewModel.navigateTo(StudioDestination.CAMERA) }) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chụp ảnh ngay")
                        }
                        OutlinedButton(onClick = {
                            multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Chọn từ máy")
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 180.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(
                    items = uiState.capturedPhotoPaths,
                    key = { index, path -> "${index}_$path" }
                ) { index, path ->
                    val isSwapSelected = swapSourceIndex == index
                    val thumbBitmap by produceState<Bitmap?>(initialValue = null, key1 = path) {
                        value = withContext(Dispatchers.IO) {
                            FrameCanvasRenderer.loadBitmapSafe(context, path, 640)
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSwapSelected) 2.dp else 0.5.dp,
                                color = if (isSwapSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                val bmp = thumbBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Ảnh ô #${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text("Đang tải...", style = MaterialTheme.typography.labelSmall)
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = "Ô #${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.inverseOnSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.retakeSingleSlot(index) },
                                    modifier = Modifier.testTag("retake_slot_$index")
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = "Chụp lại ô #${index + 1}")
                                }
                                IconButton(
                                    onClick = {
                                        pendingReplaceIndex = index
                                        singlePhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Thay ảnh ô #${index + 1}")
                                }
                                IconButton(
                                    onClick = {
                                        val src = swapSourceIndex
                                        if (src == null) {
                                            swapSourceIndex = index
                                        } else if (src == index) {
                                            swapSourceIndex = null
                                        } else {
                                            viewModel.swapPhotoSlots(src, index)
                                            swapSourceIndex = null
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Hoán đổi vị trí ô #${index + 1}",
                                        tint = if (isSwapSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(onClick = { sharePhotoFile(path) }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Chia sẻ ảnh ô #${index + 1}")
                                }
                                IconButton(onClick = {
                                    swapSourceIndex = null
                                    viewModel.removeSessionPhotoAt(index)
                                }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Xóa ảnh ô #${index + 1}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistorySubTab(
    uiState: PhotoboothUiState,
    sessions: List<PhotoSessionEntity>,
    events: List<EventEntity>,
    viewModel: PhotoboothViewModel
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf(SessionHistoryFilter.ALL) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    val eventNames = remember(events) { events.associate { it.id to it.name } }
    val filteredSessions = remember(sessions, filter, uiState.activeEventId, uiState.favoriteSessionIds) {
        when (filter) {
            SessionHistoryFilter.ALL -> sessions
            SessionHistoryFilter.ACTIVE_EVENT -> sessions.filter { it.eventId == uiState.activeEventId }
            SessionHistoryFilter.FAVORITES -> sessions.filter { uiState.favoriteSessionIds.contains(it.id) }
        }
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Xóa phiên chụp khỏi lịch sử?") },
            text = { Text("Thao tác này sẽ xóa bản ghi phiên chụp khỏi danh sách lịch sử trên thiết bị.") },
            confirmButton = {
                Button(onClick = {
                    val target = pendingDeleteId
                    pendingDeleteId = null
                    if (target != null) viewModel.deleteSession(target)
                }) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("Hủy") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SessionHistoryFilter.entries) { f ->
                    val count = when (f) {
                        SessionHistoryFilter.ALL -> sessions.size
                        SessionHistoryFilter.ACTIVE_EVENT -> sessions.count { it.eventId == uiState.activeEventId }
                        SessionHistoryFilter.FAVORITES -> sessions.count { uiState.favoriteSessionIds.contains(it.id) }
                    }
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text("${f.labelVi} ($count)") }
                    )
                }
            }
        }

        if (filteredSessions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            "Chưa có phiên chụp nào phù hợp bộ lọc",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Các phiên chụp và ảnh đã xuất sẽ tự động lưu tại đây để bạn mở sửa lại hoặc in thêm.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredSessions, key = { it.id }) { sess ->
                val isFav = uiState.favoriteSessionIds.contains(sess.id)
                val dateFmt = remember(sess.updatedAtMillis) {
                    SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date(sess.updatedAtMillis))
                }
                val previewPath = sess.exportedJpgPath ?: sess.exportedPngPath
                val thumbBmp by produceState<Bitmap?>(initialValue = null, key1 = previewPath) {
                    value = if (previewPath != null) {
                        withContext(Dispatchers.IO) {
                            FrameCanvasRenderer.loadBitmapSafe(context, previewPath, 360)
                        }
                    } else null
                }

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.loadSessionIntoEditor(sess) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = thumbBmp
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Ảnh xem trước phiên #${sess.id.take(6)}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.PhotoFilter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Phiên #${sess.id.take(6)} • ${eventNames[sess.eventId] ?: "Studio"}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dateFmt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Khung: ${sess.frameId} • Bố cục: ${sess.layoutId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.loadSessionIntoEditor(sess) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Mở Studio")
                                }
                                if (sess.exportedJpgPath != null || sess.exportedPngPath != null) {
                                    Button(
                                        onClick = { viewModel.reprintSession(sess) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("In lại")
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { viewModel.toggleFavoriteSession(sess.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = if (isFav) "Bỏ yêu thích phiên" else "Yêu thích phiên",
                                    tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { pendingDeleteId = sess.id }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Xóa phiên khỏi lịch sử"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
