package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.MediaActionSound
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import com.example.catalog.LayoutCatalog
import com.example.catalog.StickerCatalog
import com.example.data.local.EventEntity
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.DetectedFaceInfo
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.StickerAsset
import com.example.engine.FaceDetectionEngine
import com.example.engine.FrameCanvasRenderer
import com.example.engine.StickerCanvasRenderer
import com.example.engine.SystemAudioController
import com.example.ui.viewmodel.PhotoboothUiState
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Composable
fun CameraStudioScreen(
    uiState: PhotoboothUiState,
    events: List<EventEntity>,
    allStickers: List<StickerAsset>,
    allFilters: List<PhotoFilterPreset>,
    viewModel: PhotoboothViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraUnavailableError by remember { mutableStateOf<String?>(null) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var isBurstRunning by remember { mutableStateOf(false) }
    var burstIndexLabel by remember { mutableStateOf("") }
    var flashPulse by remember { mutableStateOf(false) }
    var focusTapOffset by remember { mutableStateOf<Offset?>(null) }
    var showEventPickerDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { viewModel.importPhotoFromPicker(it) } }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(focusTapOffset) {
        if (focusTapOffset != null) {
            delay(1100L)
            focusTapOffset = null
        }
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val shutterSound = remember {
        MediaActionSound().apply {
            runCatching { load(MediaActionSound.SHUTTER_CLICK) }
        }
    }
    val countdownToneGen = remember { SystemAudioController.createCountdownToneGenerator() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            runCatching { shutterSound.release() }
            runCatching { countdownToneGen?.release() }
        }
    }

    // Bind CameraX whenever camera permission or front/back setting changes
    LaunchedEffect(hasCameraPermission, uiState.cameraSettings.useFrontCamera) {
        if (!hasCameraPermission) return@LaunchedEffect
        try {
            val provider = ProcessCameraProvider.getInstance(context).get()
            val hasFront = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
            val hasBack = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
            if (!hasFront && !hasBack) {
                cameraUnavailableError = "Thiết bị không phát hiện camera phần cứng. Bạn có thể chọn ảnh từ thư viện hoặc dùng ảnh Studio mẫu."
                return@LaunchedEffect
            }
            val selector = when {
                uiState.cameraSettings.useFrontCamera && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                else -> CameraSelector.DEFAULT_FRONT_CAMERA
            }

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .build()

            var lastAnalyzedMs = 0L
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { analyzer ->
                    analyzer.setAnalyzer(cameraExecutor) { proxy ->
                        val now = System.currentTimeMillis()
                        if (now - lastAnalyzedMs < 350L) {
                            proxy.close()
                            return@setAnalyzer
                        }
                        lastAnalyzedMs = now
                        analyzeFrameFaces(proxy, uiState.cameraSettings.useFrontCamera) { faces ->
                            viewModel.updateLiveFaces(faces)
                        }
                    }
                }

            provider.unbindAll()
            val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, capture, analysis)
            imageCapture = capture
            boundCamera = cam
            cameraUnavailableError = null

            val zoomState = cam.cameraInfo.zoomState.value
            val minZ = zoomState?.minZoomRatio ?: 1f
            val maxZ = zoomState?.maxZoomRatio ?: 4f
            val hasFlash = cam.cameraInfo.hasFlashUnit()
            viewModel.updateCameraSettings {
                it.copy(
                    minHardwareZoom = minZ,
                    maxHardwareZoom = maxZ,
                    zoomRatio = it.zoomRatio.coerceIn(minZ, maxZ),
                    supportsUltraWideHardware = minZ <= 0.7f,
                    hasFlashUnit = hasFlash,
                    flashEnabled = if (!hasFlash || it.useFrontCamera) false else it.flashEnabled
                )
            }
        } catch (e: Exception) {
            cameraUnavailableError = "Không thể khởi động camera: ${e.localizedMessage}. Hãy kiểm tra quyền hoặc sử dụng ảnh từ thư viện."
        }
    }

    // Apply real zoom, exposure compensation & flash/torch to CameraControl
    LaunchedEffect(
        uiState.cameraSettings.zoomRatio,
        uiState.cameraSettings.exposureIndex,
        uiState.cameraSettings.flashEnabled,
        boundCamera
    ) {
        val cam = boundCamera ?: return@LaunchedEffect
        runCatching {
            cam.cameraControl.setZoomRatio(uiState.cameraSettings.zoomRatio)
            val range = cam.cameraInfo.exposureState.exposureCompensationRange
            val clampedExp = uiState.cameraSettings.exposureIndex.coerceIn(range.lower, range.upper)
            cam.cameraControl.setExposureCompensationIndex(clampedExp)
            val canTorch = cam.cameraInfo.hasFlashUnit() && !uiState.cameraSettings.useFrontCamera
            cam.cameraControl.enableTorch(canTorch && uiState.cameraSettings.flashEnabled)
            imageCapture?.flashMode = if (canTorch && uiState.cameraSettings.flashEnabled) {
                ImageCapture.FLASH_MODE_ON
            } else {
                ImageCapture.FLASH_MODE_OFF
            }
        }
    }

    fun triggerTapToFocus(tapOffset: Offset) {
        val cam = boundCamera ?: return
        focusTapOffset = tapOffset
        runCatching {
            val point = previewView.meteringPointFactory.createPoint(tapOffset.x, tapOffset.y)
            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                .build()
            cam.cameraControl.startFocusAndMetering(action)
        }
    }

    fun captureSingleShot() {
        val cap = imageCapture
        if (cap == null) {
            viewModel.reportError("Camera chưa sẵn sàng. Hãy dùng Chọn ảnh hoặc Ảnh mẫu Studio.")
            return
        }
        flashPulse = true
        val canPlaySound = SystemAudioController.shouldPlaySound(
            followSystemAudio = uiState.settingsConfig.followSystemAudio,
            state = uiState.systemAudioState
        )
        if (uiState.settingsConfig.shutterSoundEnabled && canPlaySound) {
            runCatching { shutterSound.play(MediaActionSound.SHUTTER_CLICK) }
        }
        val shouldMirror = uiState.cameraSettings.useFrontCamera && uiState.settingsConfig.mirrorFrontCamera
        cap.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bmp = imageProxyToBitmap(image, shouldMirror)
                    image.close()
                    if (bmp != null) {
                        viewModel.addCapturedBitmap(bmp)
                    } else {
                        viewModel.reportError("Lỗi giải mã ảnh từ cảm biến camera.")
                    }
                    scope.launch {
                        delay(150)
                        flashPulse = false
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    flashPulse = false
                    viewModel.reportError("Chụp ảnh thất bại: ${exception.localizedMessage}")
                }
            }
        )
    }

    fun startShootSequence() {
        if (isBurstRunning) return
        val totalShots = uiState.cameraSettings.burstCount.coerceIn(1, 10)
        val waitSecs = uiState.cameraSettings.countdownSeconds
        scope.launch {
            isBurstRunning = true
            for (shot in 1..totalShots) {
                burstIndexLabel = "Tấm $shot/$totalShots"
                if (waitSecs > 0) {
                    for (sec in waitSecs downTo 1) {
                        countdownRemaining = sec
                        val beepAllowed = uiState.settingsConfig.countdownBeepEnabled &&
                            SystemAudioController.shouldPlaySound(
                                uiState.settingsConfig.followSystemAudio,
                                uiState.systemAudioState
                            )
                        if (beepAllowed) {
                            SystemAudioController.playCountdownTone(countdownToneGen, finalTick = sec == 1)
                        }
                        delay(1000L)
                    }
                    countdownRemaining = 0
                }
                captureSingleShot()
                if (shot < totalShots) delay(900L)
            }
            burstIndexLabel = ""
            isBurstRunning = false
        }
    }

    if (showEventPickerDialog) {
        AlertDialog(
            onDismissRequest = { showEventPickerDialog = false },
            title = { Text("Chọn sự kiện Photobooth") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    events.forEach { evt ->
                        val active = evt.id == uiState.activeEventId
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectEvent(evt)
                                    showEventPickerDialog = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(evt.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${evt.eventDate} • ${evt.location.ifBlank { "Studio" }}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEventPickerDialog = false }) { Text("Đóng") }
            }
        )
    }

    val arAccessories = remember(allStickers) { allStickers.filter { it.isFaceAccessory } }
    val activeLayout = LayoutCatalog.byId(uiState.selectedLayoutId)
    val activeFrame = viewModel.currentSelectedFrame()
    val activeEventName = events.find { it.id == uiState.activeEventId }?.name ?: "Studio"
    val isOverlayCustomFrame = FrameCanvasRenderer.isUploadedCustomFrame(activeFrame) &&
        activeFrame.customFrameMode == CustomFrameMode.OVERLAY_ONLY
    val requiredSlots = when {
        isOverlayCustomFrame -> uiState.capturedPhotoPaths.size.coerceAtLeast(1)
        FrameCanvasRenderer.isUploadedCustomFrame(activeFrame) && activeFrame.customSlots.isNotEmpty() ->
            activeFrame.customSlots.size
        else -> activeLayout.slots.size
    }
    val smileReady = uiState.liveFaces.isNotEmpty() && uiState.liveFaces.all { it.smilingProbability >= 0.55f }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CameraViewportPane(
                    hasPermission = hasCameraPermission,
                    cameraError = cameraUnavailableError,
                    previewView = previewView,
                    faces = uiState.liveFaces,
                    smileReady = smileReady,
                    arAccessoryId = uiState.cameraSettings.activeArAccessoryStickerId,
                    countdown = countdownRemaining,
                    burstLabel = burstIndexLabel,
                    flashPulse = flashPulse,
                    showGrid = uiState.settingsConfig.showCameraGrid,
                    focusTapOffset = focusTapOffset,
                    activeEventName = activeEventName,
                    activeFrameName = activeFrame.name,
                    flashEnabled = uiState.cameraSettings.flashEnabled,
                    hasFlashUnit = uiState.cameraSettings.hasFlashUnit && !uiState.cameraSettings.useFrontCamera,
                    aspectRatioPreset = uiState.cameraSettings.aspectRatioPreset,
                    onTapFocus = ::triggerTapToFocus,
                    onToggleFlash = { viewModel.updateCameraSettings { it.copy(flashEnabled = !it.flashEnabled) } },
                    onOpenEventPicker = { showEventPickerDialog = true },
                    onCycleAspectRatio = {
                        val presets = listOf("3:4", "4:3", "1:1", "16:9")
                        val next = presets[(presets.indexOf(uiState.cameraSettings.aspectRatioPreset) + 1) % presets.size]
                        viewModel.updateCameraSettings { it.copy(aspectRatioPreset = next) }
                    },
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onPickPhoto = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onLoadSample = { viewModel.loadStudioSampleSet() },
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                )
                CameraControlsPane(
                    uiState = uiState,
                    viewModel = viewModel,
                    allFilters = allFilters,
                    arAccessories = arAccessories,
                    isBurstRunning = isBurstRunning,
                    requiredSlots = requiredSlots,
                    isOverlayCustomFrame = isOverlayCustomFrame,
                    onShoot = { startShootSequence() },
                    onPickPhoto = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CameraViewportPane(
                    hasPermission = hasCameraPermission,
                    cameraError = cameraUnavailableError,
                    previewView = previewView,
                    faces = uiState.liveFaces,
                    smileReady = smileReady,
                    arAccessoryId = uiState.cameraSettings.activeArAccessoryStickerId,
                    countdown = countdownRemaining,
                    burstLabel = burstIndexLabel,
                    flashPulse = flashPulse,
                    showGrid = uiState.settingsConfig.showCameraGrid,
                    focusTapOffset = focusTapOffset,
                    activeEventName = activeEventName,
                    activeFrameName = activeFrame.name,
                    flashEnabled = uiState.cameraSettings.flashEnabled,
                    hasFlashUnit = uiState.cameraSettings.hasFlashUnit && !uiState.cameraSettings.useFrontCamera,
                    aspectRatioPreset = uiState.cameraSettings.aspectRatioPreset,
                    onTapFocus = ::triggerTapToFocus,
                    onToggleFlash = { viewModel.updateCameraSettings { it.copy(flashEnabled = !it.flashEnabled) } },
                    onOpenEventPicker = { showEventPickerDialog = true },
                    onCycleAspectRatio = {
                        val presets = listOf("3:4", "4:3", "1:1", "16:9")
                        val next = presets[(presets.indexOf(uiState.cameraSettings.aspectRatioPreset) + 1) % presets.size]
                        viewModel.updateCameraSettings { it.copy(aspectRatioPreset = next) }
                    },
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onPickPhoto = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onLoadSample = { viewModel.loadStudioSampleSet() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (uiState.showCameraEffectsPanel) 0.78f else 1.05f)
                )
                CameraControlsPane(
                    uiState = uiState,
                    viewModel = viewModel,
                    allFilters = allFilters,
                    arAccessories = arAccessories,
                    isBurstRunning = isBurstRunning,
                    requiredSlots = requiredSlots,
                    isOverlayCustomFrame = isOverlayCustomFrame,
                    onShoot = { startShootSequence() },
                    onPickPhoto = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (uiState.showCameraEffectsPanel) 1.22f else 1f)
                )
            }
        }
    }
}

@Composable
private fun CameraViewportPane(
    hasPermission: Boolean,
    cameraError: String?,
    previewView: PreviewView,
    faces: List<DetectedFaceInfo>,
    smileReady: Boolean,
    arAccessoryId: String?,
    countdown: Int,
    burstLabel: String,
    flashPulse: Boolean,
    showGrid: Boolean,
    focusTapOffset: Offset?,
    activeEventName: String,
    activeFrameName: String,
    flashEnabled: Boolean,
    hasFlashUnit: Boolean,
    aspectRatioPreset: String,
    onTapFocus: (Offset) -> Unit,
    onToggleFlash: () -> Unit,
    onOpenEventPicker: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onRequestPermission: () -> Unit,
    onPickPhoto: () -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasPermission && cameraError == null) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset -> onTapFocus(offset) }
                        }
                )

                // ML Kit Face Framing, Tap-to-Focus Ring, Grid & AR Accessory Overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGrid) {
                        val gridColor = Color.White.copy(alpha = 0.25f)
                        drawLine(gridColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), strokeWidth = 1.5f)
                        drawLine(gridColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), strokeWidth = 1.5f)
                        drawLine(gridColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), strokeWidth = 1.5f)
                        drawLine(gridColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), strokeWidth = 1.5f)
                    }
                    focusTapOffset?.let { tap ->
                        drawCircle(
                            color = Color(0xFFF5B749),
                            radius = 38.dp.toPx(),
                            center = tap,
                            style = Stroke(width = 3f)
                        )
                    }
                    faces.forEach { face ->
                        val left = face.leftNorm * size.width
                        val top = face.topNorm * size.height
                        val right = face.rightNorm * size.width
                        val bottom = face.bottomNorm * size.height
                        drawRect(
                            color = if (face.smilingProbability >= 0.55f) Color(0xFF3FE0A8) else Color(0xFFF5B749),
                            topLeft = Offset(left, top),
                            size = Size(right - left, bottom - top),
                            style = Stroke(width = 3f)
                        )
                        val asset = arAccessoryId?.let { StickerCatalog.byId(it) }
                        if (asset != null) {
                            val faceW = (right - left).coerceAtLeast(48f)
                            val cx = (left + right) * 0.5f
                            val isHeadwear = asset.id.startsWith("hat") || asset.id.startsWith("crown") || asset.id.contains("ear")
                            val cy = if (isHeadwear) top - faceW * 0.12f else {
                                val eyeY = listOfNotNull(face.leftEyeYNorm, face.rightEyeYNorm)
                                if (eyeY.isNotEmpty()) eyeY.average().toFloat() * size.height else top + (bottom - top) * 0.36f
                            }
                            drawIntoCanvas { canvas ->
                                StickerCanvasRenderer.drawSticker(
                                    canvas = canvas.nativeCanvas,
                                    asset = asset,
                                    cx = cx,
                                    cy = cy,
                                    size = faceW * 0.92f,
                                    rotationDeg = -face.headEulerZ,
                                    alpha = 240
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Camera,
                        contentDescription = "Camera status",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = cameraError ?: "Cần quyền Camera để xem trước trực tiếp từ ống kính.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!hasPermission) {
                            Button(onClick = onRequestPermission, modifier = Modifier.testTag("grant_camera_button")) {
                                Text("Cấp quyền Camera")
                            }
                        }
                        OutlinedButton(onClick = onPickPhoto, modifier = Modifier.testTag("pick_photo_fallback_button")) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Chọn ảnh")
                        }
                        Button(onClick = onLoadSample, modifier = Modifier.testTag("load_sample_studio_button")) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ảnh mẫu")
                        }
                    }
                }
            }

            // Top HUD: Event Selector Pill, Face Telemetry & Hardware Flash / Ratio
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.68f),
                        modifier = Modifier
                            .clickable(onClick = onOpenEventPicker)
                            .testTag("camera_event_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Event,
                                contentDescription = "Chọn sự kiện",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = activeEventName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = "Detected faces",
                                tint = if (faces.isNotEmpty()) Color(0xFF3FE0A8) else Color(0xFFB3AEC4),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (faces.isEmpty()) "0" else "${faces.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    AnimatedVisibility(visible = smileReady) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF3FE0A8)
                        ) {
                            Text(
                                text = "Cười đẹp!",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF003826),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.68f),
                        modifier = Modifier
                            .clickable(onClick = onCycleAspectRatio)
                            .testTag("camera_aspect_ratio_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AspectRatio, contentDescription = "Tỷ lệ ảnh", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(aspectRatioPreset, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }

                    if (hasFlashUnit) {
                        Surface(
                            shape = CircleShape,
                            color = if (flashEnabled) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.68f),
                            modifier = Modifier
                                .size(34.dp)
                                .clickable(onClick = onToggleFlash)
                                .testTag("camera_flash_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                    contentDescription = "Bật/tắt đèn Flash",
                                    tint = if (flashEnabled) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom subtle active frame indicator
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.62f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Khung: $activeFrameName",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            if (burstLabel.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = burstLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (countdown > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = countdown.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = MaterialTheme.typography.displayLarge.fontSize * 2.2f),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (flashPulse) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
private fun CameraControlsPane(
    uiState: PhotoboothUiState,
    viewModel: PhotoboothViewModel,
    allFilters: List<PhotoFilterPreset>,
    arAccessories: List<StickerAsset>,
    isBurstRunning: Boolean,
    requiredSlots: Int,
    isOverlayCustomFrame: Boolean,
    onShoot: () -> Unit,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cam = uiState.cameraSettings
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Primary Shoot, Switch, Library & Effects Panel Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onShoot,
                    enabled = !isBurstRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("capture_sequence_button")
                ) {
                    Icon(Icons.Filled.Camera, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isBurstRunning) "Đang chụp..." else "Chụp ${cam.burstCount} tấm (${cam.countdownSeconds}s)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { viewModel.updateCameraSettings { it.copy(useFrontCamera = !it.useFrontCamera) } },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("switch_camera_button")
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = "Đổi camera trước sau")
                }

                IconButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("pick_photo_button")
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Chọn ảnh từ thư viện")
                }

                IconButton(
                    onClick = { viewModel.setCameraEffectsPanelOpen(!uiState.showCameraEffectsPanel) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (uiState.showCameraEffectsPanel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("toggle_camera_effects_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Hiệu ứng & Làm đẹp Camera",
                        tint = if (uiState.showCameraEffectsPanel) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Interactive 6-Tab Camera Effects Panel (never covers shutter button)
            AnimatedVisibility(visible = uiState.showCameraEffectsPanel) {
                CameraEffectsPanel(
                    uiState = uiState,
                    allFilters = allFilters,
                    arAccessories = arAccessories,
                    viewModel = viewModel,
                    onClose = { viewModel.setCameraEffectsPanelOpen(false) }
                )
            }

            // Countdown & Burst Count (1, 2, 3, 4, 6 strip presets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                listOf(0, 3, 5, 10).forEach { sec ->
                    FilterChip(
                        selected = cam.countdownSeconds == sec,
                        onClick = { viewModel.updateCameraSettings { it.copy(countdownSeconds = sec) } },
                        label = { Text("${sec}s") }
                    )
                }
                Spacer(Modifier.weight(1f))
                val sysVol = uiState.systemAudioState
                IconButton(
                    onClick = { viewModel.toggleSystemMute() },
                    modifier = Modifier.testTag("camera_volume_mute_button")
                ) {
                    Icon(
                        imageVector = if (sysVol.isMuted) Icons.AutoMirrored.Filled.VolumeOff
                        else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Tắt/bật âm thanh hệ thống"
                    )
                }
                Text("${sysVol.volumePercent}%", style = MaterialTheme.typography.labelSmall)
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item { Text("Số tấm:", style = MaterialTheme.typography.labelMedium) }
                items(listOf(1, 2, 3, 4, 6)) { count ->
                    FilterChip(
                        selected = cam.burstCount == count,
                        onClick = { viewModel.updateCameraSettings { it.copy(burstCount = count) } },
                        label = { Text("$count ảnh") }
                    )
                }
                item {
                    OutlinedButton(onClick = { viewModel.navigateTo(StudioDestination.FRAMES) }) {
                        Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Đổi khung")
                    }
                }
            }

            // Captured Filmstrip + Single-Slot Retake + Proceed to Studio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isOverlayCustomFrame) {
                        "Đã chụp: ${uiState.capturedPhotoPaths.size} ảnh (Khung phủ)"
                    } else {
                        "Đã chụp: ${uiState.capturedPhotoPaths.size}/$requiredSlots ô"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { viewModel.clearSessionPhotos() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Làm mới")
                    }
                    Button(
                        onClick = { viewModel.navigateTo(StudioDestination.STUDIO) },
                        modifier = Modifier.testTag("go_to_editor_button")
                    ) {
                        Text("Vào Studio →")
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(uiState.capturedPhotoPaths) { index, path ->
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(File(path)),
                            contentDescription = "Captured photo ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .clickable { viewModel.retakeSingleSlot(index) }
                        ) {
                            Text(
                                text = "Chụp lại #${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
private fun analyzeFrameFaces(
    imageProxy: ImageProxy,
    isFront: Boolean,
    onFaces: (List<DetectedFaceInfo>) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }
    val rot = imageProxy.imageInfo.rotationDegrees
    val input = InputImage.fromMediaImage(mediaImage, rot)
    val rotatedW = if (rot == 90 || rot == 270) imageProxy.height.toFloat() else imageProxy.width.toFloat()
    val rotatedH = if (rot == 90 || rot == 270) imageProxy.width.toFloat() else imageProxy.height.toFloat()

    FaceDetectionEngine.processInputImage(
        image = input,
        imgW = rotatedW,
        imgH = rotatedH,
        onResult = { detected ->
            if (isFront) {
                onFaces(
                    detected.map { f ->
                        f.copy(
                            leftNorm = 1f - f.rightNorm,
                            rightNorm = 1f - f.leftNorm,
                            leftEyeXNorm = f.leftEyeXNorm?.let { 1f - it },
                            rightEyeXNorm = f.rightEyeXNorm?.let { 1f - it }
                        )
                    }
                )
            } else {
                onFaces(detected)
            }
        },
        onDone = { imageProxy.close() }
    )
}

private fun imageProxyToBitmap(image: ImageProxy, mirrorHorizontal: Boolean): Bitmap? {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val matrix = Matrix().apply {
        postRotate(image.imageInfo.rotationDegrees.toFloat())
        if (mirrorHorizontal) postScale(-1f, 1f)
    }
    val transformed = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
    if (transformed !== raw) raw.recycle()
    return transformed
}
