package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.StickerAsset
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import java.util.Locale

@Composable
fun CameraEffectsPanel(
    uiState: PhotoboothUiState,
    allFilters: List<PhotoFilterPreset>,
    arAccessories: List<StickerAsset>,
    viewModel: PhotoboothViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableIntStateOf(0) }
    val subTabs = remember {
        listOf("Bộ lọc", "Làm đẹp", "Trang điểm", "Hiệu ứng", "Phông nền", "Chỉnh sửa")
    }
    val cfg = uiState.beautyConfig
    val cam = uiState.cameraSettings

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Bảng Hiệu Ứng & Làm Đẹp Camera", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { viewModel.resetAllBeautyAndEffects() },
                        modifier = Modifier.testTag("camera_fx_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Đặt lại")
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("camera_fx_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng bảng hiệu ứng")
                    }
                }
            }

            ScrollableTabRow(selectedTabIndex = activeSubTab, edgePadding = 0.dp) {
                subTabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = activeSubTab == idx,
                        onClick = { activeSubTab = idx },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 210.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (activeSubTab) {
                    0 -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allFilters, key = { it.id }) { filter ->
                                FilterChip(
                                    selected = cfg.filterId == filter.id,
                                    onClick = { viewModel.updateBeautyConfig { it.copy(filterId = filter.id) } },
                                    label = { Text(filter.name) }
                                )
                            }
                        }
                        CameraEffectSlider("Cường độ bộ lọc", cfg.filterIntensity) { v ->
                            viewModel.updateBeautyConfig { it.copy(filterIntensity = v) }
                        }
                    }

                    1 -> {
                        CameraEffectSlider("Làm sáng khuôn mặt", cfg.faceBrightness) { v ->
                            viewModel.updateBeautyConfig { it.copy(faceBrightness = v) }
                        }
                        CameraEffectSlider("Làm mịn da có kiểm soát", cfg.skinSmooth) { v ->
                            viewModel.updateBeautyConfig { it.copy(skinSmooth = v) }
                        }
                        CameraEffectSlider("Tông da ấm / hồng", cfg.skinWarmth) { v ->
                            viewModel.updateBeautyConfig { it.copy(skinWarmth = v) }
                        }
                        CameraEffectSlider("Dịu khuyết điểm nhẹ", cfg.blemishSoften) { v ->
                            viewModel.updateBeautyConfig { it.copy(blemishSoften = v) }
                        }
                        CameraEffectSlider("Làm sáng trắng ảnh", cfg.photoWhiten) { v ->
                            viewModel.updateBeautyConfig { it.copy(photoWhiten = v) }
                        }
                    }

                    2 -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Phủ má hồng & son môi tinh tế theo vị trí khuôn mặt ML Kit khi chụp (không làm biến dạng khuôn mặt).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        CameraEffectSlider("Má hồng tự nhiên", cfg.blushIntensity) { v ->
                            viewModel.updateBeautyConfig { it.copy(blushIntensity = v) }
                        }
                        CameraEffectSlider("Son môi nhẹ", cfg.lipTintIntensity) { v ->
                            viewModel.updateBeautyConfig { it.copy(lipTintIntensity = v) }
                        }
                        Text("Tông màu son môi:", style = MaterialTheme.typography.labelMedium)
                        val lipPalette = listOf(0xFFE63946L, 0xFFFF5C77L, 0xFFC94C4CL, 0xFFE07A5FL, 0xFF9E1946L)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            lipPalette.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (cfg.lipColorHex == hex) 2.5.dp else 1.dp,
                                            color = if (cfg.lipColorHex == hex) Color.White else Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.updateBeautyConfig { it.copy(lipColorHex = hex) } }
                                )
                            }
                        }
                    }

                    3 -> {
                        CameraEffectSlider("Hạt Film (Grain)", cfg.filmGrain) { v ->
                            viewModel.updateBeautyConfig { it.copy(filmGrain = v) }
                        }
                        CameraEffectSlider("Light Leak", cfg.lightLeak) { v ->
                            viewModel.updateBeautyConfig { it.copy(lightLeak = v) }
                        }
                        CameraEffectSlider("Bokeh ánh sáng", cfg.bokehOverlay) { v ->
                            viewModel.updateBeautyConfig { it.copy(bokehOverlay = v) }
                        }
                        CameraEffectSlider("Lấp lánh (Sparkle)", cfg.sparkleOverlay) { v ->
                            viewModel.updateBeautyConfig { it.copy(sparkleOverlay = v) }
                        }
                        CameraEffectSlider("Đèn Flash Studio", cfg.studioFlash) { v ->
                            viewModel.updateBeautyConfig { it.copy(studioFlash = v) }
                        }
                        CameraEffectSlider("Tối góc (Vignette)", cfg.vignette) { v ->
                            viewModel.updateBeautyConfig { it.copy(vignette = v) }
                        }
                    }

                    4 -> {
                        Text(
                            "Làm mờ hậu cảnh mềm (vùng khuôn mặt được giữ nét) & chọn màu nền khung ghép.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CameraEffectSlider("Làm mờ hậu cảnh mềm", cfg.backgroundBlur) { v ->
                            viewModel.updateBeautyConfig { it.copy(backgroundBlur = v) }
                        }
                        Text("Màu nền khung ghép:", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = uiState.customBackgroundHex == null,
                                    onClick = {
                                        viewModel.updateSpacingAndRadius(uiState.cellSpacingDp, uiState.cornerRadiusDp, null)
                                    },
                                    label = { Text("Mặc định") }
                                )
                            }
                            items(listOf(0xFF0E0D14L, 0xFFFFFFFFL, 0xFFFFF0F3L, 0xFFFFF8E7L, 0xFF1D3557L)) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(hex))
                                        .border(
                                            width = if (uiState.customBackgroundHex == hex) 2.5.dp else 1.dp,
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

                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bù sáng phần cứng (EV ${cam.exposureIndex})", style = MaterialTheme.typography.labelMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = {
                                    viewModel.updateCameraSettings { it.copy(exposureIndex = (it.exposureIndex - 1).coerceAtLeast(-4)) }
                                }) { Text("−") }
                                Spacer(Modifier.width(6.dp))
                                OutlinedButton(onClick = {
                                    viewModel.updateCameraSettings { it.copy(exposureIndex = (it.exposureIndex + 1).coerceAtMost(4)) }
                                }) { Text("+") }
                            }
                        }
                        Text(
                            text = if (cam.supportsUltraWideHardware) {
                                "Zoom phần cứng (${String.format(Locale.US, "%.1f", cam.zoomRatio)}× • Hỗ trợ 0.6×)"
                            } else {
                                "Zoom phần cứng (${String.format(Locale.US, "%.1f", cam.zoomRatio)}× • Min ${String.format(Locale.US, "%.1f", cam.minHardwareZoom)}×)"
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                        Slider(
                            value = cam.zoomRatio,
                            onValueChange = { z -> viewModel.updateCameraSettings { it.copy(zoomRatio = z) } },
                            valueRange = cam.minHardwareZoom..cam.maxHardwareZoom.coerceAtLeast(cam.minHardwareZoom + 0.5f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kịch bản tạo dáng tự chụp", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = cam.scriptedAutoPose,
                                onCheckedChange = { on -> viewModel.updateCameraSettings { it.copy(scriptedAutoPose = on) } }
                            )
                        }
                        Text("Đạo cụ AR bám khuôn mặt (ML Kit)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = cam.activeArAccessoryStickerId == null,
                                    onClick = { viewModel.updateCameraSettings { it.copy(activeArAccessoryStickerId = null) } },
                                    label = { Text("Tắt AR") }
                                )
                            }
                            items(arAccessories.take(16)) { acc ->
                                FilterChip(
                                    selected = cam.activeArAccessoryStickerId == acc.id,
                                    onClick = { viewModel.updateCameraSettings { it.copy(activeArAccessoryStickerId = acc.id) } },
                                    label = { Text(acc.name) }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onClose,
                    modifier = Modifier.testTag("camera_fx_apply_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Xác nhận")
                }
            }
        }
    }
}

@Composable
private fun CameraEffectSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..1f)
    }
}
