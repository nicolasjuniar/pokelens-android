package juniar.nicolas.pokelens.feature.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsRoute(
    onNavigateLogin: () -> Unit,
    onNavigateChangePassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val cameraPermissionMessage = stringResource(R.string.feature_settings_camera_permission)
    val photoErrorMessage = stringResource(R.string.feature_settings_photo_error)
    var cameraPath by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.onIntent(SettingsUiIntent.CameraRequested)
        } else {
            cameraPath = null
            scope.launch {
                snackbarHostState.showSnackbar(cameraPermissionMessage)
            }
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
                SettingsUiEffect.NavigateChangePassword -> onNavigateChangePassword()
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
                    snackbarHostState.showSnackbar(photoErrorMessage)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val path = cameraPath
        if (path != null) {
            CameraCaptureScreen(
                absolutePath = path,
                onPhotoCaptured = { capturedPath ->
                    cameraPath = null
                    viewModel.onIntent(SettingsUiIntent.CameraPhotoSaved(capturedPath))
                },
                onCancel = { cameraPath = null },
            )
        } else {
            SettingsScreen(state = state, onIntent = viewModel::onIntent)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
