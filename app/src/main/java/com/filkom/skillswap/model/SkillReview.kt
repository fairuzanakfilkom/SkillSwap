package com.filkom.skillswap.model
data class SkillReview(
    val id: String,
    val sessionId: String,
    val reviewerId: String,
    val revieweeId: String,
    val reviewerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)
