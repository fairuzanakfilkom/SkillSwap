
package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SkillOffer(
    val id: Long,
    @SerialName("user_id")
    val userId: String,
    @SerialName("category_id")
    val categoryId: Long? = null,
    val title: String,
    val description: String,
    @SerialName("skill_level")
    val skillLevel: String,
    @SerialName("offer_type")
    val offerType: String,
    val status: String,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class NewSkillOffer(
    @SerialName("user_id")
    val userId: String,
    @SerialName("category_id")
    val categoryId: Long? = null,
    val title: String,
    val description: String,
    @SerialName("skill_level")
    val skillLevel: String,
    @SerialName("offer_type")
    val offerType: String
)
