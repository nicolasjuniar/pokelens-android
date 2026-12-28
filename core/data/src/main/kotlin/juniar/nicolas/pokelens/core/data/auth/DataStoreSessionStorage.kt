package juniar.nicolas.pokelens.core.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import juniar.nicolas.pokelens.core.domain.auth.SessionStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pokelens_session",
)

@Singleton
class DataStoreSessionStorage @Inject constructor(
    private val context: Context,
) : SessionStorage {
    override fun observeSessionUserId(): Flow<Int?> =
        context.sessionDataStore.data.map { preferences -> preferences[SESSION_USER_ID] }

    override suspend fun saveSession(userId: Int) {
        context.sessionDataStore.edit { preferences -> preferences[SESSION_USER_ID] = userId }
    }

    override suspend fun clearSession() {
        context.sessionDataStore.edit { preferences -> preferences.remove(SESSION_USER_ID) }
    }

    private companion object {
        val SESSION_USER_ID = intPreferencesKey("session_user_id")
    }
}
