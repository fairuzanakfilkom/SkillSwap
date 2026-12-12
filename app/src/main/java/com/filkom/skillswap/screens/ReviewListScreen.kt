
package com.filkom.skillswap.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.model.SkillReview
import com.filkom.skillswap.viewmodel.SkillReviewVM

@Composable
fun ReviewListScreen(
    viewModel: SkillReviewVM = viewModel(),
    onReviewClick: (String) -> Unit,
    onAddReviewClick: () -> Unit
) {
    val reviews by viewModel.reviews.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadReviews()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddReviewClick) {
                Text("+")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Reviews & Ratings",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "Terjadi kesalahan.",
                    color = MaterialTheme.colorScheme.error
                )
            } else if (reviews.isEmpty()) {
                Text("No reviews yet.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reviews) { review ->
                        ReviewCard(
                            review = review,
                            onClick = {
                                review.id?.let {
                                    onReviewClick(it.toString())
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewCard(
    review: SkillReview,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Reviewer: ${review.reviewerId}",
                style = MaterialTheme.typography.titleMedium
            )

            Text("⭐".repeat(review.rating.coerceIn(1, 5)))

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = review.comment,
                maxLines = 2
            )
        }
    }
}
