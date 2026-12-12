package com.filkom.skillswap.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.NewSkillReview
import com.filkom.skillswap.model.SkillReview
import com.filkom.skillswap.viewmodel.SkillReviewViewModel
import io.github.jan.supabase.auth.auth

@Composable
fun ReviewFormScreen(
    skillOfferId: Long,
    revieweeId: String,
    existingReview: SkillReview? = null,
    viewModel: SkillReviewViewModel = viewModel(),
    onBack: () -> Unit
) {
    var rating by remember(existingReview) {
        mutableIntStateOf(existingReview?.rating ?: 0)
    }

    var comment by remember(existingReview) {
        mutableStateOf(existingReview?.comment ?: "")
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val isEditing = existingReview != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isEditing) "Edit Review" else "Write a Review",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("How would you rate this skill offer?")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { star ->
                TextButton(
                    onClick = { rating = star },
                    enabled = !isSubmitting
                ) {
                    Text(
                        text = if (star <= rating) "★" else "☆",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Write your feedback") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            enabled = !isSubmitting
        )

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                if (rating !in 1..5) {
                    errorMessage = "Please select a rating."
                    return@Button
                }

                if (comment.isBlank()) {
                    errorMessage = "Please write a comment."
                    return@Button
                }

                isSubmitting = true
                errorMessage = null

                if (existingReview != null) {
                    viewModel.updateReview(
                        reviewId = existingReview.id,
                        skillOfferId = skillOfferId,
                        rating = rating,
                        comment = comment.trim(),
                        onSuccess = {
                            isSubmitting = false
                            onBack()
                        },
                        onError = { message ->
                            isSubmitting = false
                            errorMessage = message
                        }
                    )
                } else {
                    val currentUser =
                        SupabaseClientProvider.client.auth.currentUserOrNull()

                    if (currentUser == null) {
                        isSubmitting = false
                        errorMessage = "Please log in before submitting a review."
                        return@Button
                    }

                    val newReview = NewSkillReview(
                        skillOfferId = skillOfferId,
                        reviewerId = currentUser.id,
                        reviewerName = "SkillSwap User",
                        revieweeId = revieweeId,
                        rating = rating,
                        comment = comment.trim()
                    )

                    viewModel.addReview(
                        review = newReview,
                        onSuccess = {
                            isSubmitting = false
                            onBack()
                        },
                        onError = { message ->
                            isSubmitting = false
                            errorMessage = message
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting
        ) {
            Text(
                when {
                    isSubmitting -> "Saving..."
                    isEditing -> "Update Review"
                    else -> "Submit Review"
                }
            )
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting
        ) {
            Text("Cancel")
        }
    }
}