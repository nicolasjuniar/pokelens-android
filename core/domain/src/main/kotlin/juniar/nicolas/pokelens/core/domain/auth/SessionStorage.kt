package juniar.nicolas.pokelens.core.domain.auth

import kotlinx.coroutines.flow.Flow

interface SessionStorage {
    fun observeSessionUserId(): Flow<Int?>
    suspend fun saveSession(userId: Int)
    suspend fun clearSession()
}
