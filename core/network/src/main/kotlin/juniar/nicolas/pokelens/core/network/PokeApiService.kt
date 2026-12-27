package juniar.nicolas.pokelens.core.network

import juniar.nicolas.pokelens.core.network.model.PokemonDto
import juniar.nicolas.pokelens.core.network.model.PokemonPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApiService {
    @GET("api/v2/pokemon")
    suspend fun getPokemonPage(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
    ): PokemonPageDto

    @GET("api/v2/pokemon/{id}")
    suspend fun getPokemon(@Path("id") id: Int): PokemonDto
}
