package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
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
        when {
            currentPassword.isEmpty() -> {
                return AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
            }
            newPassword.length < MIN_PASSWORD_LENGTH -> {
                return AuthResult.Failure(
                    AuthFailure.Validation(AuthError.PasswordTooShort(MIN_PASSWORD_LENGTH)),
                )
            }
            newPassword != confirmPassword -> {
                return AuthResult.Failure(AuthFailure.Validation(AuthError.PasswordMismatch))
            }
            newPassword == currentPassword -> {
                return AuthResult.Failure(AuthFailure.Validation(AuthError.NewPasswordSameAsCurrent))
            }
        }
        return repository.changePassword(currentPassword, newPassword)
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
