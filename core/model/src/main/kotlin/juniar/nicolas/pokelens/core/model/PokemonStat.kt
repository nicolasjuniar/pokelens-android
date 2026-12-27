package juniar.nicolas.pokelens.core.model

enum class StatName {
    HP,
    ATTACK,
    DEFENSE,
    SPECIAL_ATTACK,
    SPECIAL_DEFENSE,
    SPEED,
    UNKNOWN,
    ;

    companion object {
        fun fromApiName(name: String): StatName =
            entries.firstOrNull { it.name == name.uppercase().replace('-', '_') } ?: UNKNOWN
    }
}

data class PokemonStat(
    val name: StatName,
    val baseValue: Int,
)
