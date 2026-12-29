package juniar.nicolas.pokelens.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.common.AppLanguage
import juniar.nicolas.pokelens.core.common.AppThemeMode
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
    authRepository: AuthRepository,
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
