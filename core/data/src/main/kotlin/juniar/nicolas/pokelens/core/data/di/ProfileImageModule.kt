package juniar.nicolas.pokelens.core.data.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.data.profile.InternalProfileImageStorage
import juniar.nicolas.pokelens.core.domain.profile.ProfileImageStorage
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileImageModule {
    @Binds
    @Singleton
    abstract fun bindProfileImageStorage(impl: InternalProfileImageStorage): ProfileImageStorage

    companion object {
        @Provides
        @Singleton
        fun provideInternalProfileImageStorage(
            @ApplicationContext context: Context,
            dispatchers: DispatcherProvider,
        ): InternalProfileImageStorage = InternalProfileImageStorage(context, dispatchers)
    }
}
