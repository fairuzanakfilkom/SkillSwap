
package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.SkillReviewRepo
import com.filkom.skillswap.model.SkillReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SkillReviewVM : ViewModel() {

    private val _reviews = MutableStateFlow<List<SkillReview>>(emptyList())
    val reviews: StateFlow<List<SkillReview>> = _reviews.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadReviews() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                _reviews.value = SkillReviewRepo.getReviews()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal mengambil review."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addReview(
        learningSessionId: Long,
        reviewerId: String,
        revieweeId: String,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null

            try {
                SkillReviewRepo.addReview(
                    learningSessionId = learningSessionId,
                    reviewerId = reviewerId,
                    revieweeId = revieweeId,
                    rating = rating,
                    comment = comment
                )

                loadReviews()
                onSuccess()

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal menambahkan review."
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun updateReview(
        reviewId: Long,
        reviewerId: String,
        rating: Int,
        comment: String
    ) {
        viewModelScope.launch {
            try {
                SkillReviewRepo.updateReview(
                    reviewId,
                    reviewerId,
                    rating,
                    comment
                )
                loadReviews()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal memperbarui review."
            }
        }
    }

    fun deleteReview(
        reviewId: Long,
        reviewerId: String
    ) {
        viewModelScope.launch {
            try {
                SkillReviewRepo.deleteReview(
                    reviewId,
                    reviewerId
                )
                loadReviews()
            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Gagal menghapus review."
            }
        }
    }
}
