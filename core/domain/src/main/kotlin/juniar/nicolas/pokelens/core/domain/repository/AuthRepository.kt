package juniar.nicolas.pokelens.core.domain.repository

import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun register(name: String, username: String, password: String): AuthResult<AuthUser>
    suspend fun login(username: String, password: String): AuthResult<AuthUser>
    suspend fun logout()
    suspend fun changePassword(currentPassword: String, newPassword: String): AuthResult<Unit>
    suspend fun updateProfileImage(fileName: String?): AuthResult<Unit>
    fun observeCurrentUser(): Flow<AuthUser?>
}
