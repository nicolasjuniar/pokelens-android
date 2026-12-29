package juniar.nicolas.pokelens.core.domain.auth

data class AuthUser(
    val id: Int,
    val name: String,
    val username: String,
    val profileImagePath: String? = null,
)
