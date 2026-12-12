package com.filkom.skillswap.viewmodel
import androidx.lifecycle.ViewModel
import com.filkom.skillswap.data.repository.SkillReviewRepository
import com.filkom.skillswap.model.SkillReview

class SkillReviewViewModel : ViewModel() {

    private val repository = SkillReviewRepository

    // Get reviews from repository
    val reviews = repository.reviews

    // Add a review
    fun addReview(review: SkillReview) {
        repository.addReview(review)
    }

    // Update a review
    fun updateReview(review: SkillReview) {
        repository.updateReview(review)
    }

    // Delete a review
    fun deleteReview(reviewId: String) {
        repository.deleteReview(reviewId)
    }
}
