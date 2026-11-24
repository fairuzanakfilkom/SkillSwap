package com.filkom.skillswap.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth

object SupabaseClient {

    private const val SUPABASE_URL = "https://yjlaxxxdxqmwismegoak.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_w0kyo-SaTML4C5QZcvtH8A_pQAS97_2"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Postgrest)
        install(Auth)
    }
}