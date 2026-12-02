package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.domain.model.ExportImageFormat
import com.example.domain.model.PrintPaperSize
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import java.io.File

@Composable
fun ExportPrintScreen(
    uiState: PhotoboothUiState,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var exportIndividual by remember { mutableStateOf(false) }
    var saveToDeviceGallery by remember { mutableStateOf(true) }
    var exportQuality by remember(uiState.settingsConfig.exportQuality) {
        mutableStateOf(uiState.settingsConfig.exportQuality.toFloat())
    }
    var serverPrefixInput by remember { mutableStateOf("http://192.168.1.50:8080") }

    val printCfg = uiState.printConfig
    val activePaperW = if (printCfg.paperSize == PrintPaperSize.CUSTOM) printCfg.customWidthMm else printCfg.paperSize.widthMm
    val activePaperH = if (printCfg.paperSize == PrintPaperSize.CUSTOM) printCfg.customHeightMm else printCfg.paperSize.heightMm

    fun shareExportedFile(path: String) {
        val file = File(path)
        if (!file.exists()) {
            viewModel.reportError("Tệp xuất không tồn tại.")
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = when {
                path.endsWith(".png", ignoreCase = true) -> "image/png"
                path.endsWith(".webp", ignoreCase = true) -> "image/webp"
                else -> "image/jpeg"
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ ảnh ${uiState.studioBrandName}"))
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 780.dp
        val previewCard: @Composable (Modifier) -> Unit = { mod ->
            Card(
                modifier = mod,
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Xem trước bản in (${activePaperW.toInt()}×${activePaperH.toInt()} mm • ${printCfg.dpi} DPI)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF201E2B)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Paper sheet frame showing real margin preview
                        Box(
                            modifier = Modifier
                                .padding(12.dp)
                                .aspectRatio((activePaperW / activePaperH).coerceIn(0.25f, 2.5f))
                                .background(Color.White)
                                .border(1.dp, Color.LightGray)
                                .padding((printCfg.marginMm * 1.2f).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = uiState.compositePreviewBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Print preview",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text("Chưa có ảnh ghép", color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        val controlsCard: @Composable (Modifier) -> Unit = { mod ->
            Card(
                modifier = mod,
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. High-Res Export Section
                    item {
                        Text("1. Xuất tệp ảnh chất lượng cao", style = MaterialTheme.typography.titleLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = saveToDeviceGallery, onCheckedChange = { saveToDeviceGallery = it })
                            Text("Lưu vào Thư viện ảnh máy (Pictures/LocketPhotobooth)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = exportIndividual, onCheckedChange = { exportIndividual = it })
                            Text("Xuất kèm từng ảnh đơn lẻ trong phiên")
                        }
                        Text("Chất lượng nén JPG/WebP: ${exportQuality.toInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = exportQuality,
                            onValueChange = { exportQuality = it },
                            valueRange = 60f..100f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.exportCompositeWithFormat(
                                        format = ExportImageFormat.PNG,
                                        quality = exportQuality.toInt(),
                                        saveToDeviceGallery = saveToDeviceGallery,
                                        exportIndividualPhotos = exportIndividual
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_png_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PNG")
                            }
                            Button(
                                onClick = {
                                    viewModel.exportCompositeWithFormat(
                                        format = ExportImageFormat.JPG,
                                        quality = exportQuality.toInt(),
                                        saveToDeviceGallery = saveToDeviceGallery,
                                        exportIndividualPhotos = exportIndividual
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_jpg_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("JPG")
                            }
                            Button(
                                onClick = {
                                    viewModel.exportCompositeWithFormat(
                                        format = ExportImageFormat.WEBP,
                                        quality = exportQuality.toInt(),
                                        saveToDeviceGallery = saveToDeviceGallery,
                                        exportIndividualPhotos = exportIndividual
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_webp_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WebP")
                            }
                        }
                        val exportedPath = uiState.lastExportedJpgPath ?: uiState.lastExportedWebpPath ?: uiState.lastExportedPngPath
                        if (exportedPath != null) {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { shareExportedFile(exportedPath) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Chia sẻ tệp vừa xuất")
                            }
                        }
                    }

                    // 2. Real Android Print Framework Section
                    item {
                        Text("2. In ảnh trực tiếp (Android PrintManager)", style = MaterialTheme.typography.titleLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PrintPaperSize.entries) { size ->
                                FilterChip(
                                    selected = printCfg.paperSize == size,
                                    onClick = { viewModel.updatePrintConfig { it.copy(paperSize = size) } },
                                    label = { Text(size.label) }
                                )
                            }
                        }

                        if (printCfg.paperSize == PrintPaperSize.CUSTOM) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = printCfg.customWidthMm.toInt().toString(),
                                    onValueChange = { v ->
                                        v.toFloatOrNull()?.let { w -> viewModel.updatePrintConfig { it.copy(customWidthMm = w) } }
                                    },
                                    label = { Text("Rộng (mm)") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = printCfg.customHeightMm.toInt().toString(),
                                    onValueChange = { v ->
                                        v.toFloatOrNull()?.let { h -> viewModel.updatePrintConfig { it.copy(customHeightMm = h) } }
                                    },
                                    label = { Text("Cao (mm)") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text("Căn lề in: ${printCfg.marginMm.toInt()} mm", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = printCfg.marginMm,
                            onValueChange = { m -> viewModel.updatePrintConfig { it.copy(marginMm = m) } },
                            valueRange = 0f..20f
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(150, 300, 600).forEach { dpi ->
                                    FilterChip(
                                        selected = printCfg.dpi == dpi,
                                        onClick = { viewModel.updatePrintConfig { it.copy(dpi = dpi) } },
                                        label = { Text("$dpi DPI") }
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Bản in: ${printCfg.copies}")
                                IconButton(onClick = {
                                    viewModel.updatePrintConfig { it.copy(copies = (it.copies - 1).coerceAtLeast(1)) }
                                }) { Text("−") }
                                IconButton(onClick = {
                                    viewModel.updatePrintConfig { it.copy(copies = (it.copies + 1).coerceAtMost(20)) }
                                }) { Text("+") }
                            }
                        }

                        Button(
                            onClick = { viewModel.printCurrentComposite() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("print_now_button")
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Mở hộp thoại chọn máy in & In ngay")
                        }
                    }

                    // 3. QR Code & Privacy-First Sharing Section
                    item {
                        Text("3. Mã QR nhận ảnh (Bảo mật riêng tư)", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Ảnh cá nhân luôn lưu cục bộ theo mặc định và KHÔNG tự động tải lên Internet nếu chưa có sự đồng ý.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Đồng ý tạo link máy chủ chia sẻ LAN")
                            Switch(
                                checked = uiState.externalShareConsentGranted,
                                onCheckedChange = { granted ->
                                    viewModel.setExternalShareConsent(granted, serverPrefixInput)
                                }
                            )
                        }
                        if (uiState.externalShareConsentGranted) {
                            OutlinedTextField(
                                value = serverPrefixInput,
                                onValueChange = { serverPrefixInput = it },
                                label = { Text("Địa chỉ máy chủ LAN / chia sẻ") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.setExternalShareConsent(uiState.externalShareConsentGranted, serverPrefixInput)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Tạo / Cập nhật mã QR phiên chụp")
                        }
                        uiState.qrBitmap?.let { qr ->
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    bitmap = qr.asImageBitmap(),
                                    contentDescription = "Session QR Code",
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .padding(6.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Liên kết QR:", style = MaterialTheme.typography.labelLarge)
                                    Text(uiState.shareLink, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                previewCard(Modifier.weight(1f).fillMaxHeight())
                controlsCard(Modifier.weight(1.25f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                previewCard(Modifier.fillMaxWidth().weight(0.75f))
                controlsCard(Modifier.fillMaxWidth().weight(1.25f))
            }
        }
    }
}
