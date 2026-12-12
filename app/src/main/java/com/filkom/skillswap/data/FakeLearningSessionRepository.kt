package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant

/** Repository dummy untuk Progress 2 (UI + navigasi tanpa Supabase). Tanggal dihitung dari hari ini. */
class FakeLearningSessionRepository : LearningSessionRepository {

    private fun at(hours: Long) = Instant.now().plus(Duration.ofHours(hours)).toString()

    private val data = mutableListOf(
        LearningSession(
            id = 1, scheduleId = 11, title = "Kotlin Coroutines untuk pemula",
            description = "Memahami suspend function dan viewModelScope lewat contoh kecil.",
            learningMaterials = "Siapkan Android Studio dan contoh proyek dari repo.",
            status = SessionStatus.ONGOING, startedAt = at(-1),
            scheduledAt = at(-1), durationMinutes = 90, meetingLocation = "Google Meet",
            teacherId = "u3", learnerId = "me"
        ),
        LearningSession(
            id = 2, scheduleId = 12, title = "Dasar desain UI/UX di Figma",
            description = "Auto layout, komponen, dan prototipe sederhana.",
            learningMaterials = "Bawa laptop yang sudah terpasang Figma.",
            scheduledAt = at(20), durationMinutes = 60, meetingLocation = "F4.6",
            teacherId = "me", learnerId = "u2"
        ),
        LearningSession(
            id = 3, scheduleId = 13, title = "Bahasa Jepang percakapan sehari-hari",
            scheduledAt = at(72), durationMinutes = 45, meetingLocation = "Zoom",
            teacherId = "u4", learnerId = "me"
        ),
        LearningSession(
            id = 4, scheduleId = 14, title = "Fotografi portrait dengan cahaya alami",
            learningMaterials = "Latihan lanjutan: pengaturan white balance.",
            status = SessionStatus.COMPLETED, startedAt = at(-120), completedAt = at(-118),
            scheduledAt = at(-120), durationMinutes = 120, meetingLocation = "Taman Kampus",
            teacherId = "me", learnerId = "u5"
        ),
        LearningSession(
            id = 5, scheduleId = 15, title = "Public speaking untuk presentasi kelas",
            status = SessionStatus.CANCELLED, scheduledAt = at(-48),
            teacherId = "u6", learnerId = "me"
        )
    )

    override suspend fun getMySessions(userId: String) = runCatching { delay(500); data.toList() }

    override suspend fun getSessionById(id: Long) = runCatching { data.first { it.id == id } }

    override suspend fun updateStatus(id: Long, newStatus: SessionStatus) = runCatching {
        val i = data.indexOfFirst { it.id == id }
        val now = Instant.now().toString()
        data[i] = data[i].copy(
            status = newStatus,
            startedAt = if (newStatus == SessionStatus.ONGOING) now else data[i].startedAt,
            completedAt = if (newStatus == SessionStatus.COMPLETED) now else data[i].completedAt
        )
        data[i]
    }

    override suspend fun updateMaterials(id: Long, materials: String) = runCatching {
        val i = data.indexOfFirst { it.id == id }
        data[i] = data[i].copy(learningMaterials = materials); data[i]
    }
}
