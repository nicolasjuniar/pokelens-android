package juniar.nicolas.pokelens.core.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonType

@PreviewLightDark
@Composable
private fun AllTypeBadgesPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        LazyRow(
            modifier = Modifier.padding(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(PokemonType.entries) { type -> PokemonTypeBadge(type = type) }
        }
    }
}

@PreviewLightDark
@Composable
private fun PokemonListRowPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            PokemonListRow(
                id = PokemonId(1),
                name = "Bulbasaur",
                spriteUrl = null,
                types = listOf(PokemonType.GRASS, PokemonType.POISON),
                isFavorite = false,
                spriteDescription = "Bulbasaur sprite",
                favoriteDescription = "Add to favorites",
                onClick = {},
                onToggleFavorite = {},
            )
            PokemonListRow(
                id = PokemonId(6),
                name = "Charizard",
                spriteUrl = null,
                types = listOf(PokemonType.FIRE, PokemonType.FLYING),
                isFavorite = true,
                spriteDescription = "Charizard sprite",
                favoriteDescription = "Remove from favorites",
                onClick = {},
                onToggleFavorite = {},
            )
        }
    }
}
