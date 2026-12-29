package juniar.nicolas.pokelens.core.database

import androidx.room.TypeConverter
import juniar.nicolas.pokelens.core.database.model.StoredStat
import juniar.nicolas.pokelens.core.database.model.toDomain
import juniar.nicolas.pokelens.core.database.model.toStored
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Registered on [PokeLensDatabase] via `@TypeConverters` so KSP validates entity columns. */
object RoomConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun typesToString(types: List<PokemonType>): String = types.joinToString(",") { it.name }

    @TypeConverter
    fun stringToTypes(value: String): List<PokemonType> =
        value.split(',').filter { it.isNotBlank() }.map { PokemonType.valueOf(it) }

    @TypeConverter
    fun statsToString(stats: List<PokemonStat>): String =
        json.encodeToString(stats.map { it.toStored() })

    @TypeConverter
    fun stringToStats(value: String): List<PokemonStat> =
        json.decodeFromString<List<StoredStat>>(value).map { it.toDomain() }

    @TypeConverter
    fun abilitiesToString(abilities: List<String>): String = json.encodeToString(abilities)

    @TypeConverter
    fun stringToAbilities(value: String): List<String> = json.decodeFromString(value)
}
