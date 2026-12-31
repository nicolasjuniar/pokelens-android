package juniar.nicolas.pokelens.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.usecase.LoginUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<LoginUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<LoginUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: LoginUiIntent) {
        when (intent) {
            is LoginUiIntent.UsernameChanged -> _uiState.update {
                it.copy(username = intent.value, usernameTouched = true)
            }
            is LoginUiIntent.PasswordChanged -> _uiState.update {
                it.copy(password = intent.value, passwordTouched = true)
            }
            LoginUiIntent.Submit -> submit()
            LoginUiIntent.RegisterClicked -> emitEffect(LoginUiEffect.NavigateRegister)
        }
    }

    private fun submit() {
        val state = _uiState.value.copy(usernameTouched = true, passwordTouched = true)
        _uiState.update { state }
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = loginUseCase(state.username, state.password)) {
                is AuthResult.Success -> {
                    emitEffect(LoginUiEffect.ShowSuccess)
                    emitEffect(LoginUiEffect.NavigateHome)
                }
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    when (result.error) {
                        is AuthFailure.Validation -> {
                            emitEffect(LoginUiEffect.ShowMessage(result.error))
                        }
                        is AuthFailure.Data -> emitEffect(LoginUiEffect.ShowMessage(result.error))
                    }
                }
            }
        }
    }

    private fun emitEffect(effect: LoginUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
