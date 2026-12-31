package juniar.nicolas.pokelens.feature.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.component.PrimaryButton
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.feature.auth.message

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsRoute(
    onNavigateLogin: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val passwordViewModel: ChangePasswordViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val passwordState by passwordViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var sheet by remember { mutableStateOf<SettingsSheet?>(null) }
    var cameraPath by remember { mutableStateOf<String?>(null) }

    val cameraPermissionMessage = stringResource(R.string.feature_settings_camera_permission)
    val photoErrorMessage = stringResource(R.string.feature_settings_photo_error)
    val passwordChangedMessage = stringResource(R.string.feature_settings_password_changed)
    val loggedOutMessage = stringResource(R.string.feature_settings_logged_out)

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.onIntent(SettingsUiIntent.CameraRequested)
        else {
            cameraPath = null
            onMessage(cameraPermissionMessage)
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
                SettingsUiEffect.ShowProfilePhotoError -> onMessage(photoErrorMessage)
            }
        }
    }
    LaunchedEffect(passwordViewModel.uiEffect) {
        passwordViewModel.uiEffect.collect { effect ->
            when (effect) {
                ChangePasswordUiEffect.NavigateBack -> sheet = null
                ChangePasswordUiEffect.Success -> {
                    sheet = null
                    passwordViewModel.onIntent(ChangePasswordUiIntent.Done)
                    onMessage(passwordChangedMessage)
                }
                is ChangePasswordUiEffect.ShowMessage -> onMessage(effect.error.message(context))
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
                SettingsSheet.LANGUAGE -> OptionSheet(
                    title = stringResource(R.string.feature_settings_language),
                    options = AppLanguage.entries.map { language ->
                        SheetOption(
                            icon = Icons.Outlined.Language,
                            label = language.displayName,
                            selected = state.language == language,
                            onClick = {
                                viewModel.onIntent(SettingsUiIntent.LanguageSelected(language))
                                sheet = null
                            },
                        )
                    },
                )
                SettingsSheet.THEME -> OptionSheet(
                    title = stringResource(R.string.feature_settings_theme),
                    options = AppThemeMode.entries.map { mode ->
                        val label = when (mode) {
                            AppThemeMode.SYSTEM -> stringResource(R.string.feature_settings_theme_system)
                            AppThemeMode.LIGHT -> stringResource(R.string.feature_settings_theme_light)
                            AppThemeMode.DARK -> stringResource(R.string.feature_settings_theme_dark)
                        }
                        val icon = when (mode) {
                            AppThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                            AppThemeMode.LIGHT -> Icons.Outlined.LightMode
                            AppThemeMode.DARK -> Icons.Outlined.DarkMode
                        }
                        SheetOption(
                            icon = icon,
                            label = label,
                            selected = state.themeMode == mode,
                            onClick = {
                                viewModel.onIntent(SettingsUiIntent.ThemeSelected(mode))
                                sheet = null
                            },
                        )
                    },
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
                SettingsSheet.LOGOUT -> LogoutConfirmSheet(
                    onConfirm = {
                        sheet = null
                        viewModel.onIntent(SettingsUiIntent.LogoutClicked)
                        onMessage(loggedOutMessage)
                    },
                    onCancel = { sheet = null },
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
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
            SettingsScreen(
                state = state,
                onIntent = viewModel::onIntent,
                onOpenSheet = { sheet = it },
                onLogoutClick = { sheet = SettingsSheet.LOGOUT },
            )
        }
    }
}

private data class SheetOption(
    val icon: ImageVector,
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun OptionSheet(title: String, options: List<SheetOption>) {
    Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(Spacing.lg))
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        if (option.selected) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .clickable(onClick = option.onClick)
                    .padding(Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    tint = if (option.selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(Spacing.xl),
                )
                Spacer(modifier = Modifier.width(Spacing.lg))
                Text(
                    option.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (option.selected) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (option.selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
        }
        Spacer(modifier = Modifier.height(Spacing.md))
    }
}

@Composable
private fun PhotoOptionsSheet(onCamera: () -> Unit, onGallery: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl)) {
        Text(
            stringResource(R.string.feature_settings_profile_photo),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(Spacing.lg))
        PhotoOptionRow(
            icon = Icons.Outlined.PhotoCamera,
            title = stringResource(R.string.feature_settings_take_photo),
            subtitle = stringResource(R.string.feature_settings_camera_hint),
            onClick = onCamera,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        PhotoOptionRow(
            icon = Icons.Outlined.Image,
            title = stringResource(R.string.feature_settings_pick_gallery),
            subtitle = stringResource(R.string.feature_settings_gallery_hint),
            onClick = onGallery,
        )
        Spacer(modifier = Modifier.height(Spacing.md))
    }
}

@Composable
private fun PhotoOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(Spacing.xxl * 2)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Spacing.xl),
            )
        }
        Spacer(modifier = Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LogoutConfirmSheet(onConfirm: () -> Unit, onCancel: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(Spacing.xl)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(Spacing.xxl * 2)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(modifier = Modifier.width(Spacing.lg))
            Text(
                stringResource(R.string.feature_settings_logout_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(Spacing.lg))
        Text(
            stringResource(R.string.feature_settings_logout_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(Spacing.xl))
        PrimaryButton(
            text = stringResource(R.string.feature_settings_logout_confirm),
            onClick = onConfirm,
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.feature_settings_logout_cancel))
        }
    }
}
