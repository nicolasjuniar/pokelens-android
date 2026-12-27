package juniar.nicolas.pokelens.core.data

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import juniar.nicolas.pokelens.core.testing.TestDispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class DataErrorMapperTest : StringSpec({
    val dispatchers = TestDispatcherProvider()

    "safeCall returns Success for normal result" {
        val result = safeCall(dispatchers.io) { 42 }

        result.shouldBeInstanceOf<AppResult.Success<Int>>()
        result.getOrNull() shouldBe 42
    }

    "safeCall maps IOException to DataError.Network" {
        val result = safeCall<String>(dispatchers.io) { throw IOException("timeout") }

        result shouldBe AppResult.Failure(DataError.Network)
    }

    "safeCall maps HttpException to DataError.Http" {
        val exception = HttpException(Response.error<Any>(404, okhttp3.ResponseBody.create(null, "")))
        val result = safeCall<String>(dispatchers.io) { throw exception }

        result shouldBe AppResult.Failure(DataError.Http(404))
    }

    "safeCall maps SerializationException to DataError.Serialization" {
        val result = safeCall<String>(dispatchers.io) { throw SerializationException("bad json") }

        result shouldBe AppResult.Failure(DataError.Serialization)
    }

    "safeCall rethrows CancellationException" {
        val result = runCatching {
            safeCall<String>(dispatchers.io) { throw CancellationException("cancelled") }
        }

        result.exceptionOrNull().shouldBeInstanceOf<CancellationException>()
    }
})
