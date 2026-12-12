
package com.filkom.skillswap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ReviewFormScreen(
    learningSessionId: Long,
    reviewerId: String,
    revieweeId: String,
    onBack: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    isSubmitting: Boolean = false,
    errorMessage: String? = null
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Beri Review",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Berikan penilaian terhadap sesi pembelajaran yang telah selesai."
        )

        Text("Rating (1–5)")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { value ->
                FilterChip(
                    selected = rating == value,
                    onClick = { rating = value },
                    enabled = !isSubmitting,
                    label = { Text("$value ⭐") }
                )
            }
        }

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Komentar") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            enabled = !isSubmitting
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                onSubmit(rating, comment.trim())
            },
            enabled = comment.isNotBlank() && !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Kirim Review")
            }
        }

        OutlinedButton(
            onClick = onBack,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}
