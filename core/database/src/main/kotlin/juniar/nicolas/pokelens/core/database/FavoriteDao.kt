package juniar.nicolas.pokelens.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT id FROM favorite_pokemon ORDER BY added_at DESC")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Upsert
    suspend fun upsert(entity: FavoriteEntity)

    @Query("DELETE FROM favorite_pokemon WHERE id = :id")
    suspend fun delete(id: Int)
}
