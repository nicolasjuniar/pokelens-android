package juniar.nicolas.pokelens.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Favorites are scoped per user so logging out never leaks the previous account's list. */
@Entity(
    tableName = "favorite_pokemon",
    indices = [Index(value = ["user_id", "id"], unique = true)],
)
data class FavoriteEntity(
    @PrimaryKey
    val id: Int,
    @ColumnInfo(name = "user_id")
    val userId: Int,
    @ColumnInfo(name = "added_at")
    val addedAt: Long,
)
