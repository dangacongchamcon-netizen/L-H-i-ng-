package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.catalog.DynamicCatalogStore
import com.example.catalog.FilterCatalog
import com.example.catalog.FrameCatalog
import com.example.catalog.LayoutCatalog
import com.example.catalog.ResourcePackCatalog
import com.example.catalog.StickerCatalog
import com.example.data.ai.AiDirectorRepository
import com.example.data.ai.AiDirectorSuggestion
import com.example.data.ai.FirebaseAiDirectorRepository
import com.example.data.local.AppVersionEntity
import com.example.data.local.EventEntity
import com.example.data.local.PhotoSessionEntity
import com.example.data.local.PhotoboothRepository
import com.example.data.remote.PersonalTemplateDoc
import com.example.data.remote.PersonalTemplateRepository
import com.example.data.remote.PersonalTemplateType
import com.example.domain.model.AppThemeMode
import com.example.domain.model.PersonalOverlayFrame
import com.example.domain.model.BeautyAndFxConfig
import com.example.domain.model.BoothFrameTemplate
import com.example.domain.model.CollageLayoutTemplate
import com.example.domain.model.CustomFrameDesign
import com.example.domain.model.CustomFrameMode
import com.example.domain.model.DetectedFaceInfo
import com.example.domain.model.ExportImageFormat
import com.example.domain.model.FrameCategory
import com.example.domain.model.FrameFontStyle
import com.example.domain.model.FrameOriginType
import com.example.domain.model.LayoutSlot
import com.example.domain.model.PhotoFilterPreset
import com.example.domain.model.PlacedSticker
import com.example.domain.model.PlacedText
import com.example.domain.model.PrintJobConfig
import com.example.domain.model.SavedCustomFrameOverride
import com.example.domain.model.SlotAdjustment
import com.example.domain.model.SlotFitMode
import com.example.domain.model.SlotShapeType
import com.example.domain.model.StickerAsset
import com.example.domain.model.StickerCategory
import com.example.domain.model.StickerGraphicType
import com.example.domain.model.StorageStats
import com.example.domain.model.StudioResourcePack
import com.example.domain.model.StudioSettingsConfig
import com.example.domain.model.SystemAudioState
import com.example.engine.BoothPrintManager
import com.example.engine.BulkImportEngine
import com.example.engine.BulkImportResult
import com.example.engine.FaceDetectionEngine
import com.example.engine.FrameCanvasRenderer
import com.example.engine.QrGenerator
import com.example.engine.SystemAudioController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class StudioDestination(val labelVi: String) {
    CAMERA("Chụp ảnh"),
    FRAMES("Kho khung"),
    STUDIO("Studio"),
    LIBRARY("Thư viện")
}

data class CameraHardwareSettings(
    val useFrontCamera: Boolean = true,
    val countdownSeconds: Int = 3,
    val burstCount: Int = 4,
    val scriptedAutoPose: Boolean = false,
    val exposureIndex: Int = 0,
    val previewContrast: Float = 1f,
    val zoomRatio: Float = 1f,
    val minHardwareZoom: Float = 1f,
    val maxHardwareZoom: Float = 4f,
    val supportsUltraWideHardware: Boolean = false,
    val activeArAccessoryStickerId: String? = null,
    val flashEnabled: Boolean = false,
    val hasFlashUnit: Boolean = false,
    val aspectRatioPreset: String = "3:4"
)

data class PhotoboothUiState(
    val studioBrandName: String = "Locket beta",
    val activeDestination: StudioDestination = StudioDestination.CAMERA,
    val isDarkTheme: Boolean = true,
    val activeSessionId: String = UUID.randomUUID().toString(),
    val activeEventId: String = "evt_wedding_demo",
    val selectedFrameId: String = "wed_1",
    val selectedLayoutId: String = "grid_2x2",
    val capturedPhotoPaths: List<String> = emptyList(),
    val beautyConfig: BeautyAndFxConfig = BeautyAndFxConfig(),
    val placedStickers: List<PlacedSticker> = emptyList(),
    val selectedStickerInstanceId: String? = null,
    val placedTexts: List<PlacedText> = emptyList(),
    val selectedTextId: String? = null,
    val slotAdjustments: Map<Int, SlotAdjustment> = emptyMap(),
    val cellSpacingDp: Float = 14f,
    val cornerRadiusDp: Float = 10f,
    val customBackgroundHex: Long? = null,
    val cameraSettings: CameraHardwareSettings = CameraHardwareSettings(),
    val liveFaces: List<DetectedFaceInfo> = emptyList(),
    val printConfig: PrintJobConfig = PrintJobConfig(),
    val compositePreviewBitmap: Bitmap? = null,
    val isRenderingComposite: Boolean = false,
    val lastExportedPngPath: String? = null,
    val lastExportedJpgPath: String? = null,
    val qrBitmap: Bitmap? = null,
    val shareLink: String = "",
    val externalShareConsentGranted: Boolean = false,
    val recoverableDraft: PhotoSessionEntity? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val aiDirectorResult: AiDirectorSuggestion? = null,
    val isAiLoading: Boolean = false,
    val isUploadingPersonalTemplate: Boolean = false,
    val cloudUserEmail: String? = null,
    val settingsConfig: StudioSettingsConfig = StudioSettingsConfig(),
    val storageStats: StorageStats = StorageStats(),
    val lastExportedWebpPath: String? = null,
    val lastSavedGalleryUri: String? = null,
    val lastBulkImportSummary: BulkImportResult? = null,
    val isBulkImporting: Boolean = false,
    val systemAudioState: SystemAudioState = SystemAudioState(),
    val favoriteFrameIds: Set<String> = emptySet(),
    val favoriteStickerIds: Set<String> = emptySet(),
    val favoriteSessionIds: Set<String> = emptySet(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showFrameDesigner: Boolean = false,
    val showPersonalFrameUpload: Boolean = false,
    val showCameraEffectsPanel: Boolean = false,
    val editingSlotDesignerFrameId: String? = null
)

class PhotoboothViewModel(
    application: Application,
    private val currentUserId: String,
    firestoreDb: FirebaseFirestore
) : AndroidViewModel(application) {

    private val repo = PhotoboothRepository(application)
    private val aiDirector: AiDirectorRepository = FirebaseAiDirectorRepository()
    private val personalTemplateRepo = PersonalTemplateRepository(firestoreDb)
    private val systemAudioController = SystemAudioController(application)

    val events: StateFlow<List<EventEntity>> = repo.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<PhotoSessionEntity>> = repo.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _personalFrameCache = MutableStateFlow<Map<String, PersonalOverlayFrame>>(emptyMap())

    val personalOverlayFrames: StateFlow<List<PersonalOverlayFrame>> = combine(
        repo.personalOverlayFrames,
        _personalFrameCache
    ) { dbList, cache ->
        val merged = dbList.associateBy { it.id }.toMutableMap()
        cache.forEach { (id, cached) ->
            merged[id] = cached
        }
        merged.values.sortedByDescending { it.createdAtMillis }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customFrames: StateFlow<List<BoothFrameTemplate>> = repo.customFrames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val versions: StateFlow<List<AppVersionEntity>> = repo.versions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val installedPacks: StateFlow<List<StudioResourcePack>> = repo.installedPacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalTemplates: StateFlow<List<PersonalTemplateDoc>> =
        personalTemplateRepo.observePersonalTemplates(currentUserId)
            .map { docs ->
                val companionLayouts = docs.mapNotNull { it.toCompanionFrameLayoutOrNull() }
                DynamicCatalogStore.updateFromCloudTemplates(
                    personalFrames = docs.mapNotNull { it.toBoothFrameOrNull() },
                    personalLayouts = docs.mapNotNull { it.toCollageLayoutOrNull() } + companionLayouts,
                    personalStickers = docs.mapNotNull { it.toStickerAssetOrNull() },
                    personalFilters = docs.mapNotNull { it.toPhotoFilterOrNull() }
                )
                docs
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableExpansionPacks: List<StudioResourcePack> = ResourcePackCatalog.expansionPacks

    private val _uiState = MutableStateFlow(PhotoboothUiState())
    val uiState: StateFlow<PhotoboothUiState> = _uiState.asStateFlow()

    private val _customFrameOverrides = MutableStateFlow<Map<String, SavedCustomFrameOverride>>(emptyMap())

    @Volatile
    private var latestSavedCustomFrame: BoothFrameTemplate? = null
    private var compositePreviewJob: Job? = null

    private data class StudioEditSnapshot(
        val selectedFrameId: String,
        val selectedLayoutId: String,
        val beautyConfig: BeautyAndFxConfig,
        val placedStickers: List<PlacedSticker>,
        val placedTexts: List<PlacedText>,
        val slotAdjustments: Map<Int, SlotAdjustment>,
        val cellSpacingDp: Float,
        val cornerRadiusDp: Float,
        val customBackgroundHex: Long?
    )

    private val undoStack = ArrayDeque<StudioEditSnapshot>()
    private val redoStack = ArrayDeque<StudioEditSnapshot>()
    private var lastUndoThrottleKey: String? = null
    private var lastUndoThrottleMs: Long = 0L

    private fun captureSnapshot(s: PhotoboothUiState = _uiState.value) = StudioEditSnapshot(
        selectedFrameId = s.selectedFrameId,
        selectedLayoutId = s.selectedLayoutId,
        beautyConfig = s.beautyConfig,
        placedStickers = s.placedStickers,
        placedTexts = s.placedTexts,
        slotAdjustments = s.slotAdjustments,
        cellSpacingDp = s.cellSpacingDp,
        cornerRadiusDp = s.cornerRadiusDp,
        customBackgroundHex = s.customBackgroundHex
    )

    private fun pushUndoSnapshot(throttleKey: String? = null) {
        val now = System.currentTimeMillis()
        if (throttleKey != null && throttleKey == lastUndoThrottleKey && (now - lastUndoThrottleMs) < 700L) {
            lastUndoThrottleMs = now
            return
        }
        lastUndoThrottleKey = throttleKey
        lastUndoThrottleMs = now
        if (undoStack.size >= 30) undoStack.removeFirst()
        undoStack.addLast(captureSnapshot())
        redoStack.clear()
        _uiState.update { it.copy(canUndo = undoStack.isNotEmpty(), canRedo = false) }
    }

    fun undoStudioEdit() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(captureSnapshot())
        lastUndoThrottleKey = null
        _uiState.update {
            it.copy(
                selectedFrameId = prev.selectedFrameId,
                selectedLayoutId = prev.selectedLayoutId,
                beautyConfig = prev.beautyConfig,
                placedStickers = prev.placedStickers,
                placedTexts = prev.placedTexts,
                slotAdjustments = prev.slotAdjustments,
                cellSpacingDp = prev.cellSpacingDp,
                cornerRadiusDp = prev.cornerRadiusDp,
                customBackgroundHex = prev.customBackgroundHex,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                statusMessage = "Đã hoàn tác chỉnh sửa."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun redoStudioEdit() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(captureSnapshot())
        lastUndoThrottleKey = null
        _uiState.update {
            it.copy(
                selectedFrameId = next.selectedFrameId,
                selectedLayoutId = next.selectedLayoutId,
                beautyConfig = next.beautyConfig,
                placedStickers = next.placedStickers,
                placedTexts = next.placedTexts,
                slotAdjustments = next.slotAdjustments,
                cellSpacingDp = next.cellSpacingDp,
                cornerRadiusDp = next.cornerRadiusDp,
                customBackgroundHex = next.customBackgroundHex,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                statusMessage = "Đã làm lại bước vừa hoàn tác."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    private fun applyCustomOverride(
        frame: BoothFrameTemplate,
        overrides: Map<String, SavedCustomFrameOverride>
    ): BoothFrameTemplate {
        val ov = overrides[frame.id] ?: return frame
        return frame.copy(
            originType = FrameOriginType.CUSTOM_FRAME,
            originalImagePath = ov.originalImagePath ?: frame.originalImagePath,
            originalFormat = ov.originalFormat ?: frame.originalFormat,
            originalWidthPx = if (ov.originalWidthPx > 0) ov.originalWidthPx else frame.originalWidthPx,
            originalHeightPx = if (ov.originalHeightPx > 0) ov.originalHeightPx else frame.originalHeightPx,
            ownerUserId = ov.ownerUserId ?: frame.ownerUserId,
            customFrameMode = ov.customFrameMode,
            customSlots = ov.customSlots,
            titleText = "",
            subtitleText = "",
            badgeText = "",
            ornaments = emptyList()
        )
    }

    fun currentSelectedFrame(): BoothFrameTemplate = resolveFrameById(_uiState.value.selectedFrameId)

    fun resolveFrameByIdPublic(frameId: String): BoothFrameTemplate = resolveFrameById(frameId)

    private fun resolveFrameById(frameId: String): BoothFrameTemplate {
        val cachedPersonal = _personalFrameCache.value[frameId]?.toBoothFrameTemplate()
        if (cachedPersonal != null) return cachedPersonal
        val personalMatch = personalOverlayFrames.value.find { it.id == frameId }?.toBoothFrameTemplate()
        if (personalMatch != null) return personalMatch
        val latest = latestSavedCustomFrame?.takeIf { it.id == frameId }
        if (latest != null) return applyCustomOverride(latest, _customFrameOverrides.value)
        val fromFlow = allAvailableFrames.value.find { it.id == frameId }
        if (fromFlow != null) return applyCustomOverride(fromFlow, _customFrameOverrides.value)
        val mergedCustoms = (listOfNotNull(latestSavedCustomFrame) + customFrames.value).distinctBy { it.id }
        val base = FrameCatalog.byId(frameId, mergedCustoms)
        return applyCustomOverride(base, _customFrameOverrides.value)
    }

    val allAvailableFrames: StateFlow<List<BoothFrameTemplate>> = combine(
        customFrames,
        installedPacks,
        personalTemplates,
        _customFrameOverrides
    ) { customs, packs, cloudDocs, overrides ->
        val cloudFrames = cloudDocs.mapNotNull { it.toBoothFrameOrNull() }
        (cloudFrames + customs + packs.flatMap { it.frames } + FrameCatalog.builtInFrames)
            .distinctBy { it.id }
            .map { applyCustomOverride(it, overrides) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FrameCatalog.builtInFrames)

    val allAvailableLayouts: StateFlow<List<CollageLayoutTemplate>> = combine(
        installedPacks,
        personalTemplates
    ) { packs, cloudDocs ->
        val cloudLayouts = cloudDocs.mapNotNull { it.toCollageLayoutOrNull() } +
            cloudDocs.mapNotNull { it.toCompanionFrameLayoutOrNull() }
        (cloudLayouts + packs.flatMap { it.layouts } + LayoutCatalog.allLayouts).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LayoutCatalog.allLayouts)

    val allAvailableStickers: StateFlow<List<StickerAsset>> = combine(
        installedPacks,
        personalTemplates
    ) { packs, cloudDocs ->
        val cloudStickers = cloudDocs.mapNotNull { it.toStickerAssetOrNull() }
        (cloudStickers + packs.flatMap { it.stickers } + StickerCatalog.allStickers).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StickerCatalog.allStickers)

    val allAvailableFilters: StateFlow<List<PhotoFilterPreset>> = combine(
        installedPacks,
        personalTemplates
    ) { packs, cloudDocs ->
        val cloudFilters = cloudDocs.mapNotNull { it.toPhotoFilterOrNull() }
        (cloudFilters + packs.flatMap { it.filters } + FilterCatalog.allFilters).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FilterCatalog.allFilters)

    init {
        viewModelScope.launch {
            _customFrameOverrides.value = repo.loadCustomFrameOverrides()
            repo.ensureSeedData()
            val draft = repo.getRecoverableDraft()
            if (draft != null && repo.parsePhotoPaths(draft.capturedPhotoPathsJson).isNotEmpty()) {
                _uiState.update { it.copy(recoverableDraft = draft) }
            }
            val currentBrand = repo.studioBrandName.first()
            val authUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            _uiState.update { it.copy(cloudUserEmail = authUser?.email) }
            personalTemplateRepo.ensureUserProfile(
                uid = currentUserId,
                displayName = authUser?.displayName ?: "Studio User",
                email = authUser?.email ?: "",
                photoUrl = authUser?.photoUrl?.toString(),
                studioBrandName = currentBrand
            )
            refreshStorageStats()
        }
        viewModelScope.launch {
            repo.studioBrandName.collect { brand ->
                _uiState.update { it.copy(studioBrandName = brand) }
            }
        }
        viewModelScope.launch {
            var appliedInitialCameraDefaults = false
            repo.settingsConfig.collect { cfg ->
                _uiState.update { state ->
                    val nextCam = if (!appliedInitialCameraDefaults) {
                        appliedInitialCameraDefaults = true
                        state.cameraSettings.copy(
                            countdownSeconds = cfg.defaultTimerSeconds,
                            burstCount = cfg.defaultBurstCount
                        )
                    } else state.cameraSettings
                    state.copy(
                        settingsConfig = cfg,
                        isDarkTheme = cfg.themeMode == AppThemeMode.DARK,
                        cameraSettings = nextCam
                    )
                }
            }
        }
        viewModelScope.launch {
            systemAudioController.observeSystemAudio().collect { audio ->
                _uiState.update { it.copy(systemAudioState = audio) }
            }
        }
        viewModelScope.launch {
            repo.favoriteFrameIds.collect { ids ->
                _uiState.update { it.copy(favoriteFrameIds = ids) }
            }
        }
        viewModelScope.launch {
            repo.favoriteStickerIds.collect { ids ->
                _uiState.update { it.copy(favoriteStickerIds = ids) }
            }
        }
        viewModelScope.launch {
            repo.favoriteSessionIds.collect { ids ->
                _uiState.update { it.copy(favoriteSessionIds = ids) }
            }
        }
    }

    fun adjustSystemVolume(raise: Boolean) {
        val updated = systemAudioController.adjustVolume(raise = raise, showSystemUi = true)
        _uiState.update { it.copy(systemAudioState = updated) }
    }

    fun setSystemVolumeStep(step: Int) {
        val updated = systemAudioController.setVolumeStep(step = step, showSystemUi = false)
        _uiState.update { it.copy(systemAudioState = updated) }
    }

    fun toggleSystemMute() {
        val updated = systemAudioController.toggleMute(showSystemUi = true)
        _uiState.update { it.copy(systemAudioState = updated) }
    }

    fun updateStudioBrandName(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) {
            reportError("Vui lòng nhập tên Studio hợp lệ.")
            return
        }
        viewModelScope.launch {
            repo.setStudioBrandName(trimmed)
            personalTemplateRepo.updateStudioBrandInCloud(currentUserId, trimmed)
            _uiState.update { it.copy(studioBrandName = trimmed, statusMessage = "Đã đổi tên hiển thị Studio thành \"$trimmed\" & đồng bộ Cloud.") }
            refreshCompositePreview()
        }
    }

    fun navigateTo(dest: StudioDestination) {
        if (_uiState.value.settingsConfig.kioskModeEnabled &&
            (dest == StudioDestination.STUDIO || dest == StudioDestination.LIBRARY)
        ) {
            _uiState.update {
                it.copy(statusMessage = "Chế độ Kiosk đang hoạt động. Nhấn biểu tượng ổ khóa để mở bằng PIN nếu muốn chỉnh sửa.")
            }
            return
        }
        _uiState.update {
            it.copy(
                activeDestination = dest,
                showSettingsSheet = false,
                showFrameDesigner = false,
                showPersonalFrameUpload = false,
                editingSlotDesignerFrameId = null
            )
        }
        if (dest == StudioDestination.STUDIO || dest == StudioDestination.LIBRARY) {
            refreshCompositePreview()
        }
    }

    fun openSettingsSheet(open: Boolean) {
        if (open && _uiState.value.settingsConfig.kioskModeEnabled) {
            _uiState.update {
                it.copy(statusMessage = "Chế độ Kiosk đang khóa cài đặt quản trị. Nhấn biểu tượng ổ khóa để mở bằng PIN.")
            }
            return
        }
        _uiState.update { it.copy(showSettingsSheet = open) }
    }

    fun openFrameDesigner(open: Boolean) {
        if (open && _uiState.value.settingsConfig.kioskModeEnabled) {
            _uiState.update {
                it.copy(statusMessage = "Chế độ Kiosk đang khóa trình thiết kế khung.")
            }
            return
        }
        _uiState.update { it.copy(showFrameDesigner = open) }
    }

    fun openPersonalFrameUpload(open: Boolean) {
        if (open && _uiState.value.settingsConfig.kioskModeEnabled) {
            _uiState.update {
                it.copy(statusMessage = "Chế độ Kiosk đang khóa tải khung cá nhân.")
            }
            return
        }
        _uiState.update { it.copy(showPersonalFrameUpload = open) }
    }

    fun openCustomSlotDesigner(frameId: String?) {
        if (frameId != null && _uiState.value.settingsConfig.kioskModeEnabled) {
            _uiState.update {
                it.copy(statusMessage = "Chế độ Kiosk đang khóa chỉnh sửa vùng khung.")
            }
            return
        }
        _uiState.update {
            it.copy(
                editingSlotDesignerFrameId = frameId,
                showPersonalFrameUpload = false,
                showFrameDesigner = false,
                showSettingsSheet = false
            )
        }
    }

    suspend fun inspectPersonalPngUri(uri: Uri): PhotoboothRepository.PersonalPngInspectionReport =
        repo.inspectPersonalPngUri(uri)

    suspend fun inspectCustomFrameUri(uri: Uri): PhotoboothRepository.PersonalPngInspectionReport =
        repo.inspectCustomFrameUri(uri)

    fun savePersonalOverlayFrame(
        uri: Uri,
        name: String,
        description: String,
        category: FrameCategory,
        onResult: (PhotoboothRepository.SavePersonalFrameResult) -> Unit = {}
    ) {
        saveCustomPersonalFrame(
            uri = uri,
            name = name,
            description = description,
            category = category,
            frameMode = CustomFrameMode.OVERLAY_ONLY,
            customSlots = emptyList(),
            overlayLayoutId = null,
            openSlotDesignerAfterSave = false,
            onResult = onResult
        )
    }

    fun saveCustomPersonalFrame(
        uri: Uri,
        name: String,
        description: String,
        category: FrameCategory,
        frameMode: CustomFrameMode,
        customSlots: List<LayoutSlot> = emptyList(),
        overlayLayoutId: String? = null,
        openSlotDesignerAfterSave: Boolean = false,
        onResult: (PhotoboothRepository.SavePersonalFrameResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repo.saveCustomPersonalFrameFromUri(
                uri = uri,
                name = name,
                description = description,
                category = category,
                frameMode = frameMode,
                customSlots = customSlots,
                overlayLayoutId = overlayLayoutId
            )
            when (result) {
                is PhotoboothRepository.SavePersonalFrameResult.Success -> {
                    _personalFrameCache.update { it + (result.frame.id to result.frame) }
                    latestSavedCustomFrame = result.frame.toBoothFrameTemplate()
                    _uiState.update {
                        it.copy(
                            selectedFrameId = result.frame.id,
                            customBackgroundHex = null,
                            slotAdjustments = emptyMap(),
                            showPersonalFrameUpload = false,
                            editingSlotDesignerFrameId = if (openSlotDesignerAfterSave) result.frame.id else null,
                            statusMessage = "Đã lưu khung cá nhân \"${result.frame.name}\" (${result.frame.originalFormat}, ${result.frame.frameMode.labelVi}, ${result.frame.width}×${result.frame.height} px)."
                        )
                    }
                    persistDraftSnapshot()
                    refreshCompositePreview()
                }
                is PhotoboothRepository.SavePersonalFrameResult.Duplicate -> {
                    reportError("Tệp ảnh này trùng lặp (SHA-256) với khung \"${result.existingFrame.name}\" đã lưu.")
                }
                is PhotoboothRepository.SavePersonalFrameResult.InvalidPng -> {
                    reportError(result.reason)
                }
            }
            onResult(result)
        }
    }

    fun savePersonalSlotConfiguration(
        frameId: String,
        frameMode: CustomFrameMode,
        customSlots: List<LayoutSlot>,
        overlayLayoutId: String?,
        name: String? = null,
        description: String? = null,
        category: FrameCategory? = null,
        navigateToStudio: Boolean = false
    ) {
        val normalizedSlots = customSlots.mapIndexed { idx, slot -> slot.copy(index = idx) }
        val base = resolveFrameById(frameId)
        val cleanLayoutId = overlayLayoutId?.takeIf { it.isNotBlank() && it != "single_1" }
        val updatedTemplate = base.copy(
            name = name?.trim()?.takeIf { it.isNotBlank() } ?: base.name,
            category = category ?: base.category,
            defaultLayoutId = cleanLayoutId ?: "single_1",
            customFrameMode = frameMode,
            customSlots = normalizedSlots,
            isOverlayFrame = frameMode == CustomFrameMode.OVERLAY_ONLY ||
                (personalOverlayFrames.value.find { it.id == frameId }?.hasAlphaChannel ?: base.isOverlayFrame)
        )
        if (frameId.startsWith("pers_frm_")) {
            val currentPersonal = _personalFrameCache.value[frameId]
                ?: personalOverlayFrames.value.find { it.id == frameId }
            if (currentPersonal != null) {
                _personalFrameCache.update {
                    it + (frameId to currentPersonal.copy(
                        name = name?.trim()?.takeIf { n -> n.isNotBlank() } ?: currentPersonal.name,
                        description = description?.trim() ?: currentPersonal.description,
                        category = category ?: currentPersonal.category,
                        frameMode = frameMode,
                        customSlots = normalizedSlots,
                        overlayLayoutId = cleanLayoutId
                    ))
                }
            }
            viewModelScope.launch {
                val persisted = repo.updatePersonalFrameConfiguration(
                    frameId = frameId,
                    frameMode = frameMode,
                    customSlots = normalizedSlots,
                    overlayLayoutId = cleanLayoutId,
                    name = name,
                    description = description,
                    category = category
                )
                if (persisted != null) {
                    _personalFrameCache.update { it + (frameId to persisted) }
                }
            }
        } else {
            persistCustomFrameConfig(updatedTemplate, frameMode, normalizedSlots)
        }
        latestSavedCustomFrame = updatedTemplate
        _uiState.update { state ->
            state.copy(
                selectedFrameId = frameId,
                editingSlotDesignerFrameId = null,
                activeDestination = if (navigateToStudio) StudioDestination.STUDIO else state.activeDestination,
                statusMessage = if (frameMode == CustomFrameMode.CUSTOM_SLOTS) {
                    "Đã lưu ${normalizedSlots.size} vùng ảnh cho \"${updatedTemplate.name}\" (tệp gốc giữ nguyên 100%)."
                } else {
                    "Đã lưu cấu hình Overlay cho \"${updatedTemplate.name}\"."
                }
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun deletePersonalOverlayFrame(frameId: String) {
        viewModelScope.launch {
            repo.deletePersonalOverlayFrame(frameId)
            _personalFrameCache.update { it - frameId }
            _uiState.update { state ->
                val resetFrame = if (state.selectedFrameId == frameId) FrameCatalog.builtInFrames.first().id else state.selectedFrameId
                state.copy(
                    selectedFrameId = resetFrame,
                    editingSlotDesignerFrameId = if (state.editingSlotDesignerFrameId == frameId) null else state.editingSlotDesignerFrameId,
                    statusMessage = "Đã xóa khung cá nhân khỏi thiết bị."
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun setCameraEffectsPanelOpen(open: Boolean) {
        _uiState.update { it.copy(showCameraEffectsPanel = open) }
    }

    fun toggleTheme() {
        val nextMode = if (_uiState.value.isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
        updateSettingsConfig { it.copy(themeMode = nextMode) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun reportError(msg: String) {
        _uiState.update { it.copy(errorMessage = msg) }
    }

    fun selectEvent(event: EventEntity) {
        _uiState.update {
            it.copy(
                activeEventId = event.id,
                selectedFrameId = event.defaultFrameId,
                selectedLayoutId = event.defaultLayoutId,
                statusMessage = "Đã chọn sự kiện: ${event.name}"
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun createEvent(name: String, date: String, location: String, category: FrameCategory, logoUri: String?) {
        if (name.isBlank()) {
            reportError("Vui lòng nhập tên sự kiện.")
            return
        }
        viewModelScope.launch {
            val created = repo.createEvent(name, date.ifBlank { "2026-12-31" }, location, category, logoUri)
            selectEvent(created)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repo.deleteEvent(eventId)
            _uiState.update { it.copy(statusMessage = "Đã xóa sự kiện.") }
        }
    }

    fun selectFrame(frameId: String, applyDefaultLayout: Boolean = true) {
        val frame = resolveFrameById(frameId)
        val isUploaded = FrameCanvasRenderer.isUploadedCustomFrame(frame)
        _uiState.update { state ->
            state.copy(
                selectedFrameId = frame.id,
                selectedLayoutId = if (!isUploaded && applyDefaultLayout) frame.defaultLayoutId else state.selectedLayoutId,
                customBackgroundHex = null,
                slotAdjustments = if (applyDefaultLayout) emptyMap() else state.slotAdjustments,
                statusMessage = if (isUploaded) {
                    "Đã chọn khung cá nhân \"${frame.name}\" (${frame.customFrameMode.labelVi}) — giữ nguyên thiết kế gốc."
                } else {
                    state.statusMessage
                }
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun setCustomFrameMode(frameId: String, mode: CustomFrameMode) {
        val frame = resolveFrameById(frameId)
        if (!FrameCanvasRenderer.isUploadedCustomFrame(frame)) return
        persistCustomFrameConfig(frame, mode, frame.customSlots)
        _uiState.update {
            it.copy(
                statusMessage = "Đã chuyển sang chế độ: ${mode.labelVi}."
            )
        }
    }

    fun addDrawnCustomSlot(
        frameId: String,
        leftFrac: Float,
        topFrac: Float,
        widthFrac: Float,
        heightFrac: Float
    ) {
        val frame = resolveFrameById(frameId)
        if (!FrameCanvasRenderer.isUploadedCustomFrame(frame)) return
        val w = widthFrac.coerceIn(0.08f, 0.96f)
        val h = heightFrac.coerceIn(0.08f, 0.96f)
        val l = leftFrac.coerceIn(0f, (1f - w).coerceAtLeast(0f))
        val t = topFrac.coerceIn(0f, (1f - h).coerceAtLeast(0f))
        val nextSlots = frame.customSlots + LayoutSlot(
            index = frame.customSlots.size,
            leftFrac = l,
            topFrac = t,
            widthFrac = w,
            heightFrac = h
        )
        persistCustomFrameConfig(frame, CustomFrameMode.CUSTOM_SLOTS, nextSlots)
        _uiState.update {
            it.copy(statusMessage = "Đã thêm vùng đặt ảnh #${nextSlots.size} lên khung.")
        }
    }

    fun addDefaultCustomSlot(frameId: String) {
        val frame = resolveFrameById(frameId)
        val offset = (frame.customSlots.size % 4) * 0.06f
        addDrawnCustomSlot(
            frameId = frameId,
            leftFrac = (0.25f + offset).coerceIn(0.04f, 0.55f),
            topFrac = (0.25f + offset).coerceIn(0.04f, 0.55f),
            widthFrac = 0.42f,
            heightFrac = 0.42f
        )
    }

    fun updateCustomSlotGeometry(
        frameId: String,
        slotIndex: Int,
        transform: (LayoutSlot) -> LayoutSlot
    ) {
        val frame = resolveFrameById(frameId)
        if (!FrameCanvasRenderer.isUploadedCustomFrame(frame)) return
        val updatedSlots = frame.customSlots.mapIndexed { idx, slot ->
            if (idx == slotIndex) {
                val edited = transform(slot)
                val clampedW = edited.widthFrac.coerceIn(0.08f, 1.0f)
                val clampedH = edited.heightFrac.coerceIn(0.08f, 1.0f)
                edited.copy(
                    index = idx,
                    widthFrac = clampedW,
                    heightFrac = clampedH,
                    leftFrac = edited.leftFrac.coerceIn(0f, (1f - clampedW).coerceAtLeast(0f)),
                    topFrac = edited.topFrac.coerceIn(0f, (1f - clampedH).coerceAtLeast(0f))
                )
            } else {
                slot.copy(index = idx)
            }
        }
        persistCustomFrameConfig(frame, CustomFrameMode.CUSTOM_SLOTS, updatedSlots)
    }

    fun deleteCustomSlot(frameId: String, slotIndex: Int) {
        val frame = resolveFrameById(frameId)
        if (!FrameCanvasRenderer.isUploadedCustomFrame(frame)) return
        val remaining = frame.customSlots
            .filterIndexed { idx, _ -> idx != slotIndex }
            .mapIndexed { newIdx, slot -> slot.copy(index = newIdx) }
        persistCustomFrameConfig(frame, frame.customFrameMode, remaining)
        _uiState.update {
            it.copy(statusMessage = "Đã xóa vùng ảnh #${slotIndex + 1}.")
        }
    }

    fun setCustomSlotFitMode(frameId: String, slotIndex: Int, fitMode: SlotFitMode) {
        updateCustomSlotGeometry(frameId, slotIndex) { it.copy(fitMode = fitMode) }
    }

    fun saveCustomFrameConfigExplicitly(frameId: String) {
        val frame = resolveFrameById(frameId)
        if (!FrameCanvasRenderer.isUploadedCustomFrame(frame)) return
        persistCustomFrameConfig(frame, frame.customFrameMode, frame.customSlots)
        _uiState.update {
            it.copy(statusMessage = "Đã lưu cấu hình riêng (${frame.customFrameMode.labelVi}, ${frame.customSlots.size} vùng ảnh) — tệp khung gốc giữ nguyên 100%.")
        }
    }

    private fun persistCustomFrameConfig(
        frame: BoothFrameTemplate,
        mode: CustomFrameMode,
        slots: List<LayoutSlot>
    ) {
        if (frame.id.startsWith("pers_frm_")) {
            val cleanLayoutId = frame.defaultLayoutId.takeIf { it.isNotBlank() && it != "single_1" }
            val currentPersonal = _personalFrameCache.value[frame.id]
                ?: personalOverlayFrames.value.find { it.id == frame.id }
            if (currentPersonal != null) {
                _personalFrameCache.update {
                    it + (frame.id to currentPersonal.copy(
                        frameMode = mode,
                        customSlots = slots,
                        overlayLayoutId = cleanLayoutId
                    ))
                }
            }
            viewModelScope.launch {
                val persisted = repo.updatePersonalFrameConfiguration(
                    frameId = frame.id,
                    frameMode = mode,
                    customSlots = slots,
                    overlayLayoutId = cleanLayoutId
                )
                if (persisted != null) {
                    _personalFrameCache.update { it + (frame.id to persisted) }
                }
            }
            refreshCompositePreview()
            return
        }

        val override = SavedCustomFrameOverride(
            frameId = frame.id,
            originalImagePath = frame.originalImagePath,
            originalFormat = frame.originalFormat,
            originalWidthPx = frame.originalWidthPx,
            originalHeightPx = frame.originalHeightPx,
            ownerUserId = frame.ownerUserId ?: currentUserId,
            customFrameMode = mode,
            customSlots = slots
        )
        _customFrameOverrides.value = _customFrameOverrides.value.toMutableMap().apply {
            put(frame.id, override)
        }
        viewModelScope.launch {
            repo.saveCustomFrameOverride(override)
            val existingPack = repo.getPackById("user_custom_pack")
            if (existingPack != null && existingPack.frames.any { it.id == frame.id }) {
                val updatedFrames = existingPack.frames.map { f ->
                    if (f.id == frame.id) {
                        f.copy(
                            originType = FrameOriginType.CUSTOM_FRAME,
                            customFrameMode = mode,
                            customSlots = slots,
                            titleText = "",
                            subtitleText = "",
                            badgeText = "",
                            ornaments = emptyList()
                        )
                    } else f
                }
                repo.installResourcePack(existingPack.copy(frames = updatedFrames))
            }
        }
        refreshCompositePreview()
    }

    fun selectLayout(layoutId: String) {
        pushUndoSnapshot()
        _uiState.update { it.copy(selectedLayoutId = layoutId) }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun updateSpacingAndRadius(spacingDp: Float, radiusDp: Float, customBgHex: Long?) {
        pushUndoSnapshot("spacing_bg")
        _uiState.update {
            it.copy(cellSpacingDp = spacingDp, cornerRadiusDp = radiusDp, customBackgroundHex = customBgHex)
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun updateSlotAdjustment(slotIndex: Int, transform: (SlotAdjustment) -> SlotAdjustment) {
        pushUndoSnapshot("slot_adj_$slotIndex")
        _uiState.update { state ->
            val current = state.slotAdjustments[slotIndex] ?: SlotAdjustment(slotIndex)
            val updated = state.slotAdjustments.toMutableMap().apply {
                put(slotIndex, transform(current))
            }
            state.copy(slotAdjustments = updated)
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun resetSlotAdjustment(slotIndex: Int) {
        pushUndoSnapshot()
        _uiState.update { state ->
            val updated = state.slotAdjustments.toMutableMap().apply {
                remove(slotIndex)
            }
            state.copy(slotAdjustments = updated, statusMessage = "Đã đặt lại ô #${slotIndex + 1} về mặc định.")
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun resetAllSlotAdjustments() {
        pushUndoSnapshot()
        _uiState.update {
            it.copy(slotAdjustments = emptyMap(), statusMessage = "Đã đặt lại vị trí tất cả các ô ảnh.")
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun applySlotSizeToAllSlots(sourceSlotIndex: Int) {
        pushUndoSnapshot()
        val state = _uiState.value
        val layout = LayoutCatalog.byId(state.selectedLayoutId)
        val sourceAdj = state.slotAdjustments[sourceSlotIndex] ?: SlotAdjustment(sourceSlotIndex)
        val updated = state.slotAdjustments.toMutableMap()
        layout.slots.forEach { slot ->
            val cur = updated[slot.index] ?: SlotAdjustment(slot.index)
            updated[slot.index] = cur.copy(
                sizeMultiplier = sourceAdj.sizeMultiplier,
                widthScale = sourceAdj.widthScale,
                heightScale = sourceAdj.heightScale,
                scale = sourceAdj.scale
            )
        }
        _uiState.update {
            it.copy(
                slotAdjustments = updated,
                statusMessage = "Đã áp dụng kích thước ô #${sourceSlotIndex + 1} cho toàn bộ ${layout.slots.size} ô."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun swapPhotoSlots(fromIdx: Int, toIdx: Int) {
        _uiState.update { state ->
            val list = state.capturedPhotoPaths.toMutableList()
            if (fromIdx in list.indices && toIdx in list.indices) {
                val tmp = list[fromIdx]
                list[fromIdx] = list[toIdx]
                list[toIdx] = tmp
            }
            state.copy(capturedPhotoPaths = list)
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun updateBeautyConfig(transform: (BeautyAndFxConfig) -> BeautyAndFxConfig) {
        pushUndoSnapshot("beauty_fx")
        _uiState.update { it.copy(beautyConfig = transform(it.beautyConfig)) }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun resetAllBeautyAndEffects() {
        pushUndoSnapshot()
        _uiState.update {
            it.copy(
                beautyConfig = BeautyAndFxConfig(),
                statusMessage = "Đã đặt lại toàn bộ bộ lọc, làm đẹp & hiệu ứng về tự nhiên."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun addSticker(stickerId: String, customUri: String? = null) {
        pushUndoSnapshot()
        val newSticker = PlacedSticker(
            instanceId = UUID.randomUUID().toString(),
            stickerId = stickerId,
            customImageUri = customUri
        )
        _uiState.update {
            it.copy(
                placedStickers = it.placedStickers + newSticker,
                selectedStickerInstanceId = newSticker.instanceId
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun selectStickerInstance(instanceId: String?) {
        _uiState.update { it.copy(selectedStickerInstanceId = instanceId) }
    }

    fun updateSelectedSticker(transform: (PlacedSticker) -> PlacedSticker) {
        val targetId = _uiState.value.selectedStickerInstanceId ?: return
        pushUndoSnapshot("sticker_$targetId")
        _uiState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map {
                    if (it.instanceId == targetId) transform(it) else it
                }
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun duplicateSelectedSticker() {
        val targetId = _uiState.value.selectedStickerInstanceId ?: return
        val source = _uiState.value.placedStickers.find { it.instanceId == targetId } ?: return
        pushUndoSnapshot()
        val copy = source.copy(
            instanceId = UUID.randomUUID().toString(),
            normX = (source.normX + 0.08f).coerceAtMost(0.92f),
            normY = (source.normY + 0.08f).coerceAtMost(0.92f)
        )
        _uiState.update {
            it.copy(
                placedStickers = it.placedStickers + copy,
                selectedStickerInstanceId = copy.instanceId
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun deleteSelectedSticker() {
        val targetId = _uiState.value.selectedStickerInstanceId ?: return
        pushUndoSnapshot()
        _uiState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.filterNot { it.instanceId == targetId },
                selectedStickerInstanceId = null
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun addPlacedText(
        text: String,
        colorHex: Long = 0xFFFFFFFFL,
        fontStyle: FrameFontStyle = FrameFontStyle.EDITORIAL_BOLD
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) {
            reportError("Vui lòng nhập nội dung chữ muốn chèn.")
            return
        }
        pushUndoSnapshot()
        val offsetIdx = (_uiState.value.placedTexts.size % 4) * 0.06f
        val newText = PlacedText(
            id = "txt_${UUID.randomUUID().toString().take(8)}",
            text = cleaned,
            normX = 0.5f,
            normY = (0.82f - offsetIdx).coerceIn(0.15f, 0.92f),
            colorHex = colorHex,
            fontSizeSp = 24f,
            fontStyle = fontStyle
        )
        _uiState.update {
            it.copy(
                placedTexts = it.placedTexts + newText,
                selectedTextId = newText.id,
                statusMessage = "Đã chèn chữ \"$cleaned\" lên ảnh."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun selectPlacedText(textId: String?) {
        _uiState.update { it.copy(selectedTextId = textId) }
    }

    fun updateSelectedText(throttleKey: String? = null, transform: (PlacedText) -> PlacedText) {
        val targetId = _uiState.value.selectedTextId ?: return
        pushUndoSnapshot(throttleKey ?: "text_$targetId")
        _uiState.update { state ->
            state.copy(
                placedTexts = state.placedTexts.map {
                    if (it.id == targetId) transform(it) else it
                }
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun deleteSelectedText() {
        val targetId = _uiState.value.selectedTextId ?: return
        pushUndoSnapshot()
        _uiState.update { state ->
            state.copy(
                placedTexts = state.placedTexts.filterNot { it.id == targetId },
                selectedTextId = null
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun toggleFavoriteFrame(frameId: String) {
        viewModelScope.launch {
            if (frameId.startsWith("pers_frm_")) {
                repo.togglePersonalFrameFavorite(frameId)
            } else {
                repo.toggleFavoriteFrame(frameId)
            }
        }
    }

    fun toggleFavoriteSticker(stickerId: String) {
        viewModelScope.launch { repo.toggleFavoriteSticker(stickerId) }
    }

    fun toggleFavoriteSession(sessionId: String) {
        viewModelScope.launch { repo.toggleFavoriteSession(sessionId) }
    }

    fun updateCameraSettings(transform: (CameraHardwareSettings) -> CameraHardwareSettings) {
        _uiState.update { it.copy(cameraSettings = transform(it.cameraSettings)) }
    }

    fun updateLiveFaces(faces: List<DetectedFaceInfo>) {
        _uiState.update { it.copy(liveFaces = faces) }
    }

    fun addCapturedBitmap(bitmap: Bitmap, replaceSlotIndex: Int? = null) {
        viewModelScope.launch {
            val activeEvt = currentEvent()
            val file = repo.saveBitmapToEventFolder(
                folderName = activeEvt.folderName,
                bitmap = bitmap,
                prefix = "shot",
                asPng = false,
                quality = 95
            )
            // Run face detection to check lighting/smile telemetry
            val detected = FaceDetectionEngine.detectFacesInBitmap(bitmap)
            _uiState.update { state ->
                val list = state.capturedPhotoPaths.toMutableList()
                if (replaceSlotIndex != null && replaceSlotIndex >= 0) {
                    while (list.size <= replaceSlotIndex) list.add("")
                    list[replaceSlotIndex] = file.absolutePath
                } else {
                    list.add(file.absolutePath)
                }
                state.copy(
                    capturedPhotoPaths = list,
                    liveFaces = detected,
                    statusMessage = "Đã lưu ảnh #${(replaceSlotIndex?.plus(1)) ?: list.size} vào thư mục ${activeEvt.folderName}"
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun importPhotoFromPicker(uri: Uri, replaceSlotIndex: Int? = null) {
        viewModelScope.launch {
            val activeEvt = currentEvent()
            val file = repo.copyUriToEventFolder(activeEvt.folderName, uri, "pick")
            if (file == null) {
                reportError("Không thể đọc tệp ảnh đã chọn.")
                return@launch
            }
            _uiState.update { state ->
                val list = state.capturedPhotoPaths.toMutableList()
                val nextAdjustments = state.slotAdjustments.toMutableMap()
                if (replaceSlotIndex != null && replaceSlotIndex >= 0) {
                    while (list.size <= replaceSlotIndex) list.add("")
                    list[replaceSlotIndex] = file.absolutePath
                    nextAdjustments.remove(replaceSlotIndex)
                } else {
                    list.add(file.absolutePath)
                }
                state.copy(
                    capturedPhotoPaths = list,
                    slotAdjustments = nextAdjustments,
                    statusMessage = if (replaceSlotIndex != null) {
                        "Đã thay ảnh vùng #${replaceSlotIndex + 1} thành công."
                    } else {
                        "Đã thêm ảnh từ thư viện thiết bị."
                    }
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun replaceSlotPhoto(slotIndex: Int, uri: Uri) {
        importPhotoFromPicker(uri = uri, replaceSlotIndex = slotIndex)
    }

    fun replaceAllSlotPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val activeEvt = currentEvent()
            val importedPaths = mutableListOf<String>()
            uris.forEachIndexed { idx, uri ->
                val file = repo.copyUriToEventFolder(activeEvt.folderName, uri, "batch_${idx + 1}")
                if (file != null) {
                    importedPaths.add(file.absolutePath)
                }
            }
            if (importedPaths.isEmpty()) {
                reportError("Không thể đọc các tệp ảnh đã chọn.")
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    capturedPhotoPaths = importedPaths,
                    slotAdjustments = emptyMap(),
                    statusMessage = "Đã thay thế ${importedPaths.size} ảnh cho toàn bộ các vùng."
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun clearSlotPhoto(slotIndex: Int) {
        _uiState.update { state ->
            val list = state.capturedPhotoPaths.toMutableList()
            if (slotIndex in list.indices) {
                list[slotIndex] = ""
            }
            state.copy(
                capturedPhotoPaths = list,
                statusMessage = "Đã bỏ ảnh khỏi vùng #${slotIndex + 1}."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun loadStudioSampleSet() {
        viewModelScope.launch {
            val activeEvt = currentEvent()
            val frame = resolveFrameById(_uiState.value.selectedFrameId)
            val layout = LayoutCatalog.byId(_uiState.value.selectedLayoutId)
            val needed = if (FrameCanvasRenderer.isUploadedCustomFrame(frame)) {
                when {
                    frame.customFrameMode == CustomFrameMode.CUSTOM_SLOTS && frame.customSlots.isNotEmpty() ->
                        frame.customSlots.size.coerceIn(1, 8)
                    frame.customFrameMode == CustomFrameMode.OVERLAY_ONLY && frame.defaultLayoutId != "single_1" ->
                        LayoutCatalog.byId(frame.defaultLayoutId).slots.size.coerceIn(1, 8)
                    else -> 1
                }
            } else {
                layout.slots.size.coerceIn(1, 6)
            }
            val paths = (0 until needed).map { idx ->
                repo.createSamplePhotoInEvent(activeEvt.folderName, idx).absolutePath
            }
            _uiState.update {
                it.copy(
                    capturedPhotoPaths = paths,
                    statusMessage = "Đã nạp $needed ảnh mẫu Studio để kiểm thử nhanh."
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun clearSessionPhotos() {
        undoStack.clear()
        redoStack.clear()
        _uiState.update {
            it.copy(
                activeSessionId = UUID.randomUUID().toString(),
                capturedPhotoPaths = emptyList(),
                placedStickers = emptyList(),
                placedTexts = emptyList(),
                selectedStickerInstanceId = null,
                selectedTextId = null,
                slotAdjustments = emptyMap(),
                compositePreviewBitmap = null,
                lastExportedPngPath = null,
                lastExportedJpgPath = null,
                qrBitmap = null,
                canUndo = false,
                canRedo = false,
                statusMessage = "Đã làm mới phiên chụp."
            )
        }
        persistDraftSnapshot()
    }

    fun retakeSingleSlot(slotIndex: Int) {
        _uiState.update { state ->
            val updated = state.capturedPhotoPaths.toMutableList()
            if (slotIndex in updated.indices) {
                updated.removeAt(slotIndex)
            }
            state.copy(
                capturedPhotoPaths = updated,
                activeDestination = StudioDestination.CAMERA,
                statusMessage = "Sẵn sàng chụp lại ô #${slotIndex + 1}."
            )
        }
        persistDraftSnapshot()
    }

    fun removeSessionPhotoAt(slotIndex: Int) {
        _uiState.update { state ->
            val updated = state.capturedPhotoPaths.toMutableList()
            if (slotIndex !in updated.indices) return@update state
            updated.removeAt(slotIndex)
            state.copy(
                capturedPhotoPaths = updated,
                statusMessage = "Đã xóa ảnh ở vị trí #${slotIndex + 1}."
            )
        }
        persistDraftSnapshot()
        refreshCompositePreview()
    }

    fun recoverInterruptedDraft() {
        val draft = _uiState.value.recoverableDraft ?: return
        viewModelScope.launch {
            val loadedTexts = repo.loadSessionPlacedTexts(draft.id)
            undoStack.clear()
            redoStack.clear()
            _uiState.update {
                it.copy(
                    activeSessionId = draft.id,
                    activeEventId = draft.eventId,
                    selectedLayoutId = draft.layoutId,
                    selectedFrameId = draft.frameId,
                    capturedPhotoPaths = repo.parsePhotoPaths(draft.capturedPhotoPathsJson),
                    beautyConfig = repo.parseBeautyConfig(draft.beautyConfigJson),
                    placedStickers = repo.parsePlacedStickers(draft.placedStickersJson),
                    placedTexts = loadedTexts,
                    slotAdjustments = repo.parseSlotAdjustments(draft.slotAdjustmentsJson),
                    cellSpacingDp = draft.spacingDp,
                    cornerRadiusDp = draft.cornerRadiusDp,
                    customBackgroundHex = draft.customBgHex,
                    recoverableDraft = null,
                    canUndo = false,
                    canRedo = false,
                    activeDestination = StudioDestination.STUDIO,
                    statusMessage = "Đã khôi phục phiên chụp trước khi đóng ứng dụng!"
                )
            }
            refreshCompositePreview()
        }
    }

    fun dismissDraftRecovery() {
        _uiState.update { it.copy(recoverableDraft = null) }
    }

    fun refreshCompositePreview() {
        val state = _uiState.value
        val layout = LayoutCatalog.byId(state.selectedLayoutId)
        val frame = resolveFrameById(state.selectedFrameId)
        compositePreviewJob?.cancel()
        compositePreviewJob = viewModelScope.launch {
            _uiState.update { it.copy(isRenderingComposite = true) }
            val bmp = withContext(Dispatchers.Default) {
                val ctx = getApplication<Application>()
                val isUploaded = FrameCanvasRenderer.isUploadedCustomFrame(frame)
                val slotCount = if (isUploaded) {
                    when (frame.customFrameMode) {
                        CustomFrameMode.CUSTOM_SLOTS -> maxOf(frame.customSlots.size, state.capturedPhotoPaths.size)
                        CustomFrameMode.OVERLAY_ONLY -> if (frame.defaultLayoutId != "single_1") {
                            maxOf(LayoutCatalog.byId(frame.defaultLayoutId).slots.size, state.capturedPhotoPaths.size)
                        } else {
                            state.capturedPhotoPaths.size
                        }
                    }
                } else {
                    layout.slots.size
                }
                val slotBmps = (0 until slotCount).map { idx ->
                    val path = state.capturedPhotoPaths.getOrNull(idx)
                    if (!path.isNullOrBlank()) FrameCanvasRenderer.loadBitmapSafe(ctx, path, 900) else null
                }
                val rendered = FrameCanvasRenderer.renderCompositeCollage(
                    context = ctx,
                    layout = layout,
                    frame = frame,
                    slotBitmaps = slotBmps,
                    slotAdjustments = state.slotAdjustments,
                    placedStickers = state.placedStickers,
                    placedTexts = state.placedTexts,
                    beautyConfig = state.beautyConfig,
                    spacingDp = state.cellSpacingDp,
                    cornerRadiusDp = state.cornerRadiusDp,
                    overrideBgHex = state.customBackgroundHex,
                    targetLongEdgePx = 1100,
                    studioBrandName = state.studioBrandName,
                    showDateWatermark = state.settingsConfig.autoDateWatermark,
                    isExport = false
                )
                slotBmps.forEach { it?.recycle() }
                rendered
            }
            ensureActive()
            _uiState.update { it.copy(compositePreviewBitmap = bmp, isRenderingComposite = false) }
        }
    }

    fun exportComposite(asPng: Boolean, asJpg: Boolean, exportIndividualPhotos: Boolean) {
        val format = if (asPng) ExportImageFormat.PNG else ExportImageFormat.JPG
        exportCompositeWithFormat(
            format = format,
            quality = _uiState.value.settingsConfig.exportQuality,
            saveToDeviceGallery = false,
            exportIndividualPhotos = exportIndividualPhotos
        )
    }

    fun exportCompositeWithFormat(
        format: ExportImageFormat,
        quality: Int,
        saveToDeviceGallery: Boolean,
        exportIndividualPhotos: Boolean
    ) {
        val state = _uiState.value
        if (state.capturedPhotoPaths.none { it.isNotBlank() }) {
            reportError("Chưa có ảnh nào trong phiên để xuất.")
            return
        }
        val safeQuality = quality.coerceIn(60, 100)
        viewModelScope.launch {
            _uiState.update { it.copy(isRenderingComposite = true) }
            try {
                val ctx = getApplication<Application>()
                val evt = currentEvent()
                val layout = LayoutCatalog.byId(state.selectedLayoutId)
                val frame = resolveFrameById(state.selectedFrameId)

                val highRes = withContext(Dispatchers.Default) {
                    val isUploaded = FrameCanvasRenderer.isUploadedCustomFrame(frame)
                    val slotCount = if (isUploaded) {
                        when (frame.customFrameMode) {
                            CustomFrameMode.CUSTOM_SLOTS -> maxOf(frame.customSlots.size, state.capturedPhotoPaths.size)
                            CustomFrameMode.OVERLAY_ONLY -> if (frame.defaultLayoutId != "single_1") {
                                maxOf(LayoutCatalog.byId(frame.defaultLayoutId).slots.size, state.capturedPhotoPaths.size)
                            } else {
                                state.capturedPhotoPaths.size
                            }
                        }
                    } else {
                        layout.slots.size
                    }
                    val slotBmps = (0 until slotCount).map { idx ->
                        val path = state.capturedPhotoPaths.getOrNull(idx)
                        if (!path.isNullOrBlank()) FrameCanvasRenderer.loadBitmapSafe(ctx, path, 1800) else null
                    }
                    val rendered = FrameCanvasRenderer.renderCompositeCollage(
                        context = ctx,
                        layout = layout,
                        frame = frame,
                        slotBitmaps = slotBmps,
                        slotAdjustments = state.slotAdjustments,
                        placedStickers = state.placedStickers,
                        placedTexts = state.placedTexts,
                        beautyConfig = state.beautyConfig,
                        spacingDp = state.cellSpacingDp,
                        cornerRadiusDp = state.cornerRadiusDp,
                        overrideBgHex = state.customBackgroundHex,
                        targetLongEdgePx = 2200,
                        studioBrandName = state.studioBrandName,
                        showDateWatermark = state.settingsConfig.autoDateWatermark,
                        isExport = true
                    )
                    slotBmps.forEach { it?.recycle() }
                    rendered
                }

                var pngPath: String? = state.lastExportedPngPath
                var jpgPath: String? = state.lastExportedJpgPath
                var webpPath: String? = state.lastExportedWebpPath

                val exportedFile = repo.saveBitmapToEventFolderWithFormat(
                    folderName = evt.folderName,
                    bitmap = highRes,
                    prefix = "collage",
                    format = format,
                    quality = safeQuality
                )
                when (format) {
                    ExportImageFormat.PNG -> pngPath = exportedFile.absolutePath
                    ExportImageFormat.JPG -> jpgPath = exportedFile.absolutePath
                    ExportImageFormat.WEBP -> webpPath = exportedFile.absolutePath
                }

                val galleryUri = if (saveToDeviceGallery) {
                    repo.saveBitmapToDeviceGallery(
                        bitmap = highRes,
                        displayName = "Locket_${evt.folderName}_${state.activeSessionId.take(6)}",
                        format = format,
                        quality = safeQuality
                    )?.toString()
                } else state.lastSavedGalleryUri

                if (exportIndividualPhotos) {
                    state.capturedPhotoPaths.forEachIndexed { idx, p ->
                        val src = FrameCanvasRenderer.loadBitmapSafe(ctx, p, 1800)
                        if (src != null) {
                            repo.saveBitmapToEventFolderWithFormat(evt.folderName, src, "single_${idx + 1}", format, safeQuality)
                            src.recycle()
                        }
                    }
                }
                highRes.recycle()

                val localShareUri = "photobooth://local/${evt.folderName}/${exportedFile.name}"
                val qr = withContext(Dispatchers.Default) {
                    QrGenerator.generateQrBitmap(localShareUri, 512)
                }

                repo.saveSessionPlacedTexts(state.activeSessionId, state.placedTexts)
                repo.saveSessionSnapshot(
                    sessionId = state.activeSessionId,
                    eventId = evt.id,
                    layoutId = state.selectedLayoutId,
                    frameId = state.selectedFrameId,
                    photoPaths = state.capturedPhotoPaths,
                    beautyConfig = state.beautyConfig,
                    placedStickers = state.placedStickers,
                    slotAdjustments = state.slotAdjustments,
                    spacingDp = state.cellSpacingDp,
                    cornerRadiusDp = state.cornerRadiusDp,
                    customBgHex = state.customBackgroundHex,
                    exportedPngPath = pngPath,
                    exportedJpgPath = jpgPath,
                    shareLink = localShareUri,
                    isDraft = false
                )
                refreshStorageStats()

                _uiState.update {
                    it.copy(
                        isRenderingComposite = false,
                        lastExportedPngPath = pngPath,
                        lastExportedJpgPath = jpgPath,
                        lastExportedWebpPath = webpPath,
                        lastSavedGalleryUri = galleryUri,
                        qrBitmap = qr,
                        shareLink = localShareUri,
                        statusMessage = if (saveToDeviceGallery && galleryUri != null) {
                            "Đã xuất ${format.name} (${safeQuality}%) và lưu vào Thư viện ảnh thiết bị!"
                        } else {
                            "Đã xuất ${format.name} (${safeQuality}%) vào thư mục sự kiện ${evt.folderName}!"
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isRenderingComposite = false, errorMessage = "Lỗi xuất ảnh: ${e.localizedMessage}")
                }
            }
        }
    }

    fun updatePrintConfig(transform: (PrintJobConfig) -> PrintJobConfig) {
        _uiState.update { it.copy(printConfig = transform(it.printConfig)) }
    }

    fun printCurrentComposite() {
        val state = _uiState.value
        val bmp = state.compositePreviewBitmap
        if (bmp == null) {
            reportError("Chưa có ảnh ghép để in. Hãy chọn hoặc chụp ảnh trước.")
            return
        }
        val res = BoothPrintManager.printCompositeBitmap(
            context = getApplication(),
            jobName = "Photobooth_${state.activeSessionId.take(6)}",
            bitmap = bmp,
            config = state.printConfig
        )
        res.onSuccess {
            _uiState.update { it.copy(statusMessage = "Đã mở hàng đợi máy in hệ thống Android.") }
        }.onFailure { err ->
            reportError("Không thể khởi tạo lệnh in: ${err.localizedMessage}")
        }
    }

    fun reprintSession(session: PhotoSessionEntity) {
        val path = session.exportedJpgPath ?: session.exportedPngPath
        if (path == null) {
            reportError("Phiên này chưa có bản xuất để in lại.")
            return
        }
        val bmp = FrameCanvasRenderer.loadBitmapSafe(getApplication(), path, 2200)
        if (bmp == null) {
            reportError("Không tìm thấy tệp ảnh đã lưu: $path")
            return
        }
        BoothPrintManager.printCompositeBitmap(
            context = getApplication(),
            jobName = "Reprint_${session.id.take(6)}",
            bitmap = bmp,
            config = _uiState.value.printConfig
        ).onFailure { reportError("Lỗi in lại: ${it.localizedMessage}") }
    }

    fun setExternalShareConsent(granted: Boolean, customUrlPrefix: String? = null) {
        val link = if (granted && !customUrlPrefix.isNullOrBlank()) {
            "${customUrlPrefix.trimEnd('/')}/session/${_uiState.value.activeSessionId.take(8)}"
        } else {
            val evt = currentEvent()
            "photobooth://local/${evt.folderName}/${_uiState.value.activeSessionId.take(8)}"
        }
        val qr = QrGenerator.generateQrBitmap(link, 512)
        _uiState.update {
            it.copy(
                externalShareConsentGranted = granted,
                shareLink = link,
                qrBitmap = qr
            )
        }
    }

    fun saveCustomFrameDesign(design: CustomFrameDesign) {
        val cleanedName = design.name.trim()
        if (cleanedName.length < 2) {
            reportError("Tên mẫu khung phải có ít nhất 2 ký tự.")
            return
        }
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            // Copy transient PickVisualMedia URIs to permanent internal storage before saving JSON
            val persistedElements = design.elements.map { el ->
                val uriStr = el.imageUri
                if (!uriStr.isNullOrBlank() && uriStr.startsWith("content://")) {
                    val savedPath = repo.copyUriToInternalCustomAsset(Uri.parse(uriStr), "logo")
                    if (savedPath != null) el.copy(imageUri = savedPath) else el
                } else {
                    el
                }
            }
            val cleanDesign = design.copy(name = cleanedName, elements = persistedElements)
            val preview = Bitmap.createBitmap(600, 900, Bitmap.Config.ARGB_8888).also { bmp ->
                val canvas = android.graphics.Canvas(bmp)
                FrameCanvasRenderer.renderCustomFrameDesign(canvas, 600f, 900f, cleanDesign, ctx)
            }
            repo.saveCustomFrame(cleanDesign, preview)
            preview.recycle()

            val serialized = repo.serializeCustomDesign(cleanDesign)
            latestSavedCustomFrame = BoothFrameTemplate(
                id = cleanDesign.id,
                name = cleanDesign.name,
                category = FrameCategory.ARTISTIC,
                titleText = cleanDesign.name.uppercase(),
                subtitleText = "Custom User Design",
                badgeText = "CUSTOM STUDIO",
                pattern = com.example.domain.model.FrameBackgroundPattern.SOLID_LUXE,
                borderStyle = com.example.domain.model.FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = listOf(com.example.domain.model.FrameOrnament.STARS),
                palette = com.example.domain.model.FramePalette(
                    primaryBgHex = cleanDesign.backgroundHex,
                    secondaryBgHex = cleanDesign.backgroundHex,
                    accentHex = cleanDesign.borderHex,
                    borderHex = cleanDesign.borderHex,
                    textHex = 0xFFFFFFFFL,
                    ornamentHex = cleanDesign.borderHex
                ),
                fontStyle = com.example.domain.model.FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = "grid_2x2",
                isCustom = true,
                customDesignJson = serialized,
                isOverlayFrame = cleanDesign.transparentBackground
            )

            _uiState.update {
                it.copy(
                    selectedFrameId = cleanDesign.id,
                    customBackgroundHex = null,
                    showFrameDesigner = false,
                    activeDestination = StudioDestination.STUDIO,
                    statusMessage = "Đã lưu & áp dụng khung \"${cleanDesign.name}\"!"
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun exportCustomFrameJson(design: CustomFrameDesign): File {
        val json = repo.serializeCustomDesign(design)
        val file = File(repo.getLocalShareDirectory(), "${design.id}.frame.json")
        file.writeText(json)
        _uiState.update { it.copy(statusMessage = "Đã xuất mẫu khung JSON: ${file.name}") }
        return file
    }

    fun importCustomFrameJson(json: String) {
        val parsed = repo.deserializeCustomDesign(json)
        if (parsed == null) {
            reportError("Tệp JSON mẫu khung không hợp lệ.")
            return
        }
        saveCustomFrameDesign(parsed.copy(id = "custom_${UUID.randomUUID().toString().take(8)}"))
    }

    fun requestAiDirectorPlan(query: String) {
        val evt = currentEvent()
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true, errorMessage = null) }
            val result = aiDirector.generateStudioPlan(
                eventName = evt.name,
                eventCategory = evt.dedicatedFrameCategory,
                guestQuery = query
            )
            result.onSuccess { suggestion ->
                _uiState.update { it.copy(aiDirectorResult = suggestion, isAiLoading = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAiLoading = false,
                        errorMessage = err.localizedMessage ?: "Không thể kết nối Gemini AI."
                    )
                }
            }
        }
    }

    fun installExpansionPack(pack: StudioResourcePack) {
        viewModelScope.launch {
            repo.installResourcePack(pack)
            _uiState.update {
                it.copy(
                    statusMessage = "Đã cài đặt/cập nhật ${pack.title} (+${pack.frames.size} khung, +${pack.layouts.size} bố cục, +${pack.stickers.size} sticker, +${pack.filters.size} filter)."
                )
            }
        }
    }

    fun uninstallExpansionPack(packId: String) {
        viewModelScope.launch {
            repo.uninstallResourcePack(packId)
            _uiState.update { it.copy(statusMessage = "Đã gỡ gói tài nguyên $packId (Ảnh & sự kiện vẫn được giữ nguyên).") }
        }
    }

    fun importResourcePackJson(json: String) {
        val parsed = repo.deserializeResourcePack(json)
        if (parsed == null) {
            reportError("Tệp JSON gói tài nguyên không đúng định dạng StudioResourcePack.")
            return
        }
        viewModelScope.launch {
            repo.installResourcePack(parsed)
            _uiState.update {
                it.copy(
                    statusMessage = "Đã nhập & cập nhật gói \"${parsed.title}\" (${parsed.frames.size} khung, ${parsed.layouts.size} bố cục, ${parsed.stickers.size} sticker, ${parsed.filters.size} filter)."
                )
            }
        }
    }

    fun exportResourcePackSample(pack: StudioResourcePack) {
        viewModelScope.launch {
            val file = repo.exportResourcePackJson(pack)
            _uiState.update { it.copy(statusMessage = "Đã xuất mẫu gói JSON: ${file.name}") }
        }
    }

    fun addQuickStickerToPack(
        name: String,
        badgeText: String,
        category: StickerCategory,
        primaryHex: Long,
        isFaceAccessory: Boolean
    ) {
        if (name.isBlank()) {
            reportError("Vui lòng nhập tên nhãn dán.")
            return
        }
        viewModelScope.launch {
            val existing = repo.getPackById("user_custom_pack") ?: StudioResourcePack(
                packId = "user_custom_pack",
                packVersion = "3.x-Custom",
                title = "Gói Tài Nguyên Tùy Chỉnh",
                releaseNotes = "Khung, bố cục, nhãn dán và bộ lọc do người dùng thêm."
            )
            val graphic = when {
                isFaceAccessory -> StickerGraphicType.GLASSES_HEART
                badgeText.isNotBlank() -> StickerGraphicType.CALLOUT_BADGE_VI
                else -> StickerGraphicType.STAR_SPARKLE
            }
            val newSticker = StickerAsset(
                id = "usr_st_${UUID.randomUUID().toString().take(6)}",
                name = name.trim(),
                category = category,
                graphicType = graphic,
                primaryHex = primaryHex,
                secondaryHex = 0xFFFFFFFFL,
                accentHex = 0xFFFFD166L,
                labelText = badgeText.trim().ifBlank { null },
                isFaceAccessory = isFaceAccessory
            )
            repo.installResourcePack(
                existing.copy(stickers = listOf(newSticker) + existing.stickers)
            )
            _uiState.update { it.copy(statusMessage = "Đã thêm nhãn dán \"${newSticker.name}\" vào kho Sticker!") }
        }
    }

    fun addQuickLayoutToPack(
        nameVi: String,
        rows: Int,
        cols: Int,
        shapeType: SlotShapeType
    ) {
        if (nameVi.isBlank()) {
            reportError("Vui lòng nhập tên bố cục.")
            return
        }
        val safeRows = rows.coerceIn(1, 4)
        val safeCols = cols.coerceIn(1, 4)
        viewModelScope.launch {
            val existing = repo.getPackById("user_custom_pack") ?: StudioResourcePack(
                packId = "user_custom_pack",
                packVersion = "3.x-Custom",
                title = "Gói Tài Nguyên Tùy Chỉnh",
                releaseNotes = "Khung, bố cục, nhãn dán và bộ lọc do người dùng thêm."
            )
            val total = safeRows * safeCols
            val marginX = 0.07f
            val topArea = 0.14f
            val usableW = 1f - marginX * 2f
            val usableH = 0.72f
            val gapX = 0.025f
            val gapY = 0.022f
            val cellW = (usableW - gapX * (safeCols - 1)) / safeCols
            val cellH = (usableH - gapY * (safeRows - 1)) / safeRows
            val slots = (0 until total).map { idx ->
                val r = idx / safeCols
                val c = idx % safeCols
                LayoutSlot(
                    index = idx,
                    leftFrac = marginX + c * (cellW + gapX),
                    topFrac = topArea + r * (cellH + gapY),
                    widthFrac = cellW,
                    heightFrac = cellH,
                    shapeType = shapeType
                )
            }
            val layoutId = "usr_lay_${UUID.randomUUID().toString().take(6)}"
            val newLayout = CollageLayoutTemplate(
                id = layoutId,
                name = nameVi.trim(),
                nameVi = nameVi.trim(),
                aspectRatioW = if (safeCols > safeRows) 4f else 2f,
                aspectRatioH = 3f,
                slots = slots
            )
            repo.installResourcePack(
                existing.copy(layouts = listOf(newLayout) + existing.layouts)
            )
            _uiState.update {
                it.copy(
                    selectedLayoutId = layoutId,
                    statusMessage = "Đã thêm & áp dụng bố cục \"${newLayout.nameVi}\" ($total ô)!"
                )
            }
            refreshCompositePreview()
        }
    }

    fun addQuickFilterToPack(
        name: String,
        saturation: Float,
        contrast: Float,
        warmth: Float,
        tintHex: Long,
        tintAlpha: Float
    ) {
        if (name.isBlank()) {
            reportError("Vui lòng nhập tên bộ lọc.")
            return
        }
        viewModelScope.launch {
            val existing = repo.getPackById("user_custom_pack") ?: StudioResourcePack(
                packId = "user_custom_pack",
                packVersion = "3.x-Custom",
                title = "Gói Tài Nguyên Tùy Chỉnh",
                releaseNotes = "Khung, bố cục, nhãn dán và bộ lọc do người dùng thêm."
            )
            val filterId = "usr_flt_${UUID.randomUUID().toString().take(6)}"
            val preset = PhotoFilterPreset(
                id = filterId,
                name = name.trim(),
                group = "Tùy chỉnh",
                saturation = saturation,
                contrast = contrast,
                warmth = warmth,
                tintHex = tintHex,
                tintAlpha = tintAlpha
            )
            repo.installResourcePack(
                existing.copy(filters = listOf(preset) + existing.filters)
            )
            _uiState.update {
                it.copy(
                    beautyConfig = it.beautyConfig.copy(filterId = filterId),
                    statusMessage = "Đã thêm & áp dụng bộ lọc \"${preset.name}\"!"
                )
            }
            refreshCompositePreview()
        }
    }

    fun addQuickFrameToPack(
        name: String,
        titleText: String,
        subtitleText: String,
        category: FrameCategory,
        primaryHex: Long,
        accentHex: Long,
        imageUri: Uri?,
        defaultLayoutId: String = "grid_2x2",
        customFrameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY
    ) {
        val cleaned = name.trim()
        if (cleaned.length < 2) {
            reportError("Tên khung ảnh phải có ít nhất 2 ký tự.")
            return
        }
        viewModelScope.launch {
            val frameId = "usr_frm_${UUID.randomUUID().toString().take(8)}"
            val originalAsset = if (imageUri != null) {
                repo.importOriginalUploadedFrameFile(imageUri, frameId)
                    ?: run {
                        reportError("Không thể đọc tệp ảnh khung đã chọn. Hãy thử ảnh PNG/JPG/WebP khác.")
                        return@launch
                    }
            } else {
                null
            }
            val existing = repo.getPackById("user_custom_pack") ?: StudioResourcePack(
                packId = "user_custom_pack",
                packVersion = "3.x-Custom",
                title = "Gói Tài Nguyên Tùy Chỉnh",
                releaseNotes = "Khung, bố cục, nhãn dán và bộ lọc do người dùng thêm."
            )
            val textHex = if (primaryHex == 0xFFFFF5E9L || primaryHex == 0xFFFFFFFFL) 0xFF1A1826L else 0xFFFFFFFFL
            val isUploadedCustom = originalAsset != null
            val newFrame = BoothFrameTemplate(
                id = frameId,
                name = cleaned,
                category = category,
                titleText = if (isUploadedCustom) "" else titleText.trim().ifBlank { cleaned.uppercase() },
                subtitleText = if (isUploadedCustom) "" else subtitleText.trim().ifBlank { "Custom Frame" },
                badgeText = if (isUploadedCustom) "" else "CUSTOM FRAME",
                pattern = com.example.domain.model.FrameBackgroundPattern.SILK_GRADIENT,
                borderStyle = com.example.domain.model.FrameBorderStyle.DOUBLE_GOLD_FILIGREE,
                ornaments = if (isUploadedCustom) emptyList() else listOf(com.example.domain.model.FrameOrnament.STARS),
                palette = com.example.domain.model.FramePalette(
                    primaryBgHex = primaryHex,
                    secondaryBgHex = primaryHex,
                    accentHex = accentHex,
                    borderHex = accentHex,
                    textHex = textHex,
                    ornamentHex = accentHex
                ),
                fontStyle = com.example.domain.model.FrameFontStyle.EDITORIAL_BOLD,
                defaultLayoutId = defaultLayoutId,
                customImageBase64 = originalAsset?.cloudBase64,
                isOverlayFrame = originalAsset?.hasTransparency == true,
                originType = if (isUploadedCustom) FrameOriginType.CUSTOM_FRAME else FrameOriginType.SYSTEM_FRAME,
                originalImagePath = originalAsset?.originalFilePath,
                originalFormat = originalAsset?.originalFormat,
                originalWidthPx = originalAsset?.widthPx ?: 0,
                originalHeightPx = originalAsset?.heightPx ?: 0,
                ownerUserId = currentUserId,
                customFrameMode = customFrameMode,
                customSlots = emptyList()
            )
            if (originalAsset != null) {
                val override = SavedCustomFrameOverride(
                    frameId = frameId,
                    originalImagePath = originalAsset.originalFilePath,
                    originalFormat = originalAsset.originalFormat,
                    originalWidthPx = originalAsset.widthPx,
                    originalHeightPx = originalAsset.heightPx,
                    ownerUserId = currentUserId,
                    customFrameMode = customFrameMode,
                    customSlots = emptyList()
                )
                _customFrameOverrides.value = repo.saveCustomFrameOverride(override)
            }
            repo.installResourcePack(
                existing.copy(frames = listOf(newFrame) + existing.frames)
            )
            _uiState.update { state ->
                state.copy(
                    selectedFrameId = frameId,
                    selectedLayoutId = if (isUploadedCustom) state.selectedLayoutId else newFrame.defaultLayoutId,
                    customBackgroundHex = null,
                    slotAdjustments = emptyMap(),
                    statusMessage = if (originalAsset != null) {
                        "Đã lưu khung gốc \"${newFrame.name}\" (${originalAsset.originalFormat} ${originalAsset.widthPx}×${originalAsset.heightPx}, chế độ ${customFrameMode.labelVi}) — giữ nguyên 100%!"
                    } else {
                        "Đã thêm & áp dụng khung \"${newFrame.name}\"!"
                    }
                )
            }
            persistDraftSnapshot()
            refreshCompositePreview()
        }
    }

    fun installVersionUpdate(versionCode: String, title: String, notes: String) {
        viewModelScope.launch {
            repo.applyPackUpdate(versionCode, title, notes)
            _uiState.update {
                it.copy(statusMessage = "Đã cập nhật lên phiên bản $versionCode — Toàn bộ ảnh & khung tự thiết kế được giữ nguyên.")
            }
        }
    }

    fun createDataBackup() {
        viewModelScope.launch {
            val file = repo.exportBackupJson()
            _uiState.update { it.copy(statusMessage = "Đã sao lưu dữ liệu & khung tự thiết kế: ${file.name}") }
        }
    }

    fun loadSessionIntoEditor(session: PhotoSessionEntity) {
        viewModelScope.launch {
            val loadedTexts = repo.loadSessionPlacedTexts(session.id)
            undoStack.clear()
            redoStack.clear()
            _uiState.update {
                it.copy(
                    activeSessionId = session.id,
                    activeEventId = session.eventId,
                    selectedLayoutId = session.layoutId,
                    selectedFrameId = session.frameId,
                    capturedPhotoPaths = repo.parsePhotoPaths(session.capturedPhotoPathsJson),
                    beautyConfig = repo.parseBeautyConfig(session.beautyConfigJson),
                    placedStickers = repo.parsePlacedStickers(session.placedStickersJson),
                    placedTexts = loadedTexts,
                    slotAdjustments = repo.parseSlotAdjustments(session.slotAdjustmentsJson),
                    cellSpacingDp = session.spacingDp,
                    cornerRadiusDp = session.cornerRadiusDp,
                    customBackgroundHex = session.customBgHex,
                    canUndo = false,
                    canRedo = false,
                    showSettingsSheet = false,
                    showFrameDesigner = false,
                    activeDestination = StudioDestination.STUDIO
                )
            }
            refreshCompositePreview()
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch { repo.deleteSession(sessionId) }
    }

    private fun currentEvent(): EventEntity {
        val list = events.value
        return list.find { it.id == _uiState.value.activeEventId }
            ?: list.firstOrNull()
            ?: EventEntity(
                id = "evt_wedding_demo",
                name = "Tiệc Cưới Minh & Thảo",
                eventDate = "2026-12-12",
                folderName = "wedding_minh_thao"
            )
    }

    private fun persistDraftSnapshot() {
        val s = _uiState.value
        viewModelScope.launch {
            repo.saveSessionPlacedTexts(s.activeSessionId, s.placedTexts)
            repo.saveSessionSnapshot(
                sessionId = s.activeSessionId,
                eventId = s.activeEventId,
                layoutId = s.selectedLayoutId,
                frameId = s.selectedFrameId,
                photoPaths = s.capturedPhotoPaths,
                beautyConfig = s.beautyConfig,
                placedStickers = s.placedStickers,
                slotAdjustments = s.slotAdjustments,
                spacingDp = s.cellSpacingDp,
                cornerRadiusDp = s.cornerRadiusDp,
                customBgHex = s.customBackgroundHex,
                exportedPngPath = s.lastExportedPngPath,
                exportedJpgPath = s.lastExportedJpgPath,
                shareLink = s.shareLink.ifBlank { null },
                isDraft = true
            )
        }
    }

    fun uploadPersonalTemplate(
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
        customFrameMode: CustomFrameMode = CustomFrameMode.OVERLAY_ONLY,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val cleanedTitle = title.trim()
        if (cleanedTitle.length < 2) {
            reportError("Tên mẫu cá nhân phải có ít nhất 2 ký tự.")
            onComplete(false)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPersonalTemplate = true, errorMessage = null) }
            val imageBase64 = if (imageUri != null) {
                PersonalTemplateRepository.encodeUriToSafeBase64(getApplication(), imageUri)
            } else {
                null
            }
            if (imageUri != null && imageBase64 == null) {
                _uiState.update { it.copy(isUploadingPersonalTemplate = false) }
                reportError("Không thể đọc ảnh đã chọn. Hãy chọn ảnh PNG/JPG/WebP khác.")
                onComplete(false)
                return@launch
            }
            val hasFrameFile = imageUri != null &&
                (templateType == PersonalTemplateType.FRAME || templateType == PersonalTemplateType.REQUEST_BRIEF)
            val doc = PersonalTemplateDoc(
                userId = currentUserId,
                title = cleanedTitle,
                templateType = templateType.name,
                category = category.ifBlank { FrameCategory.ARTISTIC.name },
                requestNote = requestNote.trim(),
                titleText = if (hasFrameFile) "" else titleText.trim(),
                subtitleText = if (hasFrameFile) "" else subtitleText.trim(),
                primaryHex = primaryHex,
                accentHex = accentHex,
                textHex = textHex,
                rows = rows.toLong().coerceIn(1L, 4L),
                cols = cols.toLong().coerceIn(1L, 4L),
                slotShape = slotShape.name,
                saturation = saturation.toDouble().coerceIn(0.0, 2.0),
                contrast = contrast.toDouble().coerceIn(0.5, 2.0),
                warmth = warmth.toDouble().coerceIn(-1.0, 1.0),
                isFaceAccessory = isFaceAccessory,
                imageBase64 = imageBase64
            )
            val result = personalTemplateRepo.uploadPersonalTemplate(currentUserId, doc)
            result.onSuccess { docId ->
                if (hasFrameFile && imageUri != null) {
                    val cloudFrameId = "cloud_frm_$docId"
                    val asset = repo.importOriginalUploadedFrameFile(imageUri, cloudFrameId)
                    if (asset != null) {
                        val override = SavedCustomFrameOverride(
                            frameId = cloudFrameId,
                            originalImagePath = asset.originalFilePath,
                            originalFormat = asset.originalFormat,
                            originalWidthPx = asset.widthPx,
                            originalHeightPx = asset.heightPx,
                            ownerUserId = currentUserId,
                            customFrameMode = customFrameMode,
                            customSlots = emptyList()
                        )
                        _customFrameOverrides.value = repo.saveCustomFrameOverride(override)
                    }
                }
                val savedDoc = doc.copy(id = docId)
                // Ensure DynamicCatalogStore knows immediately before preview refresh
                val updatedCloud = (listOf(savedDoc) + personalTemplates.value).distinctBy { it.id }
                val companionLayouts = updatedCloud.mapNotNull { it.toCompanionFrameLayoutOrNull() }
                DynamicCatalogStore.updateFromCloudTemplates(
                    personalFrames = updatedCloud.mapNotNull { it.toBoothFrameOrNull() },
                    personalLayouts = updatedCloud.mapNotNull { it.toCollageLayoutOrNull() } + companionLayouts,
                    personalStickers = updatedCloud.mapNotNull { it.toStickerAssetOrNull() },
                    personalFilters = updatedCloud.mapNotNull { it.toPhotoFilterOrNull() }
                )
                applyPersonalTemplateInternal(savedDoc, showBanner = false)
                _uiState.update {
                    it.copy(
                        isUploadingPersonalTemplate = false,
                        statusMessage = "Đã tải mẫu cá nhân \"$cleanedTitle\" lên Firebase Cloud & giữ nguyên thiết kế gốc!"
                    )
                }
                onComplete(true)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isUploadingPersonalTemplate = false,
                        errorMessage = "Không thể tải mẫu lên Firebase: ${err.localizedMessage ?: "Kiểm tra kết nối."}"
                    )
                }
                onComplete(false)
            }
        }
    }

    fun applyPersonalTemplate(doc: PersonalTemplateDoc) {
        applyPersonalTemplateInternal(doc, showBanner = true)
    }

    private fun applyPersonalTemplateInternal(doc: PersonalTemplateDoc, showBanner: Boolean) {
        when (doc.parsedType) {
            PersonalTemplateType.FRAME, PersonalTemplateType.REQUEST_BRIEF -> {
                doc.toBoothFrameOrNull()?.let { frame ->
                    val resolved = applyCustomOverride(frame, _customFrameOverrides.value)
                    val isUploaded = FrameCanvasRenderer.isUploadedCustomFrame(resolved)
                    _uiState.update { state ->
                        state.copy(
                            selectedFrameId = resolved.id,
                            selectedLayoutId = if (isUploaded) state.selectedLayoutId else resolved.defaultLayoutId,
                            customBackgroundHex = null,
                            slotAdjustments = emptyMap(),
                            showSettingsSheet = false,
                            showFrameDesigner = false,
                            statusMessage = if (showBanner) "Đã áp dụng mẫu khung cá nhân \"${doc.title}\"." else state.statusMessage
                        )
                    }
                    persistDraftSnapshot()
                    refreshCompositePreview()
                }
            }
            PersonalTemplateType.LAYOUT -> {
                doc.toCollageLayoutOrNull()?.let { layout ->
                    _uiState.update {
                        it.copy(
                            selectedLayoutId = layout.id,
                            showSettingsSheet = false,
                            showFrameDesigner = false,
                            statusMessage = if (showBanner) "Đã áp dụng bố cục cá nhân \"${doc.title}\"." else it.statusMessage
                        )
                    }
                    persistDraftSnapshot()
                    refreshCompositePreview()
                }
            }
            PersonalTemplateType.STICKER -> {
                doc.toStickerAssetOrNull()?.let { st ->
                    addSticker(st.id)
                    if (showBanner) {
                        _uiState.update {
                            it.copy(
                                showSettingsSheet = false,
                                statusMessage = "Đã gắn nhãn dán cá nhân \"${doc.title}\" lên ảnh!"
                            )
                        }
                    }
                }
            }
            PersonalTemplateType.FILTER -> {
                doc.toPhotoFilterOrNull()?.let { flt ->
                    _uiState.update {
                        it.copy(
                            beautyConfig = it.beautyConfig.copy(filterId = flt.id),
                            showSettingsSheet = false,
                            statusMessage = if (showBanner) "Đã áp dụng bộ lọc cá nhân \"${doc.title}\"." else it.statusMessage
                        )
                    }
                    persistDraftSnapshot()
                    refreshCompositePreview()
                }
            }
        }
    }

    fun deletePersonalTemplate(templateId: String) {
        viewModelScope.launch {
            val result = personalTemplateRepo.deletePersonalTemplate(currentUserId, templateId)
            result.onSuccess {
                _uiState.update { it.copy(statusMessage = "Đã xóa mẫu cá nhân khỏi Cloud.") }
            }.onFailure { err ->
                reportError("Không thể xóa mẫu: ${err.localizedMessage}")
            }
        }
    }

    fun updateSettingsConfig(transform: (StudioSettingsConfig) -> StudioSettingsConfig) {
        val next = transform(_uiState.value.settingsConfig)
        viewModelScope.launch {
            repo.saveSettingsConfig(next)
            _uiState.update {
                it.copy(
                    settingsConfig = next,
                    isDarkTheme = next.themeMode == AppThemeMode.DARK,
                    cameraSettings = it.cameraSettings.copy(
                        countdownSeconds = next.defaultTimerSeconds,
                        burstCount = next.defaultBurstCount
                    )
                )
            }
            refreshCompositePreview()
        }
    }

    fun resetDefaultSettings() {
        val currentPinHash = _uiState.value.settingsConfig.kioskPinSha256
        val defaults = StudioSettingsConfig(kioskPinSha256 = currentPinHash)
        viewModelScope.launch {
            repo.saveSettingsConfig(defaults)
            _uiState.update {
                it.copy(
                    settingsConfig = defaults,
                    statusMessage = "Đã khôi phục cài đặt mặc định (Ảnh & sự kiện được giữ nguyên)."
                )
            }
            refreshCompositePreview()
        }
    }

    fun enableKioskMode(pin: String) {
        val cleanPin = pin.trim()
        if (cleanPin.length < 4) {
            reportError("Mã PIN Kiosk phải có ít nhất 4 chữ số.")
            return
        }
        val hash = PhotoboothRepository.hashPinSha256(cleanPin)
        updateSettingsConfig { it.copy(kioskModeEnabled = true, kioskPinSha256 = hash) }
        _uiState.update {
            it.copy(
                activeDestination = StudioDestination.CAMERA,
                statusMessage = "Đã bật Chế độ Kiosk khóa quản trị."
            )
        }
    }

    fun unlockKioskMode(pin: String): Boolean {
        val currentHash = _uiState.value.settingsConfig.kioskPinSha256
        val inputHash = PhotoboothRepository.hashPinSha256(pin.trim())
        if (currentHash.isNotBlank() && currentHash != inputHash) {
            reportError("Mã PIN không chính xác.")
            return false
        }
        updateSettingsConfig { it.copy(kioskModeEnabled = false) }
        _uiState.update { it.copy(statusMessage = "Đã mở khóa Chế độ Kiosk.") }
        return true
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            val stats = repo.computeStorageStats()
            _uiState.update { it.copy(storageStats = stats) }
        }
    }

    fun clearTempCache() {
        viewModelScope.launch {
            val bytes = repo.clearCacheDirectory()
            val stats = repo.computeStorageStats()
            _uiState.update {
                it.copy(
                    storageStats = stats,
                    statusMessage = "Đã dọn bộ nhớ đệm (${bytes / 1024} KB). Ảnh chụp gốc vẫn an toàn."
                )
            }
        }
    }

    fun bulkImportFromZipUri(uri: Uri, asStickers: Boolean, allowDuplicates: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkImporting = true) }
            val existing = repo.importedHashes.first()
            val res = BulkImportEngine.importFromZipUri(
                context = getApplication(),
                uri = uri,
                importAsStickers = asStickers,
                existingHashes = existing,
                allowDuplicates = allowDuplicates
            )
            res.onSuccess { report ->
                if (report.importedCount > 0) {
                    repo.installResourcePack(report.pack)
                    repo.recordImportedHashes(report.newHashes)
                }
                val firstFrame = report.pack.frames.firstOrNull()
                _uiState.update {
                    it.copy(
                        isBulkImporting = false,
                        selectedFrameId = firstFrame?.id ?: it.selectedFrameId,
                        lastBulkImportSummary = report,
                        statusMessage = "Nhập ZIP: +${report.importedCount} mục, bỏ qua ${report.skippedDuplicates} trùng, lỗi ${report.failedCount}."
                    )
                }
                if (firstFrame != null) refreshCompositePreview()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBulkImporting = false,
                        errorMessage = "Lỗi nhập tệp ZIP: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    fun bulkImportFromCsvText(csvText: String, allowDuplicates: Boolean) {
        if (csvText.isBlank()) {
            reportError("Vui lòng dán hoặc chọn nội dung CSV.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkImporting = true) }
            val existing = repo.importedHashes.first()
            val report = BulkImportEngine.parseCsv(csvText, existing, allowDuplicates)
            if (report.importedCount > 0) {
                repo.installResourcePack(report.pack)
                repo.recordImportedHashes(report.newHashes)
            }
            val firstFrame = report.pack.frames.firstOrNull()
            _uiState.update {
                it.copy(
                    isBulkImporting = false,
                    selectedFrameId = firstFrame?.id ?: it.selectedFrameId,
                    lastBulkImportSummary = report,
                    statusMessage = "Nhập CSV: +${report.importedCount} mục, bỏ qua ${report.skippedDuplicates} trùng."
                )
            }
            if (firstFrame != null) refreshCompositePreview()
        }
    }

    fun bulkImportFromHttpsUrl(url: String, title: String, asSticker: Boolean, allowDuplicates: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkImporting = true) }
            val existing = repo.importedHashes.first()
            val res = BulkImportEngine.importFromHttpsImageUrl(url, title, asSticker, existing, allowDuplicates)
            res.onSuccess { report ->
                if (report.importedCount > 0) {
                    repo.installResourcePack(report.pack)
                    repo.recordImportedHashes(report.newHashes)
                }
                val firstFrame = report.pack.frames.firstOrNull()
                _uiState.update {
                    it.copy(
                        isBulkImporting = false,
                        selectedFrameId = firstFrame?.id ?: it.selectedFrameId,
                        lastBulkImportSummary = report,
                        statusMessage = if (report.importedCount > 0) {
                            "Đã tải mẫu từ URL thành công!"
                        } else {
                            "Đã bỏ qua mẫu trùng SHA-256."
                        }
                    )
                }
                if (firstFrame != null) refreshCompositePreview()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBulkImporting = false,
                        errorMessage = err.localizedMessage ?: "Không thể tải từ liên kết URL."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            application: Application,
            currentUserId: String,
            firestoreDb: FirebaseFirestore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(PhotoboothViewModel::class.java)) {
                    return PhotoboothViewModel(application, currentUserId, firestoreDb) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
