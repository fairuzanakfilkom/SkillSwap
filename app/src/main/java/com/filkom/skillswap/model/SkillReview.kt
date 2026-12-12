
package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SkillReview(
    val id: Long? = null,

    @SerialName("learning_session_id")
    val learningSessionId: Long,

    @SerialName("reviewer_id")
    val reviewerId: String,

    @SerialName("reviewee_id")
    val revieweeId: String,

    val rating: Int,

    val comment: String,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)
