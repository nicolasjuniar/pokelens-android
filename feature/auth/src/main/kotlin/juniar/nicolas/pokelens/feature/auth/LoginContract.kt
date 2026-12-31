package juniar.nicolas.pokelens.feature.auth

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthValidationRules

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val usernameTouched: Boolean = false,
    val passwordTouched: Boolean = false,
) {
    val usernameError: AuthError?
        get() = if (usernameTouched) AuthValidationRules.usernameError(username) else null

    val passwordError: AuthError?
        get() = if (passwordTouched && password.isBlank()) AuthError.EmptyPassword else null

    val canSubmit: Boolean
        get() = username.isNotBlank() && password.isNotBlank() &&
            usernameError == null && passwordError == null && !isLoading
}

sealed interface LoginUiIntent {
    data class UsernameChanged(val value: String) : LoginUiIntent
    data class PasswordChanged(val value: String) : LoginUiIntent
    data object Submit : LoginUiIntent
    data object RegisterClicked : LoginUiIntent
}

sealed interface LoginUiEffect {
    data object NavigateHome : LoginUiEffect
    data object NavigateRegister : LoginUiEffect
    data object ShowSuccess : LoginUiEffect
    data class ShowMessage(val error: AuthFailure) : LoginUiEffect
}
