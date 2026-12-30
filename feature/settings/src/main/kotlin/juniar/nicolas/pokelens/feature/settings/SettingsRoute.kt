package juniar.nicolas.pokelens.feature.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsRoute(
    onNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val passwordViewModel: ChangePasswordViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val passwordState by passwordViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sheet by remember { mutableStateOf<SettingsSheet?>(null) }
    var cameraPath by remember { mutableStateOf<String?>(null) }

    val cameraPermissionMessage = stringResource(R.string.feature_settings_camera_permission)
    val photoErrorMessage = stringResource(R.string.feature_settings_photo_error)

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.onIntent(SettingsUiIntent.CameraRequested)
        else {
            cameraPath = null
            scope.launch { snackbarHostState.showSnackbar(cameraPermissionMessage) }
        }
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.onIntent(SettingsUiIntent.GalleryImagePicked(uri.toString()))
    }

    LaunchedEffect(viewModel.uiEffect) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                SettingsUiEffect.NavigateLogin -> onNavigateLogin()
                SettingsUiEffect.NavigateChangePassword -> sheet = SettingsSheet.CHANGE_PASSWORD
                is SettingsUiEffect.LaunchCameraFile -> {
                    cameraPath = effect.absolutePath
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
                SettingsUiEffect.LaunchGallery -> {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                }
                SettingsUiEffect.ShowProfilePhotoError -> {
                    scope.launch { snackbarHostState.showSnackbar(photoErrorMessage) }
                }
            }
        }
    }
    LaunchedEffect(passwordViewModel.uiEffect) {
        passwordViewModel.uiEffect.collect { effect ->
            when (effect) {
                ChangePasswordUiEffect.NavigateBack -> {
                    sheet = null
                    passwordViewModel.onIntent(ChangePasswordUiIntent.Done)
                }
                is ChangePasswordUiEffect.ShowMessage -> {
                    scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }
            }
        }
    }

    val activeSheet = sheet
    if (activeSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { sheet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            when (activeSheet) {
                SettingsSheet.LANGUAGE -> SheetOptions(
                    title = stringResource(R.string.feature_settings_language),
                    options = AppLanguage.entries.map { language ->
                        Triple(language.displayName, state.language == language) {
                            viewModel.onIntent(SettingsUiIntent.LanguageSelected(language))
                        }
                    },
                    onDismiss = { sheet = null },
                )
                SettingsSheet.THEME -> SheetOptions(
                    title = stringResource(R.string.feature_settings_theme),
                    options = AppThemeMode.entries.map { mode ->
                        val label = when (mode) {
                            AppThemeMode.SYSTEM -> stringResource(R.string.feature_settings_theme_system)
                            AppThemeMode.LIGHT -> stringResource(R.string.feature_settings_theme_light)
                            AppThemeMode.DARK -> stringResource(R.string.feature_settings_theme_dark)
                        }
                        Triple(label, state.themeMode == mode) {
                            viewModel.onIntent(SettingsUiIntent.ThemeSelected(mode))
                        }
                    },
                    onDismiss = { sheet = null },
                )
                SettingsSheet.CHANGE_PASSWORD -> ChangePasswordSheetContent(
                    state = passwordState,
                    onIntent = passwordViewModel::onIntent,
                )
                SettingsSheet.PHOTO -> PhotoOptionsSheet(
                    onCamera = {
                        sheet = null
                        viewModel.onIntent(SettingsUiIntent.CameraRequested)
                    },
                    onGallery = {
                        sheet = null
                        viewModel.onIntent(SettingsUiIntent.GalleryRequested)
                    },
                )
            }
        }
    }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxWidth()) {
        val path = cameraPath
        if (path != null) {
            CameraCaptureScreen(
                absolutePath = path,
                onPhotoCaptured = { captured ->
                    cameraPath = null
                    viewModel.onIntent(SettingsUiIntent.CameraPhotoSaved(captured))
                },
                onCancel = { cameraPath = null },
            )
        } else {
            SettingsScreen(state = state, onIntent = viewModel::onIntent, onOpenSheet = { sheet = it })
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun SheetOptions(
    title: String,
    options: List<Triple<String, Boolean, () -> Unit>>,
    onDismiss: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(Spacing.md))
        options.forEach { (label, selected, onClick) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected, onClick = onClick)
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = Spacing.sm),
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.feature_language_continue))
        }
    }
}

@Composable
private fun PhotoOptionsSheet(onCamera: () -> Unit, onGallery: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl)) {
        Text(
            stringResource(R.string.feature_settings_profile_photo),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        TextButton(onClick = onCamera, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.feature_settings_take_photo))
        }
        TextButton(onClick = onGallery, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.feature_settings_pick_gallery))
        }
    }
}
