package juniar.nicolas.pokelens.core.domain.repository

import juniar.nicolas.pokelens.core.common.AppThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeLanguageTag(): Flow<String?>
    suspend fun setLanguageTag(tag: String)
    fun observeThemeMode(): Flow<AppThemeMode>
    suspend fun setThemeMode(mode: AppThemeMode)
}
