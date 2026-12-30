package juniar.nicolas.pokelens.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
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
import juniar.nicolas.pokelens.core.database.UserDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private const val DATABASE_NAME = "pokelens.db"

    /** Adds the local `user` table without dropping existing Pokemon/favorite data. */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `user` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`username` TEXT NOT NULL, " +
                    "`password_salt` TEXT NOT NULL, " +
                    "`password_hash` TEXT NOT NULL)",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_user_username` ON `user` (`username`)",
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `user` ADD COLUMN `profile_image_path` TEXT")
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE `favorite_pokemon` ADD COLUMN `user_id` INTEGER NOT NULL DEFAULT 0",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_favorite_pokemon_user_id_id` " +
                    "ON `favorite_pokemon` (`user_id`, `id`)",
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PokeLensDatabase =
        Room.databaseBuilder(
            context,
            PokeLensDatabase::class.java,
            DATABASE_NAME,
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideTransactionRunner(database: PokeLensDatabase): TransactionRunner =
        TransactionRunner { block -> database.withTransaction { block() } }

    @Provides
    fun providePokemonDao(database: PokeLensDatabase): PokemonDao = database.pokemonDao()

    @Provides
    fun provideFavoriteDao(database: PokeLensDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun providePageMetaDao(database: PokeLensDatabase): PageMetaDao = database.pageMetaDao()

    @Provides
    fun provideUserDao(database: PokeLensDatabase): UserDao = database.userDao()
}
