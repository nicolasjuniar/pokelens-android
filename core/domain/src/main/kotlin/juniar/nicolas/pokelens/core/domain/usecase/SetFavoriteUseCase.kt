package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.model.PokemonId
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(id: PokemonId, isFavorite: Boolean): AppResult<Unit> {
        if (id.value <= 0) {
            return AppResult.Failure(
                DataError.Unknown(IllegalArgumentException("PokemonId must be positive")),
            )
        }
        return repository.setFavorite(id, isFavorite)
    }
}
