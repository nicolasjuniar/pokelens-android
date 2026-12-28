package juniar.nicolas.pokelens.di

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.domain.settings.LocaleController
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidLocaleController @Inject constructor() : LocaleController {
    override fun apply(tag: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindLocaleController(impl: AndroidLocaleController): LocaleController
}
