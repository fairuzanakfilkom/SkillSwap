
package com.filkom.skillswap.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.SkillOffer
import com.filkom.skillswap.viewmodel.SkillOfferViewModel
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

    var showForm by remember { mutableStateOf(false) }
    var selectedOffer by remember { mutableStateOf<SkillOffer?>(null) }
    var offerToDelete by remember { mutableStateOf<SkillOffer?>(null) }

    val currentUser = SupabaseClientProvider.client.auth.currentUserOrNull()
    val userId = currentUser?.id

    LaunchedEffect(Unit) {
        viewModel.loadOffers()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showForm = false
            selectedOffer = null
        }
    }

    // Form tambah dan edit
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
                title = { Text("SkillSwap") },
                actions = {
                    TextButton(onClick = onLogoutClick) {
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
                    end = 16.dp
                )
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

                            val isOwner = userId != null &&
                                    offer.userId == userId

                            SkillOfferCard(
                                offer = offer,
                                isOwner = isOwner,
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
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus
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
}

@Composable
private fun SkillOfferCard(
    offer: SkillOffer,
    isOwner: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = offer.title,
                modifier = Modifier.clickable(onClick = onClick)
            )

            Text(text = offer.description)

            Text(text = "Level: ${offer.skillLevel}")

            Text(text = "Tipe: ${offer.offerType}")

            Text(text = "Status: ${offer.status}")

            if (isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onEditClick
                    ) {
                        Text("Edit")
                    }

                    TextButton(
                        onClick = onDeleteClick
                    ) {
                        Text("Hapus")
                    }
                }
            }
        }
    }
}
