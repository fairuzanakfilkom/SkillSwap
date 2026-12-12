package com.filkom.skillswap.ui.theme.review
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.model.SkillReview
import com.filkom.skillswap.viewmodel.SkillReviewVM
import androidx.compose.foundation.lazy.items

@Composable
fun ReviewListScreen(
    viewModel: SkillReviewVM= viewModel(),
    onReviewClick: (String) -> Unit,
    onAddReviewClick: () -> Unit
) {
    val reviews by viewModel.reviews.collectAsState()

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

            if (reviews.isEmpty()) {
                Text("No reviews yet.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reviews) { review ->
                        ReviewCard(
                            review = review,
                            onClick = { onReviewClick(review.id) }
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
                text = review.reviewerName,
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
