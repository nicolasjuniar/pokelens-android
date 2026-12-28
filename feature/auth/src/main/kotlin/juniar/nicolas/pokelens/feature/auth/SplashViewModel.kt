package juniar.nicolas.pokelens.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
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
    data object NavigateLogin : SplashUiEffect
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiEffect = Channel<SplashUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<SplashUiEffect> = _uiEffect.receiveAsFlow()

    fun checkSession() {
        viewModelScope.launch {
            if (settingsRepository.observeLanguageTag().first() == null) {
                _uiEffect.send(SplashUiEffect.NavigateToLanguageSelection)
                return@launch
            }
            val user = authRepository.observeCurrentUser().first()
            _uiEffect.send(
                if (user != null) SplashUiEffect.NavigateHome else SplashUiEffect.NavigateLogin,
            )
        }
    }
}
