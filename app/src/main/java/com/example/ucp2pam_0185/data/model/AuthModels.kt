package com.example.ucp2pam_0185.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserAccount(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserAccount
)

data class RegisterResponse(
    val message: String,
    val data: UserAccount? = null
)

data class UserSession(
    val token: String,
    val userId: String,
    val username: String,
    val email: String
)
