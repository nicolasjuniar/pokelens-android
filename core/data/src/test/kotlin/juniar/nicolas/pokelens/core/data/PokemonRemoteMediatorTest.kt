package juniar.nicolas.pokelens.core.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.data.paging.PokemonRemoteMediator
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.PokemonEntity
import juniar.nicolas.pokelens.core.testing.TestDispatcherProvider
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class PokemonRemoteMediatorTest : StringSpec({

    fun state() = PagingState<Int, PokemonEntity>(
        pages = emptyList(),
        anchorPosition = null,
        config = PagingConfig(pageSize = 20),
        leadingPlaceholderCount = 0,
    )

    fun create(
        api: FakePokeApiService = FakePokeApiService(),
        dao: FakePokemonDao = FakePokemonDao(),
        meta: FakePageMetaDao = FakePageMetaDao(),
    ) = PokemonRemoteMediator(
        api = api,
        transactionRunner = immediateTransactionRunner,
        pokemonDao = dao,
        pageMetaDao = meta,
        dispatchers = TestDispatcherProvider(),
    )

    "REFRESH loads first page, upserts details and stores nextOffset" {
        val api = FakePokeApiService(
            page = pageDto(3, 0, 2, listOf(1 to "bulbasaur", 25 to "pikachu"), true),
        )
        val dao = FakePokemonDao()
        val meta = FakePageMetaDao()
        val mediator = create(api, dao, meta)

        val result = mediator.load(LoadType.REFRESH, state())

        result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Success>()
        result.endOfPaginationReached shouldBe false
        api.pageCalls shouldBe 1
        api.detailCalls shouldBe 2
        dao.getById(25)?.name shouldBe "pikachu"
        meta.get("pokemon_page")?.nextOffset shouldBe 2
    }

    "APPEND uses stored nextOffset and reaches end when next is null" {
        val api = FakePokeApiService(page = pageDto(2, 2, 2, listOf(1 to "bulbasaur"), false))
        val meta = FakePageMetaDao().apply {
            upsert(PageMetaEntity("pokemon_page", 2, 2))
        }
        val mediator = create(api = api, meta = meta)

        val result = mediator.load(LoadType.APPEND, state())

        result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Success>()
        result.endOfPaginationReached shouldBe true
        meta.get("pokemon_page")?.nextOffset shouldBe null
    }

    "APPEND stops immediately when nextOffset is null" {
        val api = FakePokeApiService()
        val mediator = create(api = api)

        val result = mediator.load(LoadType.APPEND, state())

        result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Success>()
        result.endOfPaginationReached shouldBe true
        api.pageCalls shouldBe 0
    }

    "PREPEND reaches end without network call" {
        val api = FakePokeApiService()
        val mediator = create(api = api)

        val result = mediator.load(LoadType.PREPEND, state())

        result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Success>()
        result.endOfPaginationReached shouldBe true
        api.pageCalls shouldBe 0
    }

    "IOException returns MediatorResult.Error" {
        val mediator = create(api = FakePokeApiService(error = IOException("offline")))

        val result = mediator.load(LoadType.REFRESH, state())

        result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Error>()
    }
})
