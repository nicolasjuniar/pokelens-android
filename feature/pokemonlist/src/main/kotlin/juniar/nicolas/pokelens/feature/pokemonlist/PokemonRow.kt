package juniar.nicolas.pokelens.feature.pokemonlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.component.InfoChip
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.model.PokemonId

/** Shared domain-specific row used by Pokemon list and Favorites; composed from DS atoms. */
@Composable
internal fun PokemonRow(
    pokemon: PokemonUiModel,
    isFavorite: Boolean,
    onPokemonClick: (PokemonId) -> Unit,
    onToggleFavorite: (PokemonId) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = { onPokemonClick(pokemon.id) })
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(Spacing.sm))
        Row(
            modifier = Modifier
                .size(Spacing.xxl * 3 + Spacing.sm)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ImageThumbnail(
                imageUrl = pokemon.spriteUrl,
                contentDescription = stringResource(R.string.feature_pokemon_sprite, pokemon.displayName),
                modifier = Modifier.size(Spacing.xxl * 2 + Spacing.xl),
            )
        }
        Spacer(modifier = Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "#${pokemon.id.value.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = pokemon.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                pokemon.types.take(2).forEach { type ->
                    InfoChip(text = type.name.lowercase())
                }
            }
        }
        IconButton(onClick = { onToggleFavorite(pokemon.id) }) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = stringResource(
                    if (isFavorite) {
                        R.string.feature_pokemon_remove_favorite
                    } else {
                        R.string.feature_pokemon_add_favorite
                    },
                ),
                tint = if (isFavorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}
