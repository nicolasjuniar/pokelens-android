package juniar.nicolas.pokelens.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map as mapPagingData
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.database.FavoriteDao
import juniar.nicolas.pokelens.core.database.PageMetaDao
import juniar.nicolas.pokelens.core.database.PokemonDao
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.toDomain
import juniar.nicolas.pokelens.core.database.model.toEntity
import juniar.nicolas.pokelens.core.data.PokeApiUrl
import juniar.nicolas.pokelens.core.data.paging.PokemonRemoteMediator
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonRepositoryImpl @Inject constructor(
    private val api: PokeApiService,
    private val pokemonDao: PokemonDao,
    private val favoriteDao: FavoriteDao,
    private val pageMetaDao: PageMetaDao,
    private val remoteMediator: PokemonRemoteMediator,
    private val sessionStorage: juniar.nicolas.pokelens.core.domain.auth.SessionStorage,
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
        val nextOffset = page.next?.let(PokeApiUrl::parseOffset)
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

    @OptIn(androidx.paging.ExperimentalPagingApi::class)
    override fun observePagedPokemon(): Flow<PagingData<Pokemon>> =
        Pager(
            config = PagingConfig(
                pageSize = DEFAULT_PAGE_SIZE,
                enablePlaceholders = false,
            ),
            remoteMediator = remoteMediator,
            pagingSourceFactory = { pokemonDao.pagingSource() },
        ).flow.map { pagingData ->
            pagingData.mapPagingData { entity -> entity.toDomain() }
        }

    override fun observePokemon(): Flow<List<Pokemon>> =
        pokemonDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observePokemon(id: PokemonId): Flow<Pokemon?> =
        pokemonDao.observeById(id.value).map { it?.toDomain() }

    /** Favorites are strictly scoped to the logged-in user; guests always observe an empty list. */
    override fun observeFavorites(): Flow<List<Pokemon>> =
        sessionStorage.observeSessionUserId()
            .flatMapLatest { userId ->
                userId?.let { pokemonDao.observeFavorites(it) } ?: flowOf(emptyList())
            }
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<List<PokemonId>> =
        sessionStorage.observeSessionUserId()
            .flatMapLatest { userId ->
                userId?.let { favoriteDao.observeFavoriteIds(it) } ?: flowOf(emptyList())
            }
            .map { ids -> ids.map(::PokemonId) }

    override suspend fun setFavorite(id: PokemonId, isFavorite: Boolean): AppResult<Unit> =
        safeCall(dispatchers.io) {
            val userId = sessionStorage.observeSessionUserId().first()
                ?: throw IllegalStateException("Login required to manage favorites")
            if (isFavorite) {
                favoriteDao.upsert(
                    FavoriteEntity(
                        id = id.value,
                        userId = userId,
                        addedAt = System.currentTimeMillis(),
                    ),
                )
            } else {
                favoriteDao.delete(userId, id.value)
            }
        }

    companion object {
        private const val PAGE_META_KEY = "pokemon_page"
        private const val DEFAULT_PAGE_SIZE = 20
    }
}
