package juniar.nicolas.pokelens.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashUiEffect {
    data object NavigateToLanguageSelection : SplashUiEffect
    data object NavigateHome : SplashUiEffect
}

/**
 * First-run gate only checks whether a language has been chosen; authentication is
 * lazy so guests land directly on the Pokemon list.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiEffect = Channel<SplashUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SplashUiEffect> = _uiEffect.receiveAsFlow()

    fun checkSession() {
        viewModelScope.launch {
            val hasLanguage = settingsRepository.observeLanguageTag().first() != null
            _uiEffect.send(
                if (hasLanguage) SplashUiEffect.NavigateHome
                else SplashUiEffect.NavigateToLanguageSelection,
            )
        }
    }
}
