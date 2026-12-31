package juniar.nicolas.pokelens.di

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import juniar.nicolas.pokelens.core.domain.settings.LocaleController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Applies per-app locale on pure `ComponentActivity` without AppCompat.
 *
 * API 33+ delegates to framework [LocaleManager] (also syncs with system settings);
 * API 29-32 relies on [MainActivity.attachBaseContext] context wrapping plus recreation.
 */
@Singleton
class AndroidLocaleController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
) : LocaleController {

    @Volatile
    private var activeActivity: Activity? = null

    @Volatile
    private var cachedTag: String? = null

    fun bind(activity: Activity) {
        activeActivity = activity
    }

    fun unbind(activity: Activity) {
        if (activeActivity === activity) activeActivity = null
    }

    /**
     * Resolves the stored tag synchronously for `attachBaseContext`, where coroutines
     * and Hilt field injection are not yet available. Caches the result to avoid
     * an extra Activity recreation after process death.
     */
    fun resolveTagBlocking(): String? {
        cachedTag?.let { return it }
        val tag = runBlocking { settingsRepository.observeLanguageTag().first() }
        cachedTag = tag
        return tag
    }

    /** Seeds the applied tag on cold start so re-applying the same locale is skipped. */
    fun seedFromStorage() {
        if (cachedTag == null) {
            cachedTag = runBlocking { settingsRepository.observeLanguageTag().first() }
        }
    }

    /** Idempotent: MainActivity is the single caller, so changing language recreates Activity once. */
    override fun apply(tag: String) {
        if (cachedTag == tag) return
        cachedTag = tag
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            localeManager.applicationLocales = LocaleList(Locale.forLanguageTag(tag))
        } else {
            activeActivity?.recreate()
        }
    }

    fun wrappedContext(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val tag = resolveTagBlocking() ?: return base
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(configuration)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindLocaleController(impl: AndroidLocaleController): LocaleController
}
