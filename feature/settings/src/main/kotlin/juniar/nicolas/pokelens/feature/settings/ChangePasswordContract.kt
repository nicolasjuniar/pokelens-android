package juniar.nicolas.pokelens.feature.settings

import juniar.nicolas.pokelens.core.domain.auth.AuthFailure

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: AuthFailure? = null,
    val success: Boolean = false,
)

sealed interface ChangePasswordUiIntent {
    data class CurrentPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class NewPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class ConfirmPasswordChanged(val value: String) : ChangePasswordUiIntent
    data object Submit : ChangePasswordUiIntent
    data object Done : ChangePasswordUiIntent
}

sealed interface ChangePasswordUiEffect {
    data object NavigateBack : ChangePasswordUiEffect
    data class ShowMessage(val message: String) : ChangePasswordUiEffect
}
