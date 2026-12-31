package juniar.nicolas.pokelens.core.domain.auth

sealed interface AuthError {
    data object EmptyName : AuthError
    data object EmptyUsername : AuthError
    data object EmptyPassword : AuthError
    data class PasswordTooShort(val minLength: Int) : AuthError
    data object PasswordMismatch : AuthError
    data object UsernameTaken : AuthError
    data object InvalidCredentials : AuthError
    data object CurrentPasswordWrong : AuthError
    data object NewPasswordSameAsCurrent : AuthError
}
