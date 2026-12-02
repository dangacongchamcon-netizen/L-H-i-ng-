package com.example

import android.app.Application
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoFilter
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.domain.model.AppThemeMode
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.screens.CameraStudioScreen
import com.example.ui.screens.CustomSlotDesignerScreen
import com.example.ui.screens.EditorStudioScreen
import com.example.ui.screens.EventsAndSystemScreen
import com.example.ui.screens.FrameDesignerScreen
import com.example.ui.screens.FramesGalleryScreen
import com.example.ui.screens.LibraryAndExportScreen
import com.example.ui.screens.PersonalFrameUploadScreen
import com.example.ui.theme.PhotoboothProTheme
import com.example.ui.viewmodel.PhotoboothViewModel
import com.example.ui.viewmodel.StudioDestination
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            PhotoboothProTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    onThemeChanged = { isDarkTheme = it }
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    onThemeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var isCheckingAutoSignIn by remember { mutableStateOf(auth.currentUser == null) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                isCheckingAutoSignIn = false
            }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(context)
            isCheckingAutoSignIn = false
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(isCheckingAutoSignIn = isCheckingAutoSignIn)
    } else {
        key(user.uid) {
            val firestoreDb = remember(user.uid) {
                FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
            }
            val viewModel: PhotoboothViewModel = viewModel(
                key = user.uid,
                factory = PhotoboothViewModel.factory(
                    application = context.applicationContext as Application,
                    currentUserId = user.uid,
                    firestoreDb = firestoreDb
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val resolvedDark = when (uiState.settingsConfig.themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemDark
            }
            LaunchedEffect(resolvedDark) {
                onThemeChanged(resolvedDark)
            }
            PhotoboothProApp(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoboothProApp(viewModel: PhotoboothViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val allFrames by viewModel.allAvailableFrames.collectAsStateWithLifecycle()
    val allLayouts by viewModel.allAvailableLayouts.collectAsStateWithLifecycle()
    val allStickers by viewModel.allAvailableStickers.collectAsStateWithLifecycle()
    val allFilters by viewModel.allAvailableFilters.collectAsStateWithLifecycle()
    val installedPacks by viewModel.installedPacks.collectAsStateWithLifecycle()
    val personalTemplates by viewModel.personalTemplates.collectAsStateWithLifecycle()
    val personalOverlayFrames by viewModel.personalOverlayFrames.collectAsStateWithLifecycle()
    val versions by viewModel.versions.collectAsStateWithLifecycle()
    var openPersonalFilterOnNextGallery by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage, uiState.errorMessage) {
        val msg = uiState.errorMessage ?: uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    when {
        uiState.editingSlotDesignerFrameId != null -> {
            BackHandler {
                viewModel.openCustomSlotDesigner(null)
            }
        }
        uiState.showPersonalFrameUpload -> {
            BackHandler {
                viewModel.openPersonalFrameUpload(false)
            }
        }
        uiState.showFrameDesigner -> {
            BackHandler {
                viewModel.openFrameDesigner(false)
            }
        }
        uiState.showSettingsSheet -> {
            BackHandler {
                viewModel.openSettingsSheet(false)
            }
        }
        uiState.activeDestination != StudioDestination.CAMERA -> {
            BackHandler {
                viewModel.navigateTo(StudioDestination.CAMERA)
            }
        }
    }

    if (uiState.recoverableDraft != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDraftRecovery() },
            title = { Text("Khôi phục phiên chụp chưa hoàn tất") },
            text = {
                Text("Ứng dụng phát hiện một phiên chụp trước đó chưa được xuất. Bạn có muốn khôi phục lại ảnh và bố cục vừa chỉnh không?")
            },
            confirmButton = {
                Button(onClick = { viewModel.recoverInterruptedDraft() }) {
                    Text("Khôi phục ngay")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDraftRecovery() }) {
                    Text("Bỏ qua")
                }
            }
        )
    }

    val activeEventName = events.find { it.id == uiState.activeEventId }?.name ?: "Studio"
    val isKiosk = uiState.settingsConfig.kioskModeEnabled
    var showUnlockKioskDialog by remember { mutableStateOf(false) }
    var unlockPinInput by remember { mutableStateOf("") }
    var showVolumeDialog by remember { mutableStateOf(false) }

    if (showVolumeDialog) {
        val sysAudio = uiState.systemAudioState
        AlertDialog(
            onDismissRequest = { showVolumeDialog = false },
            title = { Text("Âm lượng theo hệ thống (${sysAudio.volumePercent}%)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Mức âm lượng: ${sysAudio.currentVolume}/${sysAudio.maxVolume} • Chế độ máy: ${sysAudio.ringerLabelVi}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = sysAudio.currentVolume.toFloat(),
                        onValueChange = { viewModel.setSystemVolumeStep(it.toInt()) },
                        valueRange = sysAudio.minVolume.toFloat()..sysAudio.maxVolume.toFloat(),
                        modifier = Modifier.testTag("system_volume_dialog_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.adjustSystemVolume(raise = false) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Giảm (-)") }
                        OutlinedButton(
                            onClick = { viewModel.toggleSystemMute() },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (sysAudio.isMuted) "Bật tiếng" else "Tắt tiếng") }
                        OutlinedButton(
                            onClick = { viewModel.adjustSystemVolume(raise = true) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Tăng (+)") }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showVolumeDialog = false }) { Text("Xong") }
            }
        )
    }

    if (showUnlockKioskDialog) {
        AlertDialog(
            onDismissRequest = { showUnlockKioskDialog = false },
            title = { Text("Mở khóa Chế độ Kiosk") },
            text = {
                OutlinedTextField(
                    value = unlockPinInput,
                    onValueChange = { unlockPinInput = it },
                    label = { Text("Nhập mã PIN quản trị") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.testTag("unlock_kiosk_pin_input")
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (viewModel.unlockKioskMode(unlockPinInput)) {
                        unlockPinInput = ""
                        showUnlockKioskDialog = false
                    }
                }) { Text("Mở khóa") }
            },
            dismissButton = {
                TextButton(onClick = { showUnlockKioskDialog = false }) { Text("Hủy") }
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isKiosk) "${uiState.studioBrandName}  •  KIOSK ($activeEventName)"
                            else "${uiState.studioBrandName}  •  $activeEventName",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        if (isKiosk) {
                            IconButton(
                                onClick = { showUnlockKioskDialog = true },
                                modifier = Modifier.testTag("unlock_kiosk_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Mở khóa chế độ Kiosk"
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { viewModel.openSettingsSheet(!uiState.showSettingsSheet) },
                                modifier = Modifier.testTag("topbar_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Cài đặt, Sự kiện & Gói tài nguyên",
                                    tint = if (uiState.showSettingsSheet) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { showVolumeDialog = true },
                                modifier = Modifier.testTag("topbar_volume_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.systemAudioState.isMuted) Icons.AutoMirrored.Filled.VolumeOff
                                    else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Điều chỉnh âm lượng hệ thống"
                                )
                            }
                            IconButton(onClick = { viewModel.toggleTheme() }) {
                                Icon(
                                    imageVector = if (uiState.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "Đổi giao diện Sáng / Tối"
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        GoogleAuthHelper.signOut(context)
                                    }
                                },
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Đăng xuất tài khoản"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!useRail && !isKiosk) {
                    NavigationBar {
                        StudioDestination.entries.forEach { dest ->
                            val selected = uiState.activeDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = iconForDestination(dest, selected),
                                        contentDescription = dest.labelVi
                                    )
                                },
                                label = { Text(dest.labelVi, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isKiosk) {
                    NavigationRail {
                        StudioDestination.entries.forEach { dest ->
                            val selected = uiState.activeDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = iconForDestination(dest, selected),
                                        contentDescription = dest.labelVi
                                    )
                                },
                                label = { Text(dest.labelVi, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val editingSlotFrameId = uiState.editingSlotDesignerFrameId
                    when {
                        editingSlotFrameId != null -> CustomSlotDesignerScreen(
                            frame = viewModel.resolveFrameByIdPublic(editingSlotFrameId),
                            allLayouts = allLayouts,
                            viewModel = viewModel,
                            onClose = { viewModel.openCustomSlotDesigner(null) }
                        )
                        uiState.showPersonalFrameUpload -> PersonalFrameUploadScreen(
                            viewModel = viewModel,
                            onSaved = {
                                openPersonalFilterOnNextGallery = true
                                viewModel.navigateTo(StudioDestination.STUDIO)
                            },
                            onClose = { viewModel.openPersonalFrameUpload(false) }
                        )
                        uiState.showFrameDesigner -> FrameDesignerScreen(
                            viewModel = viewModel,
                            onClose = { viewModel.openFrameDesigner(false) }
                        )
                        uiState.showSettingsSheet -> EventsAndSystemScreen(
                            uiState = uiState,
                            events = events,
                            sessions = sessions,
                            versions = versions,
                            allFramesCount = allFrames.size,
                            allLayoutsCount = allLayouts.size,
                            allStickersCount = allStickers.size,
                            allFiltersCount = allFilters.size,
                            installedPacks = installedPacks,
                            personalTemplates = personalTemplates,
                            viewModel = viewModel,
                            onClose = { viewModel.openSettingsSheet(false) }
                        )
                        else -> when (uiState.activeDestination) {
                            StudioDestination.CAMERA -> CameraStudioScreen(
                                uiState = uiState,
                                events = events,
                                allStickers = allStickers,
                                allFilters = allFilters,
                                viewModel = viewModel
                            )
                            StudioDestination.FRAMES -> FramesGalleryScreen(
                                uiState = uiState,
                                allFrames = allFrames,
                                personalOverlayFrames = personalOverlayFrames,
                                forcePersonalFilterSignal = openPersonalFilterOnNextGallery,
                                onConsumePersonalFilterSignal = { openPersonalFilterOnNextGallery = false },
                                viewModel = viewModel
                            )
                            StudioDestination.STUDIO -> EditorStudioScreen(
                                uiState = uiState,
                                allFrames = allFrames,
                                personalOverlayFrames = personalOverlayFrames,
                                allLayouts = allLayouts,
                                allStickers = allStickers,
                                allFilters = allFilters,
                                viewModel = viewModel
                            )
                            StudioDestination.LIBRARY -> LibraryAndExportScreen(
                                uiState = uiState,
                                sessions = sessions,
                                events = events,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun iconForDestination(dest: StudioDestination, selected: Boolean) = when (dest) {
    StudioDestination.CAMERA -> if (selected) Icons.Filled.CameraAlt else Icons.Outlined.CameraAlt
    StudioDestination.FRAMES -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
    StudioDestination.STUDIO -> if (selected) Icons.Filled.PhotoFilter else Icons.Outlined.PhotoFilter
    StudioDestination.LIBRARY -> if (selected) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary
}
