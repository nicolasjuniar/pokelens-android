package juniar.nicolas.pokelens.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT id FROM favorite_pokemon WHERE user_id = :userId ORDER BY added_at DESC")
    fun observeFavoriteIds(userId: Int): Flow<List<Int>>

    @Upsert
    suspend fun upsert(entity: FavoriteEntity)

    @Query("DELETE FROM favorite_pokemon WHERE user_id = :userId AND id = :id")
    suspend fun delete(userId: Int, id: Int)

    @Query("DELETE FROM favorite_pokemon WHERE user_id = :userId")
    suspend fun clearForUser(userId: Int)
}
