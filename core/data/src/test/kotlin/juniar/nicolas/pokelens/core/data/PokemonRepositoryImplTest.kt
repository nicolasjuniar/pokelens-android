package juniar.nicolas.pokelens.core.data

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.data.paging.PokemonRemoteMediator
import juniar.nicolas.pokelens.core.data.repository.PokemonRepositoryImpl
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.testing.TestDispatcherProvider
import kotlinx.coroutines.flow.first
import java.io.IOException

class PokemonRepositoryImplTest : StringSpec({
    fun create(
        api: FakePokeApiService = FakePokeApiService(),
        pokemonDao: FakePokemonDao = FakePokemonDao(),
        favoriteDao: FakeFavoriteDao = FakeFavoriteDao(),
        pageMetaDao: FakePageMetaDao = FakePageMetaDao(),
        sessionStorage: juniar.nicolas.pokelens.core.testing.FakeSessionStorage =
            juniar.nicolas.pokelens.core.testing.FakeSessionStorage(),
    ) = PokemonRepositoryImpl(
        api = api,
        pokemonDao = pokemonDao,
        favoriteDao = favoriteDao,
        pageMetaDao = pageMetaDao,
        remoteMediator = PokemonRemoteMediator(
            api = api,
            transactionRunner = immediateTransactionRunner,
            pokemonDao = pokemonDao,
            pageMetaDao = pageMetaDao,
            dispatchers = TestDispatcherProvider(),
        ),
        sessionStorage = sessionStorage,
        dispatchers = TestDispatcherProvider(),
    )

    "loadPage fetches details, upserts Room and returns domain page" {
        val api = FakePokeApiService(
            page = pageDto(2, 0, 20, listOf(1 to "bulbasaur", 25 to "pikachu"), false),
        )
        val dao = FakePokemonDao()
        val meta = FakePageMetaDao()
        val repository = create(api = api, pokemonDao = dao, pageMetaDao = meta)

        val result = repository.loadPage(offset = 0, limit = 20)

        result.shouldBeInstanceOf<AppResult.Success<*>>()
        val page = result.getOrNull()!!
        page.items.map { it.name } shouldBe listOf("bulbasaur", "pikachu")
        page.nextOffset shouldBe null
        page.totalCount shouldBe 2
        api.pageCalls shouldBe 1
        api.detailCalls shouldBe 2
        dao.getById(25)?.name shouldBe "pikachu"
        meta.get("pokemon_page")?.totalCount shouldBe 2
    }

    "loadPage reuses cached details without forceRefresh" {
        val api = FakePokeApiService()
        val dao = FakePokemonDao(sampleEntities)
        val repository = create(api = api, pokemonDao = dao)

        val result = repository.loadPage(offset = 0, limit = 20)

        result.shouldBeInstanceOf<AppResult.Success<*>>()
        api.detailCalls shouldBe 0
    }

    "loadPage returns DataError.Network when API fails" {
        val api = FakePokeApiService(error = IOException("offline"))
        val repository = create(api = api)

        repository.loadPage(0, 20) shouldBe AppResult.Failure(DataError.Network)
    }

    "getPokemon returns cached entity without calling network" {
        val api = FakePokeApiService()
        val repository = create(api = api, pokemonDao = FakePokemonDao(sampleEntities))

        val result = repository.getPokemon(PokemonId(25))

        result.shouldBeInstanceOf<AppResult.Success<*>>()
        result.getOrNull()?.name shouldBe "pikachu"
        api.detailCalls shouldBe 0
    }

    "setFavorite inserts and removes favorite id for the logged-in user" {
        val favoriteDao = FakeFavoriteDao()
        val session = juniar.nicolas.pokelens.core.testing.FakeSessionStorage().apply {
            kotlinx.coroutines.runBlocking { saveSession(1) }
        }
        val repository = create(favoriteDao = favoriteDao, sessionStorage = session)

        repository.setFavorite(PokemonId(25), true) shouldBe AppResult.Success(Unit)
        repository.observeFavoriteIds().first() shouldBe listOf(PokemonId(25))

        repository.setFavorite(PokemonId(25), false) shouldBe AppResult.Success(Unit)
        repository.observeFavoriteIds().first() shouldBe emptyList()
    }
})
