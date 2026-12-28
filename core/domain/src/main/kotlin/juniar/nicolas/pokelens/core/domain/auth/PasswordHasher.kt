package juniar.nicolas.pokelens.core.domain.auth

interface PasswordHasher {
    fun hash(password: String, salt: String): String
    fun generateSalt(): String
}
