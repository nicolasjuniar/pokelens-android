package juniar.nicolas.pokelens.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class PokemonPageDto(
    val count: Int,
    val next: String?,
    val results: List<PokemonSummaryDto>,
)

@Serializable
data class PokemonSummaryDto(
    val name: String,
    val url: String,
) {
    val id: Int
        get() = ID_REGEX.find(url)?.groupValues?.get(1)?.toIntOrNull()
            ?: error("Cannot parse Pokemon id from url: $url")

    companion object {
        private val ID_REGEX = Regex("/(\\d+)/?$")
    }
}
