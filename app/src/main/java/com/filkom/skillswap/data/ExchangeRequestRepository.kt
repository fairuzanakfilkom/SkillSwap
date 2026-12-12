package com.filkom.skillswap.data

import com.filkom.skillswap.model.ExchangeRequest
import com.filkom.skillswap.model.ExchangeStatus
import com.filkom.skillswap.model.NewExchangeRequest
import com.filkom.skillswap.model.Profile
import com.filkom.skillswap.model.SkillOffer
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class ExchangeRequestRepository(
    private val client: SupabaseClient = SupabaseClientProvider.client
) {
    private companion object {
        const val TABLE = "exchange_requests"
    }

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id


    suspend fun getMyRequests(): List<ExchangeRequest> {
        val uid = currentUserId() ?: error("Sesi login tidak ditemukan")
        return client.from(TABLE).select {
            filter {
                or {
                    eq("requester_id", uid)
                    eq("receiver_id", uid)
                }
            }
            order("id", Order.DESCENDING)
        }.decodeList<ExchangeRequest>()
    }


    suspend fun sendRequest(offer: SkillOffer, message: String?) {
        val uid = currentUserId() ?: error("Sesi login tidak ditemukan")
        if (offer.userId == uid) error("Tidak bisa mengirim permintaan ke penawaran sendiri")

        // Cegah request ganda yang masih pending untuk penawaran yang sama
        val existing = client.from(TABLE).select {
            filter {
                eq("skill_offer_id", offer.id)
                eq("requester_id", uid)
                eq("status", ExchangeStatus.PENDING)
            }
        }.decodeList<ExchangeRequest>()
        if (existing.isNotEmpty()) error("Kamu sudah mengirim permintaan untuk penawaran ini")

        client.from(TABLE).insert(
            NewExchangeRequest(
                skillOfferId = offer.id,
                requesterId = uid,
                receiverId = offer.userId,
                message = message?.takeIf { it.isNotBlank() },
                status = ExchangeStatus.PENDING
            )
        )
    }


    suspend fun updateStatus(requestId: Long, newStatus: String) {
        client.from(TABLE).update({
            set("status", newStatus)
        }) {
            filter { eq("id", requestId) }
        }
    }


    suspend fun getOffersByIds(ids: List<Long>): List<SkillOffer> {
        if (ids.isEmpty()) return emptyList()
        return client.from("skill_offers").select {
            filter { isIn("id", ids) }
        }.decodeList<SkillOffer>()
    }


    suspend fun getProfilesByIds(ids: List<String>): List<Profile> {
        if (ids.isEmpty()) return emptyList()
        return client.from("profiles").select {
            filter { isIn("id", ids) }
        }.decodeList<Profile>()
    }
}
