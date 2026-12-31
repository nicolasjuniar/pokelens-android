package juniar.nicolas.pokelens.feature.auth

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthValidationRules

data class RegisterUiState(
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val nameTouched: Boolean = false,
    val usernameTouched: Boolean = false,
    val passwordTouched: Boolean = false,
    val confirmTouched: Boolean = false,
) {
    val nameError: AuthError?
        get() = if (nameTouched) AuthValidationRules.nameError(name) else null

    val usernameError: AuthError?
        get() = if (usernameTouched) AuthValidationRules.usernameError(username) else null

    val passwordError: AuthError?
        get() = if (passwordTouched) AuthValidationRules.passwordError(password) else null

    val confirmPasswordError: AuthError?
        get() = if (confirmTouched) {
            AuthValidationRules.confirmPasswordError(password, confirmPassword)
        } else {
            null
        }

    val canSubmit: Boolean
        get() = nameError == null && usernameError == null &&
            passwordError == null && confirmPasswordError == null &&
            name.isNotBlank() && username.isNotBlank() &&
            password.length >= AuthValidationRules.MIN_PASSWORD_LENGTH &&
            password == confirmPassword && !isLoading
}

sealed interface RegisterUiIntent {
    data class NameChanged(val value: String) : RegisterUiIntent
    data class UsernameChanged(val value: String) : RegisterUiIntent
    data class PasswordChanged(val value: String) : RegisterUiIntent
    data class ConfirmPasswordChanged(val value: String) : RegisterUiIntent
    data object Submit : RegisterUiIntent
    data object LoginClicked : RegisterUiIntent
}

sealed interface RegisterUiEffect {
    data object NavigateHome : RegisterUiEffect
    data object NavigateLogin : RegisterUiEffect
    data object ShowSuccess : RegisterUiEffect
    data class ShowMessage(val error: AuthFailure) : RegisterUiEffect
}
