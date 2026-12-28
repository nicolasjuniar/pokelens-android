package juniar.nicolas.pokelens.core.domain.auth

sealed interface AuthResult<out T> {
    data class Success<out T>(val data: T) : AuthResult<T>
    data class Failure(val error: AuthFailure) : AuthResult<Nothing>
}
