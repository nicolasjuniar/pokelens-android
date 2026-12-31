package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthValidationRules
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): AuthResult<Unit> {
        val validationError: AuthError? = when {
            currentPassword.isBlank() -> AuthError.InvalidCredentials
            else -> AuthValidationRules.newPasswordError(newPassword, currentPassword)
                ?: AuthValidationRules.confirmPasswordError(newPassword, confirmPassword)
        }
        if (validationError != null) return AuthResult.Failure(AuthFailure.Validation(validationError))
        return repository.changePassword(currentPassword, newPassword)
    }
}
