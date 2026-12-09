
package com.filkom.skillswap

import com.filkom.skillswap.screens.SkillOfferScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.filkom.skillswap.data.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import com.filkom.skillswap.ui.learning_session.LearningSessionEntry

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AuthScreen(
                        onLogin = { email, password, onResult ->
                            lifecycleScope.launch {
                                try {
                                    SupabaseClientProvider.client.auth
                                        .signInWith(Email) {
                                            this.email = email
                                            this.password = password
                                        }

                                    onResult(true, "Login berhasil!")
                                } catch (e: Exception) {
                                    onResult(
                                        false,
                                        e.message ?: "Login gagal."
                                    )
                                }
                            }
                        },

                        onRegister = {
                                fullName,
                                nim,
                                studyProgram,
                                email,
                                password,
                                onResult ->

                            lifecycleScope.launch {
                                try {
                                    SupabaseClientProvider.client.auth
                                        .signUpWith(Email) {
                                            this.email = email
                                            this.password = password

                                            data = buildJsonObject {
                                                put("full_name", fullName)
                                                put("nim", nim)
                                                put(
                                                    "study_program",
                                                    studyProgram
                                                )
                                            }
                                        }

                                    onResult(
                                        true,
                                        "Registrasi berhasil. Periksa email untuk konfirmasi jika diminta."
                                    )
                                } catch (e: Exception) {
                                    onResult(
                                        false,
                                        e.message ?: "Registrasi gagal."
                                    )
                                }
                            }
                        },

                        onLogout = {
                            lifecycleScope.launch {
                                try {
                                    SupabaseClientProvider.client.auth
                                        .signOut()
                                } catch (_: Exception) {
                                    // Tangani kegagalan logout secara terpisah
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    onLogin: (
        String,
        String,
        (Boolean, String) -> Unit
    ) -> Unit,

    onRegister: (
        String,
        String,
        String,
        String,
        String,
        (Boolean, String) -> Unit
    ) -> Unit,

    onLogout: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }
    var studyProgram by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoggedIn by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }


    if (isLoggedIn) {
        var selectedTab by remember { mutableIntStateOf(0) }

        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("Penawaran") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        label = { Text("Sesi") }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                if (selectedTab == 0) {
                    SkillOfferScreen(
                        onLogoutClick = {
                            onLogout()
                            isLoggedIn = false
                            message = "Kamu telah logout."
                        },
                        onAddClick = {
                            message = "Form buat penawaran akan ditambahkan."
                        }
                    )
                } else {
                    LearningSessionEntry()
                }
            }
        }

        return
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SkillSwap",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Share What You Know, Learn What You Don't.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isRegister) "Buat Akun" else "Login",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isRegister) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Nama Lengkap") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = nim,
                onValueChange = { nim = it },
                label = { Text("NIM") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = studyProgram,
                onValueChange = { studyProgram = it },
                label = { Text("Program Studi") },
                placeholder = {
                    Text("Contoh: Sistem Informasi")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        if (isRegister) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Konfirmasi Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val cleanEmail = email.trim()
                val enteredPassword = password
                val enteredFullName = fullName.trim()
                val enteredNim = nim.trim()
                val enteredStudyProgram = studyProgram.trim()

                when {
                    cleanEmail.isBlank() ||
                            enteredPassword.isBlank() -> {
                        message = "Email dan password wajib diisi."
                    }

                    isRegister && (
                            enteredFullName.isBlank() ||
                                    enteredNim.isBlank() ||
                                    enteredStudyProgram.isBlank()
                            ) -> {
                        message =
                            "Nama, NIM, dan program studi wajib diisi."
                    }

                    isRegister && enteredPassword.length < 6 -> {
                        message = "Password minimal 6 karakter."
                    }

                    isRegister &&
                            enteredPassword != confirmPassword -> {
                        message = "Konfirmasi password tidak cocok."
                    }

                    else -> {
                        isLoading = true
                        message = ""

                        val result: (Boolean, String) -> Unit =
                            { success, resultMessage ->
                                isLoading = false
                                message = resultMessage

                                if (success && !isRegister) {
                                    isLoggedIn = true
                                }
                            }

                        if (isRegister) {
                            onRegister(
                                enteredFullName,
                                enteredNim,
                                enteredStudyProgram,
                                cleanEmail,
                                enteredPassword,
                                result
                            )
                        } else {
                            onLogin(
                                cleanEmail,
                                enteredPassword,
                                result
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text(
                text = when {
                    isLoading -> "Memproses..."
                    isRegister -> "Daftar"
                    else -> "Login"
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = {
                isRegister = !isRegister
                message = ""
            }
        ) {
            Text(
                text = if (isRegister) {
                    "Sudah punya akun? Login"
                } else {
                    "Belum punya akun? Daftar"
                }
            )
        }

        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
