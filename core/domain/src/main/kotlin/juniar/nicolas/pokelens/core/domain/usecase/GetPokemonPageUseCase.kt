package juniar.nicolas.pokelens.core.domain.usecase

import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.domain.repository.PokemonRepository
import juniar.nicolas.pokelens.core.model.PokemonPage
import javax.inject.Inject

class GetPokemonPageUseCase @Inject constructor(
    private val repository: PokemonRepository,
) {
    suspend operator fun invoke(
        offset: Int = 0,
        limit: Int = DEFAULT_LIMIT,
        forceRefresh: Boolean = false,
    ): AppResult<PokemonPage> {
        val safeOffset = offset.coerceAtLeast(0)
        val safeLimit = limit.coerceIn(1, MAX_LIMIT)
        return repository.loadPage(safeOffset, safeLimit, forceRefresh)
    }

    companion object {
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 100
    }
}
