
package com.filkom.skillswap.data

import com.filkom.skillswap.model.SkillReview
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.filter.FilterOperator

object SkillReviewRepo {

    // Mengambil semua review
    suspend fun getReviews(): List<SkillReview> {
        return SupabaseClientProvider.client
            .from("skill_reviews")
            .select()
            .decodeList<SkillReview>()
    }

    // Mengambil review berdasarkan learning session
    suspend fun getReviewsBySession(
        learningSessionId: Long
    ): List<SkillReview> {
        return SupabaseClientProvider.client
            .from("skill_reviews")
            .select {
                filter {
                    eq("learning_session_id", learningSessionId)
                }
            }
            .decodeList<SkillReview>()
    }

    // Menambahkan review
    suspend fun addReview(
        learningSessionId: Long,
        reviewerId: String,
        revieweeId: String,
        rating: Int,
        comment: String
    ) {
        require(rating in 1..5) {
            "Rating harus antara 1 sampai 5."
        }

        require(comment.isNotBlank()) {
            "Komentar tidak boleh kosong."
        }

        val review = SkillReview(
            learningSessionId = learningSessionId,
            reviewerId = reviewerId,
            revieweeId = revieweeId,
            rating = rating,
            comment = comment.trim()
        )

        SupabaseClientProvider.client
            .from("skill_reviews")
            .insert(review)
    }

    // Mengubah review milik pengguna
    suspend fun updateReview(
        reviewId: Long,
        reviewerId: String,
        rating: Int,
        comment: String
    ) {
        require(rating in 1..5) {
            "Rating harus antara 1 sampai 5."
        }

        require(comment.isNotBlank()) {
            "Komentar tidak boleh kosong."
        }

        SupabaseClientProvider.client
            .from("skill_reviews")
            .update({
                set("rating", rating)
                set("comment", comment.trim())
            }) {
                filter {
                    eq("id", reviewId)
                    eq("reviewer_id", reviewerId)
                }
            }
    }

    // Menghapus review milik pengguna
    suspend fun deleteReview(
        reviewId: Long,
        reviewerId: String
    ) {
        SupabaseClientProvider.client
            .from("skill_reviews")
            .delete {
                filter {
                    eq("id", reviewId)
                    eq("reviewer_id", reviewerId)
                }
            }
    }
}
