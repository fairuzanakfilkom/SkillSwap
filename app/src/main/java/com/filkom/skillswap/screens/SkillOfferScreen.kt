
package com.filkom.skillswap.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.SkillOffer
import com.filkom.skillswap.model.SkillReview
import com.filkom.skillswap.viewmodel.SkillOfferViewModel
import com.filkom.skillswap.viewmodel.SkillReviewViewModel
import io.github.jan.supabase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillOfferScreen(
    onAddClick: () -> Unit = {},
    onOfferClick: (SkillOffer) -> Unit = {},
    onLogoutClick: () -> Unit = {},
    viewModel: SkillOfferViewModel = viewModel()
) {
    val offers by viewModel.offers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val reviewViewModel: SkillReviewViewModel = viewModel()
    val reviewsByOffer by reviewViewModel.reviewsByOffer.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var selectedOffer by remember { mutableStateOf<SkillOffer?>(null) }
    var offerToDelete by remember { mutableStateOf<SkillOffer?>(null) }

    // Review form state
    var selectedReviewOffer by remember {
        mutableStateOf<SkillOffer?>(null)
    }

    var selectedReview by remember {
        mutableStateOf<SkillReview?>(null)
    }

    // Review deletion state
    var reviewToDelete by remember {
        mutableStateOf<SkillReview?>(null)
    }

    var reviewDeleteOfferId by remember {
        mutableStateOf<Long?>(null)
    }

    var reviewActionError by remember {
        mutableStateOf<String?>(null)
    }

    val currentUser =
        SupabaseClientProvider.client.auth.currentUserOrNull()

    val userId = currentUser?.id

    // Load skill offers
    LaunchedEffect(Unit) {
        viewModel.loadOffers()
    }

    // Load reviews for every skill offer
    LaunchedEffect(offers) {
        offers.forEach { offer ->
            reviewViewModel.loadReviews(offer.id)
        }
    }

    // Close offer form after successful save
    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showForm = false
            selectedOffer = null
        }
    }

    // Show review form (create or edit)
    val reviewOffer = selectedReviewOffer

    if (reviewOffer != null) {
        ReviewFormScreen(
            skillOfferId = reviewOffer.id,
            revieweeId = reviewOffer.userId,
            existingReview = selectedReview,
            onBack = {
                reviewViewModel.loadReviews(reviewOffer.id)
                selectedReview = null
                selectedReviewOffer = null
            }
        )
        return
    }

    // Show add/edit skill offer form
    if (showForm) {
        SkillOfferFormScreen(
            isLoading = isLoading,
            errorMessage = errorMessage,
            initialOffer = selectedOffer,
            onBackClick = {
                showForm = false
                selectedOffer = null
                viewModel.clearMessages()
            },
            onSaveClick = { title, description, skillLevel, offerType ->

                if (userId == null) {
                    viewModel.setError(
                        "Akun pengguna tidak ditemukan. Silakan login kembali."
                    )
                } else {
                    val offer = selectedOffer

                    if (offer == null) {
                        viewModel.addOffer(
                            userId = userId,
                            title = title,
                            description = description,
                            categoryId = null,
                            skillLevel = skillLevel,
                            offerType = offerType
                        )
                    } else {
                        viewModel.updateOffer(
                            offerId = offer.id,
                            userId = userId,
                            title = title,
                            description = description,
                            categoryId = offer.categoryId,
                            skillLevel = skillLevel,
                            offerType = offerType
                        )
                    }
                }
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SkillSwap")
                },
                actions = {
                    TextButton(
                        onClick = onLogoutClick
                    ) {
                        Text("Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            Button(
                onClick = {
                    selectedOffer = null
                    viewModel.clearMessages()
                    showForm = true
                    onAddClick()
                }
            ) {
                Text("Buat Penawaran")
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            Text(
                text = "Daftar Skill Offer",
                modifier = Modifier.padding(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                ),
                style = MaterialTheme.typography.titleLarge
            )

            if (successMessage != null) {
                Text(
                    text = successMessage.orEmpty(),
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )

                Button(
                    onClick = {
                        viewModel.loadOffers()
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text("Coba Lagi")
                }
            }

            when {
                isLoading && offers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Memuat penawaran...")
                    }
                }

                offers.isEmpty() && errorMessage == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Belum ada penawaran skill.")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Yuk, bagikan keterampilanmu!")
                    }
                }

                offers.isNotEmpty() -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = offers,
                            key = { offer -> offer.id }
                        ) { offer ->

                            val isOwner =
                                userId != null && offer.userId == userId

                            SkillOfferCard(
                                offer = offer,
                                reviews = reviewsByOffer[offer.id].orEmpty(),
                                isOwner = isOwner,
                                currentUserId = userId,

                                onClick = {
                                    onOfferClick(offer)
                                },

                                onEditClick = {
                                    viewModel.clearMessages()
                                    selectedOffer = offer
                                    showForm = true
                                },

                                onDeleteClick = {
                                    offerToDelete = offer
                                },

                                onReviewClick = {
                                    selectedReview = null
                                    selectedReviewOffer = offer
                                },

                                onEditReview = { review ->
                                    selectedReview = review
                                    selectedReviewOffer = offer
                                },

                                onDeleteReview = { review ->
                                    reviewToDelete = review
                                    reviewDeleteOfferId = offer.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Skill offer deletion confirmation
    offerToDelete?.let { offer ->

        AlertDialog(
            onDismissRequest = {
                offerToDelete = null
            },
            title = {
                Text("Hapus Penawaran?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus penawaran \"${offer.title}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        if (userId != null) {
                            viewModel.deleteOffer(
                                offerId = offer.id,
                                userId = userId
                            )
                        } else {
                            viewModel.setError(
                                "Akun pengguna tidak ditemukan. Silakan login kembali."
                            )
                        }

                        offerToDelete = null
                    }
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        offerToDelete = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Review deletion confirmation
    reviewToDelete?.let { review ->

        AlertDialog(
            onDismissRequest = {
                reviewToDelete = null
                reviewDeleteOfferId = null
            },
            title = {
                Text("Hapus Review?")
            },
            text = {
                Text("Apakah kamu yakin ingin menghapus review ini?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val offerId = reviewDeleteOfferId

                        if (offerId != null) {
                            reviewViewModel.deleteReview(
                                reviewId = review.id,
                                skillOfferId = offerId,
                                onSuccess = {
                                    reviewActionError = null
                                },
                                onError = { message ->
                                    reviewActionError = message
                                }
                            )
                        }

                        reviewToDelete = null
                        reviewDeleteOfferId = null
                    }
                ) {
                    Text(
                        "Ya, Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        reviewToDelete = null
                        reviewDeleteOfferId = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Review action error dialog
    reviewActionError?.let { message ->

        AlertDialog(
            onDismissRequest = {
                reviewActionError = null
            },
            title = {
                Text("Terjadi Kesalahan")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        reviewActionError = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun SkillOfferCard(
    offer: SkillOffer,
    reviews: List<SkillReview>,
    isOwner: Boolean,
    currentUserId: String?,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReviewClick: () -> Unit,
    onEditReview: (SkillReview) -> Unit,
    onDeleteReview: (SkillReview) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Skill offer information
            Text(
                text = offer.title,
                modifier = Modifier.clickable(onClick = onClick),
                style = MaterialTheme.typography.titleMedium
            )

            Text(text = offer.description)
            Text(text = "Level: ${offer.skillLevel}")
            Text(text = "Tipe: ${offer.offerType}")
            Text(text = "Status: ${offer.status}")

            HorizontalDivider()

            // Reviews section
            Text(
                text = "Reviews & Ratings",
                style = MaterialTheme.typography.titleMedium
            )

            if (reviews.isEmpty()) {
                Text("Belum ada review.")
            } else {
                reviews.forEach { review ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = review.reviewerName ?: "Anonymous",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = "⭐".repeat(
                                review.rating.coerceIn(1, 5)
                            )
                        )

                        Text(text = review.comment)

                        // Only the review author can edit/delete it
                        if (
                            currentUserId != null &&
                            review.reviewerId == currentUserId
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        onEditReview(review)
                                    }
                                ) {
                                    Text("Edit Review")
                                }

                                TextButton(
                                    onClick = {
                                        onDeleteReview(review)
                                    }
                                ) {
                                    Text(
                                        "Hapus Review",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                }
            }

            // Add review button
            if (!isOwner) {
                TextButton(
                    onClick = onReviewClick
                ) {
                    Text("Beri Review")
                }
            }

            // Skill offer owner controls
            if (isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onEditClick
                    ) {
                        Text("Edit Penawaran")
                    }

                    TextButton(
                        onClick = onDeleteClick
                    ) {
                        Text(
                            "Hapus Penawaran",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
