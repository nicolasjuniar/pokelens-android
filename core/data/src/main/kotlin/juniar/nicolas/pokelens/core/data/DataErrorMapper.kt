package juniar.nicolas.pokelens.core.data

import juniar.nicolas.pokelens.core.common.AppResult
import juniar.nicolas.pokelens.core.common.DataError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

internal fun Throwable.toDataError(): DataError = when (this) {
    is HttpException -> DataError.Http(code())
    is IOException -> DataError.Network
    is SerializationException -> DataError.Serialization
    else -> DataError.Unknown(this)
}

internal suspend inline fun <T> safeCall(
    dispatcher: CoroutineDispatcher,
    crossinline block: suspend () -> T,
): AppResult<T> = withContext(dispatcher) {
    try {
        AppResult.Success(block())
    } catch (throwable: Throwable) {
        if (throwable is CancellationException) throw throwable
        AppResult.Failure(throwable.toDataError())
    }
}
