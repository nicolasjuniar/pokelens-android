package juniar.nicolas.pokelens.feature.pokemonlist

import app.cash.turbine.test
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.testing.FakeAuthRepository
import juniar.nicolas.pokelens.core.testing.FakePokemonRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class FavoritesViewModelTest : StringSpec({

    val dispatcher = UnconfinedTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "shows only favorite Pokemon in uiState" {
        val repository = FakePokemonRepository()
        repository.setFavorite(PokemonId(25), true)
        val viewModel = FavoritesViewModel(repository, FakeAuthRepository(), SetFavoriteUseCase(repository))

        viewModel.uiState.test {
            awaitItem().items.map { it.id } shouldBe listOf(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }

    "removes favorite and emits NavigateToDetail on click" {
        val repository = FakePokemonRepository()
        repository.setFavorite(PokemonId(25), true)
        val viewModel = FavoritesViewModel(repository, FakeAuthRepository(), SetFavoriteUseCase(repository))

        viewModel.onIntent(FavoritesUiIntent.ToggleFavorite(PokemonId(25)))

        viewModel.uiState.test {
            awaitItem().items shouldBe emptyList()
            cancelAndIgnoreRemainingEvents()
        }

        viewModel.onIntent(FavoritesUiIntent.PokemonClicked(PokemonId(1)))
        viewModel.uiEffect.test {
            awaitItem() shouldBe FavoritesUiEffect.NavigateToDetail(PokemonId(1))
            cancelAndIgnoreRemainingEvents()
        }
    }

    "emits ShowMessage when favorite update fails" {
        val repository = object : FakePokemonRepository() {
            override suspend fun setFavorite(id: PokemonId, isFavorite: Boolean): AppResult<Unit> =
                AppResult.Failure(DataError.Network)
        }
        val viewModel = FavoritesViewModel(repository, FakeAuthRepository(), SetFavoriteUseCase(repository))

        viewModel.onIntent(FavoritesUiIntent.ToggleFavorite(PokemonId(25)))

        viewModel.uiEffect.test {
            awaitItem() shouldBe FavoritesUiEffect.ShowMessage(DataError.Network)
            cancelAndIgnoreRemainingEvents()
        }
    }
})
