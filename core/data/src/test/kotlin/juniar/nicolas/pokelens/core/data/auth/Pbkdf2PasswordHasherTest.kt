package juniar.nicolas.pokelens.core.data.auth

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class Pbkdf2PasswordHasherTest : StringSpec({
    val hasher = Pbkdf2PasswordHasher()

    "same password and salt produce identical hash" {
        val salt = hasher.generateSalt()
        hasher.hash("secret123", salt) shouldBe hasher.hash("secret123", salt)
    }

    "different salts produce different hashes" {
        val saltA = hasher.generateSalt()
        val saltB = hasher.generateSalt()
        saltA shouldNotBe saltB
        hasher.hash("secret123", saltA) shouldNotBe hasher.hash("secret123", saltB)
    }

    "different passwords produce different hashes" {
        val salt = hasher.generateSalt()
        hasher.hash("secret123", salt) shouldNotBe hasher.hash("secret124", salt)
    }
})
