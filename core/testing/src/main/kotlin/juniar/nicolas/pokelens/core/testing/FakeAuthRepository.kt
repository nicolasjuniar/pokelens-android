package juniar.nicolas.pokelens.core.testing

import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import juniar.nicolas.pokelens.core.domain.auth.SessionStorage
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class FakeSessionStorage : SessionStorage {
    private val userId = MutableStateFlow<Int?>(null)

    override fun observeSessionUserId(): Flow<Int?> = userId.asStateFlow()
    override suspend fun saveSession(userId: Int) {
        this.userId.value = userId
    }
    override suspend fun clearSession() {
        userId.value = null
    }
}

open class FakeAuthRepository(
    private val sessionStorage: SessionStorage = FakeSessionStorage(),
) : AuthRepository {

    val users = mutableMapOf<String, Triple<Int, String, String>>() // username -> (id, name, password)

    override suspend fun register(
        name: String,
        username: String,
        password: String,
    ): AuthResult<AuthUser> {
        if (users.containsKey(username)) {
            return AuthResult.Failure(AuthFailure.Validation(AuthError.UsernameTaken))
        }
        val id = users.size + 1
        users[username] = Triple(id, name, password)
        sessionStorage.saveSession(id)
        return AuthResult.Success(AuthUser(id, name, username))
    }

    override suspend fun login(
        username: String,
        password: String,
    ): AuthResult<AuthUser> {
        val invalid = AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
        val entry = users[username] ?: return invalid
        if (entry.third != password) return invalid
        sessionStorage.saveSession(entry.first)
        return AuthResult.Success(AuthUser(entry.first, entry.second, username))
    }

    override suspend fun logout() = sessionStorage.clearSession()

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
    ): AuthResult<Unit> {
        val id = sessionStorage.observeSessionUserId().first()
            ?: return AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
        val entry = users.entries.firstOrNull { it.value.first == id }
            ?: return AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
        if (entry.value.third != currentPassword) {
            return AuthResult.Failure(AuthFailure.Validation(AuthError.CurrentPasswordWrong))
        }
        users[entry.key] = Triple(id, entry.value.second, newPassword)
        return AuthResult.Success(Unit)
    }

    var profileImagePath: String? = null
        set(value) {
            field = value
            profileImageFlow.value = value
        }
    private val profileImageFlow = MutableStateFlow<String?>(null)

    override suspend fun updateProfileImage(fileName: String?): AuthResult<Unit> {
        profileImagePath = fileName
        return AuthResult.Success(Unit)
    }

    override fun observeCurrentUser(): Flow<AuthUser?> =
        kotlinx.coroutines.flow.combine(
            sessionStorage.observeSessionUserId(),
            profileImageFlow,
        ) { id, path ->
            users.entries.firstOrNull { it.value.first == id }?.let { (username, entry) ->
                AuthUser(entry.first, entry.second, username, path)
            }
        }
}
