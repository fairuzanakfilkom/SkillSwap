package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.SkillReview
import com.filkom.skillswap.model.NewSkillReview
import io.github.jan.supabase.postgrest.from

object SkillReviewRepository {

    suspend fun getReviews(skillOfferId: Long): List<SkillReview> {
        return SupabaseClientProvider.client
            .from("skill_reviews")
            .select {
                filter {
                    eq("skill_offer_id", skillOfferId)
                }
            }
            .decodeList<SkillReview>()
    }

    suspend fun addReview(review: NewSkillReview) {
        require(review.rating in 1..5) {
            "Rating must be between 1 and 5."
        }

        require(review.comment.isNotBlank()) {
            "Review comment cannot be empty."
        }

        SupabaseClientProvider.client
            .from("skill_reviews")
            .insert(review)
    }

    suspend fun updateReview(
        reviewId: Long,
        rating: Int,
        comment: String
    ) {
        require(rating in 1..5) {
            "Rating must be between 1 and 5."
        }

        require(comment.isNotBlank()) {
            "Review comment cannot be empty."
        }

        SupabaseClientProvider.client
            .from("skill_reviews")
            .update({
                set("rating", rating)
                set("comment", comment)
            }) {
                filter {
                    eq("id", reviewId)
                }
            }
    }

    suspend fun deleteReview(reviewId: Long) {
        SupabaseClientProvider.client
            .from("skill_reviews")
            .delete {
                filter {
                    eq("id", reviewId)
                }
            }
    }
}