package com.example.ucp2pam_0185.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0185.data.model.Hewan
import com.example.ucp2pam_0185.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val allHewan: List<Hewan> = emptyList(),
    val displayedHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "semua",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
) {
    val totalCount: Int get() = allHewan.size
    val tersediaCount: Int get() = allHewan.count { it.status.equals("tersedia", ignoreCase = true) }
    val terjualCount: Int get() = allHewan.count { it.status.equals("terjual", ignoreCase = true) }
    val totalNilaiTersedia: Long
        get() = allHewan.filter { it.status.equals("tersedia", ignoreCase = true) }.sumOf { it.harga }
}

class HewanListViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        refreshHewan()
    }

    fun refreshHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val query = _uiState.value.searchQuery.trim().takeIf { it.isNotEmpty() }
            val result = hewanRepository.getAllHewan(search = query)
            result.fold(
                onSuccess = { list ->
                    _uiState.update { current ->
                        // Keep global stats synchronized when there is no search query,
                        // or update displayed list based on current status & search filter
                        val updatedAll = if (query == null) list else current.allHewan.ifEmpty { list }
                        current.copy(
                            allHewan = updatedAll,
                            displayedHewan = applyFilters(
                                source = list,
                                query = current.searchQuery,
                                status = current.selectedStatus
                            ),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat katalog hewan"
                        )
                    }
                }
            )
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = newQuery,
                displayedHewan = applyFilters(
                    source = current.allHewan,
                    query = newQuery,
                    status = current.selectedStatus
                )
            )
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            syncSearchWithServer(newQuery)
        }
    }

    private suspend fun syncSearchWithServer(query: String) {
        val cleanQuery = query.trim().takeIf { it.isNotEmpty() }
        val result = hewanRepository.getAllHewan(search = cleanQuery)
        result.onSuccess { list ->
            _uiState.update { current ->
                val updatedAll = if (cleanQuery == null) list else current.allHewan
                current.copy(
                    allHewan = updatedAll,
                    displayedHewan = applyFilters(
                        source = list,
                        query = current.searchQuery,
                        status = current.selectedStatus
                    ),
                    errorMessage = null
                )
            }
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { current ->
            current.copy(
                selectedStatus = status,
                displayedHewan = applyFilters(
                    source = current.allHewan,
                    query = current.searchQuery,
                    status = status
                )
            )
        }
    }

    fun deleteHewan(hewan: Hewan) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = hewanRepository.deleteHewan(hewan.id)
            result.fold(
                onSuccess = { msg ->
                    _uiState.update { it.copy(snackbarMessage = msg) }
                    loadFullCatalogAfterMutation()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            snackbarMessage = err.message ?: "Gagal menghapus data hewan"
                        )
                    }
                }
            )
        }
    }

    private suspend fun loadFullCatalogAfterMutation() {
        val allResult = hewanRepository.getAllHewan()
        allResult.fold(
            onSuccess = { fullList ->
                _uiState.update { current ->
                    current.copy(
                        allHewan = fullList,
                        displayedHewan = applyFilters(
                            source = fullList,
                            query = current.searchQuery,
                            status = current.selectedStatus
                        ),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            },
            onFailure = { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = err.message)
                }
            }
        )
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun applyFilters(source: List<Hewan>, query: String, status: String): List<Hewan> {
        val q = query.trim().lowercase()
        return source.filter { item ->
            val matchesStatus = when (status) {
                "tersedia" -> item.status.equals("tersedia", ignoreCase = true)
                "terjual" -> item.status.equals("terjual", ignoreCase = true)
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                item.nama.lowercase().contains(q) ||
                item.jenis.lowercase().contains(q) ||
                item.id.toString() == q
            matchesStatus && matchesQuery
        }
    }
}
