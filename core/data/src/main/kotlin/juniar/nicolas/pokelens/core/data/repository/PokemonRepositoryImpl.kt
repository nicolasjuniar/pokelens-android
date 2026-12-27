package juniar.nicolas.pokelens.core.data.repository

import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.database.FavoriteDao
import juniar.nicolas.pokelens.core.database.PageMetaDao
import juniar.nicolas.pokelens.core.database.PokemonDao
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.toDomain
import juniar.nicolas.pokelens.core.database.model.toEntity
import juniar.nicolas.pokelens.core.data.safeCall
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonPage
import juniar.nicolas.pokelens.core.network.PokeApiService
import juniar.nicolas.pokelens.core.network.mapper.toDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonRepositoryImpl @Inject constructor(
    private val api: PokeApiService,
    private val pokemonDao: PokemonDao,
    private val favoriteDao: FavoriteDao,
    private val pageMetaDao: PageMetaDao,
    private val dispatchers: DispatcherProvider,
) : PokemonRepository {

    override suspend fun loadPage(
        offset: Int,
        limit: Int,
        forceRefresh: Boolean,
    ): AppResult<PokemonPage> = safeCall(dispatchers.io) {
        val page = api.getPokemonPage(offset = offset, limit = limit)

        val entities = coroutineScope {
            page.results.map { summary ->
                async(dispatchers.io) {
                    val cached = pokemonDao.getById(summary.id)
                    if (cached != null && !forceRefresh) {
                        cached
                    } else {
                        api.getPokemon(summary.id).toDomain().toEntity()
                            .also { pokemonDao.upsert(it) }
                    }
                }
            }.awaitAll()
        }

        pokemonDao.upsertAll(entities)
        val nextOffset = page.next?.let(::parseOffset)
        pageMetaDao.upsert(PageMetaEntity(PAGE_META_KEY, page.count, nextOffset))

        PokemonPage(
            items = entities.map { it.toDomain() },
            nextOffset = nextOffset,
            totalCount = page.count,
        )
    }

    override suspend fun getPokemon(id: PokemonId): AppResult<Pokemon> =
        safeCall(dispatchers.io) {
            val entity = pokemonDao.getById(id.value)
                ?: api.getPokemon(id.value).toDomain().toEntity()
                    .also { pokemonDao.upsert(it) }
            entity.toDomain()
        }

    override fun observePokemon(): Flow<List<Pokemon>> =
        pokemonDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observePokemon(id: PokemonId): Flow<Pokemon?> =
        pokemonDao.observeById(id.value).map { it?.toDomain() }

    override fun observeFavorites(): Flow<List<Pokemon>> =
        pokemonDao.observeFavorites().map { entities -> entities.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<List<PokemonId>> =
        favoriteDao.observeFavoriteIds().map { ids -> ids.map(::PokemonId) }

    override suspend fun setFavorite(id: PokemonId, isFavorite: Boolean) =
        withContext(dispatchers.io) {
            if (isFavorite) {
                favoriteDao.upsert(FavoriteEntity(id = id.value, addedAt = System.currentTimeMillis()))
            } else {
                favoriteDao.delete(id.value)
            }
        }

    private fun parseOffset(url: String): Int? =
        OFFSET_REGEX.find(url)?.groupValues?.get(1)?.toIntOrNull()

    companion object {
        private const val PAGE_META_KEY = "pokemon_page"
        private val OFFSET_REGEX = Regex("[?&]offset=(\\d+)")
    }
}
