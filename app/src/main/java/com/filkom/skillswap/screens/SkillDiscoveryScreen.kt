
package com.filkom.skillswap.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.filkom.skillswap.data.SupabaseClientProvider
import com.filkom.skillswap.model.SkillCategory
import com.filkom.skillswap.model.SkillOffer
import com.filkom.skillswap.viewmodel.ExchangeRequestViewModel
import com.filkom.skillswap.viewmodel.SkillDiscoveryViewModel
import io.github.jan.supabase.auth.auth

// Warna lembut untuk kartu kategori
private val CategoryColors = listOf(
    Color(0xFFE8DEF8),
    Color(0xFFD7F0E2),
    Color(0xFFFFE3D6),
    Color(0xFFDCEBFA),
    Color(0xFFFCE4EC),
    Color(0xFFFFF4CC)
)

private val CategoryTextColor = Color(0xFF1D1B20)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillDiscoveryScreen(
    viewModel: SkillDiscoveryViewModel = viewModel(),
    exchangeRequestViewModel: ExchangeRequestViewModel = viewModel()
) {
    val categories by viewModel.categories.collectAsState()
    val offers by viewModel.offers.collectAsState()
    val offerCounts by viewModel.offerCounts.collectAsState()
    val query by viewModel.query.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val isAdmin by viewModel.isAdmin.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    val exchangeRequestState by exchangeRequestViewModel.uiState.collectAsState()

    var selectedOffer by remember { mutableStateOf<SkillOffer?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<SkillCategory?>(null) }
    var categoryToDelete by remember { mutableStateOf<SkillCategory?>(null) }

    var requestSubmittedForOfferId by remember {
        mutableStateOf<Long?>(null)
    }

    val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id
    val isBrowsing = query.isBlank() && selectedCategoryId == null
    val dialogOpen = showAddDialog || categoryToEdit != null

    LaunchedEffect(Unit) {
        viewModel.loadInitial(userId)
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showAddDialog = false
            categoryToEdit = null
            categoryToDelete = null
        }
    }

    LaunchedEffect(exchangeRequestState.infoMessage) {
        if (exchangeRequestState.infoMessage == "Permintaan berhasil dikirim") {
            requestSubmittedForOfferId = selectedOffer?.id
        }
    }

    BackHandler(enabled = selectedOffer != null || !isBrowsing) {
        if (selectedOffer != null) {
            selectedOffer = null
        } else {
            viewModel.clearFilters()
        }
    }

    selectedOffer?.let { offer ->
        OfferDetailPage(
            offer = offer,
            categoryName = categories.firstOrNull {
                it.id == offer.categoryId
            }?.name,
            currentUserId = userId,
            isSubmitting = exchangeRequestState.isActionRunning,
            isAlreadySubmitted = requestSubmittedForOfferId == offer.id,
            infoMessage = exchangeRequestState.infoMessage,
            errorMessage = exchangeRequestState.errorMessage,
            onSendRequest = { message ->
                exchangeRequestViewModel.sendRequest(offer, message)
            },
            onClearMessage = {
                exchangeRequestViewModel.messageShown()
            },
            onBackClick = {
                selectedOffer = null
                requestSubmittedForOfferId = null
                exchangeRequestViewModel.messageShown()
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jelajahi Keterampilan") },
                navigationIcon = {
                    if (!isBrowsing) {
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Kembali")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Cari keterampilan") },
                placeholder = {
                    Text("Contoh: desain, Kotlin, Inggris")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.onQueryChange("") }
                        ) {
                            Text("Hapus")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (successMessage != null && !dialogOpen) {
                MessageBanner(
                    text = successMessage.orEmpty(),
                    isError = false
                )
            }

            if (errorMessage != null && !dialogOpen) {
                MessageBanner(
                    text = errorMessage.orEmpty(),
                    isError = true,
                    actionLabel = "Coba Lagi",
                    onAction = {
                        if (isBrowsing) {
                            viewModel.loadInitial(userId)
                        } else {
                            viewModel.retry()
                        }
                    }
                )
            }

            if (isBrowsing) {
                CategorySection(
                    categories = categories,
                    offerCounts = offerCounts,
                    isLoading = isLoading,
                    hasError = errorMessage != null,
                    isAdmin = isAdmin,
                    onAddClick = {
                        viewModel.clearMessages()
                        showAddDialog = true
                    },
                    onCategoryClick = {
                        viewModel.selectCategory(it.id)
                    },
                    onEditClick = {
                        viewModel.clearMessages()
                        categoryToEdit = it
                    },
                    onDeleteClick = {
                        viewModel.clearMessages()
                        categoryToDelete = it
                    }
                )
            } else {
                CategoryChips(
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    onSelect = viewModel::selectCategory
                )

                SearchResults(
                    offers = offers,
                    categories = categories,
                    isLoading = isLoading,
                    hasError = errorMessage != null,
                    onOfferClick = { selectedOffer = it }
                )
            }
        }
    }

    if (dialogOpen) {
        val editing = categoryToEdit

        CategoryNameDialog(
            title = if (editing == null) {
                "Tambah Kategori"
            } else {
                "Edit Kategori"
            },
            initialName = editing?.name ?: "",
            isLoading = isLoading,
            errorMessage = errorMessage,
            onDismiss = {
                showAddDialog = false
                categoryToEdit = null
                viewModel.clearMessages()
            },
            onSave = { name ->
                if (editing == null) {
                    viewModel.addCategory(name)
                } else {
                    viewModel.updateCategory(editing.id, name)
                }
            }
        )
    }

    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Hapus Kategori?") },
            text = {
                Text(
                    "Kategori \"${category.name}\" akan dihapus. " +
                            "Penawaran yang memakai kategori ini bisa " +
                            "kehilangan kategorinya."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        viewModel.deleteCategory(category.id)
                    }
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { categoryToDelete = null }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

// ---------------------------------------------------------------
// Daftar kategori
// ---------------------------------------------------------------

@Composable
private fun CategorySection(
    categories: List<SkillCategory>,
    offerCounts: Map<Long, Int>,
    isLoading: Boolean,
    hasError: Boolean,
    isAdmin: Boolean,
    onAddClick: () -> Unit,
    onCategoryClick: (SkillCategory) -> Unit,
    onEditClick: (SkillCategory) -> Unit,
    onDeleteClick: (SkillCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Pilih kategori untuk melihat penawaran",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isAdmin) {
            FilledTonalButton(onClick = onAddClick) {
                Text("+ Tambah")
            }
        }
    }

    when {
        isLoading && categories.isEmpty() -> {
            CenteredMessage(
                showProgress = true,
                text = "Memuat kategori..."
            )
        }

        categories.isEmpty() && hasError -> Unit

        categories.isEmpty() -> {
            CenteredMessage(
                showProgress = false,
                text = if (isAdmin) {
                    "Belum ada kategori. Tekan \"+ Tambah\" untuk membuat."
                } else {
                    "Belum ada kategori keterampilan."
                }
            )
        }

        else -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                gridItems(
                    items = categories,
                    key = { category -> category.id }
                ) { category ->
                    CategoryCard(
                        category = category,
                        offerCount = offerCounts[category.id] ?: 0,
                        color = CategoryColors[
                            (category.id % CategoryColors.size).toInt()
                        ],
                        isAdmin = isAdmin,
                        onClick = { onCategoryClick(category) },
                        onEdit = { onEditClick(category) },
                        onDelete = { onDeleteClick(category) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: SkillCategory,
    offerCount: Int,
    color: Color,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = CategoryTextColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isAdmin) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { menuOpen = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⋮",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    menuOpen = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus") },
                                onClick = {
                                    menuOpen = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$offerCount penawaran",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

// ---------------------------------------------------------------
// Filter kategori dan hasil pencarian
// ---------------------------------------------------------------

@Composable
private fun CategoryChips(
    categories: List<SkillCategory>,
    selectedCategoryId: Long?,
    onSelect: (Long?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onSelect(null) },
                label = { Text("Semua") }
            )
        }

        items(
            items = categories,
            key = { category -> category.id }
        ) { category ->
            FilterChip(
                selected = selectedCategoryId == category.id,
                onClick = {
                    onSelect(
                        if (selectedCategoryId == category.id) {
                            null
                        } else {
                            category.id
                        }
                    )
                },
                label = { Text(category.name) }
            )
        }
    }
}

@Composable
private fun SearchResults(
    offers: List<SkillOffer>,
    categories: List<SkillCategory>,
    isLoading: Boolean,
    hasError: Boolean,
    onOfferClick: (SkillOffer) -> Unit
) {
    when {
        isLoading && offers.isEmpty() -> {
            CenteredMessage(
                showProgress = true,
                text = "Mencari..."
            )
        }

        offers.isEmpty() && hasError -> Unit

        offers.isEmpty() -> {
            CenteredMessage(
                showProgress = false,
                text = "Tidak ada penawaran yang cocok.\n" +
                        "Coba kata kunci atau kategori lain."
            )
        }

        else -> {
            Text(
                text = "${offers.size} penawaran ditemukan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = offers,
                    key = { offer -> offer.id }
                ) { offer ->
                    OfferCard(
                        offer = offer,
                        categoryName = categories.firstOrNull {
                            it.id == offer.categoryId
                        }?.name,
                        onClick = { onOfferClick(offer) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    offer: SkillOffer,
    categoryName: String?,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = offer.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (categoryName != null) {
                    Tag(categoryName)
                }
                Tag(levelLabel(offer.skillLevel))
                Tag(typeLabel(offer.offerType))
            }
        }
    }
}

// ---------------------------------------------------------------
// Detail penawaran + pengajuan Exchange Request
// ---------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfferDetailPage(
    offer: SkillOffer,
    categoryName: String?,
    currentUserId: String?,
    isSubmitting: Boolean,
    isAlreadySubmitted: Boolean,
    infoMessage: String?,
    errorMessage: String?,
    onSendRequest: (String?) -> Unit,
    onClearMessage: () -> Unit,
    onBackClick: () -> Unit
) {
    var message by remember(offer.id) {
        mutableStateOf("")
    }

    val isOwnOffer = currentUserId == offer.userId

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Penawaran") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = offer.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (categoryName != null) {
                    Tag(categoryName)
                }
                Tag(levelLabel(offer.skillLevel))
                Tag(typeLabel(offer.offerType))
            }

            HorizontalDivider()

            Text(
                text = "Deskripsi",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = offer.description,
                style = MaterialTheme.typography.bodyLarge
            )

            HorizontalDivider()

            Text(
                text = "Ajukan Pertukaran Keterampilan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            when {
                currentUserId == null -> {
                    Text(
                        text = "Silakan login terlebih dahulu untuk mengajukan permintaan.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                isOwnOffer -> {
                    Text(
                        text = "Ini adalah penawaran milikmu sendiri.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                isAlreadySubmitted -> {
                    Text(
                        text = "Permintaan berhasil dikirim. Tunggu pemilik penawaran menyetujuinya.",
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                else -> {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = {
                            Text("Pesan untuk pemilik penawaran")
                        },
                        placeholder = {
                            Text("Ceritakan alasan kamu tertarik...")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )

                    Button(
                        onClick = {
                            onSendRequest(message)
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Mengirim...")
                        } else {
                            Text("Ajukan Exchange Request")
                        }
                    }
                }
            }

            if (infoMessage != null) {
                MessageBanner(
                    text = infoMessage,
                    isError = false
                )
            }

            if (errorMessage != null) {
                MessageBanner(
                    text = errorMessage,
                    isError = true,
                    actionLabel = "Tutup",
                    onAction = onClearMessage
                )
            }
        }
    }
}

// ---------------------------------------------------------------
// Komponen kecil
// ---------------------------------------------------------------

@Composable
private fun Tag(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 4.dp
            )
        )
    }
}

@Composable
private fun MessageBanner(
    text: String,
    isError: Boolean,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                start = 12.dp,
                end = 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            )

            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun CategoryNameDialog(
    title: String,
    initialName: String,
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(initialName) {
        mutableStateOf(initialName)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama kategori") },
                    placeholder = { Text("Contoh: Desain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading && name.isNotBlank(),
                onClick = { onSave(name) }
            ) {
                Text(
                    if (isLoading) "Menyimpan..." else "Simpan"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun CenteredMessage(
    showProgress: Boolean,
    text: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (showProgress) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun levelLabel(value: String): String = when (value) {
    "beginner" -> "Pemula"
    "intermediate" -> "Menengah"
    "advanced" -> "Mahir"
    else -> value
}

private fun typeLabel(value: String): String = when (value) {
    "teach" -> "Mengajar"
    "exchange" -> "Bertukar Skill"
    else -> value
}
