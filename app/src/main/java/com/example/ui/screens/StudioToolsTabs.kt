package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlipToBack
import androidx.compose.material.icons.filled.FlipToFront
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.ui.components.StickerThumbnail
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import java.util.Locale

@Composable
fun FiltersAndFxTab(
    uiState: PhotoboothUiState,
    allFilters: List<PhotoFilterPreset>,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.beautyConfig
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${allFilters.size} Bộ lọc màu Studio", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { viewModel.resetAllBeautyAndEffects() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Đặt lại")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allFilters, key = { it.id }) { f ->
                    FilterChip(
                        selected = cfg.filterId == f.id,
                        onClick = { viewModel.updateBeautyConfig { it.copy(filterId = f.id) } },
                        label = { Text(f.name) }
                    )
                }
            }
        }

        item {
            EffectSliderRow("Cường độ Filter", cfg.filterIntensity) { v ->
                viewModel.updateBeautyConfig { it.copy(filterIntensity = v) }
            }
            EffectSliderRow("Làm sáng khuôn mặt", cfg.faceBrightness) { v ->
                viewModel.updateBeautyConfig { it.copy(faceBrightness = v) }
            }
            EffectSliderRow("Làm mịn da có kiểm soát", cfg.skinSmooth) { v ->
                viewModel.updateBeautyConfig { it.copy(skinSmooth = v) }
            }
            EffectSliderRow("Tông da ấm / hồng", cfg.skinWarmth) { v ->
                viewModel.updateBeautyConfig { it.copy(skinWarmth = v) }
            }
            EffectSliderRow("Làm dịu khuyết điểm nhẹ", cfg.blemishSoften) { v ->
                viewModel.updateBeautyConfig { it.copy(blemishSoften = v) }
            }
            EffectSliderRow("Làm sáng trắng ảnh", cfg.photoWhiten) { v ->
                viewModel.updateBeautyConfig { it.copy(photoWhiten = v) }
            }
            EffectSliderRow("Má hồng tự nhiên (ML Kit)", cfg.blushIntensity) { v ->
                viewModel.updateBeautyConfig { it.copy(blushIntensity = v) }
            }
            EffectSliderRow("Son môi nhẹ (ML Kit)", cfg.lipTintIntensity) { v ->
                viewModel.updateBeautyConfig { it.copy(lipTintIntensity = v) }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text("Màu son:", style = MaterialTheme.typography.labelMedium)
                listOf(0xFFE63946L, 0xFFFF5C77L, 0xFFC94C4CL, 0xFFE07A5FL, 0xFF9E1946L).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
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
            EffectSliderRow("Làm mờ hậu cảnh mềm (vùng mặt giữ nét)", cfg.backgroundBlur) { v ->
                viewModel.updateBeautyConfig { it.copy(backgroundBlur = v) }
            }
            EffectSliderRow("Hạt Film (Grain)", cfg.filmGrain) { v ->
                viewModel.updateBeautyConfig { it.copy(filmGrain = v) }
            }
            EffectSliderRow("Light Leak", cfg.lightLeak) { v ->
                viewModel.updateBeautyConfig { it.copy(lightLeak = v) }
            }
            EffectSliderRow("Bokeh ánh sáng", cfg.bokehOverlay) { v ->
                viewModel.updateBeautyConfig { it.copy(bokehOverlay = v) }
            }
            EffectSliderRow("Lấp lánh (Sparkle)", cfg.sparkleOverlay) { v ->
                viewModel.updateBeautyConfig { it.copy(sparkleOverlay = v) }
            }
            EffectSliderRow("Đèn Flash Studio", cfg.studioFlash) { v ->
                viewModel.updateBeautyConfig { it.copy(studioFlash = v) }
            }
            EffectSliderRow("Tối góc (Vignette)", cfg.vignette) { v ->
                viewModel.updateBeautyConfig { it.copy(vignette = v) }
            }
        }
    }
}

@Composable
private fun EffectSliderRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
        }
        Slider(value = value, onValueChange = onChange, valueRange = 0f..1f)
    }
}

@Composable
fun StickersStudioTab(
    uiState: PhotoboothUiState,
    allStickers: List<StickerAsset>,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<StickerCategory?>(StickerCategory.HEARTS) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredStickers = remember(allStickers, selectedCategory, showFavoritesOnly, searchQuery, uiState.favoriteStickerIds) {
        allStickers.filter { st ->
            val matchesFav = !showFavoritesOnly || st.id in uiState.favoriteStickerIds
            val matchesCat = showFavoritesOnly || searchQuery.isNotBlank() || selectedCategory == null || st.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                st.name.contains(searchQuery, ignoreCase = true) ||
                st.category.labelVi.contains(searchQuery, ignoreCase = true)
            matchesFav && matchesCat && matchesQuery
        }
    }
    val selectedSticker = uiState.placedStickers.find { it.instanceId == uiState.selectedStickerInstanceId }

    val customStickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let { viewModel.addSticker(stickerId = "custom_png", customUri = it.toString()) }
        }
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kho ${allStickers.size} Sticker", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = {
                customStickerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tải Sticker PNG")
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Tìm sticker (tim, hoa, sinh nhật...)") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sticker_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = showFavoritesOnly,
                    onClick = { showFavoritesOnly = !showFavoritesOnly },
                    label = { Text("Yêu thích (${uiState.favoriteStickerIds.size})") }
                )
            }
            items(StickerCategory.entries) { cat ->
                FilterChip(
                    selected = !showFavoritesOnly && selectedCategory == cat,
                    onClick = {
                        showFavoritesOnly = false
                        selectedCategory = cat
                    },
                    label = { Text(cat.labelVi) }
                )
            }
        }

        if (selectedSticker != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sticker đang chọn (kéo trên ảnh)", style = MaterialTheme.typography.labelLarge)
                        Row {
                            IconButton(onClick = { viewModel.updateSelectedSticker { it.copy(behindPhoto = !it.behindPhoto) } }) {
                                Icon(
                                    if (selectedSticker.behindPhoto) Icons.Filled.FlipToFront else Icons.Filled.FlipToBack,
                                    contentDescription = "Xếp lớp trước/sau ảnh"
                                )
                            }
                            IconButton(onClick = { viewModel.duplicateSelectedSticker() }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Nhân bản sticker")
                            }
                            IconButton(onClick = { viewModel.deleteSelectedSticker() }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Xóa sticker")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cỡ: ${String.format(Locale.US, "%.1f", selectedSticker.scale)}×", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = selectedSticker.scale,
                                onValueChange = { s -> viewModel.updateSelectedSticker { it.copy(scale = s) } },
                                valueRange = 0.4f..2.5f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Xoay: ${selectedSticker.rotationDeg.toInt()}°", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = selectedSticker.rotationDeg,
                                onValueChange = { r -> viewModel.updateSelectedSticker { it.copy(rotationDeg = r) } },
                                valueRange = -180f..180f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Độ mờ: ${(selectedSticker.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = selectedSticker.opacity,
                                onValueChange = { o -> viewModel.updateSelectedSticker { it.copy(opacity = o) } },
                                valueRange = 0.15f..1f
                            )
                        }
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 82.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredStickers, key = { it.id }) { st ->
                val isFav = st.id in uiState.favoriteStickerIds
                Card(
                    modifier = Modifier.clickable { viewModel.addSticker(st.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .padding(6.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StickerThumbnail(asset = st, modifier = Modifier.size(46.dp))
                            Text(st.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(
                            onClick = { viewModel.toggleFavoriteSticker(st.id) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Yêu thích sticker",
                                tint = if (isFav) Color(0xFFFF5C77) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TextOverlayTab(
    uiState: PhotoboothUiState,
    viewModel: PhotoboothViewModel,
    onRequestTextDragMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var newTextInput by remember { mutableStateOf("LOCKET MOMENTS") }
    var newColorHex by remember { mutableStateOf(0xFFFFFFFFL) }
    var newFontStyle by remember { mutableStateOf(FrameFontStyle.EDITORIAL_BOLD) }

    val selectedText = uiState.placedTexts.find { it.id == uiState.selectedTextId }
    val textColors = remember {
        listOf(0xFFFFFFFFL, 0xFF0E0D14L, 0xFFF5B749L, 0xFFFF5C77L, 0xFF3FE0A8L, 0xFF56D8E8L)
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chèn chữ & Chữ ký lên ảnh", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = newTextInput,
                        onValueChange = { newTextInput = it },
                        label = { Text("Nội dung chữ") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_new_text_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Màu:", style = MaterialTheme.typography.labelMedium)
                        textColors.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (newColorHex == hex) 2.5.dp else 1.dp,
                                        color = if (newColorHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                        shape = CircleShape
                                    )
                                    .clickable { newColorHex = hex }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(FrameFontStyle.entries) { fs ->
                            FilterChip(
                                selected = newFontStyle == fs,
                                onClick = { newFontStyle = fs },
                                label = { Text(fontStyleLabelVi(fs)) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.addPlacedText(newTextInput, newColorHex, newFontStyle)
                            onRequestTextDragMode()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_add_text_button")
                    ) {
                        Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chèn chữ lên ảnh")
                    }
                }
            }
        }

        if (uiState.placedTexts.isNotEmpty()) {
            item {
                Text("Danh sách chữ đang có (${uiState.placedTexts.size}):", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(uiState.placedTexts, key = { it.id }) { txt ->
                        FilterChip(
                            selected = uiState.selectedTextId == txt.id,
                            onClick = {
                                viewModel.selectPlacedText(txt.id)
                                onRequestTextDragMode()
                            },
                            label = { Text(txt.text, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        }

        if (selectedText != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Chỉnh chữ đang chọn (kéo trên ảnh)", style = MaterialTheme.typography.titleSmall)
                            IconButton(
                                onClick = { viewModel.deleteSelectedText() },
                                modifier = Modifier.testTag("delete_selected_text_button")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Xóa chữ")
                            }
                        }
                        OutlinedTextField(
                            value = selectedText.text,
                            onValueChange = { updated ->
                                viewModel.updateSelectedText("text_content_${selectedText.id}") {
                                    it.copy(text = updated)
                                }
                            },
                            label = { Text("Sửa nội dung") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            textColors.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selectedText.colorHex == hex) 2.5.dp else 1.dp,
                                            color = if (selectedText.colorHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            viewModel.updateSelectedText { it.copy(colorHex = hex) }
                                        }
                                )
                            }
                        }
                        Text("Cỡ chữ: ${selectedText.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = selectedText.fontSizeSp,
                            onValueChange = { sz ->
                                viewModel.updateSelectedText("text_size_${selectedText.id}") { it.copy(fontSizeSp = sz) }
                            },
                            valueRange = 12f..54f
                        )
                        Text("Xoay: ${selectedText.rotationDeg.toInt()}°", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = selectedText.rotationDeg,
                            onValueChange = { rot ->
                                viewModel.updateSelectedText("text_rot_${selectedText.id}") { it.copy(rotationDeg = rot) }
                            },
                            valueRange = -180f..180f
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Nhấn \"Chèn chữ lên ảnh\" hoặc chạm vào chữ trên ảnh để di chuyển, đổi màu & xoay.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

private fun fontStyleLabelVi(style: FrameFontStyle): String = when (style) {
    FrameFontStyle.ROMANTIC_SERIF -> "Serif"
    FrameFontStyle.PLAYFUL_ROUNDED -> "Tròn"
    FrameFontStyle.COMIC_IMPACT -> "Nổi bật"
    FrameFontStyle.MONO_TECH -> "Tech"
    FrameFontStyle.EDITORIAL_BOLD -> "Hiện đại"
}
