package com.example.ucp2pam_0185.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0185.data.model.UserSession
import com.example.ucp2pam_0185.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val session: UserSession? = null,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val regUsername: String = "",
    val regEmail: String = "",
    val regPassword: String = "",
    val regConfirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionFlow.collect { session ->
                _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        session = session
                    )
                }
            }
        }
        viewModelScope.launch {
            authRepository.authExpiredEvent.collect { reason ->
                _uiState.update {
                    it.copy(
                        errorMessage = reason,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onLoginEmailChange(value: String) {
        _uiState.update { it.copy(loginEmail = value, errorMessage = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update { it.copy(loginPassword = value, errorMessage = null) }
    }

    fun onRegUsernameChange(value: String) {
        _uiState.update { it.copy(regUsername = value, errorMessage = null) }
    }

    fun onRegEmailChange(value: String) {
        _uiState.update { it.copy(regEmail = value, errorMessage = null) }
    }

    fun onRegPasswordChange(value: String) {
        _uiState.update { it.copy(regPassword = value, errorMessage = null) }
    }

    fun onRegConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(regConfirmPassword = value, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null, registerSuccess = false) }
    }

    fun login() {
        val state = _uiState.value
        val email = state.loginEmail.trim()
        val password = state.loginPassword

        if (email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi.") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginPassword = "",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Login gagal"
                        )
                    }
                }
            )
        }
    }

    fun register() {
        val state = _uiState.value
        val username = state.regUsername.trim()
        val email = state.regEmail.trim()
        val password = state.regPassword
        val confirm = state.regConfirmPassword

        when {
            username.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Username wajib diisi.") }
                return
            }
            username.length < 3 -> {
                _uiState.update { it.copy(errorMessage = "Username minimal 3 karakter.") }
                return
            }
            username.contains(Regex("\\s")) -> {
                _uiState.update { it.copy(errorMessage = "Username tidak boleh mengandung spasi.") }
                return
            }
            email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 8 karakter.") }
                return
            }
            password != confirm -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok.") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(username, email, password)
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginEmail = email,
                            loginPassword = "",
                            regUsername = "",
                            regEmail = "",
                            regPassword = "",
                            regConfirmPassword = "",
                            infoMessage = "${response.message}! Silakan login menggunakan akun Anda.",
                            registerSuccess = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Registrasi gagal"
                        )
                    }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update {
                it.copy(
                    loginPassword = "",
                    infoMessage = "Anda telah keluar dari sesi."
                )
            }
        }
    }
}
