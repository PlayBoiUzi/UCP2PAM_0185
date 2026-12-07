package com.example.ucp2pam_0185.data.remote

import com.example.ucp2pam_0185.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isAuthEndpoint = path.contains("/auth/login") || path.contains("/auth/register")

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        val token = tokenManager.currentToken
        if (!isAuthEndpoint && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            tokenManager.notifyUnauthorized("Sesi JWT tidak valid atau telah kadaluarsa. Silakan login kembali.")
        }

        return response
    }
}
