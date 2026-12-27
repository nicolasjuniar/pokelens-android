package juniar.nicolas.pokelens.core.common

/**
 * Single error vocabulary shared across data and presentation layers.
 * Mapped to user-facing text once in the UI layer, never ad-hoc in ViewModels.
 */
sealed interface DataError {
    data object Network : DataError
    data class Http(val statusCode: Int) : DataError
    data object Serialization : DataError
    data object Offline : DataError
    data class Unknown(val cause: Throwable? = null) : DataError
}
