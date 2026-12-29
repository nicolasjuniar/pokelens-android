package juniar.nicolas.pokelens.core.data.auth

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import juniar.nicolas.pokelens.core.database.UserDao
import juniar.nicolas.pokelens.core.database.model.UserEntity
import juniar.nicolas.pokelens.core.domain.auth.AuthError
import juniar.nicolas.pokelens.core.domain.auth.AuthFailure
import juniar.nicolas.pokelens.core.domain.auth.AuthResult
import juniar.nicolas.pokelens.core.testing.FakeSessionStorage
import juniar.nicolas.pokelens.core.testing.TestDispatcherProvider
import kotlinx.coroutines.flow.first

private class FakeUserDao : UserDao {
    val users = mutableMapOf<String, UserEntity>()
    private var nextId = 1

    override suspend fun getByUsername(username: String): UserEntity? = users[username]

    override suspend fun getById(id: Int): UserEntity? = users.values.firstOrNull { it.id == id }

    override suspend fun insert(user: UserEntity): Long {
        val id = nextId++
        users[user.username] = user.copy(id = id)
        return id.toLong()
    }

    override suspend fun updatePassword(id: Int, salt: String, hash: String) {
        users.entries.firstOrNull { it.value.id == id }?.let { entry ->
            users[entry.key] = entry.value.copy(passwordSalt = salt, passwordHash = hash)
        }
    }

    override suspend fun updateProfileImage(id: Int, path: String?) {
        users.entries.firstOrNull { it.value.id == id }?.let { entry ->
            users[entry.key] = entry.value.copy(profileImagePath = path)
        }
    }
}

class AuthRepositoryImplTest : StringSpec({
    fun create() = Triple(
        FakeUserDao(),
        FakeSessionStorage(),
        Pbkdf2PasswordHasher(),
    ).let { (dao, session, hasher) ->
        AuthRepositoryImpl(dao, session, hasher, TestDispatcherProvider()) to Pair(dao, session)
    }

    "register hashes password, stores user and saves session" {
        val (repository, extra) = create()
        val (dao, session) = extra

        val result = repository.register("Nicolas", "juniar", "secret123")

        result.shouldBeInstanceOf<AuthResult.Success<*>>()
        val stored = dao.getByUsername("juniar")!!
        stored.name shouldBe "Nicolas"
        stored.passwordHash shouldNotBe "secret123"
        stored.passwordHash shouldBe Pbkdf2PasswordHasher().hash("secret123", stored.passwordSalt)
        session.observeSessionUserId().first() shouldBe (result as AuthResult.Success).data.id
    }

    "register rejects duplicate username" {
        val (repository, _) = create()
        repository.register("Nicolas", "juniar", "secret123")
        val duplicate = repository.register("Other", "juniar", "secret456")

        duplicate shouldBe AuthResult.Failure(AuthFailure.Validation(AuthError.UsernameTaken))
    }

    "login succeeds with correct password and fails with wrong password" {
        val (repository, _) = create()
        repository.register("Nicolas", "juniar", "secret123")

        repository.login("juniar", "secret123").shouldBeInstanceOf<AuthResult.Success<*>>()
        repository.login("juniar", "wrong") shouldBe
            AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
        repository.login("unknown", "secret123") shouldBe
            AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
    }

    "changePassword verifies current password and rotates salt and hash" {
        val (repository, extra) = create()
        val (dao, _) = extra
        repository.register("Nicolas", "juniar", "secret123")
        val oldSalt = dao.getByUsername("juniar")!!.passwordSalt

        val wrong = repository.changePassword("wrong", "newsecret123")
        wrong shouldBe AuthResult.Failure(AuthFailure.Validation(AuthError.CurrentPasswordWrong))

        val success = repository.changePassword("secret123", "newsecret123")
        success.shouldBeInstanceOf<AuthResult.Success<*>>()
        val updated = dao.getByUsername("juniar")!!
        updated.passwordSalt shouldNotBe oldSalt
        repository.login("juniar", "newsecret123").shouldBeInstanceOf<AuthResult.Success<*>>()
        repository.login("juniar", "secret123") shouldBe
            AuthResult.Failure(AuthFailure.Validation(AuthError.InvalidCredentials))
    }

    "updateProfileImage persists relative file name on current user" {
        val (repository, extra) = create()
        val (dao, _) = extra
        repository.register("Nicolas", "juniar", "secret123")

        repository.updateProfileImage("user_1.jpg").shouldBeInstanceOf<AuthResult.Success<*>>()

        dao.getByUsername("juniar")?.profileImagePath shouldBe "user_1.jpg"
        repository.observeCurrentUser().first()?.profileImagePath shouldBe "user_1.jpg"
    }

    "logout clears session and observeCurrentUser follows it" {
        val (repository, _) = create()
        repository.register("Nicolas", "juniar", "secret123")
        repository.observeCurrentUser().first()?.name shouldBe "Nicolas"

        repository.logout()

        repository.observeCurrentUser().first() shouldBe null
    }
})
