package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppThemeMode
import com.example.domain.model.StorageStats
import com.example.domain.model.StudioSettingsConfig
import com.example.domain.model.SystemAudioState

@Composable
fun SettingsAndSecuritySection(
    settings: StudioSettingsConfig,
    systemAudio: SystemAudioState,
    storageStats: StorageStats,
    userEmail: String?,
    onUpdateSettings: ((StudioSettingsConfig) -> StudioSettingsConfig) -> Unit,
    onAdjustSystemVolume: (raise: Boolean) -> Unit,
    onSetSystemVolumeStep: (step: Int) -> Unit,
    onToggleSystemMute: () -> Unit,
    onResetDefaultSettings: () -> Unit,
    onClearCache: () -> Unit,
    onEnableKioskMode: (pin: String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showKioskPinDialog by remember { mutableStateOf(false) }
    var kioskPinInput by remember { mutableStateOf("") }

    if (showKioskPinDialog) {
        AlertDialog(
            onDismissRequest = { showKioskPinDialog = false },
            title = { Text("Bật Chế độ Kiosk Sự Kiện") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Chế độ Kiosk ẩn khu vực quản trị & giữ khách ở màn hình chụp. Nhập mã PIN (tối thiểu 4 ký tự) để mở khóa sau này.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = kioskPinInput,
                        onValueChange = { kioskPinInput = it },
                        label = { Text("Mã PIN bảo vệ Kiosk") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kiosk_setup_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEnableKioskMode(kioskPinInput)
                        kioskPinInput = ""
                        showKioskPinDialog = false
                    },
                    modifier = Modifier.testTag("confirm_enable_kiosk_button")
                ) {
                    Text("Khóa & Bật Kiosk")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKioskPinDialog = false }) { Text("Hủy") }
            }
        )
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Settings Center
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Trung Tâm Cài Đặt Studio", style = MaterialTheme.typography.titleMedium)
                }

                Text("Giao diện hiển thị:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppThemeMode.entries) { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                            label = { Text(mode.labelVi) }
                        )
                    }
                }

                SettingSwitchRow(
                    title = "Lưới căn chỉnh Camera (3×3)",
                    checked = settings.showCameraGrid,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(showCameraGrid = v) } }
                )
                SettingSwitchRow(
                    title = "Lật gương Camera trước",
                    checked = settings.mirrorFrontCamera,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(mirrorFrontCamera = v) } }
                )
                SettingSwitchRow(
                    title = "Âm thanh màn trập khi chụp",
                    checked = settings.shutterSoundEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(shutterSoundEnabled = v) } }
                )
                SettingSwitchRow(
                    title = "Âm thanh đếm ngược (3-2-1)",
                    checked = settings.countdownBeepEnabled,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(countdownBeepEnabled = v) } }
                )
                SettingSwitchRow(
                    title = "Đồng bộ theo âm thanh & chế độ im lặng hệ thống",
                    checked = settings.followSystemAudio,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(followSystemAudio = v) } }
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (systemAudio.isMuted) Icons.AutoMirrored.Filled.VolumeOff
                                    else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Âm lượng hệ thống: ${systemAudio.currentVolume}/${systemAudio.maxVolume} (${systemAudio.volumePercent}%)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Text(
                                systemAudio.ringerLabelVi,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = systemAudio.currentVolume.toFloat(),
                            onValueChange = { onSetSystemVolumeStep(it.toInt()) },
                            valueRange = systemAudio.minVolume.toFloat()..systemAudio.maxVolume.toFloat(),
                            modifier = Modifier.testTag("settings_system_volume_slider")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onAdjustSystemVolume(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_volume_down_button")
                            ) { Text("Giảm (-)") }
                            OutlinedButton(
                                onClick = onToggleSystemMute,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_volume_mute_button")
                            ) { Text(if (systemAudio.isMuted) "Bật tiếng" else "Im lặng") }
                            OutlinedButton(
                                onClick = { onAdjustSystemVolume(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_volume_up_button")
                            ) { Text("Tăng (+)") }
                        }
                    }
                }

                SettingSwitchRow(
                    title = "Tự động đóng dấu ngày trên ảnh ghép",
                    checked = settings.autoDateWatermark,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoDateWatermark = v) } }
                )

                Text(
                    "Chất lượng xuất mặc định: ${settings.exportQuality}%",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = settings.exportQuality.toFloat(),
                    onValueChange = { q -> onUpdateSettings { it.copy(exportQuality = q.toInt()) } },
                    valueRange = 60f..100f
                )

                // Storage management
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val eventMb = String.format(java.util.Locale.US, "%.2f", storageStats.totalEventBytes / (1024.0 * 1024.0))
                        val cacheKb = storageStats.cacheBytes / 1024L
                        Text(
                            "Dung lượng cục bộ: ${storageStats.eventPhotosCount} tệp sự kiện ($eventMb MB) • Cache: $cacheKb KB",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onClearCache,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Dọn Cache")
                            }
                            OutlinedButton(
                                onClick = onResetDefaultSettings,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mặc định")
                            }
                        }
                    }
                }
            }
        }

        // Security Center
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Trung Tâm Bảo Mật & Kiosk", style = MaterialTheme.typography.titleMedium)
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Tài khoản Google: ${userEmail ?: "Đã xác thực"}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text("• Local-first: Ảnh chụp lưu cục bộ, không tự động tải lên máy chủ hay gửi AI.", style = MaterialTheme.typography.bodySmall)
                        Text("• Firestore Rules: Chỉ chủ sở hữu tài khoản mới đọc/ghi mẫu cá nhân.", style = MaterialTheme.typography.bodySmall)
                        Text("• Nhập hàng loạt: Kiểm tra MIME, chặn tệp thực thi & chống trùng SHA-256.", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showKioskPinDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("enable_kiosk_button")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bật Chế độ Kiosk")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("security_sign_out_button")
                    ) {
                        Text("Đăng xuất")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
