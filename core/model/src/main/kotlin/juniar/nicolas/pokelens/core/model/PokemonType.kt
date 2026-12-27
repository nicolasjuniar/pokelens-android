package juniar.nicolas.pokelens.core.model

enum class PokemonType {
    NORMAL,
    FIRE,
    WATER,
    ELECTRIC,
    GRASS,
    ICE,
    FIGHTING,
    POISON,
    GROUND,
    FLYING,
    PSYCHIC,
    BUG,
    ROCK,
    GHOST,
    DRAGON,
    DARK,
    STEEL,
    FAIRY,
    UNKNOWN,
    ;

    companion object {
        fun fromApiName(name: String): PokemonType =
            entries.firstOrNull { it.name == name.uppercase() } ?: UNKNOWN
    }
}
