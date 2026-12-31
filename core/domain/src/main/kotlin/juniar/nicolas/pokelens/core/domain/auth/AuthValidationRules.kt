package juniar.nicolas.pokelens.core.domain.auth

/** Single source of truth for auth field rules, shared by UseCases and MVI UI state. */
object AuthValidationRules {
    const val MIN_PASSWORD_LENGTH = 6

    fun nameError(name: String): AuthError? =
        if (name.isBlank()) AuthError.EmptyName else null

    fun usernameError(username: String): AuthError? =
        if (username.isBlank()) AuthError.EmptyUsername else null

    fun passwordError(password: String): AuthError? =
        if (password.length < MIN_PASSWORD_LENGTH) {
            AuthError.PasswordTooShort(MIN_PASSWORD_LENGTH)
        } else {
            null
        }

    fun confirmPasswordError(password: String, confirm: String): AuthError? =
        if (confirm != password) AuthError.PasswordMismatch else null

    fun newPasswordError(newPassword: String, currentPassword: String): AuthError? =
        passwordError(newPassword)
            ?: if (newPassword == currentPassword) AuthError.NewPasswordSameAsCurrent else null
}
