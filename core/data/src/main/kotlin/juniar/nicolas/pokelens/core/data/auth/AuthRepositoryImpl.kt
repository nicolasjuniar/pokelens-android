package juniar.nicolas.pokelens.core.data.auth

import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.data.toDataError
import juniar.nicolas.pokelens.core.database.UserDao
import juniar.nicolas.pokelens.core.database.model.UserEntity
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.auth.AuthUser
import juniar.nicolas.pokelens.core.domain.auth.PasswordHasher
import juniar.nicolas.pokelens.core.domain.auth.SessionStorage
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionStorage: SessionStorage,
    private val hasher: PasswordHasher,
    private val dispatchers: DispatcherProvider,
) : AuthRepository {

    override suspend fun register(
        name: String,
        username: String,
        password: String,
    ): AuthResult<AuthUser> = withContext(dispatchers.io) {
        if (userDao.getByUsername(username) != null) {
            return@withContext AuthResult.Failure(AuthFailure.Validation(AuthError.UsernameTaken))
        }
        authCall {
            val salt = hasher.generateSalt()
            val id = userDao.insert(
                UserEntity(
                    name = name,
                    username = username,
                    passwordSalt = salt,
                    passwordHash = hasher.hash(password, salt),
                ),
            ).toInt()
            sessionStorage.saveSession(id)
            AuthUser(id = id, name = name, username = username)
        }
    }

    override suspend fun login(
        username: String,
        password: String,
    ): AuthResult<AuthUser> = withContext(dispatchers.io) {
        val user = userDao.getByUsername(username)
            ?: return@withContext AuthResult.Failure(
                AuthFailure.Validation(AuthError.InvalidCredentials),
            )
        val candidateHash = hasher.hash(password, user.passwordSalt)
        if (!constantTimeEquals(candidateHash, user.passwordHash)) {
            return@withContext AuthResult.Failure(
                AuthFailure.Validation(AuthError.InvalidCredentials),
            )
        }
        authCall {
            sessionStorage.saveSession(user.id)
            user.toAuthUser()
        }
    }

    override suspend fun logout() = withContext(dispatchers.io) {
        sessionStorage.clearSession()
    }

    /**
     * Verifies the current password before rotating both salt and hash, so a leaked
     * hash cannot be reused after a password change. Session stays active.
     */
    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
    ): AuthResult<Unit> = withContext(dispatchers.io) {
        val userId = sessionStorage.observeSessionUserId().first()
            ?: return@withContext AuthResult.Failure(
                AuthFailure.Validation(AuthError.InvalidCredentials),
            )
        val user = userDao.getById(userId)
            ?: return@withContext AuthResult.Failure(
                AuthFailure.Validation(AuthError.InvalidCredentials),
            )
        if (!constantTimeEquals(hasher.hash(currentPassword, user.passwordSalt), user.passwordHash)) {
            return@withContext AuthResult.Failure(
                AuthFailure.Validation(AuthError.CurrentPasswordWrong),
            )
        }
        authCall {
            val newSalt = hasher.generateSalt()
            userDao.updatePassword(user.id, newSalt, hasher.hash(newPassword, newSalt))
        }
    }

    override suspend fun updateProfileImage(fileName: String?): AuthResult<Unit> =
        withContext(dispatchers.io) {
            val userId = sessionStorage.observeSessionUserId().first()
                ?: return@withContext AuthResult.Failure(
                    AuthFailure.Validation(AuthError.InvalidCredentials),
                )
            authCall { userDao.updateProfileImage(userId, fileName) }
        }

    override fun observeCurrentUser(): Flow<AuthUser?> =
        sessionStorage.observeSessionUserId().map { id ->
            id?.let { userDao.getById(it) }?.toAuthUser()
        }

    private suspend fun <T> authCall(block: suspend () -> T): AuthResult<T> = try {
        AuthResult.Success(block())
    } catch (error: Throwable) {
        if (error is CancellationException) throw error
        AuthResult.Failure(AuthFailure.Data(error.toDataError()))
    }

    /** Avoids timing leaks when comparing stored and candidate password hashes. */
    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }

    private fun UserEntity.toAuthUser() = AuthUser(
        id = id,
        name = name,
        username = username,
        profileImagePath = profileImagePath,
    )
}
