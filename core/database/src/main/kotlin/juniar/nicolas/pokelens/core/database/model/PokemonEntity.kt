package juniar.nicolas.pokelens.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName
import kotlinx.serialization.Serializable

@Entity(tableName = "pokemon")
data class PokemonEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val spriteUrl: String?,
    val heightMeters: Float,
    val weightKg: Float,
    val types: List<PokemonType>,
    val stats: List<PokemonStat>,
    val abilities: List<String>,
)

@Serializable
data class StoredStat(
    val name: String,
    val baseValue: Int,
)

fun PokemonEntity.toDomain(): Pokemon = Pokemon(
    id = PokemonId(id),
    name = name,
    spriteUrl = spriteUrl,
    heightMeters = heightMeters,
    weightKg = weightKg,
    types = types,
    stats = stats,
    abilities = abilities,
)

fun Pokemon.toEntity(): PokemonEntity = PokemonEntity(
    id = id.value,
    name = name,
    spriteUrl = spriteUrl,
    heightMeters = heightMeters,
    weightKg = weightKg,
    types = types,
    stats = stats,
    abilities = abilities,
)

fun PokemonStat.toStored(): StoredStat = StoredStat(name.name, baseValue)

fun StoredStat.toDomain(): PokemonStat = PokemonStat(
    name = StatName.fromApiName(name),
    baseValue = baseValue,
)
