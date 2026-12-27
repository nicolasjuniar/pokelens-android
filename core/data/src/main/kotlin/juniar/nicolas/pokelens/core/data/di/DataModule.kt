package juniar.nicolas.pokelens.core.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.common.DefaultDispatcherProvider
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.data.repository.PokemonRepositoryImpl
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindPokemonRepository(impl: PokemonRepositoryImpl): PokemonRepository

    companion object {
        @Provides
        @Singleton
        fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider
    }
}
