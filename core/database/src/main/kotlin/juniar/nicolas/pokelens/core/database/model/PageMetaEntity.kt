package juniar.nicolas.pokelens.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "page_meta")
data class PageMetaEntity(
    @PrimaryKey
    val key: String,
    val totalCount: Int,
    val nextOffset: Int?,
)
