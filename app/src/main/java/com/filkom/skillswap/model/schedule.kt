package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Schedule(
    val id: Long? = null,

    @SerialName("exchange_request_id")
    val exchangeRequestId: Long,

    @SerialName("scheduled_at")
    val scheduledAt: String,

    @SerialName("duration_minutes")
    val durationMinutes: Int,

    @SerialName("meeting_location")
    val meetingLocation: String,

    val notes: String? = null,

    val status: String = "pending",

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)