package juniar.nicolas.pokelens.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.PokemonEntity
import juniar.nicolas.pokelens.core.database.model.UserEntity

@Database(
    entities = [
        PokemonEntity::class,
        FavoriteEntity::class,
        PageMetaEntity::class,
        UserEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class PokeLensDatabase : RoomDatabase() {
    abstract fun pokemonDao(): PokemonDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun pageMetaDao(): PageMetaDao
    abstract fun userDao(): UserDao
}
