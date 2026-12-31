package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import juniar.nicolas.pokelens.core.domain.auth.AuthValidationRules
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
        val validationError = AuthValidationRules.nameError(cleanName)
            ?: AuthValidationRules.usernameError(cleanUsername)
            ?: AuthValidationRules.passwordError(password)
            ?: AuthValidationRules.confirmPasswordError(password, confirmPassword)
        if (validationError != null) return AuthResult.Failure(AuthFailure.Validation(validationError))
        return repository.register(cleanName, cleanUsername, password)
    }
}
