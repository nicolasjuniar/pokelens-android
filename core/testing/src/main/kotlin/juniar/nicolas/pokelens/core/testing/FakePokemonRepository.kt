package juniar.nicolas.pokelens.core.testing

import androidx.paging.PagingData
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonPage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

open class FakePokemonRepository(
    initialPokemon: List<Pokemon> = listOf(sampleBulbasaur, samplePikachu),
    private val totalCount: Int = initialPokemon.size,
) : PokemonRepository {

    open var error: DataError? = null
    var loadPageCalls: Int = 0
        private set

    private val pokemon = MutableStateFlow(initialPokemon.associateBy { it.id })
    private val favorites = MutableStateFlow<List<PokemonId>>(emptyList())

    override suspend fun loadPage(
        offset: Int,
        limit: Int,
        forceRefresh: Boolean,
    ): AppResult<PokemonPage> {
        loadPageCalls++
        error?.let { return AppResult.Failure(it) }
        val all = pokemon.value.values.toList()
        val pageItems = all.drop(offset).take(limit)
        val nextOffset = (offset + pageItems.size).takeIf { it < totalCount }
        return AppResult.Success(
            PokemonPage(items = pageItems, nextOffset = nextOffset, totalCount = totalCount),
        )
    }

    override suspend fun getPokemon(id: PokemonId): AppResult<Pokemon> {
        error?.let { return AppResult.Failure(it) }
        return pokemon.value[id]?.let { AppResult.Success(it) }
            ?: AppResult.Failure(DataError.Http(404))
    }

    override fun observePagedPokemon(): Flow<PagingData<Pokemon>> =
        flowOf(PagingData.from(pokemon.value.values.toList()))

    override fun observePokemon(): Flow<List<Pokemon>> =
        pokemon.asStateFlow().map { it.values.toList() }

    override fun observePokemon(id: PokemonId): Flow<Pokemon?> =
        pokemon.asStateFlow().map { it[id] }

    override fun observeFavorites(): Flow<List<Pokemon>> =
        favorites.asStateFlow().map { ids ->
            ids.mapNotNull { pokemon.value[it] }
        }

    override fun observeFavoriteIds(): Flow<List<PokemonId>> = favorites.asStateFlow()

    open override suspend fun setFavorite(id: PokemonId, isFavorite: Boolean): AppResult<Unit> {
        favorites.value = if (isFavorite) {
            (favorites.value - id) + id
        } else {
            favorites.value - id
        }
        return AppResult.Success(Unit)
    }

    fun addPokemon(item: Pokemon) {
        pokemon.value = pokemon.value + (item.id to item)
    }
}
