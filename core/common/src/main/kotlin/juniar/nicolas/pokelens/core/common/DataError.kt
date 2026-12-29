package juniar.nicolas.pokelens.core.common

/**
 * Single error vocabulary shared across data and presentation layers.
 *
 * Created only at the repository boundary; mapped to user-facing text once in
 * `:core:designsystem`, never ad-hoc in ViewModels or Composables.
 */
sealed interface DataError {
    data object Network : DataError
    data class Http(val statusCode: Int) : DataError
    data object Serialization : DataError
    data object Offline : DataError
    data class Unknown(val cause: Throwable? = null) : DataError
}
