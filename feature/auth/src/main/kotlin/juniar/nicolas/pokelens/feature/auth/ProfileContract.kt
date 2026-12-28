package juniar.nicolas.pokelens.feature.auth

import juniar.nicolas.pokelens.core.domain.auth.AuthUser

data class ProfileUiState(
    val user: AuthUser? = null,
)

sealed interface ProfileUiIntent {
    data object LoginClicked : ProfileUiIntent
    data object LogoutClicked : ProfileUiIntent
}

sealed interface ProfileUiEffect {
    data object NavigateLogin : ProfileUiEffect
}
