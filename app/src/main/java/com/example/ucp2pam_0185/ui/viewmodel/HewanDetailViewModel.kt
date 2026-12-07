package com.example.ucp2pam_0185.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0185.data.model.Hewan
import com.example.ucp2pam_0185.data.model.HewanRequest
import com.example.ucp2pam_0185.data.repository.HewanRepository
import com.example.ucp2pam_0185.ui.navigation.DestinasiDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.HEWAN_ID_ARG])

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = hewanRepository.getHewanById(hewanId)
            result.fold(
                onSuccess = { hewan ->
                    _uiState.update { it.copy(hewan = hewan, isLoading = false, errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat detail hewan"
                        )
                    }
                }
            )
        }
    }

    fun toggleStatus() {
        val current = _uiState.value.hewan ?: return
        val nextStatus = if (current.status.equals("tersedia", ignoreCase = true)) {
            "terjual"
        } else {
            "tersedia"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val request = HewanRequest(
                nama = current.nama,
                jenis = current.jenis,
                tanggalLahir = current.tanggalLahir,
                harga = current.harga,
                status = nextStatus
            )
            val result = hewanRepository.updateHewan(current.id, request)
            result.fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            hewan = updated,
                            isSubmitting = false,
                            snackbarMessage = "Status berhasil diubah menjadi ${updated.status.uppercase()}"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = err.message ?: "Gagal memperbarui status"
                        )
                    }
                }
            )
        }
    }

    fun deleteHewan(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = hewanRepository.deleteHewan(hewanId)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onDeleted()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            snackbarMessage = err.message ?: "Gagal menghapus data hewan"
                        )
                    }
                }
            )
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
