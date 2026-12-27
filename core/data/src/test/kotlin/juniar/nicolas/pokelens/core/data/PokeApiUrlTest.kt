package juniar.nicolas.pokelens.core.data

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class PokeApiUrlTest : StringSpec({
    "parses offset from PokeAPI next url" {
        PokeApiUrl.parseOffset("https://pokeapi.co/api/v2/pokemon?offset=20&limit=20") shouldBe 20
        PokeApiUrl.parseOffset("https://pokeapi.co/api/v2/pokemon?limit=20&offset=40") shouldBe 40
    }

    "returns null for missing or malformed offset" {
        PokeApiUrl.parseOffset("https://pokeapi.co/api/v2/pokemon?limit=20") shouldBe null
        PokeApiUrl.parseOffset("https://pokeapi.co/api/v2/pokemon?offset=abc") shouldBe null
    }
})
