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
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            text = "Review Details",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = review.reviewerName ?: "Anonymous",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "⭐".repeat(review.rating.coerceIn(1, 5))
        )

        Text(
            text = review.comment,
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = { onEdit(review.id) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Review")
        }

        OutlinedButton(
            onClick = { onDelete(review.id) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Review")
        }
    }
}