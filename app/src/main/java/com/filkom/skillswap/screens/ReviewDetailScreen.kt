
package com.filkom.skillswap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.model.SkillReview

@Composable
fun ReviewDetailScreen(
    review: SkillReview,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Detail Review",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Reviewer ID: ${review.reviewerId}")
        Text("Reviewee ID: ${review.revieweeId}")

        Text(
            text = "Rating: ${"⭐".repeat(review.rating.coerceIn(1, 5))}",
            style = MaterialTheme.typography.titleMedium
        )

        Text("Komentar:")
        Text(review.comment)

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Kembali")
            }

            Button(onClick = onEdit) {
                Text("Edit")
            }

            OutlinedButton(onClick = onDelete) {
                Text("Hapus")
            }
        }
    }
}
