
package com.filkom.skillswap.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.repository.ScheduleRepository
import com.filkom.skillswap.model.Schedule
import com.filkom.skillswap.model.ExchangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val schedules: List<Schedule> = emptyList(),
    val approvedRequests: List<ExchangeRequest> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ScheduleViewModel : ViewModel() {

    private val repository = ScheduleRepository()

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    // Mengambil semua jadwal
    fun loadSchedules() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val schedules = repository.getSchedules()

                _uiState.value = _uiState.value.copy(
                    schedules = schedules,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Gagal mengambil jadwal"
                )
            }
        }
    }

    // Mengambil Exchange Request berstatus approved
    fun loadApprovedExchangeRequests() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val requests = repository.getApprovedExchangeRequests()

                _uiState.value = _uiState.value.copy(
                    approvedRequests = requests,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                        ?: "Gagal mengambil Exchange Request"
                )
            }
        }
    }

    // Membuat jadwal baru
    fun createSchedule(schedule: Schedule) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                repository.createSchedule(schedule)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Jadwal berhasil dibuat"
                )

                loadSchedules()

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Gagal membuat jadwal"
                )
            }
        }
    }
}
