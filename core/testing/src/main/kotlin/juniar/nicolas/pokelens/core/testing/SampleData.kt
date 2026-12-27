package juniar.nicolas.pokelens.core.testing

import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName

val samplePikachu = Pokemon(
    id = PokemonId(25),
    name = "pikachu",
    spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
    heightMeters = 0.4f,
    weightKg = 6f,
    types = listOf(PokemonType.ELECTRIC),
    stats = listOf(
        PokemonStat(StatName.HP, 35),
        PokemonStat(StatName.SPEED, 90),
    ),
    abilities = listOf("static", "lightning-rod"),
)

val sampleBulbasaur = Pokemon(
    id = PokemonId(1),
    name = "bulbasaur",
    spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png",
    heightMeters = 0.7f,
    weightKg = 6.9f,
    types = listOf(PokemonType.GRASS, PokemonType.POISON),
    stats = listOf(PokemonStat(StatName.HP, 45)),
    abilities = listOf("overgrow", "chlorophyll"),
)
