package juniar.nicolas.pokelens.core.data

internal object PokeApiUrl {
    private val OFFSET_REGEX = Regex("[?&]offset=(\\d+)")

    fun parseOffset(url: String): Int? =
        OFFSET_REGEX.find(url)?.groupValues?.get(1)?.toIntOrNull()
}
