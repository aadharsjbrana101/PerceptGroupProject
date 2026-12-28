package com.example.percept.repository

import com.example.percept.model.AuthUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.util.UUID

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>
    suspend fun login(email: String, password: String): Result<AuthUser>
    suspend fun register(
        fullName: String,
        email: String,
        cohort: String,
        password: String
    ): Result<AuthUser>
    fun continueAsQuickStart(displayName: String = "Student Guest"): AuthUser
    suspend fun sendPasswordReset(email: String): Result<String>
    fun logout()
}

class LocalAuthRepository(
    private val userRepository: UserRepository,
    private val storageStore: LocalStorageStore = LocalStorageStore()
) : AuthRepository {

    private val accounts: MutableMap<String, StoredAuthAccount> = run {
        val loaded = storageStore.loadAccounts().toMutableMap()
        if (loaded.isEmpty()) {
            loaded[SEEDED_EMAIL] = StoredAuthAccount(
                user = AuthUser(
                    uid = "student-alex-001",
                    fullName = "Alex Chen",
                    email = SEEDED_EMAIL,
                    cohort = "Undergraduate Computing • Class of 2026"
                ),
                passwordHash = hashPassword(SEEDED_PASSWORD)
            )
            storageStore.saveAccounts(loaded)
        }
        loaded
    }

    private val _currentUser = MutableStateFlow(storageStore.loadCurrentSessionUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    override suspend fun login(email: String, password: String): Result<AuthUser> {
        delay(350)
        val normalizedEmail = email.trim().lowercase()
        val stored = accounts[normalizedEmail]
            ?: return Result.failure(IllegalArgumentException("No account found for $normalizedEmail"))

        if (stored.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }

        _currentUser.value = stored.user
        storageStore.saveCurrentSessionUser(stored.user)
        userRepository.syncWithAuthUser(stored.user)
        return Result.success(stored.user)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        cohort: String,
        password: String
    ): Result<AuthUser> {
        delay(400)
        val normalizedEmail = email.trim().lowercase()
        if (accounts.containsKey(normalizedEmail)) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val newUser = AuthUser(
            uid = "student-${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            email = normalizedEmail,
            cohort = cohort.trim().ifBlank { "Cognitive Science • Class of 2026" }
        )
        accounts[normalizedEmail] = StoredAuthAccount(
            user = newUser,
            passwordHash = hashPassword(password)
        )
        storageStore.saveAccounts(accounts)
        _currentUser.value = newUser
        storageStore.saveCurrentSessionUser(newUser)
        userRepository.syncWithAuthUser(newUser, isNewRegistration = true)
        return Result.success(newUser)
    }

    override fun continueAsQuickStart(displayName: String): AuthUser {
        val guest = AuthUser(
            uid = "guest-local-student",
            fullName = displayName.trim().ifBlank { "Student Explorer" },
            email = "offline.profile@percept.local",
            cohort = "Offline Cognitive Session"
        )
        _currentUser.value = guest
        storageStore.saveCurrentSessionUser(guest)
        userRepository.syncWithAuthUser(guest)
        return guest
    }

    override suspend fun sendPasswordReset(email: String): Result<String> {
        delay(350)
        val normalizedEmail = email.trim().lowercase()
        if (!accounts.containsKey(normalizedEmail)) {
            return Result.failure(
                IllegalArgumentException("No student account registered under $normalizedEmail")
            )
        }
        return Result.success("Password reset instructions prepared for $normalizedEmail (offline demo mode).")
    }

    override fun logout() {
        _currentUser.value = null
        storageStore.saveCurrentSessionUser(null)
    }

    companion object {
        private const val SEEDED_EMAIL = "alex.chen@student.university.edu"
        private const val SEEDED_PASSWORD = "Percept123!"

        internal fun hashPassword(password: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            return digest.digest(password.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }
    }
}
