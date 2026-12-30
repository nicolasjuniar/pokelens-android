package juniar.nicolas.pokelens.feature.pokemondetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import juniar.nicolas.pokelens.core.designsystem.component.EmptyStateView
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.component.RetryMessage
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing
import juniar.nicolas.pokelens.core.designsystem.userMessage
import juniar.nicolas.pokelens.core.model.PokemonType
import juniar.nicolas.pokelens.core.shared.PokemonTypeBadge
import juniar.nicolas.pokelens.core.shared.palette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    state: PokemonDetailUiState,
    onIntent: (PokemonDetailUiIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.pokemon?.displayName
                            ?: stringResource(R.string.feature_detail_title),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onIntent(PokemonDetailUiIntent.Back) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.feature_detail_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(PokemonDetailUiIntent.ToggleFavorite) }) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(
                                if (state.isFavorite) {
                                    R.string.feature_detail_favorite_remove
                                } else {
                                    R.string.feature_detail_favorite_add
                                },
                            ),
                            tint = if (state.isFavorite) {
                                androidx.compose.ui.graphics.Color(0xFFF5A623)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading && state.pokemon == null -> LoadingIndicator()
            state.error != null && state.pokemon == null -> RetryMessage(
                message = state.error.userMessage(),
                onRetry = { onIntent(PokemonDetailUiIntent.Refresh) },
            )
            state.pokemon == null -> EmptyStateView(
                title = stringResource(R.string.feature_detail_empty),
                modifier = Modifier.padding(padding).fillMaxWidth(),
            )
            else -> DetailContent(
                pokemon = state.pokemon,
                modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()),
            )
        }
    }
}

@Composable
private fun DetailContent(pokemon: PokemonDetailUiModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        HeroCard(pokemon)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            MetricCard(
                label = stringResource(R.string.feature_detail_height),
                value = stringResource(R.string.feature_detail_measurement_m, pokemon.heightMeters),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = stringResource(R.string.feature_detail_weight),
                value = stringResource(R.string.feature_detail_measurement_kg, pokemon.weightKg),
                modifier = Modifier.weight(1f),
            )
        }
        ChipSection(title = stringResource(R.string.feature_detail_types)) {
            pokemon.types.forEach { PokemonTypeBadge(type = it) }
        }
        ChipSection(title = stringResource(R.string.feature_detail_abilities)) {
            pokemon.abilities.forEach { ability ->
                androidx.compose.material3.AssistChip(
                    onClick = {},
                    label = { Text(text = ability.replace('_', ' ')) },
                )
            }
        }
        Text(
            text = stringResource(R.string.feature_detail_stats),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        val accent = (pokemon.types.firstOrNull() ?: PokemonType.UNKNOWN).palette().container
        pokemon.stats.forEach { stat ->
            StatRow(
                label = stat.name.name.lowercase().replace('_', ' '),
                value = stat.baseValue,
                accent = accent,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.xl))
    }
}

@Composable
private fun HeroCard(pokemon: PokemonDetailUiModel) {
    val palette = (pokemon.types.firstOrNull() ?: PokemonType.UNKNOWN).palette()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.container),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "#${pokemon.id.value.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = palette.onContainer.copy(alpha = 0.85f),
            )
            ImageThumbnail(
                imageUrl = pokemon.spriteUrl,
                contentDescription = stringResource(R.string.feature_detail_sprite, pokemon.displayName),
                modifier = Modifier.size(Spacing.xxl * 7),
            )
            Text(
                text = pokemon.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = palette.onContainer,
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                pokemon.types.forEach { type ->
                    Text(
                        text = type.name.lowercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.onContainer,
                        modifier = Modifier
                            .padding(Spacing.xs)
                            .padding(horizontal = Spacing.sm),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = Spacing.xs),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ChipSection(title: String, content: @Composable RowScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            content = content,
        )
    }
}

@Composable
private fun StatRow(label: String, value: Int, accent: androidx.compose.ui.graphics.Color) {
    val progress = value.coerceAtMost(150) / 150f
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label.replace('_', ' '),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(Spacing.sm),
            color = accent,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}
