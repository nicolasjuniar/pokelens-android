package juniar.nicolas.pokelens.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.usecase.RegisterUseCase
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
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<RegisterUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<RegisterUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: RegisterUiIntent) {
        when (intent) {
            is RegisterUiIntent.NameChanged -> _uiState.update {
                it.copy(name = intent.value, nameTouched = true)
            }
            is RegisterUiIntent.UsernameChanged -> _uiState.update {
                it.copy(username = intent.value, usernameTouched = true)
            }
            is RegisterUiIntent.PasswordChanged -> _uiState.update {
                it.copy(password = intent.value, passwordTouched = true)
            }
            is RegisterUiIntent.ConfirmPasswordChanged -> _uiState.update {
                it.copy(confirmPassword = intent.value, confirmTouched = true)
            }
            RegisterUiIntent.Submit -> submit()
            RegisterUiIntent.LoginClicked -> emitEffect(RegisterUiEffect.NavigateLogin)
        }
    }

    private fun submit() {
        val state = _uiState.value.copy(
            nameTouched = true,
            usernameTouched = true,
            passwordTouched = true,
            confirmTouched = true,
        )
        _uiState.update { state }
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = registerUseCase(
                state.name,
                state.username,
                state.password,
                state.confirmPassword,
            )) {
                is AuthResult.Success -> {
                    emitEffect(RegisterUiEffect.ShowSuccess)
                    emitEffect(RegisterUiEffect.NavigateHome)
                }
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    emitEffect(RegisterUiEffect.ShowMessage(result.error))
                }
            }
        }
    }

    private fun emitEffect(effect: RegisterUiEffect) {
        viewModelScope.launch { _uiEffect.send(effect) }
    }
}
