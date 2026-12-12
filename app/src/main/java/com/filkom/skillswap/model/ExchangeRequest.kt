package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


object ExchangeStatus {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val REJECTED = "rejected"


    const val CANCELLED = "cancelled"
}

@Serializable
data class ExchangeRequest(
    val id: Long,
    @SerialName("skill_offer_id")
    val skillOfferId: Long,
    @SerialName("requester_id")
    val requesterId: String,
    @SerialName("receiver_id")
    val receiverId: String,

    val message: String? = null,
    val status: String,
    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class NewExchangeRequest(
    @SerialName("skill_offer_id")
    val skillOfferId: Long,
    @SerialName("requester_id")
    val requesterId: String,
    @SerialName("receiver_id")
    val receiverId: String,
    val message: String? = null,
    val status: String
)


data class ExchangeRequestItem(
    val request: ExchangeRequest,
    val offerTitle: String,
    val requesterName: String,
    val receiverName: String
)