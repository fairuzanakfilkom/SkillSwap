package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class SupabaseLearningSessionRepository(
    private val supabase: SupabaseClient
) : LearningSessionRepository {

    private val table = "learning_sessions"

    @Serializable
    private data class SessionIdParam(@SerialName("p_session_id") val sessionId: Long)

    /**
     * Membaca lewat fungsi database get_my_learning_sessions() karena pengajar dan peserta
     * berada di tabel lain (skill_offers & exchange_requests). Fungsi itu hanya
     * mengembalikan sesi milik user yang sedang login (auth.uid()).
     */
    override suspend fun getMySessions(userId: String) = runCatching {
        supabase.postgrest.rpc("get_my_learning_sessions").decodeList<LearningSession>()
    }

    override suspend fun getSessionById(id: Long) = runCatching { fetch(id) }

    override suspend fun updateStatus(id: Long, newStatus: SessionStatus) = runCatching {
        // started_at / completed_at / updated_at diisi trigger database
        supabase.from(table).update({
            set("status", newStatus.name.lowercase())
        }) {
            filter { eq("id", id) }
        }
        val result = fetch(id)
        if (result.status != newStatus) error("Perubahan status ditolak oleh database")
        result
    }

    override suspend fun updateMaterials(id: Long, materials: String) = runCatching {
        supabase.from(table).update({
            set("learning_materials", materials)
        }) {
            filter { eq("id", id) }
        }
        fetch(id)
    }

    private suspend fun fetch(id: Long): LearningSession =
        supabase.postgrest.rpc(
            "get_my_learning_sessions",
            buildJsonObject { put("p_session_id", id) }
        ).decodeList<LearningSession>()
            .firstOrNull() ?: error("Sesi tidak ditemukan atau kamu tidak punya akses")
}
