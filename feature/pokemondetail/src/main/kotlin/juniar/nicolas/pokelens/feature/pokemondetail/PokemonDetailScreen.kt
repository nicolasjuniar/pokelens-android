package juniar.nicolas.pokelens.feature.pokemondetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import juniar.nicolas.pokelens.core.designsystem.component.ImageThumbnail
import juniar.nicolas.pokelens.core.designsystem.userMessage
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
            state.pokemon == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Spacing.xxl),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = stringResource(R.string.feature_detail_empty))
            }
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
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ImageThumbnail(
            imageUrl = pokemon.spriteUrl,
            contentDescription = stringResource(R.string.feature_detail_sprite, pokemon.displayName),
            modifier = Modifier.size(Spacing.xxl * 5),
        )
        Spacer(modifier = Modifier.height(Spacing.md))
        Text(
            text = pokemon.displayName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(Spacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            InfoColumn(
                label = stringResource(R.string.feature_detail_height),
                value = stringResource(R.string.feature_detail_measurement_m, pokemon.heightMeters),
            )
            InfoColumn(
                label = stringResource(R.string.feature_detail_weight),
                value = stringResource(R.string.feature_detail_measurement_kg, pokemon.weightKg),
            )
        }
        Spacer(modifier = Modifier.height(Spacing.lg))
        HorizontalDivider()
        Section(
            title = stringResource(R.string.feature_detail_types),
            items = pokemon.types.map { it.name.lowercase() },
        )
        Section(
            title = stringResource(R.string.feature_detail_abilities),
            items = pokemon.abilities,
        )
        Text(
            text = stringResource(R.string.feature_detail_stats),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.lg),
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        pokemon.stats.forEach { stat ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xs)) {
                Text(
                    text = "${stat.name.name.lowercase().replace('_', ' ')} · ${stat.baseValue}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                LinearProgressIndicator(
                    progress = { (stat.baseValue.coerceAtMost(150) / 150f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun InfoColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Section(title: String, items: List<String>) {
    if (items.isEmpty()) return
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.lg),
    )
    Spacer(modifier = Modifier.height(Spacing.sm))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        items.forEach { item ->
            Text(
                text = item.replace('_', ' '),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                    )
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            )
        }
    }
}
