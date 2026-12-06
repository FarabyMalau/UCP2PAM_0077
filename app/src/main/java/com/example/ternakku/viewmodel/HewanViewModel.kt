package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.NetworkResult
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<HewanDto> = emptyList(),
    val filteredHewan: List<HewanDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "Semua", // "Semua", "tersedia", "terjual"
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val isSessionExpired: Boolean = false
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    init {
        fetchAllHewan()
    }

    fun fetchAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAllHewan()) {
                is NetworkResult.Success -> {
                    val list = result.data
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            allHewan = list,
                            filteredHewan = applyFilter(list, state.searchQuery, state.selectedStatusFilter)
                        )
                    }
                }
                is NetworkResult.Error -> {
                    if (result.isUnauthorized) repository.logout()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isSessionExpired = result.isUnauthorized
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    // Fitur Search (S) dan Filter Status secara reaktif
    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredHewan = applyFilter(state.allHewan, query, state.selectedStatusFilter)
            )
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { state ->
            state.copy(
                selectedStatusFilter = status,
                filteredHewan = applyFilter(state.allHewan, state.searchQuery, status)
            )
        }
    }

    private fun applyFilter(list: List<HewanDto>, query: String, status: String): List<HewanDto> {
        return list.filter { hewan ->
            val matchesQuery = query.isBlank() ||
                    hewan.nama.contains(query, ignoreCase = true) ||
                    hewan.jenis.contains(query, ignoreCase = true)
            val matchesStatus = status == "Semua" ||
                    hewan.status.equals(status, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }

    // Fitur Create (C)
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan harga valid wajib diisi") }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifEmpty { null },
            harga = harga,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.createHewan(request)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionSuccessMessage = "Data ternak berhasil ditambahkan"
                        )
                    }
                    fetchAllHewan()
                }
                is NetworkResult.Error -> {
                    if (result.isUnauthorized) repository.logout()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isSessionExpired = result.isUnauthorized
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    // Fitur Update (U)
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan harga valid wajib diisi") }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifEmpty { null },
            harga = harga,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updateHewan(id, request)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionSuccessMessage = "Data ternak berhasil diperbarui"
                        )
                    }
                    fetchAllHewan()
                }
                is NetworkResult.Error -> {
                    if (result.isUnauthorized) repository.logout()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isSessionExpired = result.isUnauthorized
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    // Fitur Delete (D)
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.deleteHewan(id)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionSuccessMessage = result.data
                        )
                    }
                    fetchAllHewan()
                }
                is NetworkResult.Error -> {
                    if (result.isUnauthorized) repository.logout()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            isSessionExpired = result.isUnauthorized
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    fun getHewanByIdFromState(id: Int): HewanDto? {
        return _uiState.value.allHewan.find { it.id == id }
    }

    fun logout() {
        repository.logout()
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, actionSuccessMessage = null)
        }
    }
}