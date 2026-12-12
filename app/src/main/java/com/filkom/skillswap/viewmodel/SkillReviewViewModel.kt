package com.filkom.skillswap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filkom.skillswap.data.repository.SkillReviewRepository
import com.filkom.skillswap.model.NewSkillReview
import com.filkom.skillswap.model.SkillReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SkillReviewViewModel : ViewModel() {

    private val _reviewsByOffer =
        MutableStateFlow<Map<Long, List<SkillReview>>>(emptyMap())

    val reviewsByOffer: StateFlow<Map<Long, List<SkillReview>>> =
        _reviewsByOffer

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun loadReviews(skillOfferId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result =
                    SkillReviewRepository.getReviews(skillOfferId)

                _reviewsByOffer.value =
                    _reviewsByOffer.value + (skillOfferId to result)

            } catch (e: Exception) {
                _errorMessage.value =
                    e.message ?: "Failed to load reviews."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addReview(
        review: NewSkillReview,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                SkillReviewRepository.addReview(review)

                refreshReviews(review.skillOfferId)

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Failed to submit review.")
            }
        }
    }

    fun updateReview(
        reviewId: Long,
        skillOfferId: Long,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                SkillReviewRepository.updateReview(
                    reviewId = reviewId,
                    rating = rating,
                    comment = comment
                )

                refreshReviews(skillOfferId)

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Failed to update review.")
            }
        }
    }

    fun deleteReview(
        reviewId: Long,
        skillOfferId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                SkillReviewRepository.deleteReview(reviewId)

                refreshReviews(skillOfferId)

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Failed to delete review.")
            }
        }
    }

    private suspend fun refreshReviews(skillOfferId: Long) {
        val result =
            SkillReviewRepository.getReviews(skillOfferId)

        _reviewsByOffer.value =
            _reviewsByOffer.value + (skillOfferId to result)
    }
}