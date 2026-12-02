package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.remote.PersonalTemplateDoc
import com.example.data.remote.PersonalTemplateType
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.FrameCategory
import com.example.domain.model.SlotShapeType
import com.example.domain.model.StickerCategory
import java.util.Locale

@Composable
fun PersonalTemplateCloudCard(
    userEmail: String?,
    personalTemplates: List<PersonalTemplateDoc>,
    isUploading: Boolean,
    onOpenUploadDialog: () -> Unit,
    onApplyTemplate: (PersonalTemplateDoc) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Mẫu Theo Yêu Cầu Cá Nhân (${personalTemplates.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = if (!userEmail.isNullOrBlank()) {
                            "Đồng bộ Firebase Cloud cho $userEmail"
                        } else {
                            "Tải khung, bố cục, sticker, bộ lọc hoặc yêu cầu riêng lên Cloud"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onOpenUploadDialog,
                    enabled = !isUploading,
                    modifier = Modifier.testTag("upload_personal_template_button")
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Tải mẫu lên")
                }
            }

            if (personalTemplates.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Chưa có mẫu cá nhân nào trên Cloud. Nhấn \"Tải mẫu lên\" để tạo hoặc tải ảnh mẫu theo yêu cầu riêng của bạn.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                personalTemplates.forEach { tpl ->
                    val thumbBitmap = remember(tpl.imageBase64) {
                        tpl.imageBase64?.let { b64 ->
                            runCatching {
                                val bytes = Base64.decode(b64, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            }.getOrNull()
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (thumbBitmap != null) {
                            Image(
                                bitmap = thumbBitmap,
                                contentDescription = tpl.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.5.dp, Color(tpl.accentHex), RoundedCornerShape(8.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(tpl.primaryHex))
                                    .border(2.dp, Color(tpl.accentHex), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tpl.parsedType.name.take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(tpl.textHex)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tpl.title,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tpl.parsedType.labelVi} • ${tpl.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (tpl.requestNote.isNotBlank()) {
                                Text(
                                    text = tpl.requestNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onApplyTemplate(tpl) },
                            modifier = Modifier.testTag("apply_personal_template_${tpl.id}")
                        ) {
                            Text("Áp dụng")
                        }
                        IconButton(
                            onClick = { onDeleteTemplate(tpl.id) },
                            modifier = Modifier.testTag("delete_personal_template_${tpl.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Xóa mẫu cá nhân")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalTemplateUploadDialog(
    isUploading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        templateType: PersonalTemplateType,
        category: String,
        requestNote: String,
        titleText: String,
        subtitleText: String,
        primaryHex: Long,
        accentHex: Long,
        textHex: Long,
        rows: Int,
        cols: Int,
        slotShape: SlotShapeType,
        saturation: Float,
        contrast: Float,
        warmth: Float,
        isFaceAccessory: Boolean,
        imageUri: Uri?,
        customFrameMode: CustomFrameMode
    ) -> Unit
) {
    var templateType by remember { mutableStateOf(PersonalTemplateType.FRAME) }
    var title by remember { mutableStateOf("Mẫu Kỷ Niệm Cá Nhân") }
    var frameCategory by remember { mutableStateOf(FrameCategory.WEDDING) }
    var stickerCategory by remember { mutableStateOf(StickerCategory.TEXT_VI) }
    var requestNote by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("LOCKET STUDIO") }
    var subtitleText by remember { mutableStateOf("SPECIAL EDITION") }
    var primaryHex by remember { mutableLongStateOf(0xFF1A1826L) }
    var accentHex by remember { mutableLongStateOf(0xFFF5B749L) }
    var rows by remember { mutableIntStateOf(2) }
    var cols by remember { mutableIntStateOf(2) }
    var slotShape by remember { mutableStateOf(SlotShapeType.RECT) }
    var saturation by remember { mutableFloatStateOf(1.12f) }
    var contrast by remember { mutableFloatStateOf(1.06f) }
    var warmth by remember { mutableFloatStateOf(0.10f) }
    var isFaceAccessory by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var customFrameMode by remember { mutableStateOf(CustomFrameMode.OVERLAY_ONLY) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedImageUri = uri
            }
        }
    )

    val bgOptions = remember {
        listOf(0xFF1A1826L, 0xFF3E182BL, 0xFF102A43L, 0xFF1B4332L, 0xFFFFF5E9L)
    }
    val accentOptions = remember {
        listOf(0xFFF5B749L, 0xFFFF5C77L, 0xFF3FE0A8L, 0xFF4CC9F0L, 0xFF9B5DE5L)
    }

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        title = { Text("Tải mẫu cá nhân lên Firebase Cloud") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Loại mẫu muốn tải lên:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PersonalTemplateType.entries) { type ->
                        FilterChip(
                            selected = templateType == type,
                            onClick = { templateType = type },
                            label = { Text(type.labelVi) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên mẫu cá nhân") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_template_title_input")
                )

                OutlinedTextField(
                    value = requestNote,
                    onValueChange = { requestNote = it },
                    label = { Text("Yêu cầu chi tiết (chữ, sự kiện, phong cách...)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personal_template_note_input")
                )

                val isUploadedFrameFile = selectedImageUri != null &&
                    (templateType == PersonalTemplateType.FRAME || templateType == PersonalTemplateType.REQUEST_BRIEF)

                if (templateType != PersonalTemplateType.LAYOUT && templateType != PersonalTemplateType.FILTER && !isUploadedFrameFile) {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text(if (templateType == PersonalTemplateType.STICKER) "Chữ trên nhãn dán" else "Tiêu đề in trên khung") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if ((templateType == PersonalTemplateType.FRAME || templateType == PersonalTemplateType.REQUEST_BRIEF) && !isUploadedFrameFile) {
                    OutlinedTextField(
                        value = subtitleText,
                        onValueChange = { subtitleText = it },
                        label = { Text("Phụ đề / Ngày sự kiện") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (templateType == PersonalTemplateType.FRAME || templateType == PersonalTemplateType.REQUEST_BRIEF) {
                    Text("Chủ đề khung:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(FrameCategory.entries) { cat ->
                            FilterChip(
                                selected = frameCategory == cat,
                                onClick = { frameCategory = cat },
                                label = { Text(cat.labelVi) }
                            )
                        }
                    }
                }

                if (templateType == PersonalTemplateType.STICKER) {
                    Text("Nhóm nhãn dán:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(StickerCategory.TEXT_VI, StickerCategory.TEXT_EN, StickerCategory.EVENT, StickerCategory.GLASSES, StickerCategory.HEARTS)) { cat ->
                            FilterChip(
                                selected = stickerCategory == cat,
                                onClick = { stickerCategory = cat },
                                label = { Text(cat.labelVi) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dùng làm đạo cụ AR bám khuôn mặt")
                        Switch(checked = isFaceAccessory, onCheckedChange = { isFaceAccessory = it })
                    }
                }

                if (isUploadedFrameFile) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Khung ảnh cá nhân giữ nguyên 100% file gốc: Không chèn chữ, logo, watermark hay ô ảnh mặc định.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = customFrameMode == CustomFrameMode.OVERLAY_ONLY,
                                    onClick = { customFrameMode = CustomFrameMode.OVERLAY_ONLY },
                                    label = { Text(CustomFrameMode.OVERLAY_ONLY.labelVi) }
                                )
                                FilterChip(
                                    selected = customFrameMode == CustomFrameMode.CUSTOM_SLOTS,
                                    onClick = { customFrameMode = CustomFrameMode.CUSTOM_SLOTS },
                                    label = { Text(CustomFrameMode.CUSTOM_SLOTS.labelVi) }
                                )
                            }
                        }
                    }
                } else if (templateType == PersonalTemplateType.LAYOUT || templateType == PersonalTemplateType.FRAME || templateType == PersonalTemplateType.REQUEST_BRIEF) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bố cục: $rows hàng × $cols cột", style = MaterialTheme.typography.labelLarge)
                        Row {
                            TextButton(onClick = { rows = (rows - 1).coerceAtLeast(1) }) { Text("H-") }
                            TextButton(onClick = { rows = (rows + 1).coerceAtMost(4) }) { Text("H+") }
                            TextButton(onClick = { cols = (cols - 1).coerceAtLeast(1) }) { Text("C-") }
                            TextButton(onClick = { cols = (cols + 1).coerceAtMost(4) }) { Text("C+") }
                        }
                    }
                    if (templateType == PersonalTemplateType.LAYOUT) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SlotShapeType.entries) { sh ->
                                FilterChip(
                                    selected = slotShape == sh,
                                    onClick = { slotShape = sh },
                                    label = { Text(sh.name) }
                                )
                            }
                        }
                    }
                }

                if (templateType == PersonalTemplateType.FILTER) {
                    Text("Độ bão hòa: ${String.format(Locale.US, "%.2f", saturation)}", style = MaterialTheme.typography.labelSmall)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1.8f)
                    Text("Tương phản: ${String.format(Locale.US, "%.2f", contrast)}", style = MaterialTheme.typography.labelSmall)
                    Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.6f..1.6f)
                    Text("Độ ấm: ${String.format(Locale.US, "%.2f", warmth)}", style = MaterialTheme.typography.labelSmall)
                    Slider(value = warmth, onValueChange = { warmth = it }, valueRange = -0.4f..0.4f)
                }

                if (!isUploadedFrameFile) {
                    Text("Màu nền & Màu viền:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        bgOptions.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(hex))
                                    .border(
                                        width = if (primaryHex == hex) 2.5.dp else 1.dp,
                                        color = if (primaryHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { primaryHex = hex }
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        accentOptions.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(hex))
                                    .border(
                                        width = if (accentHex == hex) 2.5.dp else 1.dp,
                                        color = if (accentHex == hex) Color.White else Color.Gray,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { accentHex = hex }
                            )
                        }
                    }
                }

                if (templateType == PersonalTemplateType.FRAME ||
                    templateType == PersonalTemplateType.STICKER ||
                    templateType == PersonalTemplateType.REQUEST_BRIEF
                ) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_personal_template_image_button")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (selectedImageUri != null) "Đã chọn tệp mẫu gốc (Nhấn để đổi)"
                            else "Đính kèm tệp PNG / JPG / WebP từ máy"
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cat = if (templateType == PersonalTemplateType.STICKER) {
                        stickerCategory.name
                    } else if (templateType == PersonalTemplateType.FILTER || templateType == PersonalTemplateType.LAYOUT) {
                        "Tùy chỉnh"
                    } else {
                        frameCategory.name
                    }
                    val textHex = if (primaryHex == 0xFFFFF5E9L) 0xFF1A1826L else 0xFFFFFFFFL
                    onSubmit(
                        title,
                        templateType,
                        cat,
                        requestNote,
                        titleText,
                        subtitleText,
                        primaryHex,
                        accentHex,
                        textHex,
                        rows,
                        cols,
                        slotShape,
                        saturation,
                        contrast,
                        warmth,
                        isFaceAccessory,
                        selectedImageUri,
                        customFrameMode
                    )
                },
                enabled = !isUploading,
                modifier = Modifier.testTag("submit_personal_template_button")
            ) {
                Text(if (isUploading) "Đang tải..." else "Tải lên Firebase")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isUploading
            ) {
                Text("Hủy")
            }
        }
    )
}
