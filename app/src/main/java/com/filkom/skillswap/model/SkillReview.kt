package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SkillReview(
    val id: Long,

    @SerialName("skill_offer_id")
    val skillOfferId: Long,

    @SerialName("reviewer_id")
    val reviewerId: String,

    @SerialName("reviewer_name")
    val reviewerName: String? = null,

    @SerialName("reviewee_id")
    val revieweeId: String,

    @SerialName("learning_session_id")
    val learningSessionId: Long? = null,

    val rating: Int,
    val comment: String
)

@Serializable
data class NewSkillReview(
    @SerialName("skill_offer_id")
    val skillOfferId: Long,

    @SerialName("reviewer_id")
    val reviewerId: String,

    @SerialName("reviewer_name")
    val reviewerName: String,

    @SerialName("reviewee_id")
    val revieweeId: String,

    val rating: Int,
    val comment: String
)