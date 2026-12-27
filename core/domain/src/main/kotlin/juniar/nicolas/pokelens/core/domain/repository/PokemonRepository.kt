package juniar.nicolas.pokelens.core.domain.repository

import androidx.paging.PagingData
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.model.Pokemon
import juniar.nicolas.pokelens.core.model.PokemonId
import juniar.nicolas.pokelens.core.model.PokemonPage
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    suspend fun loadPage(offset: Int, limit: Int, forceRefresh: Boolean = false): AppResult<PokemonPage>

    suspend fun getPokemon(id: PokemonId): AppResult<Pokemon>

    fun observePokemon(): Flow<List<Pokemon>>

    fun observePokemon(id: PokemonId): Flow<Pokemon?>

    fun observePagedPokemon(): Flow<PagingData<Pokemon>>

    fun observeFavorites(): Flow<List<Pokemon>>

    fun observeFavoriteIds(): Flow<List<PokemonId>>

    suspend fun setFavorite(id: PokemonId, isFavorite: Boolean): AppResult<Unit>
}
