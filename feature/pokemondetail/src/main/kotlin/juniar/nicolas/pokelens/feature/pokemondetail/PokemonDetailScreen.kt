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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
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
import juniar.nicolas.pokelens.core.designsystem.userMessage
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.component.InfoChip
import juniar.nicolas.pokelens.core.designsystem.component.LoadingIndicator
import juniar.nicolas.pokelens.core.designsystem.component.RetryMessage
import juniar.nicolas.pokelens.core.designsystem.theme.Spacing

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
                            imageVector = if (state.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = stringResource(
                                if (state.isFavorite) {
                                    R.string.feature_detail_favorite_remove
                                } else {
                                    R.string.feature_detail_favorite_add
                                },
                            ),
                            tint = if (state.isFavorite) {
                                MaterialTheme.colorScheme.primary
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
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
            )
        }
    }
}

@Composable
private fun DetailContent(
    pokemon: PokemonDetailUiModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        HeroCard(pokemon = pokemon)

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
            pokemon.types.forEach { InfoChip(text = it.name.lowercase(), highlighted = true) }
        }
        ChipSection(title = stringResource(R.string.feature_detail_abilities)) {
            pokemon.abilities.forEach { InfoChip(text = it.replace('_', ' ')) }
        }

        Text(
            text = stringResource(R.string.feature_detail_stats),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        pokemon.stats.forEach { stat ->
            StatRow(
                label = stat.name.name.lowercase().replace('_', ' '),
                value = stat.baseValue,
            )
        }
        Spacer(modifier = Modifier.height(Spacing.lg))
    }
}

@Composable
private fun HeroCard(pokemon: PokemonDetailUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "#${pokemon.id.value.toString().padStart(3, '0')}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(modifier = Modifier.height(Spacing.sm))
            ImageThumbnail(
                imageUrl = pokemon.spriteUrl,
                contentDescription = stringResource(R.string.feature_detail_sprite, pokemon.displayName),
                modifier = Modifier.size(Spacing.xxl * 6),
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(
                text = pokemon.displayName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ChipSection(
    title: String,
    content: @Composable RowScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            content = content,
        )
    }
}

@Composable
private fun StatRow(label: String, value: Int) {
    val progress = (value.coerceAtMost(150) / 150f)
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
                fontWeight = FontWeight.SemiBold,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(Spacing.sm),
            color = if (progress >= 0.7f) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}
