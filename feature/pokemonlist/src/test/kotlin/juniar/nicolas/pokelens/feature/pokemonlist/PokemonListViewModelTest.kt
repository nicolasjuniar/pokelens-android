package juniar.nicolas.pokelens.feature.pokemonlist

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.domain.repository.AuthRepository
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.testing.FakeAuthRepository
import juniar.nicolas.pokelens.core.testing.FakePokemonRepository
import juniar.nicolas.pokelens.core.testing.samplePikachu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class PokemonListViewModelTest : StringSpec({

    val dispatcher = UnconfinedTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "maps domain Pokemon to UI model with capitalized display name" {
        val uiModel = PokemonUiModel.fromDomain(samplePikachu)

        uiModel.displayName shouldBe "Pikachu"
        uiModel.id shouldBe PokemonId(25)
    }

    "emits RefreshPaging effect on Refresh intent" {
        val repository = FakePokemonRepository()
        val viewModel = PokemonListViewModel(repository, FakeAuthRepository(), SetFavoriteUseCase(repository))

        viewModel.onIntent(PokemonListUiIntent.Refresh)

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonListUiEffect.RefreshPaging
            cancelAndIgnoreRemainingEvents()
        }
    }

    "emits NavigateToDetail effect on PokemonClicked intent" {
        val repository = FakePokemonRepository()
        val viewModel = PokemonListViewModel(repository, FakeAuthRepository(), SetFavoriteUseCase(repository))

        viewModel.onIntent(PokemonListUiIntent.PokemonClicked(PokemonId(25)))

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonListUiEffect.NavigateToDetail(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }

    "guest tapping favorite is routed to login" {
        val viewModel = PokemonListViewModel(
            FakePokemonRepository(),
            FakeAuthRepository(),
            SetFavoriteUseCase(FakePokemonRepository()),
        )

        viewModel.onIntent(PokemonListUiIntent.ToggleFavorite(PokemonId(25)))

        viewModel.uiEffect.test {
            awaitItem() shouldBe PokemonListUiEffect.NavigateToLogin
            cancelAndIgnoreRemainingEvents()
        }
    }

    "toggles favorite state through SetFavoriteUseCase" {
        val repository = FakePokemonRepository()
        val auth = FakeAuthRepository()
        kotlinx.coroutines.runBlocking { auth.register("Nicolas", "juniar", "secret123") }
        val viewModel = PokemonListViewModel(repository, auth, SetFavoriteUseCase(repository))

        viewModel.uiState.test {
            awaitItem().favoriteIds shouldBe emptySet()

            viewModel.onIntent(PokemonListUiIntent.ToggleFavorite(PokemonId(25)))

            awaitItem().favoriteIds shouldBe setOf(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }
})
