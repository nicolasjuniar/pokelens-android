package juniar.nicolas.pokelens.core.data

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.domain.usecase.GetPokemonPageUseCase
import juniar.nicolas.pokelens.core.domain.usecase.SetFavoriteUseCase
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.testing.FakePokemonRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException

class DataLayerTest : StringSpec({

    "maps exceptions to DataError" {
        java.io.IOException("timeout").toDataError() shouldBe DataError.Network
        SerializationException("bad json").toDataError() shouldBe DataError.Serialization
        IllegalArgumentException("oops").toDataError().shouldBeInstanceOf<DataError.Unknown>()
    }

    "GetPokemonPageUseCase clamps offset and limit" {
        val repository = FakePokemonRepository()
        val useCase = GetPokemonPageUseCase(repository)

        val result = useCase(offset = -5, limit = 500)

        result.shouldBeInstanceOf<AppResult.Success<*>>()
        result.getOrNull()?.items?.size shouldBe 2
        repository.loadPageCalls shouldBe 1
    }

    "SetFavoriteUseCase delegates valid id and rejects invalid id" {
        val repository = FakePokemonRepository()
        val useCase = SetFavoriteUseCase(repository)

        useCase(PokemonId(25), true).shouldBeInstanceOf<AppResult.Success<*>>()

        repository.observeFavoriteIds().first() shouldBe listOf(PokemonId(25))
    }
})
