# Unit test recipes (Kotest + Turbine + Kover)

Copy these patterns; every class not excluded by the project's coverage filters needs tests for its logic branches.

## 1. ViewModel (StateFlow + UiEffect)
```kotlin
class <Name>ViewModelTest : StringSpec({
    val dispatcher = UnconfinedTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    "emits effect on intent" {
        val viewModel = <Name>ViewModel(FakeRepository())
        viewModel.onIntent(<Name>UiIntent.ItemClicked(<DomainId>(1)))
        viewModel.uiEffect.test {
            awaitItem() shouldBe <Name>UiEffect.NavigateToDetail(<DomainId>(1))
            cancelAndIgnoreRemainingEvents()
        }
    }
})
```
Imports: `app.cash.turbine.test`, `io.kotest.core.spec.style.StringSpec`, `io.kotest.matchers.shouldBe`, `kotlinx.coroutines.Dispatchers`, `kotlinx.coroutines.test.*`.

## 2. UseCase with fake repository
```kotlin
"clamps inputs before calling repository" {
    val repository = FakeRepository()
    val result = <Name>UseCase(repository)(offset = -5, limit = 500)
    result.shouldBeInstanceOf<AppResult.Success<*>>()
    repository.loadCalls shouldBe 1
}
```

## 3. Boundary mapper (DTO / Entity / UiModel)
```kotlin
val dto = json.decodeFromString<<Entity>Dto>(SAMPLE_JSON)
dto.toDomain().someField shouldBe expected
```

## 4. Error mapping & safeCall branches
Test success, `IOException`/network, `HttpException`/HTTP status, `SerializationException`, and `CancellationException` rethrow.

## 5. Framework-boundary logic (DIP)
Wrap framework calls (Room transactions, clock, connectivity) in a small `fun interface` port provided by DI, e.g.:
```kotlin
fun interface TransactionRunner { suspend operator fun invoke(block: suspend () -> Unit) }
```
In tests, fake with `TransactionRunner { block -> block() }` — no Robolectric needed for pure JVM tests.

## 6. Hand-written fakes for repository / paging mediator
Fake the API interface + DAO interfaces in `src/test` (in-memory maps + `MutableStateFlow`) to cover load/caching/error/refresh and paging `REFRESH`/`APPEND`/`PREPEND`/error branches without an Android runtime.

## 7. Verification, 0% audit & report freshness
```bash
./gradlew :feature:<name>:testDebugUnitTest :app:compileDebugKotlin -q   # fast loop
./gradlew check -q                                                     # full gate + HTML/XML reports
```
**Stale-report trap:** report tasks can stay `UP-TO-DATE` after exclusion filters change:
```bash
./gradlew :koverHtmlReport :koverXmlReport --rerun-tasks -q
```
**0% audit:**
```bash
python3 -c "import xml.etree.ElementTree as ET; [print(c.get('name')) for p in ET.parse('build/reports/kover/report.xml').getroot().findall('package') for c in p.findall('class') if any(x.get('type')=='LINE' and x.get('covered')=='0' for x in c.findall('counter'))]"
```
Classify each 0% class: generated/glue/pure data holder → add wildcard exclusion; real logic → write a unit test. Never exclude real logic.
