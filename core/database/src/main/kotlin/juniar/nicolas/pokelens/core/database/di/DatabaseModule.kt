package juniar.nicolas.pokelens.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import juniar.nicolas.pokelens.core.common.TransactionRunner
import juniar.nicolas.pokelens.core.database.FavoriteDao
import juniar.nicolas.pokelens.core.database.PageMetaDao
import juniar.nicolas.pokelens.core.database.PokeLensDatabase
import juniar.nicolas.pokelens.core.database.PokemonDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private const val DATABASE_NAME = "pokelens.db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PokeLensDatabase =
        Room.databaseBuilder(
            context,
            PokeLensDatabase::class.java,
            DATABASE_NAME,
        ).build()

    @Provides
    fun provideTransactionRunner(database: PokeLensDatabase): TransactionRunner =
        TransactionRunner { block -> database.withTransaction { block() } }

    @Provides
    fun providePokemonDao(database: PokeLensDatabase): PokemonDao = database.pokemonDao()

    @Provides
    fun provideFavoriteDao(database: PokeLensDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun providePageMetaDao(database: PokeLensDatabase): PageMetaDao = database.pageMetaDao()
}
