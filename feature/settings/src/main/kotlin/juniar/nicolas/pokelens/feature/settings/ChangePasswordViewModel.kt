package juniar.nicolas.pokelens.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.usecase.ChangePasswordUseCase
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
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<ChangePasswordUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<ChangePasswordUiEffect> = _uiEffect.receiveAsFlow()

    fun onIntent(intent: ChangePasswordUiIntent) {
        when (intent) {
            is ChangePasswordUiIntent.CurrentPasswordChanged -> _uiState.update {
                it.copy(currentPassword = intent.value, currentTouched = true)
            }
            is ChangePasswordUiIntent.NewPasswordChanged -> _uiState.update {
                it.copy(newPassword = intent.value, newTouched = true)
            }
            is ChangePasswordUiIntent.ConfirmPasswordChanged -> _uiState.update {
                it.copy(confirmPassword = intent.value, confirmTouched = true)
            }
            ChangePasswordUiIntent.Submit -> submit()
            ChangePasswordUiIntent.Done -> Unit
        }
    }

    private fun submit() {
        val state = _uiState.value.copy(
            currentTouched = true,
            newTouched = true,
            confirmTouched = true,
        )
        _uiState.update { state }
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = changePasswordUseCase(
                state.currentPassword,
                state.newPassword,
                state.confirmPassword,
            )) {
                is AuthResult.Success -> _uiEffect.send(ChangePasswordUiEffect.Success)
                is AuthResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(ChangePasswordUiEffect.ShowMessage(result.error))
                }
            }
        }
    }
}
