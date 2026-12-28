package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        username: String,
        password: String,
        confirmPassword: String,
    ): AuthResult<AuthUser> {
        val cleanName = name.trim()
        val cleanUsername = username.trim().lowercase()

        val validationError: AuthError? = when {
            cleanName.isEmpty() -> AuthError.EmptyName
            cleanUsername.isEmpty() -> AuthError.EmptyUsername
            password.length < MIN_PASSWORD_LENGTH -> AuthError.PasswordTooShort(MIN_PASSWORD_LENGTH)
            password != confirmPassword -> AuthError.PasswordMismatch
            else -> null
        }
        if (validationError != null) return AuthResult.Failure(AuthFailure.Validation(validationError))

        return repository.register(cleanName, cleanUsername, password)
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
