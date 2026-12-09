package com.filkom.skillswap.ui.learning_session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.data.repository.FakeLearningSessionRepository
import com.filkom.skillswap.data.repository.SupabaseLearningSessionRepository
import com.filkom.skillswap.navigation.LearningSessionRoute
import com.filkom.skillswap.navigation.learningSessionGraph
import io.github.jan.supabase.auth.auth

/**
 * true  = data dummy (tanpa Supabase, aman untuk uji tampilan)
 * false = data asli dari Supabase (butuh SQL sudah dijalankan + user sudah login)
 */
private val USE_FAKE_DATA = true

/**
 * Pintu masuk fitur Sesi Pembelajaran. Dipanggil dari tab "Sesi" di MainActivity.
 * Warna dan font mengikuti MaterialTheme aplikasi (tidak ada tema khusus di sini).
 */
@Composable
fun LearningSessionEntry() {
    val navController = rememberNavController()
    val repository = remember {
        if (USE_FAKE_DATA) FakeLearningSessionRepository()
        else SupabaseLearningSessionRepository(SupabaseClientProvider.client)
    }
    val userId: String? =
        if (USE_FAKE_DATA) "me" else SupabaseClientProvider.client.auth.currentUserOrNull()?.id

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (userId == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum login.") }
        } else {
            NavHost(navController, startDestination = LearningSessionRoute.LIST) {
                learningSessionGraph(navController, repository, userId)
            }
        }
    }
}
