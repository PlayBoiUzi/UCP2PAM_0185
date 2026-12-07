package com.example.ucp2pam_0185.di

import android.content.Context
import com.example.ucp2pam_0185.data.local.TokenManager
import com.example.ucp2pam_0185.data.remote.AuthInterceptor
import com.example.ucp2pam_0185.data.remote.TernakApiService
import com.example.ucp2pam_0185.data.repository.AuthRepository
import com.example.ucp2pam_0185.data.repository.HewanRepository
import com.example.ucp2pam_0185.data.repository.NetworkAuthRepository
import com.example.ucp2pam_0185.data.repository.NetworkHewanRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val tokenManager: TokenManager
    val authRepository: AuthRepository
    val hewanRepository: HewanRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    override val tokenManager: TokenManager = TokenManager(context)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(TokenManager.DEFAULT_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(apiService, tokenManager)
    }

    override val hewanRepository: HewanRepository by lazy {
        NetworkHewanRepository(apiService)
    }
}
