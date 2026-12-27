package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.model.PokemonId
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(id: PokemonId, isFavorite: Boolean) {
        require(id.value > 0) { "PokemonId must be positive" }
        repository.setFavorite(id, isFavorite)
    }
}
