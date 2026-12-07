package com.example.ucp2pam_0185.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ucp2pam_0185.data.model.UserSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ternakku_auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/api/v1/"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var currentToken: String? = null
        private set

    private val _authExpiredEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val authExpiredEvent: SharedFlow<String> = _authExpiredEvent.asSharedFlow()

    val sessionFlow: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        val token = prefs[KEY_TOKEN]
        currentToken = token
        if (token.isNullOrBlank()) {
            null
        } else {
            UserSession(
                token = token,
                userId = prefs[KEY_USER_ID].orEmpty(),
                username = prefs[KEY_USERNAME].orEmpty(),
                email = prefs[KEY_EMAIL].orEmpty()
            )
        }
    }

    init {
        scope.launch {
            context.dataStore.data.collect { prefs ->
                currentToken = prefs[KEY_TOKEN]
            }
        }
    }

    suspend fun saveSession(token: String, userId: String, username: String, email: String) {
        currentToken = token
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USERNAME] = username
            prefs[KEY_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        currentToken = null
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_EMAIL)
        }
    }

    fun notifyUnauthorized(reason: String = "Sesi berakhir atau token tidak valid. Silakan login kembali.") {
        scope.launch {
            clearSession()
            _authExpiredEvent.tryEmit(reason)
        }
    }
}
