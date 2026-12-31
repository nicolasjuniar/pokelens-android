package juniar.nicolas.pokelens.feature.settings

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthValidationRules

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val currentTouched: Boolean = false,
    val newTouched: Boolean = false,
    val confirmTouched: Boolean = false,
) {
    val currentError: AuthError?
        get() = if (currentTouched && currentPassword.isBlank()) AuthError.InvalidCredentials else null

    val newError: AuthError?
        get() = if (newTouched) AuthValidationRules.newPasswordError(newPassword, currentPassword) else null

    val confirmError: AuthError?
        get() = if (confirmTouched) {
            AuthValidationRules.confirmPasswordError(newPassword, confirmPassword)
        } else {
            null
        }

    val canSubmit: Boolean
        get() = currentError == null && newError == null && confirmError == null &&
            currentPassword.isNotBlank() &&
            newPassword.length >= AuthValidationRules.MIN_PASSWORD_LENGTH &&
            newPassword != currentPassword &&
            newPassword == confirmPassword && !isLoading
}

sealed interface ChangePasswordUiIntent {
    data class CurrentPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class NewPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class ConfirmPasswordChanged(val value: String) : ChangePasswordUiIntent
    data object Submit : ChangePasswordUiIntent
    data object Done : ChangePasswordUiIntent
}

sealed interface ChangePasswordUiEffect {
    data object NavigateBack : ChangePasswordUiEffect
    data object Success : ChangePasswordUiEffect
    data class ShowMessage(val error: AuthFailure) : ChangePasswordUiEffect
}
