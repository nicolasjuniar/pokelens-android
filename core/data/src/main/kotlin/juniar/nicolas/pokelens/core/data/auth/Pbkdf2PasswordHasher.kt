package juniar.nicolas.pokelens.core.data.auth

import juniar.nicolas.pokelens.core.domain.auth.PasswordHasher
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Salted PBKDF2WithHmacSHA256 (100k iterations, 256-bit key) using JDK crypto only.
 *
 * Random per-user salt defeats precomputed tables; iteration count slows brute force.
 * Portfolio-only local auth — not a substitute for a server-side KDF / secure storage.
 */
@Singleton
class Pbkdf2PasswordHasher @Inject constructor() : PasswordHasher {
    private val secureRandom = SecureRandom()

    override fun generateSalt(): String {
        val bytes = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    override fun hash(password: String, salt: String): String {
        val saltBytes = Base64.getDecoder().decode(salt)
        val spec = PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            ITERATIONS,
            KEY_LENGTH_BITS,
        )
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            Base64.getEncoder().encodeToString(hash)
        } finally {
            spec.clearPassword()
        }
    }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ITERATIONS = 100_000
        const val KEY_LENGTH_BITS = 256
        const val SALT_LENGTH_BYTES = 16
    }
}
