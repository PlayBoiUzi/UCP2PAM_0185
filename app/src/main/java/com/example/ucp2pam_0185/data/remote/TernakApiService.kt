package com.example.ucp2pam_0185.data.remote

import com.example.ucp2pam_0185.data.model.DeleteHewanResponse
import com.example.ucp2pam_0185.data.model.HewanListResponse
import com.example.ucp2pam_0185.data.model.HewanRequest
import com.example.ucp2pam_0185.data.model.HewanSingleResponse
import com.example.ucp2pam_0185.data.model.LoginRequest
import com.example.ucp2pam_0185.data.model.LoginResponse
import com.example.ucp2pam_0185.data.model.RegisterRequest
import com.example.ucp2pam_0185.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TernakApiService {

    // === AUTHENTICATION LAYER ===
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): RegisterResponse

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    // === AUTHORIZATION LAYER (JWT Protected CRUDS Hewan) ===
    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): HewanSingleResponse

    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): HewanSingleResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): HewanSingleResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): DeleteHewanResponse
}
