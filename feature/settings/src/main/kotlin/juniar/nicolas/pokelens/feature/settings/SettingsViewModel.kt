package juniar.nicolas.pokelens.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.profile.ProfileImageStorage
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import juniar.nicolas.pokelens.core.domain.settings.LocaleController
import juniar.nicolas.pokelens.core.domain.usecase.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val profileImageStorage: ProfileImageStorage,
    private val localeController: LocaleController,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.observeLanguageTag(),
        settingsRepository.observeThemeMode(),
        authRepository.observeCurrentUser(),
    ) { languageTag, themeMode, user ->
        SettingsUiState(
            language = AppLanguage.fromTag(languageTag) ?: AppLanguage.ENGLISH,
            themeMode = themeMode,
            user = user,
            profileImageUrl = profileImageStorage.resolve(user?.profileImagePath),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(),
    )

    private val _uiEffect = Channel<SettingsUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SettingsUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: SettingsUiIntent) {
        when (intent) {
            is SettingsUiIntent.LanguageSelected -> selectLanguage(intent.language)
            is SettingsUiIntent.ThemeSelected -> selectTheme(intent.mode)
            SettingsUiIntent.LoginClicked -> emitEffect(SettingsUiEffect.NavigateLogin)
            SettingsUiIntent.ChangePasswordClicked -> {
                emitEffect(
                    if (uiState.value.user == null) SettingsUiEffect.NavigateLogin
                    else SettingsUiEffect.NavigateChangePassword,
                )
            }
            SettingsUiIntent.LogoutClicked -> logout()
            SettingsUiIntent.CameraRequested -> requestCamera()
            SettingsUiIntent.GalleryRequested -> {
                if (uiState.value.user == null) emitEffect(SettingsUiEffect.NavigateLogin)
                else emitEffect(SettingsUiEffect.LaunchGallery)
            }
            is SettingsUiIntent.CameraPhotoSaved -> saveCameraPhoto(intent.absolutePath)
            is SettingsUiIntent.GalleryImagePicked -> saveGalleryImage(intent.uri)
        }
    }

    private fun requestCamera() {
        val user = uiState.value.user ?: return emitEffect(SettingsUiEffect.NavigateLogin)
        val path = profileImageStorage.prepareCameraFile(user.id)
        emitEffect(SettingsUiEffect.LaunchCameraFile(path))
    }

    private fun saveCameraPhoto(absolutePath: String) {
        val user = uiState.value.user ?: return
        viewModelScope.launch {
            val fileName = profileImageStorage.commitCameraFile(user.id, absolutePath)
            updateProfileImage(fileName)
        }
    }

    private fun saveGalleryImage(uri: String) {
        val user = uiState.value.user ?: return
        viewModelScope.launch {
            val fileName = profileImageStorage.saveGalleryImage(user.id, uri)
            updateProfileImage(fileName)
        }
    }

    private suspend fun updateProfileImage(fileName: String) {
        when (val result = authRepository.updateProfileImage(fileName)) {
            is AuthResult.Success -> Unit
            is AuthResult.Failure -> emitEffect(SettingsUiEffect.ShowProfilePhotoError)
        }
    }

    private fun selectLanguage(language: AppLanguage) {
        localeController.apply(language.tag)
        viewModelScope.launch {
            settingsRepository.setLanguageTag(language.tag)
        }
    }

    private fun selectTheme(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    private fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiEffect.send(SettingsUiEffect.NavigateLogin)
        }
    }

    private fun emitEffect(effect: SettingsUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
