package juniar.nicolas.pokelens.core.database

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.model.PokemonStat
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.model.StatName

class RoomConvertersTest : StringSpec({
    val converters = RoomConverters

    "round-trips PokemonType list" {
        val types = listOf(PokemonType.GRASS, PokemonType.POISON)

        converters.stringToTypes(converters.typesToString(types)) shouldBe types
    }

    "round-trips PokemonStat list" {
        val stats = listOf(PokemonStat(StatName.SPECIAL_ATTACK, 50), PokemonStat(StatName.HP, 45))

        converters.stringToStats(converters.statsToString(stats)) shouldBe stats
    }

    "round-trips abilities list" {
        val abilities = listOf("overgrow", "chlorophyll")

        converters.stringToAbilities(converters.abilitiesToString(abilities)) shouldBe abilities
    }
})
