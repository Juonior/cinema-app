package com.example.cinema_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.domain.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "cinepass_session")

/** Persists the auth session (kind, user, role, token) and exposes it as [AuthState]. */
class SessionLocalDataSource(private val context: Context) {

    private object Keys {
        val SESSION = stringPreferencesKey("session")     // GUEST | AUTHENTICATED
        val ROLE = stringPreferencesKey("role")           // USER | ADMIN
        val TOKEN = stringPreferencesKey("token")
        val ID = stringPreferencesKey("user_id")
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val AVATAR = stringPreferencesKey("avatar")
        val POINTS = intPreferencesKey("points")
        val SINCE = intPreferencesKey("since")
    }

    val authState: Flow<AuthState> = context.sessionDataStore.data.map { prefs ->
        when (prefs[Keys.SESSION]) {
            SESSION_AUTHENTICATED -> AuthState.Authenticated(
                User(
                    id = prefs[Keys.ID].orEmpty(),
                    name = prefs[Keys.NAME].orEmpty(),
                    email = prefs[Keys.EMAIL].orEmpty(),
                    avatarUrl = prefs[Keys.AVATAR].orEmpty(),
                    loyaltyPoints = prefs[Keys.POINTS] ?: 0,
                    memberSince = prefs[Keys.SINCE] ?: 0,
                    role = if (prefs[Keys.ROLE] == UserRole.ADMIN.name) UserRole.ADMIN else UserRole.USER,
                ),
            )
            SESSION_GUEST -> AuthState.Guest
            else -> AuthState.Unauthenticated
        }
    }

    suspend fun token(): String? = context.sessionDataStore.data.first()[Keys.TOKEN]

    suspend fun saveAuthenticated(user: User, token: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.SESSION] = SESSION_AUTHENTICATED
            prefs[Keys.ROLE] = user.role.name
            prefs[Keys.TOKEN] = token
            prefs[Keys.ID] = user.id
            prefs[Keys.NAME] = user.name
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.AVATAR] = user.avatarUrl
            prefs[Keys.POINTS] = user.loyaltyPoints
            prefs[Keys.SINCE] = user.memberSince
        }
    }

    suspend fun saveGuest() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.SESSION] = SESSION_GUEST
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    private companion object {
        const val SESSION_AUTHENTICATED = "AUTHENTICATED"
        const val SESSION_GUEST = "GUEST"
    }
}
