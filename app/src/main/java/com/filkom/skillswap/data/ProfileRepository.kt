
package com.filkom.skillswap.data

import com.filkom.skillswap.model.Profile
import io.github.jan.supabase.postgrest.from

object ProfileRepository {

    suspend fun saveProfile(
        userId: String,
        fullName: String,
        nim: String
    ) {
        val profile = Profile(
            id = userId,
            fullName = fullName,
            nim = nim
        )

        SupabaseClientProvider.client
            .from("profiles")
            .upsert(profile) {
                onConflict = "id"
            }
    }

    suspend fun getProfile(userId: String): Profile? {
        return SupabaseClientProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeList<Profile>()
            .firstOrNull()
    }
}
