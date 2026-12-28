package juniar.nicolas.pokelens.core.data.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.data.settings.DataStoreSettingsRepository
import juniar.nicolas.pokelens.core.domain.repository.SettingsRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    companion object {
        @Provides
        @Singleton
        fun provideDataStoreSettingsRepository(
            @ApplicationContext context: Context,
        ): DataStoreSettingsRepository = DataStoreSettingsRepository(context)
    }
}
