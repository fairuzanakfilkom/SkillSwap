
package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.SupabaseClient
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.auth

class AuthRepository {

    private val client = SupabaseClient.client

    // Register akun baru
    suspend fun register(email: String, password: String) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    // Login
    suspend fun login(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    // Logout
    suspend fun logout() {
        client.auth.signOut()
    }

    // Cek apakah pengguna sudah login
    fun isLoggedIn(): Boolean {
        return client.auth.currentSessionOrNull() != null
    }
}