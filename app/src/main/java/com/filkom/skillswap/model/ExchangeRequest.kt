package com.filkom.skillswap.model

import kotlinx.serialization.Serializable

@Serializable
data class ExchangeRequest(
    val id: Long,
    val status: String
)
