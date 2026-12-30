package juniar.nicolas.pokelens.core.shared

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonType

/** Compact domain-aware row used by Pokemon list and Favorites. */
@Composable
fun PokemonListRow(
    id: PokemonId,
    name: String,
    spriteUrl: String?,
    types: List<PokemonType>,
    isFavorite: Boolean,
    spriteDescription: String,
    favoriteDescription: String,
    onClick: (PokemonId) -> Unit,
    onToggleFavorite: (PokemonId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryType = types.firstOrNull() ?: PokemonType.UNKNOWN
    val tint = primaryType.palette().container.copy(alpha = 0.22f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(id) }
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .size(Spacing.xxl * 2 + Spacing.md)
                .clip(CircleShape)
                .background(tint),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            ImageThumbnail(
                imageUrl = spriteUrl,
                contentDescription = spriteDescription,
                modifier = Modifier.size(Spacing.xxl * 2),
            )
        }
        Spacer(modifier = Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "#${id.value.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelMedium,
                color = primaryType.palette().container,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                types.take(2).forEach { PokemonTypeBadge(type = it) }
            }
        }
        IconButton(onClick = { onToggleFavorite(id) }) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = favoriteDescription,
                tint = if (isFavorite) {
                    Color(0xFFF5A623)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                },
            )
        }
    }
}
