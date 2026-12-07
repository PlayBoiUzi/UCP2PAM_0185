package com.example.ucp2pam_0185.data.repository

import com.example.ucp2pam_0185.data.local.TokenManager
import com.example.ucp2pam_0185.data.model.LoginRequest
import com.example.ucp2pam_0185.data.model.LoginResponse
import com.example.ucp2pam_0185.data.model.RegisterRequest
import com.example.ucp2pam_0185.data.model.RegisterResponse
import com.example.ucp2pam_0185.data.model.UserSession
import com.example.ucp2pam_0185.data.remote.ApiErrorParser
import com.example.ucp2pam_0185.data.remote.TernakApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow

interface AuthRepository {
    val sessionFlow: Flow<UserSession?>
    val authExpiredEvent: SharedFlow<String>
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    suspend fun logout()
}

class NetworkAuthRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override val sessionFlow: Flow<UserSession?> = tokenManager.sessionFlow
    override val authExpiredEvent: SharedFlow<String> = tokenManager.authExpiredEvent

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email = email.trim(), password = password))
            tokenManager.saveSession(
                token = response.token,
                userId = response.user.id,
                username = response.user.username,
                email = response.user.email ?: email.trim()
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}
