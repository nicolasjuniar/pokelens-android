package juniar.nicolas.pokelens.core.model

data class PokemonSummary(
    val id: PokemonId,
    val name: String,
    val spriteUrl: String? = null,
)

data class Pokemon(
    val id: PokemonId,
    val name: String,
    val spriteUrl: String?,
    val heightMeters: Float,
    val weightKg: Float,
    val types: List<PokemonType>,
    val stats: List<PokemonStat>,
    val abilities: List<String>,
)

data class PokemonPage(
    val items: List<Pokemon>,
    val nextOffset: Int?,
    val totalCount: Int,
)
