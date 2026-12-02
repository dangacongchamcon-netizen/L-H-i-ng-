package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppVersionEntity
import com.example.data.local.EventEntity
import com.example.data.local.PhotoSessionEntity
import com.example.data.remote.PersonalTemplateDoc
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameCategory
import com.example.domain.model.SlotShapeType
import com.example.domain.model.StickerCategory
import com.example.domain.model.StudioResourcePack
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Image
import androidx.activity.result.PickVisualMediaRequest
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventsAndSystemScreen(
    uiState: PhotoboothUiState,
    events: List<EventEntity>,
    sessions: List<PhotoSessionEntity>,
    versions: List<AppVersionEntity>,
    allFramesCount: Int,
    allLayoutsCount: Int,
    allStickersCount: Int,
    allFiltersCount: Int,
    installedPacks: List<StudioResourcePack>,
    personalTemplates: List<PersonalTemplateDoc>,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current

    var showCreateEventDialog by remember { mutableStateOf(false) }
    var eventNameInput by remember { mutableStateOf("") }
    var eventDateInput by remember { mutableStateOf("2026-12-24") }
    var eventLocInput by remember { mutableStateOf("") }
    var eventCatInput by remember { mutableStateOf(FrameCategory.WEDDING) }

    var showBrandRenameDialog by remember { mutableStateOf(false) }
    var brandNameInput by remember(uiState.studioBrandName) { mutableStateOf(uiState.studioBrandName) }

    var showJsonImportDialog by remember { mutableStateOf(false) }
    var packJsonInput by remember { mutableStateOf("") }

    var showQuickResourceDialog by remember { mutableStateOf(false) }
    var quickResourceTab by remember { mutableIntStateOf(0) }

    var showPersonalUploadDialog by remember { mutableStateOf(false) }
    var showBulkImportDialog by remember { mutableStateOf(false) }
    val screenScope = rememberCoroutineScope()

    var aiQueryInput by remember { mutableStateOf("Gợi ý kịch bản tạo dáng 4 tấm cho sự kiện hiện tại") }

    val jsonFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (text.isNullOrBlank()) {
                    viewModel.reportError("Không thể đọc nội dung tệp JSON.")
                } else {
                    viewModel.importResourcePackJson(text)
                }
            }
        }
    )

    if (showCreateEventDialog) {
        AlertDialog(
            onDismissRequest = { showCreateEventDialog = false },
            title = { Text("Tạo sự kiện Photobooth mới") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = eventNameInput,
                        onValueChange = { eventNameInput = it },
                        label = { Text("Tên sự kiện") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventDateInput,
                        onValueChange = { eventDateInput = it },
                        label = { Text("Ngày tổ chức") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = eventLocInput,
                        onValueChange = { eventLocInput = it },
                        label = { Text("Địa điểm") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Bộ khung chủ đề mặc định:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(FrameCategory.entries) { cat ->
                            FilterChip(
                                selected = eventCatInput == cat,
                                onClick = { eventCatInput = cat },
                                label = { Text(cat.labelVi) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createEvent(eventNameInput, eventDateInput, eventLocInput, eventCatInput, null)
                    eventNameInput = ""
                    eventLocInput = ""
                    showCreateEventDialog = false
                }) { Text("Tạo sự kiện") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateEventDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showBrandRenameDialog) {
        AlertDialog(
            onDismissRequest = { showBrandRenameDialog = false },
            title = { Text("Đổi tên thương hiệu Studio") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tên mới sẽ hiển thị trên thanh tiêu đề và in ở chân mỗi bức ảnh ghép.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = brandNameInput,
                        onValueChange = { brandNameInput = it },
                        label = { Text("Tên thương hiệu Studio") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_brand_input")
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateStudioBrandName(brandNameInput)
                    showBrandRenameDialog = false
                }) { Text("Lưu tên mới") }
            },
            dismissButton = {
                TextButton(onClick = { showBrandRenameDialog = false }) { Text("Hủy") }
            }
        )
    }

    if (showJsonImportDialog) {
        AlertDialog(
            onDismissRequest = { showJsonImportDialog = false },
            title = { Text("Nhập gói Khung / Bố cục / Sticker JSON") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { jsonFilePicker.launch(arrayOf("application/json", "text/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chọn tệp .json từ thiết bị")
                    }
                    OutlinedTextField(
                        value = packJsonInput,
                        onValueChange = { packJsonInput = it },
                        label = { Text("Hoặc dán nội dung StudioResourcePack JSON") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.importResourcePackJson(packJsonInput)
                    packJsonInput = ""
                    showJsonImportDialog = false
                }) { Text("Cập nhật gói") }
            },
            dismissButton = {
                TextButton(onClick = { showJsonImportDialog = false }) { Text("Đóng") }
            }
        )
    }

    if (showQuickResourceDialog) {
        QuickResourceCreatorDialog(
            activeTab = quickResourceTab,
            onTabChange = { quickResourceTab = it },
            onDismiss = { showQuickResourceDialog = false },
            onAddFrame = { name, title, sub, cat, pHex, aHex, imgUri, layoutId, customMode ->
                viewModel.addQuickFrameToPack(name, title, sub, cat, pHex, aHex, imgUri, layoutId, customMode)
                showQuickResourceDialog = false
            },
            onAddLayout = { name, rows, cols, shape ->
                viewModel.addQuickLayoutToPack(name, rows, cols, shape)
                showQuickResourceDialog = false
            },
            onAddSticker = { name, badge, cat, hex, faceProp ->
                viewModel.addQuickStickerToPack(name, badge, cat, hex, faceProp)
                showQuickResourceDialog = false
            },
            onAddFilter = { name, sat, contrast, warmth, tintHex, tintAlpha ->
                viewModel.addQuickFilterToPack(name, sat, contrast, warmth, tintHex, tintAlpha)
                showQuickResourceDialog = false
            }
        )
    }

    if (showPersonalUploadDialog) {
        PersonalTemplateUploadDialog(
            isUploading = uiState.isUploadingPersonalTemplate,
            onDismiss = { showPersonalUploadDialog = false },
            onSubmit = { title, type, cat, note, tText, sText, pHex, aHex, txtHex, r, c, shape, sat, con, warm, faceProp, imgUri, customMode ->
                viewModel.uploadPersonalTemplate(
                    title = title,
                    templateType = type,
                    category = cat,
                    requestNote = note,
                    titleText = tText,
                    subtitleText = sText,
                    primaryHex = pHex,
                    accentHex = aHex,
                    textHex = txtHex,
                    rows = r,
                    cols = c,
                    slotShape = shape,
                    saturation = sat,
                    contrast = con,
                    warmth = warm,
                    isFaceAccessory = faceProp,
                    imageUri = imgUri,
                    customFrameMode = customMode,
                    onComplete = { ok -> if (ok) showPersonalUploadDialog = false }
                )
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

    val installedIds = remember(installedPacks) { installedPacks.map { it.packId }.toSet() }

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
                            modifier = Modifier.testTag("settings_sheet_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                        Text(
                            text = "Sự kiện, Gói tài nguyên & Cài đặt Studio",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Đóng cài đặt"
                        )
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Studio Hero Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero_1796086807694),
                        contentDescription = "Studio banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE60E0D14),
                                        Color(0x880E0D14),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            uiState.studioBrandName.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF5B749)
                        )
                        Text(
                            "$allFramesCount Khung • $allLayoutsCount Bố cục • $allStickersCount Sticker • $allFiltersCount Bộ lọc",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            "Lưu trữ cục bộ an toàn • Sẵn sàng tiệc cưới, sinh nhật & sự kiện",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD5D0E6)
                        )
                    }
                }
            }
        }

        // Studio Brand Rename Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Tên thương hiệu Studio: ${uiState.studioBrandName}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Hiển thị trên thanh tiêu đề và chân ảnh ghép khi xuất/in.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            brandNameInput = uiState.studioBrandName
                            showBrandRenameDialog = true
                        },
                        modifier = Modifier.testTag("rename_studio_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Đổi tên")
                    }
                }
            }
        }

        // Event Manager Header & Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quản lý sự kiện (${events.size})", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = { showCreateEventDialog = true },
                    modifier = Modifier.testTag("create_event_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tạo sự kiện")
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(events, key = { it.id }) { evt ->
                    val isActive = evt.id == uiState.activeEventId
                    val evtSessions = sessions.filter { it.eventId == evt.id }
                    Card(
                        modifier = Modifier
                            .width(265.dp)
                            .clickable { viewModel.selectEvent(evt) }
                            .border(
                                width = if (isActive) 2.dp else 0.5.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = MaterialTheme.shapes.medium
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(evt.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (isActive) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Active event", tint = MaterialTheme.colorScheme.primary)
                                } else if (events.size > 1) {
                                    IconButton(onClick = { viewModel.deleteEvent(evt.id) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete event", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text("${evt.eventDate} • ${evt.location.ifBlank { "Studio" }}", style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("events/${evt.folderName}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text("Phiên chụp: ${evtSessions.size} • Chủ đề: ${evt.dedicatedFrameCategory}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // AI Studio Director Card (Firebase AI Logic + Gemini 4 Carbon)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("AI Studio Director (Gemini AI)", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = aiQueryInput,
                            onValueChange = { aiQueryInput = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { viewModel.requestAiDirectorPlan(aiQueryInput) },
                            enabled = !uiState.isAiLoading,
                            modifier = Modifier.testTag("ai_director_button")
                        ) {
                            Text("Gợi ý")
                        }
                    }
                    if (uiState.isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                    uiState.aiDirectorResult?.let { res ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(res.headline, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            res.thoughtsTokenCount?.let { tokens ->
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Thinking: $tokens tok",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        res.posingScript.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            "Khung gợi ý: ${res.recommendedFrameCategory} • Bộ lọc: ${res.recommendedFilter}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (res.captionSuggestions.isNotEmpty()) {
                            Text("Caption gợi ý:", style = MaterialTheme.typography.labelMedium)
                            res.captionSuggestions.forEach { cap ->
                                Text("• $cap", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // Cloud Personal Template Upload & Sync Card
        item {
            PersonalTemplateCloudCard(
                userEmail = uiState.cloudUserEmail,
                personalTemplates = personalTemplates,
                isUploading = uiState.isUploadingPersonalTemplate,
                onOpenUploadDialog = { showPersonalUploadDialog = true },
                onApplyTemplate = { doc -> viewModel.applyPersonalTemplate(doc) },
                onDeleteTemplate = { id -> viewModel.deletePersonalTemplate(id) }
            )
        }

        // Dynamic Resource Pack Update Hub (Frames, Layouts, Stickers, Filters)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Cập nhật Khung, Bố cục, Nhãn dán & Bộ lọc", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showQuickResourceDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_resource_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Thêm Khung / Bố cục / Sticker / Filter")
                        }
                        OutlinedButton(
                            onClick = { showJsonImportDialog = true },
                            modifier = Modifier.testTag("import_pack_json_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("JSON")
                        }
                    }
                    OutlinedButton(
                        onClick = { showBulkImportDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bulk_import_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nhập hàng loạt từ ZIP / CSV / HTTPS URL (Kiểm tra SHA-256)")
                    }

                    // Expansion Packs List
                    viewModel.availableExpansionPacks.forEach { pack ->
                        val isInstalled = installedIds.contains(pack.packId)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isInstalled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("v${pack.packVersion} — ${pack.title}", fontWeight = FontWeight.Bold)
                                Text(pack.releaseNotes, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "+${pack.frames.size} khung • +${pack.layouts.size} bố cục • +${pack.stickers.size} sticker • +${pack.filters.size} filter",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { viewModel.installExpansionPack(pack) },
                                    modifier = Modifier.testTag("install_pack_${pack.packId}")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isInstalled) "Cập nhật lại" else "Cài đặt")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { viewModel.exportResourcePackSample(pack) }) {
                                        Text("Xuất JSON")
                                    }
                                    if (isInstalled) {
                                        TextButton(onClick = { viewModel.uninstallExpansionPack(pack.packId) }) {
                                            Text("Gỡ gói")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Installed custom / imported JSON packs
                    val customPacks = installedPacks.filter { p ->
                        viewModel.availableExpansionPacks.none { it.packId == p.packId }
                    }
                    customPacks.forEach { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${pack.title} (v${pack.packVersion})", fontWeight = FontWeight.Bold)
                                Text(
                                    "${pack.frames.size} khung • ${pack.layouts.size} bố cục • ${pack.stickers.size} sticker • ${pack.filters.size} filter",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Row {
                                TextButton(onClick = { viewModel.exportResourcePackSample(pack) }) {
                                    Text("Xuất JSON")
                                }
                                IconButton(onClick = { viewModel.uninstallExpansionPack(pack.packId) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Gỡ gói tùy chỉnh")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Session History & Reprint
        item {
            val activeSessions = sessions.filter { it.eventId == uiState.activeEventId }
            Text("Lịch sử phiên chụp của sự kiện (${activeSessions.size})", style = MaterialTheme.typography.titleLarge)
            if (activeSessions.isEmpty()) {
                Text("Chưa có phiên chụp nào. Hãy chụp ảnh hoặc xuất ảnh để lưu vào sự kiện.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        items(sessions.filter { it.eventId == uiState.activeEventId }, key = { it.id }) { sess ->
            val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(sess.updatedAtMillis))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Phiên #${sess.id.take(6)} • $fmt", style = MaterialTheme.typography.titleMedium)
                        Text("Khung: ${sess.frameId} • Bố cục: ${sess.layoutId}", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { viewModel.loadSessionIntoEditor(sess) }) {
                            Text("Sửa lại")
                        }
                        if (sess.exportedJpgPath != null || sess.exportedPngPath != null) {
                            Button(onClick = { viewModel.reprintSession(sess) }) {
                                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("In lại")
                            }
                        }
                    }
                }
            }
        }

        // Version History & Data Backup
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lịch sử phiên bản & Sao lưu", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { viewModel.createDataBackup() }) {
                            Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sao lưu dữ liệu")
                        }
                    }
                    versions.forEach { ver ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (ver.isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("v${ver.versionCode} — ${ver.title}", fontWeight = FontWeight.Bold)
                                Text(ver.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${ver.framesCount} khung • ${ver.layoutsCount} bố cục • ${ver.stickersCount} sticker • ${ver.filtersCount} filter",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (ver.isCurrent) {
                                Text("Hiện tại", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Settings Center & Security Center
        item {
            SettingsAndSecuritySection(
                settings = uiState.settingsConfig,
                systemAudio = uiState.systemAudioState,
                storageStats = uiState.storageStats,
                userEmail = uiState.cloudUserEmail,
                onUpdateSettings = { transform -> viewModel.updateSettingsConfig(transform) },
                onAdjustSystemVolume = { raise -> viewModel.adjustSystemVolume(raise) },
                onSetSystemVolumeStep = { step -> viewModel.setSystemVolumeStep(step) },
                onToggleSystemMute = { viewModel.toggleSystemMute() },
                onResetDefaultSettings = { viewModel.resetDefaultSettings() },
                onClearCache = { viewModel.clearTempCache() },
                onEnableKioskMode = { pin -> viewModel.enableKioskMode(pin) },
                onSignOut = {
                    screenScope.launch {
                        GoogleAuthHelper.signOut(context)
                    }
                }
            )
        }
    }
    }
}

@Composable
private fun QuickResourceCreatorDialog(
    activeTab: Int,
    onTabChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onAddFrame: (name: String, titleText: String, subtitleText: String, cat: FrameCategory, primaryHex: Long, accentHex: Long, imageUri: android.net.Uri?, defaultLayoutId: String, customMode: CustomFrameMode) -> Unit,
    onAddLayout: (name: String, rows: Int, cols: Int, shape: SlotShapeType) -> Unit,
    onAddSticker: (name: String, badgeText: String, cat: StickerCategory, hex: Long, faceProp: Boolean) -> Unit,
    onAddFilter: (name: String, sat: Float, contrast: Float, warmth: Float, tintHex: Long, tintAlpha: Float) -> Unit
) {
    var frameName by remember { mutableStateOf("Khung Ảnh Studio Mới") }
    var frameTitle by remember { mutableStateOf("LOCKET STUDIO") }
    var frameSubtitle by remember { mutableStateOf("CUSTOM EDITION") }
    var frameCategory by remember { mutableStateOf(FrameCategory.ARTISTIC) }
    var framePrimaryHex by remember { mutableLongStateOf(0xFF1A1826L) }
    var frameAccentHex by remember { mutableLongStateOf(0xFFF5B749L) }
    var frameImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var frameDefaultLayoutId by remember { mutableStateOf("grid_2x2") }
    var frameCustomMode by remember { mutableStateOf(CustomFrameMode.OVERLAY_ONLY) }

    val frameImgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) frameImageUri = uri }
    )

    var layoutName by remember { mutableStateOf("Lưới Studio Tùy Chỉnh") }
    var layoutRows by remember { mutableIntStateOf(2) }
    var layoutCols by remember { mutableIntStateOf(2) }
    var layoutShape by remember { mutableStateOf(SlotShapeType.RECT) }

    var stickerName by remember { mutableStateOf("Nhãn Studio VIP") }
    var stickerBadge by remember { mutableStateOf("STUDIO VIP") }
    var stickerCat by remember { mutableStateOf(StickerCategory.TEXT_VI) }
    var stickerHex by remember { mutableLongStateOf(0xFFF5B749L) }
    var stickerFaceProp by remember { mutableStateOf(false) }

    var filterName by remember { mutableStateOf("Glow Studio Custom") }
    var filterSat by remember { mutableFloatStateOf(1.12f) }
    var filterContrast by remember { mutableFloatStateOf(1.06f) }
    var filterWarmth by remember { mutableFloatStateOf(0.14f) }
    var filterTintHex by remember { mutableLongStateOf(0xFFFFD166L) }
    var filterTintAlpha by remember { mutableFloatStateOf(0.10f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm mới vào kho tài nguyên") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(selected = activeTab == 0, onClick = { onTabChange(0) }, text = { Text("Khung") })
                    Tab(selected = activeTab == 1, onClick = { onTabChange(1) }, text = { Text("Bố cục") })
                    Tab(selected = activeTab == 2, onClick = { onTabChange(2) }, text = { Text("Sticker") })
                    Tab(selected = activeTab == 3, onClick = { onTabChange(3) }, text = { Text("Filter") })
                }

                when (activeTab) {
                    0 -> {
                        OutlinedButton(
                            onClick = {
                                frameImgPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (frameImageUri != null) "Đã chọn tệp khung gốc (Nhấn để đổi)"
                                else "Tải khung PNG / JPG / WebP từ máy"
                            )
                        }
                        OutlinedTextField(
                            value = frameName,
                            onValueChange = { frameName = it },
                            label = { Text("Tên khung ảnh") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FrameCategory.entries) { cat ->
                                FilterChip(
                                    selected = frameCategory == cat,
                                    onClick = { frameCategory = cat },
                                    label = { Text(cat.labelVi) }
                                )
                            }
                        }
                        if (frameImageUri != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "Giữ nguyên ảnh gốc 100% — không tự thêm chữ, logo, watermark hay viền mặc định.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = frameCustomMode == CustomFrameMode.OVERLAY_ONLY,
                                            onClick = { frameCustomMode = CustomFrameMode.OVERLAY_ONLY },
                                            label = { Text(CustomFrameMode.OVERLAY_ONLY.labelVi) }
                                        )
                                        FilterChip(
                                            selected = frameCustomMode == CustomFrameMode.CUSTOM_SLOTS,
                                            onClick = { frameCustomMode = CustomFrameMode.CUSTOM_SLOTS },
                                            label = { Text(CustomFrameMode.CUSTOM_SLOTS.labelVi) }
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = frameTitle,
                                onValueChange = { frameTitle = it },
                                label = { Text("Tiêu đề trên khung") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = frameSubtitle,
                                onValueChange = { frameSubtitle = it },
                                label = { Text("Phụ đề / Ngày") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(0xFF1A1826L, 0xFF3E182BL, 0xFF102A43L, 0xFF1B4332L, 0xFFFFF5E9L)) { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(hex))
                                            .border(
                                                width = if (framePrimaryHex == hex) 2.5.dp else 1.dp,
                                                color = if (framePrimaryHex == hex) Color.White else Color.Gray,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable { framePrimaryHex = hex }
                                    )
                                }
                                items(listOf(0xFFF5B749L, 0xFFFF5C77L, 0xFF3FE0A8L, 0xFF4CC9F0L)) { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(hex))
                                            .border(
                                                width = if (frameAccentHex == hex) 2.5.dp else 1.dp,
                                                color = if (frameAccentHex == hex) Color.White else Color.Gray,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { frameAccentHex = hex }
                                    )
                                }
                            }
                            Text("Bố cục ô ảnh mặc định:", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(
                                    listOf(
                                        "grid_2x2" to "2×2 (4 ô)",
                                        "strip_4_v" to "Dải dọc 4",
                                        "strip_3_v" to "Dải dọc 3",
                                        "strip_2_v" to "Dải dọc 2",
                                        "single_1" to "1 ảnh đơn",
                                        "grid_2x3" to "2×3 (6 ô)",
                                        "duo_wide" to "Đôi ngang"
                                    )
                                ) { (id, label) ->
                                    FilterChip(
                                        selected = frameDefaultLayoutId == id,
                                        onClick = { frameDefaultLayoutId = id },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = layoutName,
                            onValueChange = { layoutName = it },
                            label = { Text("Tên bố cục") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Hàng: $layoutRows", style = MaterialTheme.typography.labelLarge)
                            IconButton(onClick = { layoutRows = (layoutRows - 1).coerceAtLeast(1) }) { Text("−") }
                            IconButton(onClick = { layoutRows = (layoutRows + 1).coerceAtMost(4) }) { Text("+") }
                            Text("Cột: $layoutCols", style = MaterialTheme.typography.labelLarge)
                            IconButton(onClick = { layoutCols = (layoutCols - 1).coerceAtLeast(1) }) { Text("−") }
                            IconButton(onClick = { layoutCols = (layoutCols + 1).coerceAtMost(4) }) { Text("+") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SlotShapeType.entries) { sh ->
                                FilterChip(
                                    selected = layoutShape == sh,
                                    onClick = { layoutShape = sh },
                                    label = { Text(sh.name) }
                                )
                            }
                        }
                    }

                    2 -> {
                        OutlinedTextField(
                            value = stickerName,
                            onValueChange = { stickerName = it },
                            label = { Text("Tên nhãn dán") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = stickerBadge,
                            onValueChange = { stickerBadge = it },
                            label = { Text("Chữ trên nhãn (nếu có)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(StickerCategory.TEXT_VI, StickerCategory.TEXT_EN, StickerCategory.EVENT, StickerCategory.GLASSES, StickerCategory.STARS)) { cat ->
                                FilterChip(
                                    selected = stickerCat == cat,
                                    onClick = { stickerCat = cat },
                                    label = { Text(cat.labelVi) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Đạo cụ AR bám mặt")
                            Switch(checked = stickerFaceProp, onCheckedChange = { stickerFaceProp = it })
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(0xFFF5B749L, 0xFFFF5C77L, 0xFF3FE0A8L, 0xFF4CC9F0L, 0xFF9B5DE5L)) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(hex))
                                        .border(
                                            width = if (stickerHex == hex) 2.5.dp else 1.dp,
                                            color = if (stickerHex == hex) Color.White else Color.Gray,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { stickerHex = hex }
                                )
                            }
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = filterName,
                            onValueChange = { filterName = it },
                            label = { Text("Tên bộ lọc màu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Độ bão hòa: ${String.format("%.2f", filterSat)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = filterSat, onValueChange = { filterSat = it }, valueRange = 0f..1.6f)
                        Text("Độ tương phản: ${String.format("%.2f", filterContrast)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = filterContrast, onValueChange = { filterContrast = it }, valueRange = 0.7f..1.5f)
                        Text("Độ ấm: ${String.format("%.2f", filterWarmth)}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = filterWarmth, onValueChange = { filterWarmth = it }, valueRange = -0.35f..0.4f)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(0xFFFFD166L, 0xFFFF8FA3L, 0xFF00F5D4L, 0xFF3A0CA3L)) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(hex))
                                        .border(
                                            width = if (filterTintHex == hex) 2.5.dp else 1.dp,
                                            color = if (filterTintHex == hex) Color.White else Color.Gray,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { filterTintHex = hex }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when (activeTab) {
                    0 -> onAddFrame(frameName, frameTitle, frameSubtitle, frameCategory, framePrimaryHex, frameAccentHex, frameImageUri, frameDefaultLayoutId, frameCustomMode)
                    1 -> onAddLayout(layoutName, layoutRows, layoutCols, layoutShape)
                    2 -> onAddSticker(stickerName, stickerBadge, stickerCat, stickerHex, stickerFaceProp)
                    else -> onAddFilter(filterName, filterSat, filterContrast, filterWarmth, filterTintHex, filterTintAlpha)
                }
            }) { Text("Lưu & Cập nhật") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
