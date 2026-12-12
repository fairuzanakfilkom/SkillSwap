
package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    private val client = SupabaseClientProvider.client

    // Registrasi akun baru
    suspend fun register(
        fullName: String,
        nim: String,
        studyProgram: String,
        email: String,
        password: String
    ) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password

            data = buildJsonObject {
                put("full_name", fullName)
                put("nim", nim)
                put("study_program", studyProgram)
            }
        }
    }

    // Login
    suspend fun login(
        email: String,
        password: String
    ) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    // Logout
    suspend fun logout() {
        client.auth.signOut()
    }

    // Memeriksa status login
    fun isLoggedIn(): Boolean {
        return client.auth.currentSessionOrNull() != null
    }
}
