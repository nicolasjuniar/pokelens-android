package juniar.nicolas.pokelens.core.data

import androidx.paging.PagingSource
import juniar.nicolas.pokelens.core.common.TransactionRunner
import juniar.nicolas.pokelens.core.database.FavoriteDao
import juniar.nicolas.pokelens.core.database.PageMetaDao
import juniar.nicolas.pokelens.core.database.PokemonDao
import juniar.nicolas.pokelens.core.database.model.FavoriteEntity
import juniar.nicolas.pokelens.core.database.model.PageMetaEntity
import juniar.nicolas.pokelens.core.database.model.PokemonEntity
import juniar.nicolas.pokelens.core.database.model.toEntity
import juniar.nicolas.pokelens.core.network.PokeApiService
import juniar.nicolas.pokelens.core.network.model.AbilitySlotDto
import juniar.nicolas.pokelens.core.network.model.NamedApiResourceDto
import juniar.nicolas.pokelens.core.network.model.PokemonDto
import juniar.nicolas.pokelens.core.network.model.PokemonPageDto
import juniar.nicolas.pokelens.core.network.model.PokemonSummaryDto
import juniar.nicolas.pokelens.core.network.model.SpritesDto
import juniar.nicolas.pokelens.core.network.model.StatSlotDto
import juniar.nicolas.pokelens.core.network.model.TypeSlotDto
import juniar.nicolas.pokelens.core.testing.sampleBulbasaur
import juniar.nicolas.pokelens.core.testing.samplePikachu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

internal val immediateTransactionRunner = TransactionRunner { block -> block() }

internal fun pokemonDto(id: Int, name: String): PokemonDto = PokemonDto(
    id = id,
    name = name,
    height = 4,
    weight = 60,
    sprites = SpritesDto("https://example.com/$id.png"),
    types = listOf(TypeSlotDto(1, NamedApiResourceDto("electric", "https://pokeapi.co/api/v2/type/12/"))),
    stats = listOf(StatSlotDto(35, NamedApiResourceDto("hp", "https://pokeapi.co/api/v2/stat/1/"))),
    abilities = listOf(AbilitySlotDto(NamedApiResourceDto("static", "https://pokeapi.co/api/v2/ability/9/"))),
)

internal fun pageDto(
    count: Int,
    offset: Int,
    limit: Int,
    names: List<Pair<Int, String>>,
    hasNext: Boolean,
): PokemonPageDto = PokemonPageDto(
    count = count,
    next = if (hasNext) "https://pokeapi.co/api/v2/pokemon?offset=${offset + limit}&limit=$limit" else null,
    results = names.map { (id, name) ->
        PokemonSummaryDto(name = name, url = "https://pokeapi.co/api/v2/pokemon/$id/")
    },
)

internal class FakePokeApiService(
    var page: PokemonPageDto = pageDto(2, 0, 20, listOf(1 to "bulbasaur", 25 to "pikachu"), false),
    val details: Map<Int, PokemonDto> = mapOf(
        1 to pokemonDto(1, "bulbasaur"),
        25 to pokemonDto(25, "pikachu"),
    ),
    var error: Throwable? = null,
) : PokeApiService {
    var pageCalls = 0
    var detailCalls = 0

    override suspend fun getPokemonPage(offset: Int, limit: Int): PokemonPageDto {
        pageCalls++
        error?.let { throw it }
        return page
    }

    override suspend fun getPokemon(id: Int): PokemonDto {
        detailCalls++
        error?.let { throw it }
        return details[id] ?: error("No detail for id=$id")
    }
}

internal class FakePokemonDao(
    initial: List<PokemonEntity> = emptyList(),
) : PokemonDao {
    private val items = MutableStateFlow(initial.associateBy { it.id })

    override fun pagingSource(): PagingSource<Int, PokemonEntity> =
        throw UnsupportedOperationException("Not used in pure JVM repository tests")

    override fun observeAll(): Flow<List<PokemonEntity>> =
        items.asStateFlow().map { it.values.toList() }

    override fun observeById(id: Int): Flow<PokemonEntity?> =
        items.asStateFlow().map { it[id] }

    override suspend fun getById(id: Int): PokemonEntity? = items.value[id]

    override fun observeFavorites(userId: Int): Flow<List<PokemonEntity>> =
        throw UnsupportedOperationException("Not used in pure JVM repository tests")

    override suspend fun upsert(item: PokemonEntity) {
        items.value = items.value + (item.id to item)
    }

    override suspend fun upsertAll(items: List<PokemonEntity>) {
        this.items.value = this.items.value + items.associateBy { it.id }
    }
}

internal class FakeFavoriteDao : FavoriteDao {
    private val items = MutableStateFlow<List<FavoriteEntity>>(emptyList())

    override fun observeFavoriteIds(userId: Int): Flow<List<Int>> =
        items.asStateFlow().map { list -> list.filter { it.userId == userId }.map { it.id } }

    override suspend fun upsert(entity: FavoriteEntity) {
        items.value = (items.value.filterNot { it.userId == entity.userId && it.id == entity.id }) + entity
    }

    override suspend fun delete(userId: Int, id: Int) {
        items.value = items.value.filterNot { it.userId == userId && it.id == id }
    }

    override suspend fun clearForUser(userId: Int) {
        items.value = items.value.filterNot { it.userId == userId }
    }
}

internal class FakePageMetaDao : PageMetaDao {
    private val items = mutableMapOf<String, PageMetaEntity>()

    override suspend fun get(key: String): PageMetaEntity? = items[key]

    override suspend fun upsert(entity: PageMetaEntity) {
        items[entity.key] = entity
    }
}

internal val sampleEntities = listOf(sampleBulbasaur, samplePikachu).map { it.toEntity() }
