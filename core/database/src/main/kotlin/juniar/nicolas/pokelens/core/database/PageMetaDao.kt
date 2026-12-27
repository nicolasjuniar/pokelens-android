package juniar.nicolas.pokelens.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity

@Dao
interface PageMetaDao {
    @Query("SELECT * FROM page_meta WHERE key = :key")
    suspend fun get(key: String): PageMetaEntity?

    @Upsert
    suspend fun upsert(entity: PageMetaEntity)
}
