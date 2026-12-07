
package com.filkom.skillswap.data

import com.filkom.skillswap.model.NewSkillOffer
import com.filkom.skillswap.model.SkillOffer
import io.github.jan.supabase.postgrest.from

object SkillOfferRepository {

    suspend fun getOffers(): List<SkillOffer> {
        return SupabaseClientProvider.client
            .from("skill_offers")
            .select()
            .decodeList<SkillOffer>()
    }

    suspend fun addOffer(
        userId: String,
        title: String,
        description: String,
        categoryId: Long?,
        skillLevel: String,
        offerType: String
    ) {
        require(title.isNotBlank()) {
            "Judul keterampilan wajib diisi."
        }
        require(description.isNotBlank()) {
            "Deskripsi keterampilan wajib diisi."
        }

        val offer = NewSkillOffer(
            userId = userId,
            categoryId = categoryId,
            title = title.trim(),
            description = description.trim(),
            skillLevel = skillLevel,
            offerType = offerType
        )

        SupabaseClientProvider.client
            .from("skill_offers")
            .insert(offer)
    }

    suspend fun updateOffer(
        offerId: Long,
        userId: String,
        title: String,
        description: String,
        categoryId: Long?,
        skillLevel: String,
        offerType: String
    ) {
        require(title.isNotBlank()) {
            "Judul keterampilan wajib diisi."
        }
        require(description.isNotBlank()) {
            "Deskripsi keterampilan wajib diisi."
        }

        SupabaseClientProvider.client
            .from("skill_offers")
            .update({
                set("title", title.trim())
                set("description", description.trim())
                set("category_id", categoryId)
                set("skill_level", skillLevel)
                set("offer_type", offerType)
            }) {
                filter {
                    eq("id", offerId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun deleteOffer(
        offerId: Long,
        userId: String
    ) {
        SupabaseClientProvider.client
            .from("skill_offers")
            .delete {
                filter {
                    eq("id", offerId)
                    eq("user_id", userId)
                }
            }
    }
}
