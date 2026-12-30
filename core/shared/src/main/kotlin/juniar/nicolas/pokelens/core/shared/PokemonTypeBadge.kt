package juniar.nicolas.pokelens.core.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.model.PokemonType

/** Domain-specific type badge with official type color; shared across list, favorites and detail. */
@Composable
fun PokemonTypeBadge(
    type: PokemonType,
    modifier: Modifier = Modifier,
) {
    val palette = type.palette()
    Text(
        text = type.name.lowercase(),
        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = palette.onContainer,
        modifier = modifier
            .clip(androidx.compose.material3.MaterialTheme.shapes.extraSmall)
            .background(palette.container)
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
    )
}
