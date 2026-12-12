
package com.filkom.skillswap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.ui.auth.AuthScreen
import com.filkom.skillswap.ui.auth.AuthViewModel
import com.filkom.skillswap.ui.navigation.MainNavigation
import com.filkom.skillswap.ui.theme.SkillSwapTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            SkillSwapTheme {

                val authViewModel: AuthViewModel = viewModel()

                val uiState = authViewModel.uiState
                    .collectAsStateWithLifecycle()

                if (uiState.value.isLoggedIn) {

                    MainNavigation(
                        onLogoutClick = {
                            authViewModel.logout()
                        }
                    )

                } else {

                    AuthScreen(
                        viewModel = authViewModel
                    )

                }
            }
        }
    }
}
