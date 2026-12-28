package juniar.nicolas.pokelens.core.domain.auth

import juniar.nicolas.pokelens.core.common.DataError

sealed interface AuthFailure {
    data class Validation(val error: AuthError) : AuthFailure
    data class Data(val error: DataError) : AuthFailure
}
