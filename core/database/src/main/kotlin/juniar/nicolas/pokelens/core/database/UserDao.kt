package juniar.nicolas.pokelens.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import juniar.nicolas.pokelens.core.database.model.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM user WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): UserEntity?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): UserEntity?

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Query(
        "UPDATE user SET password_salt = :salt, password_hash = :hash WHERE id = :id",
    )
    suspend fun updatePassword(id: Int, salt: String, hash: String)

    @Query("UPDATE user SET profile_image_path = :path WHERE id = :id")
    suspend fun updateProfileImage(id: Int, path: String?)
}
