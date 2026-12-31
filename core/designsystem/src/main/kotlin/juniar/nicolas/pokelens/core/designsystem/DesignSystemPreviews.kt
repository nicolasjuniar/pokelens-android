package juniar.nicolas.pokelens.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import juniar.nicolas.pokelens.core.common.AppThemeMode
import juniar.nicolas.pokelens.core.designsystem.component.AvatarImage
import juniar.nicolas.pokelens.core.designsystem.component.EmptyStateView
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.component.InfoChip
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.component.PrimaryButton
import juniar.nicolas.pokelens.core.designsystem.component.RetryMessage
import juniar.nicolas.pokelens.core.designsystem.component.SecondaryButton
import juniar.nicolas.pokelens.core.designsystem.theme.PokeLensTheme
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

@PreviewLightDark
@Composable
private fun ButtonsPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            PrimaryButton(text = "Primary enabled", onClick = {})
            PrimaryButton(text = "Primary disabled", onClick = {}, enabled = false)
            SecondaryButton(text = "Secondary enabled", onClick = {})
            SecondaryButton(text = "Secondary disabled", onClick = {}, enabled = false)
        }
    }
}

@PreviewLightDark
@Composable
private fun ChipsAndStatesPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                InfoChip(text = "grass")
                InfoChip(text = "poison", highlighted = true)
            }
            LoadingIndicator()
            RetryMessage(message = "Could not load content. Please retry.", onRetry = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyStatePreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        EmptyStateView(
            title = "No favorites yet",
            body = "Tap the heart on any Pokemon.",
            icon = Icons.Outlined.Lock,
            actionLabel = "Login",
        )
    }
}

@PreviewLightDark
@Composable
private fun AvatarsPreview() {
    PokeLensTheme(AppThemeMode.LIGHT) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            AvatarImage(
                imageUrl = null,
                contentDescription = "Empty avatar",
                modifier = Modifier.size(72.dp),
            )
            ImageThumbnail(
                imageUrl = null,
                contentDescription = "Empty thumbnail",
                modifier = Modifier.size(72.dp),
            )
            Text("Fallback icons", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
