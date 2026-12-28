package juniar.nicolas.pokelens.core.testing

import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository(
    languageTag: String? = "en",
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
) : SettingsRepository {
    private val language = MutableStateFlow(languageTag)
    private val theme = MutableStateFlow(themeMode)

    override fun observeLanguageTag(): Flow<String?> = language.asStateFlow()
    override suspend fun setLanguageTag(tag: String) {
        language.value = tag
    }
    override fun observeThemeMode(): Flow<AppThemeMode> = theme.asStateFlow()
    override suspend fun setThemeMode(mode: AppThemeMode) {
        theme.value = mode
    }
}
