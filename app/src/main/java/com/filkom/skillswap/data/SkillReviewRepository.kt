package com.filkom.skillswap.data.repository
import com.filkom.skillswap.model.SkillReview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SkillReviewRepository {

    private val _reviews = MutableStateFlow(
        listOf(
            SkillReview(
                id = "1",
                sessionId = "session_1",
                reviewerId = "user_1",
                revieweeId = "user_2",
                reviewerName = "Alex",
                rating = 5,
                comment = "Really helpful and explained everything clearly!"
            ),
            SkillReview(
                id = "2",
                sessionId = "session_2",
                reviewerId = "user_3",
                revieweeId = "user_2",
                reviewerName = "Jamie",
                rating = 4,
                comment = "Great learning experience."
            )
        )
    )

    val reviews: StateFlow<List<SkillReview>> = _reviews.asStateFlow()

    fun addReview(review: SkillReview) {
        _reviews.value = _reviews.value + review
    }

    fun updateReview(updatedReview: SkillReview) {
        _reviews.value = _reviews.value.map {
            if (it.id == updatedReview.id) updatedReview else it
        }
    }

    fun deleteReview(reviewId: String) {
        _reviews.value = _reviews.value.filterNot {
            it.id == reviewId
        }
    }
}



