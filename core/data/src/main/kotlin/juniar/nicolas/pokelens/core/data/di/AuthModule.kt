package juniar.nicolas.pokelens.core.data.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.data.auth.AuthRepositoryImpl
import juniar.nicolas.pokelens.core.data.auth.DataStoreSessionStorage
import juniar.nicolas.pokelens.core.data.auth.Pbkdf2PasswordHasher
import juniar.nicolas.pokelens.core.domain.auth.PasswordHasher
import juniar.nicolas.pokelens.core.domain.auth.SessionStorage
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPasswordHasher(impl: Pbkdf2PasswordHasher): PasswordHasher

    @Binds
    @Singleton
    abstract fun bindSessionStorage(impl: DataStoreSessionStorage): SessionStorage

    companion object {
        @Provides
        @Singleton
        fun provideDataStoreSessionStorage(
            @ApplicationContext context: Context,
        ): DataStoreSessionStorage = DataStoreSessionStorage(context)
    }
}
