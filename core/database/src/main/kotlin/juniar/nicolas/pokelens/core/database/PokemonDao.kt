package juniar.nicolas.pokelens.core.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import juniar.nicolas.pokelens.core.database.model.PokemonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon ORDER BY id ASC")
    fun pagingSource(): PagingSource<Int, PokemonEntity>

    @Query("SELECT * FROM pokemon ORDER BY id ASC")
    fun observeAll(): Flow<List<PokemonEntity>>

    @Query("SELECT * FROM pokemon WHERE id = :id")
    fun observeById(id: Int): Flow<PokemonEntity?>

    @Query("SELECT * FROM pokemon WHERE id = :id")
    suspend fun getById(id: Int): PokemonEntity?

    @Query(
        "SELECT * FROM pokemon WHERE id IN " +
            "(SELECT id FROM favorite_pokemon WHERE user_id = :userId ORDER BY added_at DESC)",
    )
    fun observeFavorites(userId: Int): Flow<List<PokemonEntity>>

    @Upsert
    suspend fun upsert(item: PokemonEntity)

    @Upsert
    suspend fun upsertAll(items: List<PokemonEntity>)
}
