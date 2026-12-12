
package com.filkom.skillswap.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = repository.isLoggedIn()
        )
    )

    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Registrasi
    fun register(
        fullName: String,
        nim: String,
        studyProgram: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                repository.register(
                    fullName = fullName,
                    nim = nim,
                    studyProgram = studyProgram,
                    email = email,
                    password = password
                )

                _uiState.value = AuthUiState(
                    successMessage = "Registrasi berhasil. Silakan cek email."
                )

            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = e.message ?: "Registrasi gagal."
                )
            }
        }
    }

    // Login
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                repository.login(email, password)

                _uiState.value = AuthUiState(
                    isLoggedIn = true,
                    successMessage = "Login berhasil."
                )

            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = e.message ?: "Login gagal."
                )
            }
        }
    }

    // Logout
    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()

                _uiState.value = AuthUiState(
                    isLoggedIn = false,
                    successMessage = "Berhasil logout."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Logout gagal."
                )
            }
        }
    }
}
