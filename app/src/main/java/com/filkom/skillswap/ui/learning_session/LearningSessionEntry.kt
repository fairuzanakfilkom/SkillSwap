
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
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.data.repository.SupabaseLearningSessionRepository
import com.filkom.skillswap.navigation.LearningSessionRoute
import com.filkom.skillswap.navigation.learningSessionGraph
import io.github.jan.supabase.auth.auth
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController

/**
 * Menggunakan data asli dari Supabase.
 * Pengguna harus sudah login terlebih dahulu.
 */
private const val USE_FAKE_DATA = false

@Composable
fun LearningSessionEntry() {
    val navController = rememberNavController()

    val repository = remember {
        SupabaseLearningSessionRepository(
            SupabaseClientProvider.client
        )
    }

    val userId = SupabaseClientProvider.client
        .auth.currentUserOrNull()?.id

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (userId == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Silakan login terlebih dahulu.")
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = LearningSessionRoute.LIST
            ) {
                learningSessionGraph(
                    navController = navController,
                    repository = repository,
                    currentUserId = userId
                )
            }
        }
    }
}
