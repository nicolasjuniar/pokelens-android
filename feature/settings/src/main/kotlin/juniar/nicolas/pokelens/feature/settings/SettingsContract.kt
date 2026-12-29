package juniar.nicolas.pokelens.feature.settings

import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.auth.AuthUser

data class SettingsUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val user: AuthUser? = null,
    val profileImageUrl: String? = null,
)

sealed interface SettingsUiIntent {
    data class LanguageSelected(val language: AppLanguage) : SettingsUiIntent
    data class ThemeSelected(val mode: AppThemeMode) : SettingsUiIntent
    data object LoginClicked : SettingsUiIntent
    data object ChangePasswordClicked : SettingsUiIntent
    data object LogoutClicked : SettingsUiIntent
    data object CameraRequested : SettingsUiIntent
    data object GalleryRequested : SettingsUiIntent
    data class CameraPhotoSaved(val absolutePath: String) : SettingsUiIntent
    data class GalleryImagePicked(val uri: String) : SettingsUiIntent
}

sealed interface SettingsUiEffect {
    data object NavigateLogin : SettingsUiEffect
    data object NavigateChangePassword : SettingsUiEffect
    data class LaunchCameraFile(val absolutePath: String) : SettingsUiEffect
    data object LaunchGallery : SettingsUiEffect
    data object ShowProfilePhotoError : SettingsUiEffect
}
