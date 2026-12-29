package juniar.nicolas.pokelens.feature.pokemondetail

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.testing.FakeAuthRepository
import juniar.nicolas.pokelens.core.testing.FakePokemonRepository
import juniar.nicolas.pokelens.core.testing.samplePikachu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class PokemonDetailViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    fun create(
        repository: FakePokemonRepository = FakePokemonRepository(),
        auth: FakeAuthRepository = FakeAuthRepository(),
    ) = PokemonDetailViewModel(repository, auth, SetFavoriteUseCase(repository))

    "maps domain Pokemon to UI model" {
        val ui = PokemonDetailUiModel.fromDomain(samplePikachu)
        ui.displayName shouldBe "Pikachu"
        ui.heightMeters shouldBe 0.4f
        ui.weightKg shouldBe 6f
    }

    "loads Pokemon on Load intent" {
        val viewModel = create()

        viewModel.onIntent(PokemonDetailUiIntent.Load(PokemonId(25)))

        viewModel.uiState.value.pokemon?.displayName shouldBe "Pikachu"
        viewModel.uiState.value.isLoading shouldBe false
        viewModel.uiState.value.error shouldBe null
    }

    "exposes DataError when repository fails" {
        val repository = FakePokemonRepository().apply { error = DataError.Http(500) }
        val viewModel = create(repository)

        viewModel.onIntent(PokemonDetailUiIntent.Load(PokemonId(25)))

        viewModel.uiState.value.error shouldBe DataError.Http(500)
        viewModel.uiState.value.pokemon shouldBe null
    }

    "toggles favorite and emits ShowMessage on failure" {
        val failingRepository = object : FakePokemonRepository() {
            override suspend fun setFavorite(id: PokemonId, isFavorite: Boolean): AppResult<Unit> =
                AppResult.Failure(DataError.Network)
        }
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = create(failingRepository, auth)
        viewModel.onIntent(PokemonDetailUiIntent.Load(PokemonId(25)))

        viewModel.onIntent(PokemonDetailUiIntent.ToggleFavorite)

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonDetailUiEffect.ShowMessage(DataError.Network)
            cancelAndIgnoreRemainingEvents()
        }
    }

    "guest toggling favorite is routed to login" {
        val viewModel = create()
        viewModel.onIntent(PokemonDetailUiIntent.Load(PokemonId(25)))
        viewModel.onIntent(PokemonDetailUiIntent.ToggleFavorite)

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonDetailUiEffect.NavigateToLogin
            cancelAndIgnoreRemainingEvents()
        }
    }

    "emits NavigateBack on Back intent" {
        val viewModel = create()
        viewModel.onIntent(PokemonDetailUiIntent.Back)

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonDetailUiEffect.NavigateBack
            cancelAndIgnoreRemainingEvents()
        }
    }
})
