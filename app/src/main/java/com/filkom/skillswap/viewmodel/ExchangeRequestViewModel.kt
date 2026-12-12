package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.ExchangeRequestRepository
import com.filkom.skillswap.model.ExchangeRequestItem
import com.filkom.skillswap.model.ExchangeStatus
import com.filkom.skillswap.model.SkillOffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExchangeRequestUiState(
    val isLoading: Boolean = false,
    val isActionRunning: Boolean = false,
    val items: List<ExchangeRequestItem> = emptyList(),
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ExchangeRequestViewModel(
    private val repository: ExchangeRequestRepository = ExchangeRequestRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExchangeRequestUiState())
    val uiState: StateFlow<ExchangeRequestUiState> = _uiState.asStateFlow()

    val currentUserId: String? get() = repository.currentUserId()

    init {
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val requests = repository.getMyRequests()


                val offers = runCatching {
                    repository.getOffersByIds(requests.map { it.skillOfferId }.distinct())
                }.getOrDefault(emptyList()).associateBy { it.id }

                val profiles = runCatching {
                    repository.getProfilesByIds(
                        requests.flatMap { listOf(it.requesterId, it.receiverId) }.distinct()
                    )
                }.getOrDefault(emptyList()).associateBy { it.id }

                val items = requests.map { r ->
                    ExchangeRequestItem(
                        request = r,
                        offerTitle = offers[r.skillOfferId]?.title ?: "Penawaran #${r.skillOfferId}",
                        requesterName = profiles[r.requesterId]?.fullName ?: "Pengguna",
                        receiverName = profiles[r.receiverId]?.fullName ?: "Pengguna"
                    )
                }
                _uiState.update { it.copy(isLoading = false, items = items) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Gagal memuat permintaan")
                }
            }
        }
    }


    fun sendRequest(offer: SkillOffer, message: String?) {
        runAction("Permintaan berhasil dikirim") {
            repository.sendRequest(offer, message)
        }
    }

    fun approve(requestId: Long) =
        runAction("Permintaan disetujui") { repository.updateStatus(requestId, ExchangeStatus.APPROVED) }

    fun reject(requestId: Long) =
        runAction("Permintaan ditolak") { repository.updateStatus(requestId, ExchangeStatus.REJECTED) }

    fun cancel(requestId: Long) =
        runAction("Permintaan dibatalkan") { repository.updateStatus(requestId, ExchangeStatus.CANCELLED) }

    fun messageShown() {
        _uiState.update { it.copy(infoMessage = null, errorMessage = null) }
    }

    private fun runAction(successMessage: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionRunning = true) }
            try {
                block()
                _uiState.update { it.copy(isActionRunning = false, infoMessage = successMessage) }
                loadRequests()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isActionRunning = false, errorMessage = e.message ?: "Aksi gagal")
                }
            }
        }
    }
}
