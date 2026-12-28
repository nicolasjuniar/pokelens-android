package juniar.nicolas.pokelens.feature.auth

import juniar.nicolas.pokelens.core.domain.auth.AuthFailure

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AuthFailure? = null,
)

sealed interface LoginUiIntent {
    data class UsernameChanged(val value: String) : LoginUiIntent
    data class PasswordChanged(val value: String) : LoginUiIntent
    data object Submit : LoginUiIntent
    data object RegisterClicked : LoginUiIntent
    data object GuestClicked : LoginUiIntent
}

sealed interface LoginUiEffect {
    data object NavigateHome : LoginUiEffect
    data object NavigateRegister : LoginUiEffect
    data object NavigateGuestHome : LoginUiEffect
}
