package com.example.cinema_app.data.remote

import com.example.cinema_app.domain.model.User
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.absoluteValue

/** Result of a successful authentication: the user plus the session token. */
data class AuthResult(val user: User, val token: String)

/**
 * Backend auth contract. Fulfilled by [RetrofitAuthRemoteDataSource] (real API) or
 * [FakeAuthRemoteDataSource] (in-memory stub).
 */
interface AuthRemoteDataSource {
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(name: String, email: String, password: String): AuthResult
}

/**
 * In-memory auth stub. A demo account is pre-seeded; registration adds accounts for
 * the session. Credential checking is intentionally lenient — the real rules live on
 * the backend. Throws on failure; the repository wraps calls in [runCatching].
 */
class FakeAuthRemoteDataSource : AuthRemoteDataSource {

    private data class Account(val user: User, val password: String)

    private val accounts = mutableMapOf(
        DEMO_EMAIL to Account(MockCatalog.currentUser, DEMO_PASSWORD),
    )

    override suspend fun login(email: String, password: String): AuthResult {
        delay(NETWORK_DELAY)
        val key = email.trim().lowercase()
        val existing = accounts[key]
        val user = when {
            existing != null && existing.password == password -> existing.user
            existing != null -> error("Неверный email или пароль")
            // Lenient stub: unknown but valid credentials sign in as a generated user.
            else -> generatedUser(key).also { accounts[key] = Account(it, password) }
        }
        return AuthResult(user, fakeToken(user.id))
    }

    override suspend fun register(name: String, email: String, password: String): AuthResult {
        delay(NETWORK_DELAY)
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) error("Аккаунт с таким email уже существует")
        val user = User(
            id = "u-" + UUID.randomUUID().toString().take(8),
            name = name.trim(),
            email = key,
            avatarUrl = avatarFor(key),
            loyaltyPoints = 0,
            memberSince = 2026,
        )
        accounts[key] = Account(user, password)
        return AuthResult(user, fakeToken(user.id))
    }

    private fun fakeToken(userId: String): String = "fake-jwt-$userId"

    private fun generatedUser(email: String): User = User(
        id = "u-" + UUID.randomUUID().toString().take(8),
        name = email.substringBefore('@').replaceFirstChar { it.uppercase() },
        email = email,
        avatarUrl = avatarFor(email),
        loyaltyPoints = 150,
        memberSince = 2026,
    )

    private fun avatarFor(seed: String): String =
        "https://i.pravatar.cc/300?img=${(seed.hashCode().absoluteValue % 70) + 1}"

    private companion object {
        const val NETWORK_DELAY = 700L
        const val DEMO_EMAIL = "alex.morozov@cinepass.app"
        const val DEMO_PASSWORD = "12345"
    }
}
