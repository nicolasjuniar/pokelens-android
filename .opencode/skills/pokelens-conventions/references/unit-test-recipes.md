# Unit test recipes (Kotest + Turbine + Kover)

Copy these patterns when adding tests. Every class **not excluded** in root `build.gradle.kts → excludedFromUnitTestCoverage` must have unit tests for its logic branches.

## 1. ViewModel (StateFlow + UiEffect)

```kotlin
class XxxViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "emits effect on intent" {
        val repository = FakePokemonRepository()
        val viewModel = XxxViewModel(repository, SetFavoriteUseCase(repository))

        viewModel.onIntent(XxxUiIntent.PokemonClicked(PokemonId(25)))

        viewModel.uiEffect.test {
            awaitItem() shouldBe XxxUiEffect.NavigateToDetail(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }

    "updates uiState when favorite changes" {
        val repository = FakePokemonRepository()
        val viewModel = XxxViewModel(repository, SetFavoriteUseCase(repository))

        viewModel.uiState.test {
            awaitItem().favoriteIds shouldBe emptySet()
            viewModel.onIntent(XxxUiIntent.ToggleFavorite(PokemonId(25)))
            awaitItem().favoriteIds shouldBe setOf(PokemonId(25))
            cancelAndIgnoreRemainingEvents()
        }
    }
})
```

Imports: `app.cash.turbine.test`, `io.kotest.core.spec.style.StringSpec`, `io.kotest.matchers.shouldBe`, `kotlinx.coroutines.Dispatchers`, `kotlinx.coroutines.test.*`.
Fixtures: `FakePokemonRepository`, `samplePikachu`, `sampleBulbasaur` from `:core:testing` (already on `testImplementation` via `pokelens.android.feature`).

## 2. UseCase with fake repository

```kotlin
"clamps offset and limit before calling repository" {
    val repository = FakePokemonRepository()
    val result = GetPokemonPageUseCase(repository)(offset = -5, limit = 500)

    result.shouldBeInstanceOf<AppResult.Success<*>>()
    result.getOrNull()?.items?.size shouldBe 2
    repository.loadPageCalls shouldBe 1
}
```

## 3. Boundary mapper (DTO / Entity / UiModel)

```kotlin
val json = Json { ignoreUnknownKeys = true }
val dto = json.decodeFromString<PokemonDto>(SAMPLE_JSON)
dto.toDomain().heightMeters shouldBe 0.4f
PokemonUiModel.fromDomain(samplePikachu).displayName shouldBe "Pikachu"
```

## 4. Error mapping (`safeCall` in `:core:data`)

```kotlin
val dispatchers = TestDispatcherProvider()
safeCall<String>(dispatchers.io) { throw IOException("timeout") } shouldBe AppResult.Failure(DataError.Network)
safeCall<String>(dispatchers.io) { throw HttpException(Response.error<Any>(404, okhttp3.ResponseBody.create(null, ""))) } shouldBe AppResult.Failure(DataError.Http(404))
safeCall<String>(dispatchers.io) { throw SerializationException("bad json") } shouldBe AppResult.Failure(DataError.Serialization)
// Must rethrow, not wrap:
runCatching { safeCall<String>(dispatchers.io) { throw CancellationException("cancelled") } }
    .exceptionOrNull().shouldBeInstanceOf<CancellationException>()
```

## 5. Testing framework-boundary logic (DIP)
When a class needs Room/Android framework calls to do its job, do **not** pull Robolectric into pure unit tests: wrap the call in a small `fun interface` in `:core:common` and inject it via constructor (Hilt `@Provides` supplies the real implementation).
- Verified port: `fun interface TransactionRunner { suspend operator fun invoke(block: suspend () -> Unit) }` in `:core:common`; `:core:database` depends on `:core:common` and `DatabaseModule` provides `TransactionRunner { block -> database.withTransaction { block() } }`; injected into `PokemonRemoteMediator`.
- Test fake (`core/data/src/test/.../TestFakes.kt`): `internal val immediateTransactionRunner = TransactionRunner { block -> block() }`.
- Same approach applies to clock (`() -> Long`), connectivity, or dispatchers (`TestDispatcherProvider`).

## 6. Repository & RemoteMediator with hand-written fakes (pure JVM, `:core:data/src/test`)

Copy `core/data/src/test/kotlin/juniar/nicolas/pokelens/core/data/TestFakes.kt`; it holds `FakePokeApiService`, `FakePokemonDao`, `FakeFavoriteDao`, `FakePageMetaDao`, `immediateTransactionRunner`, `pokemonDto(...)`, `pageDto(...)`, `sampleEntities`. Test deps: `testImplementation(projects.core.testing)` (Kotest comes from the convention plugin).

Fake design:
- DAOs back reads with `MutableStateFlow` / `mutableMapOf`; inject failures via `var error: Throwable? = null` on `FakePokeApiService` and count calls (`pageCalls`, `detailCalls`).
- Throw `UnsupportedOperationException("Not used in pure JVM repository tests")` in unused `PagingSource` / `observeFavorites` overrides — never stub them silently.

```kotlin
// RemoteMediator: build a PagingState once, inject fakes + immediateTransactionRunner
@OptIn(ExperimentalPagingApi::class)
fun state() = PagingState<Int, PokemonEntity>(
    pages = emptyList(), anchorPosition = null,
    config = PagingConfig(pageSize = 20), leadingPlaceholderCount = 0,
)
val result = mediator.load(LoadType.REFRESH, state())
result.shouldBeInstanceOf<RemoteMediator.MediatorResult.Success>()
result.endOfPaginationReached shouldBe false
meta.get("pokemon_page")?.nextOffset shouldBe 2

// Repository: assert domain result + Room side effects + call counts
repository.loadPage(0, 20).shouldBeInstanceOf<AppResult.Success<*>>()
api.detailCalls shouldBe 0 // cached entities reused without forceRefresh
repository.loadPage(0, 20) shouldBe AppResult.Failure(DataError.Network)
```

Cover: REFRESH/APPEND/PREPEND, `nextOffset == null` short-circuit, `MediatorResult.Error`, cache reuse, favorite insert/delete.

## 7. Room DAO (in-memory, Robolectric deps already in `:core:database`)

```kotlin
@RunWith(RobolectricTestRunner::class)
class PokemonDaoTest {
    @Test fun upsertAndObserve() = runTest {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), PokeLensDatabase::class.java,
        ).allowMainThreadQueries().build()
        db.pokemonDao().upsert(samplePikachu.toEntity())
        db.pokemonDao().getById(25)?.name shouldBe "pikachu"
        db.close()
    }
}
```
(If using Kotest with Robolectric, keep DAO tests as JUnit4 in `src/test` and let JUnit Platform discover them; otherwise defer until needed.)

## 8. Verification & HTML report

```bash
./gradlew :feature:<name>:testDebugUnitTest :app:compileDebugKotlin -q   # fast loop
./gradlew check -q                                                     # full gate + HTML report
```
Report: `file:///Users/a2171/project/pokelens-android/build/reports/kover/html/index.html`

**Stale-report trap:** Kover report tasks stay `UP-TO-DATE` when `excludedFromUnitTestCoverage` changes. After editing filters, regenerate once with:
```bash
./gradlew :koverHtmlReport :koverXmlReport --rerun-tasks -q
```
Then check `grep '<counter type="LINE"' build/reports/kover/report.xml | tail -1`.

**0% audit (run after every feature):**
```bash
python3 -c "import xml.etree.ElementTree as ET; [print(c.get('name')) for p in ET.parse('build/reports/kover/report.xml').getroot().findall('package') for c in p.findall('class') if any(x.get('type')=='LINE' and x.get('covered')=='0' for x in c.findall('counter'))]"
```
For each 0% class, decide:
- Generated / Compose / DI / pure data holder / 1-line PagingData bridge → add a suffix-safe pattern to `excludedFromUnitTestCoverage` (`*AppKt*` / `*RouteKt*` / `*ScreenKt*` / `*RowKt*`, `*_Impl*`, `*.hilt.*` / `*.dagger.*` / `*hilt_aggregated_deps*`, `*observePagedPokemon$2$1` / `*pokemonPagingData$1$1`). See `AGENTS.md` §11.
- Real logic (`RepositoryImpl`, `RemoteMediator`, `UseCase`, `ViewModel`, mapper, `safeCall`) → **write a unit test**, never exclude it.
