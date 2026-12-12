
package com.filkom.skillswap.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name")
    val fullName: String,
    val nim: String,
    @SerialName("study_program")
    val studyProgram: String = "Sistem Informasi"
)
