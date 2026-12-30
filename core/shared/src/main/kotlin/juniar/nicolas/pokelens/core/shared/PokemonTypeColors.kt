package juniar.nicolas.pokelens.core.shared

import androidx.compose.ui.graphics.Color
import juniar.nicolas.pokelens.core.model.PokemonType

/** Official-style type palette with accessible on-container foregrounds. */
data class TypePalette(val container: Color, val onContainer: Color)

fun PokemonType.palette(): TypePalette = when (this) {
    PokemonType.NORMAL -> TypePalette(Color(0xFFA8A77A), Color.White)
    PokemonType.FIRE -> TypePalette(Color(0xFFEE8130), Color.White)
    PokemonType.WATER -> TypePalette(Color(0xFF6390F0), Color.White)
    PokemonType.ELECTRIC -> TypePalette(Color(0xFFF7D02C), Color(0xFF3B2B00))
    PokemonType.GRASS -> TypePalette(Color(0xFF7AC74C), Color(0xFF142800))
    PokemonType.ICE -> TypePalette(Color(0xFF96D9D6), Color(0xFF103434))
    PokemonType.FIGHTING -> TypePalette(Color(0xFFC22E28), Color.White)
    PokemonType.POISON -> TypePalette(Color(0xFFA33EA1), Color.White)
    PokemonType.GROUND -> TypePalette(Color(0xFFE2BF65), Color(0xFF3B2B00))
    PokemonType.FLYING -> TypePalette(Color(0xFFA98FF3), Color(0xFF241B40))
    PokemonType.PSYCHIC -> TypePalette(Color(0xFFF95587), Color.White)
    PokemonType.BUG -> TypePalette(Color(0xFFA6B91A), Color(0xFF1F2400))
    PokemonType.ROCK -> TypePalette(Color(0xFFB6A136), Color(0xFF2A2400))
    PokemonType.GHOST -> TypePalette(Color(0xFF735797), Color.White)
    PokemonType.DRAGON -> TypePalette(Color(0xFF6F35FC), Color.White)
    PokemonType.DARK -> TypePalette(Color(0xFF705746), Color.White)
    PokemonType.STEEL -> TypePalette(Color(0xFFB7B7CE), Color(0xFF24242E))
    PokemonType.FAIRY -> TypePalette(Color(0xFFD685AD), Color(0xFF3D1B2B))
    PokemonType.UNKNOWN -> TypePalette(Color(0xFF9E9E9E), Color.White)
}
