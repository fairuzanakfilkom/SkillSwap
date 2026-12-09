package com.filkom.skillswap.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SessionStatus(val label: String) {
    @SerialName("scheduled") SCHEDULED("Terjadwal"),
    @SerialName("ongoing") ONGOING("Berlangsung"),
    @SerialName("completed") COMPLETED("Selesai"),
    @SerialName("cancelled") CANCELLED("Dibatalkan");

    /** Status tujuan yang valid dari status saat ini (sesuai trigger di database). */
    fun nextOptions(): List<SessionStatus> = when (this) {
        SCHEDULED -> listOf(ONGOING, CANCELLED)
        ONGOING -> listOf(COMPLETED, CANCELLED)
        COMPLETED, CANCELLED -> emptyList()
    }
}

/**
 * Sesuai skema kelompok. Kolom dari tabel learning_sessions:
 * id, schedule_id, title, description, learning_materials, status,
 * started_at, completed_at, created_at, updated_at.
 *
 * Kolom lainnya (scheduled_at, teacher_id, learner_id, dst.) diambil dari tabel terkait
 * lewat fungsi database get_my_learning_sessions() — lihat supabase/learning_sessions.sql.
 */
@Serializable
data class LearningSession(
    val id: Long,
    @SerialName("schedule_id") val scheduleId: Long,
    val title: String,
    val description: String? = null,
    @SerialName("learning_materials") val learningMaterials: String? = null,
    val status: SessionStatus = SessionStatus.SCHEDULED,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,

    // dari exchange_schedules
    @SerialName("scheduled_at") val scheduledAt: String,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("meeting_location") val meetingLocation: String? = null,

    // dari exchange_requests dan skill_offers
    @SerialName("exchange_request_id") val exchangeRequestId: Long? = null,
    @SerialName("skill_offer_id") val skillOfferId: Long? = null,
    @SerialName("teacher_id") val teacherId: String,   // skill_offers.user_id
    @SerialName("learner_id") val learnerId: String    // exchange_requests.requester_id
) {
    fun roleOf(userId: String): String = if (userId == teacherId) "Pengajar" else "Peserta"

    /** Hanya pengajar yang boleh memulai/menyelesaikan; keduanya boleh membatalkan. */
    fun canChangeTo(target: SessionStatus, userId: String): Boolean {
        if (target !in status.nextOptions()) return false
        return when (target) {
            SessionStatus.ONGOING, SessionStatus.COMPLETED -> userId == teacherId
            SessionStatus.CANCELLED -> userId == teacherId || userId == learnerId
            else -> false
        }
    }
}
