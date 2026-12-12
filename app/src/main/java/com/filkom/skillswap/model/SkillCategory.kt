package com.filkom.skillswap.model

import kotlinx.serialization.Serializable

@Serializable
data class SkillCategory(
    val id: Long,
    val name: String
)

@Serializable
data class NewSkillCategory(
    val name: String
)
