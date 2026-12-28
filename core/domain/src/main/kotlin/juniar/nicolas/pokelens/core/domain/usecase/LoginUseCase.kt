package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): AuthResult<AuthUser> {
        val cleanUsername = username.trim().lowercase()
        if (cleanUsername.isEmpty()) {
            return AuthResult.Failure(AuthFailure.Validation(AuthError.EmptyUsername))
        }
        if (password.isEmpty()) {
            return AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
        }
        return repository.login(cleanUsername, password)
    }
}
