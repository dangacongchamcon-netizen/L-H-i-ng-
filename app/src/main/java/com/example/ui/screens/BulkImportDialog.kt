package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.BulkImportResult

@Composable
fun BulkImportDialog(
    isImporting: Boolean,
    lastSummary: BulkImportResult?,
    onDismiss: () -> Unit,
    onImportZip: (uri: android.net.Uri, asStickers: Boolean, allowDuplicates: Boolean) -> Unit,
    onImportCsv: (csvText: String, allowDuplicates: Boolean) -> Unit,
    onImportUrl: (url: String, title: String, asSticker: Boolean, allowDuplicates: Boolean) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var importAsStickers by remember { mutableStateOf(false) }
    var allowDuplicates by remember { mutableStateOf(false) }

    var csvInput by remember {
        mutableStateOf(
            "type,name,category,titleText,subtitleText,primaryHex,accentHex\n" +
                "FRAME,Khung Gala Đỏ Vàng,FESTIVAL,GALA 2026,SPRING EDITION,#4A0E17,#F5B749\n" +
                "STICKER,Nhãn Chúc Mừng,TEXT_VI,CHÚC MỪNG,,#F5B749,#FF5C77"
        )
    }
    var urlInput by remember { mutableStateOf("") }
    var urlTitle by remember { mutableStateOf("Mẫu PNG từ Cloud") }

    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                onImportZip(uri, importAsStickers, allowDuplicates)
            }
        }
    )

    val csvPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (!text.isNullOrBlank()) {
                    csvInput = text
                }
            }
        }
    )

    AlertDialog(
        onDismissRequest = { if (!isImporting) onDismiss() },
        title = { Text("Nhập & Cập Nhật Hàng Loạt") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("ZIP") })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("CSV") })
                    Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("HTTPS URL") })
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = allowDuplicates, onCheckedChange = { allowDuplicates = it })
                    Text("Cho phép ghi đè / nhập lại tệp trùng SHA-256", style = MaterialTheme.typography.bodySmall)
                }

                when (activeTab) {
                    0 -> {
                        Text(
                            "Chọn tệp .zip chứa khung PNG (nền trong suốt), JPG, WebP, JSON hoặc CSV. Hệ thống tự lọc tệp thực thi & kiểm tra trùng SHA-256.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Nhập ảnh trong ZIP thành Sticker")
                            Switch(checked = importAsStickers, onCheckedChange = { importAsStickers = it })
                        }
                        Button(
                            onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "*/*")) },
                            enabled = !isImporting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_zip_bulk_button")
                        ) {
                            Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Chọn tệp .ZIP từ thiết bị")
                        }
                    }

                    1 -> {
                        OutlinedButton(
                            onClick = { csvPicker.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Mở tệp .CSV từ thiết bị")
                        }
                        OutlinedTextField(
                            value = csvInput,
                            onValueChange = { csvInput = it },
                            label = { Text("Danh sách CSV (FRAME / STICKER / FILTER)") },
                            minLines = 4,
                            maxLines = 7,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onImportCsv(csvInput, allowDuplicates) },
                            enabled = !isImporting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_csv_bulk_button")
                        ) {
                            Text("Phân tích & Nhập từ CSV")
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = urlTitle,
                            onValueChange = { urlTitle = it },
                            label = { Text("Tên mẫu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text("Liên kết HTTPS ảnh PNG/JPG/WebP trực tiếp") },
                            placeholder = { Text("https://example.com/frame-overlay.png") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Nhập thành Sticker thay vì Khung")
                            Switch(checked = importAsStickers, onCheckedChange = { importAsStickers = it })
                        }
                        Button(
                            onClick = { onImportUrl(urlInput, urlTitle, importAsStickers, allowDuplicates) },
                            enabled = !isImporting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_url_bulk_button")
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Kiểm tra & Tải từ URL")
                        }
                    }
                }

                if (isImporting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Đang kiểm tra định dạng & băm SHA-256...", style = MaterialTheme.typography.bodySmall)
                    }
                }

                lastSummary?.let { rep ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "Kết quả: +${rep.importedCount} thành công • ${rep.skippedDuplicates} trùng • ${rep.failedCount} lỗi",
                                style = MaterialTheme.typography.labelLarge
                            )
                            rep.summaryLines.take(5).forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = !isImporting) {
                Text("Đóng")
            }
        }
    )
}
