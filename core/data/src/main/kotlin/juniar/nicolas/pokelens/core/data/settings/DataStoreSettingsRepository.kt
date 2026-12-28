package juniar.nicolas.pokelens.core.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pokelens_settings",
)

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val context: Context,
) : SettingsRepository {
    override fun observeLanguageTag(): Flow<String?> =
        context.settingsDataStore.data.map { it[LANGUAGE_TAG] }

    override suspend fun setLanguageTag(tag: String) {
        context.settingsDataStore.edit { it[LANGUAGE_TAG] = tag }
    }

    override fun observeThemeMode(): Flow<AppThemeMode> =
        context.settingsDataStore.data.map { preferences ->
            AppThemeMode.fromStorage(preferences[THEME_MODE])
        }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { it[THEME_MODE] = mode.name }
    }

    private companion object {
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
