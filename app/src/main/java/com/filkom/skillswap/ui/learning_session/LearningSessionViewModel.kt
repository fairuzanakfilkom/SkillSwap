package com.filkom.skillswap.ui.learning_session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus
import com.filkom.skillswap.data.repository.LearningSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LearningSessionUiState(
    val isLoading: Boolean = false,
    val sessions: List<LearningSession> = emptyList(),
    val selected: LearningSession? = null,
    val filter: SessionStatus? = null,
    val error: String? = null,
    val message: String? = null
) {
    val visibleSessions get() = filter?.let { f -> sessions.filter { it.status == f } } ?: sessions
}

class LearningSessionViewModel(
    private val repository: LearningSessionRepository,
    val currentUserId: String
) : ViewModel() {

    private val _state = MutableStateFlow(LearningSessionUiState())
    val state: StateFlow<LearningSessionUiState> = _state.asStateFlow()

    init { loadSessions() }

    fun loadSessions() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        repository.getMySessions(currentUserId)
            .onSuccess { list -> _state.update { it.copy(isLoading = false, sessions = list) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat sesi") } }
    }

    fun loadDetail(id: Long) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        repository.getSessionById(id)
            .onSuccess { s -> _state.update { it.copy(isLoading = false, selected = s) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
    }

    fun setFilter(status: SessionStatus?) = _state.update { it.copy(filter = status) }

    fun changeStatus(session: LearningSession, target: SessionStatus) = viewModelScope.launch {
        if (!session.canChangeTo(target, currentUserId)) {
            _state.update { it.copy(error = "Kamu tidak berhak mengubah status ini") }
            return@launch
        }
        repository.updateStatus(session.id, target)
            .onSuccess { updated ->
                _state.update { st ->
                    st.copy(
                        selected = updated,
                        sessions = st.sessions.map { if (it.id == updated.id) updated else it },
                        message = "Status diubah menjadi ${updated.status.label}"
                    )
                }
            }
            .onFailure { e -> _state.update { it.copy(error = e.message ?: "Gagal mengubah status") } }
    }

    fun saveMaterials(session: LearningSession, materials: String) = viewModelScope.launch {
        repository.updateMaterials(session.id, materials)
            .onSuccess { updated ->
                _state.update { st ->
                    st.copy(
                        selected = updated,
                        sessions = st.sessions.map { if (it.id == updated.id) updated else it },
                        message = "Materi disimpan"
                    )
                }
            }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }

    fun consumeMessages() = _state.update { it.copy(error = null, message = null) }

    class Factory(
        private val repository: LearningSessionRepository,
        private val userId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LearningSessionViewModel(repository, userId) as T
    }
}
