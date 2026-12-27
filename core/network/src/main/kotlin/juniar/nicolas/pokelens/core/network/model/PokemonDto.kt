package juniar.nicolas.pokelens.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>,
    val abilities: List<AbilitySlotDto>,
)

@Serializable
data class SpritesDto(
    @SerialName("front_default")
    val frontDefault: String?,
)

@Serializable
data class NamedApiResourceDto(
    val name: String,
    val url: String,
)

@Serializable
data class TypeSlotDto(
    val slot: Int,
    val type: NamedApiResourceDto,
)

@Serializable
data class StatSlotDto(
    @SerialName("base_stat")
    val baseStat: Int,
    val stat: NamedApiResourceDto,
)

@Serializable
data class AbilitySlotDto(
    val ability: NamedApiResourceDto,
)
