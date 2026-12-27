package juniar.nicolas.pokelens.core.network

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName
import juniar.nicolas.pokelens.core.network.mapper.toDomain
import juniar.nicolas.pokelens.core.network.mapper.toSummaryId
import juniar.nicolas.pokelens.core.network.model.PokemonDto
import juniar.nicolas.pokelens.core.network.model.PokemonSummaryDto
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class PokemonDtoMapperTest : StringSpec({
    val json = Json { ignoreUnknownKeys = true }

    "maps PokeAPI detail DTO to domain model" {
        val dto = json.decodeFromString<PokemonDto>(SAMPLE_POKEMON_JSON)

        val pokemon = dto.toDomain()

        pokemon.id shouldBe PokemonId(25)
        pokemon.name shouldBe "pikachu"
        pokemon.heightMeters shouldBe 0.4f
        pokemon.weightKg shouldBe 6.0f
        pokemon.spriteUrl shouldBe "https://example.com/25.png"
        pokemon.types shouldBe listOf(PokemonType.ELECTRIC)
        pokemon.stats.first().name shouldBe StatName.HP
        pokemon.stats.first().baseValue shouldBe 35
        pokemon.abilities shouldBe listOf("static", "lightning-rod")
    }

    "parses Pokemon id from summary url" {
        val summary = PokemonSummaryDto(
            name = "pikachu",
            url = "https://pokeapi.co/api/v2/pokemon/25/",
        )

        summary.toSummaryId() shouldBe PokemonId(25)
    }

    "maps unknown type to UNKNOWN instead of throwing" {
        val dto = json.decodeFromString<PokemonDto>(
            SAMPLE_POKEMON_JSON.replace("\"electric\"", "\"future-type\""),
        )

        dto.toDomain().types shouldBe listOf(PokemonType.UNKNOWN)
    }
})

private const val SAMPLE_POKEMON_JSON = """
{
  "id": 25,
  "name": "pikachu",
  "height": 4,
  "weight": 60,
  "unknown_field": true,
  "sprites": { "front_default": "https://example.com/25.png" },
  "types": [
    { "slot": 1, "type": { "name": "electric", "url": "https://pokeapi.co/api/v2/type/12/" } }
  ],
  "stats": [
    { "base_stat": 35, "stat": { "name": "hp", "url": "https://pokeapi.co/api/v2/stat/1/" } }
  ],
  "abilities": [
    { "ability": { "name": "static", "url": "https://pokeapi.co/api/v2/ability/9/" } },
    { "ability": { "name": "lightning-rod", "url": "https://pokeapi.co/api/v2/ability/31/" } }
  ]
}
"""
