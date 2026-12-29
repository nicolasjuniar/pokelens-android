package juniar.nicolas.pokelens.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import juniar.nicolas.pokelens.core.common.DispatcherProvider
import juniar.nicolas.pokelens.core.common.TransactionRunner
import juniar.nicolas.pokelens.core.data.PokeApiUrl
import juniar.nicolas.pokelens.core.database.PageMetaDao
import juniar.nicolas.pokelens.core.database.PokemonDao
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.PokemonEntity
import juniar.nicolas.pokelens.core.database.model.toEntity
import juniar.nicolas.pokelens.core.network.PokeApiService
import juniar.nicolas.pokelens.core.network.mapper.toDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Coordinates Paging 3 loads with Room as the single source of truth.
 *
 * Fetches summary pages, resolves missing details by id, and writes entities plus
 * `nextOffset` inside one [TransactionRunner] transaction so `APPEND` never sees
 * partially written pages.
 */
@OptIn(ExperimentalPagingApi::class)
class PokemonRemoteMediator @Inject constructor(
    private val api: PokeApiService,
    private val transactionRunner: TransactionRunner,
    private val pokemonDao: PokemonDao,
    private val pageMetaDao: PageMetaDao,
    private val dispatchers: DispatcherProvider,
) : RemoteMediator<Int, PokemonEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PokemonEntity>,
    ): MediatorResult = withContext(dispatchers.io) {
        try {
            val offset = when (loadType) {
                LoadType.REFRESH -> 0
                LoadType.PREPEND -> return@withContext MediatorResult.Success(
                    endOfPaginationReached = true,
                )
                LoadType.APPEND -> {
                    val nextOffset = pageMetaDao.get(PAGE_META_KEY)?.nextOffset
                        ?: return@withContext MediatorResult.Success(
                            endOfPaginationReached = true,
                        )
                    nextOffset
                }
            }

            val page = api.getPokemonPage(offset = offset, limit = state.config.pageSize)

            val entities = coroutineScope {
                page.results.map { summary ->
                    async(dispatchers.io) {
                        val cached = pokemonDao.getById(summary.id)
                        cached ?: api.getPokemon(summary.id).toDomain().toEntity()
                            .also { pokemonDao.upsert(it) }
                    }
                }.awaitAll()
            }

            val nextOffset = page.next?.let(PokeApiUrl::parseOffset)

            transactionRunner {
                pokemonDao.upsertAll(entities)
                pageMetaDao.upsert(PageMetaEntity(PAGE_META_KEY, page.count, nextOffset))
            }

            MediatorResult.Success(
                endOfPaginationReached = nextOffset == null || page.results.isEmpty(),
            )
        } catch (error: IOException) {
            MediatorResult.Error(error)
        } catch (error: HttpException) {
            MediatorResult.Error(error)
        }
    }

    companion object {
        private const val PAGE_META_KEY = "pokemon_page"
    }
}
