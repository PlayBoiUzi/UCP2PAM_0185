package com.example.ucp2pam_0185.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0185.data.model.HewanRequest
import com.example.ucp2pam_0185.data.repository.HewanRepository
import com.example.ucp2pam_0185.ui.navigation.DestinasiEdit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val DAFTAR_JENIS_TERNAK = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Kerbau",
    "Ayam",
    "Bebek",
    "Itik",
    "Kuda",
    "Kelinci",
    "Puyuh",
    "Kalkun",
    "Angsa"
)

data class HewanFormUiState(
    val isEditMode: Boolean = false,
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val hargaInput: String = "",
    val status: String = "tersedia",
    val isLoadingInitial: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false
)

class HewanFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val editId: Int? = savedStateHandle.get<Int>(DestinasiEdit.HEWAN_ID_ARG)
        ?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        HewanFormUiState(
            isEditMode = editId != null,
            hewanId = editId,
            isLoadingInitial = editId != null
        )
    )
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    init {
        if (editId != null) {
            loadExistingHewan(editId)
        }
    }

    private fun loadExistingHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, errorMessage = null) }
            val result = hewanRepository.getHewanById(id)
            result.fold(
                onSuccess = { hewan ->
                    _uiState.update {
                        it.copy(
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            tanggalLahir = hewan.tanggalLahir.orEmpty(),
                            hargaInput = hewan.harga.toString(),
                            status = hewan.status,
                            isLoadingInitial = false
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            errorMessage = err.message ?: "Gagal memuat data hewan"
                        )
                    }
                }
            )
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, errorMessage = null) }
    }

    fun onJenisChange(value: String) {
        val matched = DAFTAR_JENIS_TERNAK.firstOrNull { it.equals(value.trim(), ignoreCase = true) }
        if (matched != null) {
            _uiState.update { it.copy(jenis = matched, errorMessage = null) }
        }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, errorMessage = null) }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(hargaInput = digitsOnly, errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value, errorMessage = null) }
    }

    fun saveHewan() {
        val state = _uiState.value
        val cleanNama = state.nama.trim()
        val cleanJenis = state.jenis.trim()
        val cleanTanggal = state.tanggalLahir.trim()
        val harga = state.hargaInput.toLongOrNull()

        when {
            cleanNama.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Nama hewan wajib diisi.") }
                return
            }
            cleanJenis.isEmpty() -> {
                _uiState.update { it.copy(errorMessage = "Jenis hewan ternak wajib dipilih.") }
                return
            }
            DAFTAR_JENIS_TERNAK.none { it.equals(cleanJenis, ignoreCase = true) } -> {
                _uiState.update {
                    it.copy(errorMessage = "Jenis hewan harus dipilih dari daftar hewan ternak yang tersedia.")
                }
                return
            }
            harga == null || harga <= 0L -> {
                _uiState.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari Rp 0.") }
                return
            }
            cleanTanggal.isNotEmpty() -> {
                val dateError = validateBirthDate(cleanTanggal)
                if (dateError != null) {
                    _uiState.update { it.copy(errorMessage = dateError) }
                    return
                }
            }
        }

        val request = HewanRequest(
            nama = cleanNama,
            jenis = cleanJenis,
            tanggalLahir = cleanTanggal.ifEmpty { null },
            harga = harga,
            status = state.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.isEditMode && state.hewanId != null) {
                hewanRepository.updateHewan(state.hewanId, request)
            } else {
                hewanRepository.createHewan(request)
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveSuccess = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.message ?: "Gagal menyimpan data hewan"
                        )
                    }
                }
            )
        }
    }

    private fun validateBirthDate(dateStr: String): String? {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateStr)) {
            return "Format tanggal lahir harus YYYY-MM-DD."
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        try {
            sdf.parse(dateStr) ?: return "Tanggal lahir tidak valid."
        } catch (_: Exception) {
            return "Tanggal lahir tidak valid."
        }
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (dateStr > todayStr) {
            return "Tanggal lahir tidak boleh melebihi tanggal hari ini ($todayStr)."
        }
        return null
    }
}
