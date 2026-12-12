
package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.ProfileRepository
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.Profile
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: Profile? = null,
    val email: String = "",
    val errorMessage: String? = null
)

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)

            try {
                val user = SupabaseClientProvider.client.auth.currentUserOrNull()
                    ?: error("Sesi login tidak ditemukan.")

                val profile = ProfileRepository.getProfile(user.id)

                _uiState.value = ProfileUiState(
                    isLoading = false,
                    profile = profile,
                    email = user.email ?: ""
                )
            } catch (e: Exception) {
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Gagal memuat profil."
                )
            }
        }
    }
}
