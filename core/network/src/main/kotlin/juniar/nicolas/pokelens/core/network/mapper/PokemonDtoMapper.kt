package juniar.nicolas.pokelens.core.network.mapper

import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName
import juniar.nicolas.pokelens.core.network.model.PokemonDto
import juniar.nicolas.pokelens.core.network.model.PokemonSummaryDto

private const val DECIMETRES_PER_METRE = 10f
private const val HECTOGRAMS_PER_KILOGRAM = 10f

fun PokemonDto.toDomain(): Pokemon = Pokemon(
    id = PokemonId(id),
    name = name,
    spriteUrl = sprites.frontDefault,
    heightMeters = height / DECIMETRES_PER_METRE,
    weightKg = weight / HECTOGRAMS_PER_KILOGRAM,
    types = types
        .sortedBy { it.slot }
        .map { PokemonType.fromApiName(it.type.name) }
        .distinct(),
    stats = stats.map {
        PokemonStat(
            name = StatName.fromApiName(it.stat.name),
            baseValue = it.baseStat,
        )
    },
    abilities = abilities.map { it.ability.name }.distinct(),
)

fun PokemonSummaryDto.toSummaryId(): PokemonId = PokemonId(id)
