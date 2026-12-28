package juniar.nicolas.pokelens.feature.auth

import juniar.nicolas.pokelens.core.domain.auth.AuthFailure

data class RegisterUiState(
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: AuthFailure? = null,
)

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
}
