
package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.SkillOfferRepository
import com.filkom.skillswap.model.SkillOffer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SkillOfferViewModel : ViewModel() {

    private val _offers =
        MutableStateFlow<List<SkillOffer>>(emptyList())
    val offers: StateFlow<List<SkillOffer>> =
        _offers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> =
        _successMessage.asStateFlow()

    fun loadOffers() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _offers.value = SkillOfferRepository.getOffers()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal mengambil data keterampilan."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addOffer(
        userId: String,
        title: String,
        description: String,
        categoryId: Long?,
        skillLevel: String,
        offerType: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                SkillOfferRepository.addOffer(
                    userId = userId,
                    title = title,
                    description = description,
                    categoryId = categoryId,
                    skillLevel = skillLevel,
                    offerType = offerType
                )

                _offers.value = SkillOfferRepository.getOffers()
                _successMessage.value =
                    "Penawaran berhasil ditambahkan."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal menambahkan penawaran."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateOffer(
        offerId: Long,
        userId: String,
        title: String,
        description: String,
        categoryId: Long?,
        skillLevel: String,
        offerType: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                SkillOfferRepository.updateOffer(
                    offerId = offerId,
                    userId = userId,
                    title = title,
                    description = description,
                    categoryId = categoryId,
                    skillLevel = skillLevel,
                    offerType = offerType
                )

                _offers.value = SkillOfferRepository.getOffers()
                _successMessage.value =
                    "Penawaran berhasil diperbarui."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal memperbarui penawaran."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteOffer(
        offerId: Long,
        userId: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                SkillOfferRepository.deleteOffer(
                    offerId = offerId,
                    userId = userId
                )

                _offers.value = SkillOfferRepository.getOffers()
                _successMessage.value =
                    "Penawaran berhasil dihapus."

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal menghapus penawaran."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setError(message: String) {
        _errorMessage.value = message
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
