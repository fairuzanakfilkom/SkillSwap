package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.SkillDiscoveryRepository
import com.filkom.skillswap.model.SkillCategory
import com.filkom.skillswap.model.SkillOffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Mengubah error teknis Supabase menjadi pesan singkat yang mudah dipahami. */
private fun Exception.toFriendlyMessage(fallback: String): String {
    val raw = message.orEmpty()
    return when {
        raw.contains("permission denied", ignoreCase = true) ||
                raw.contains("42501") ->
            "Akses ditolak oleh database. Hubungi admin untuk memeriksa izin tabel."

        raw.contains("Unable to resolve host", ignoreCase = true) ||
                raw.contains("timeout", ignoreCase = true) ->
            "Tidak dapat terhubung ke server. Periksa koneksi internet."

        raw.contains("duplicate key", ignoreCase = true) ->
            "Nama kategori sudah ada."

        raw.isBlank() -> fallback

        // Batasi panjang agar layar tidak penuh teks teknis
        else -> raw.lineSequence().first().take(160)
    }
}

class SkillDiscoveryViewModel : ViewModel() {

    private val _categories =
        MutableStateFlow<List<SkillCategory>>(emptyList())
    val categories: StateFlow<List<SkillCategory>> =
        _categories.asStateFlow()

    private val _offers =
        MutableStateFlow<List<SkillOffer>>(emptyList())
    val offers: StateFlow<List<SkillOffer>> =
        _offers.asStateFlow()

    private val _offerCounts =
        MutableStateFlow<Map<Long, Int>>(emptyMap())
    val offerCounts: StateFlow<Map<Long, Int>> =
        _offerCounts.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> =
        _selectedCategoryId.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private var searchJob: Job? = null

    // ---------- Muat data awal ----------

    fun loadInitial(userId: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _categories.value = SkillDiscoveryRepository.getCategories()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value =
                    e.toFriendlyMessage("Gagal mengambil data kategori.")
            } finally {
                _isLoading.value = false
            }

            loadOfferCounts()

            if (userId != null) {
                _isAdmin.value = SkillDiscoveryRepository.isAdmin(userId)
            }
        }
    }

    // ---------- Pencarian dan filter ----------

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery

        // Debounce sederhana: tunggu user berhenti mengetik
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            refreshOffers()
        }
    }

    fun selectCategory(categoryId: Long?) {
        _selectedCategoryId.value = categoryId

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            refreshOffers()
        }
    }

    fun clearFilters() {
        searchJob?.cancel()
        _query.value = ""
        _selectedCategoryId.value = null
        _offers.value = emptyList()
        _errorMessage.value = null
    }

    fun retry() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch { refreshOffers() }
    }

    private suspend fun refreshOffers() {
        // Tanpa kata kunci dan tanpa kategori = mode jelajah kategori
        if (_query.value.isBlank() && _selectedCategoryId.value == null) {
            _offers.value = emptyList()
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        try {
            _offers.value = SkillDiscoveryRepository.searchOffers(
                query = _query.value,
                categoryId = _selectedCategoryId.value
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _errorMessage.value =
                e.toFriendlyMessage("Gagal mencari keterampilan.")
        } finally {
            _isLoading.value = false
        }
    }

    // ---------- CRUD kategori (admin) ----------

    fun addCategory(name: String) {
        runCategoryAction(
            successText = "Kategori berhasil ditambahkan.",
            failText = "Gagal menambahkan kategori."
        ) {
            SkillDiscoveryRepository.addCategory(name)
        }
    }

    fun updateCategory(id: Long, name: String) {
        runCategoryAction(
            successText = "Kategori berhasil diperbarui.",
            failText = "Gagal memperbarui kategori."
        ) {
            SkillDiscoveryRepository.updateCategory(id, name)
        }
    }

    fun deleteCategory(id: Long) {
        runCategoryAction(
            successText = "Kategori berhasil dihapus.",
            failText = "Gagal menghapus kategori."
        ) {
            SkillDiscoveryRepository.deleteCategory(id)

            if (_selectedCategoryId.value == id) {
                _selectedCategoryId.value = null
            }
        }
    }

    private fun runCategoryAction(
        successText: String,
        failText: String,
        action: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                action()
                _categories.value = SkillDiscoveryRepository.getCategories()
                loadOfferCounts()
                _successMessage.value = successText
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.toFriendlyMessage(failText)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Jumlah penawaran hanya pelengkap tampilan, jadi error diabaikan
    private suspend fun loadOfferCounts() {
        try {
            _offerCounts.value =
                SkillDiscoveryRepository.getOfferCountByCategory()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // abaikan
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
