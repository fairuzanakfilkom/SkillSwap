package com.filkom.skillswap.ui.skill_discovery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    vm: SkillDiscoveryViewModel,
    onCategoryClick: (String) -> Unit
) {
    val state by vm.state.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Kategori Keterampilan") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> CircularProgressIndicator()
                state.error != null -> Text("Error: ${state.error}")
                state.categories.isEmpty() -> Text("Belum ada kategori")
                else -> LazyColumn {
                    items(state.categories) { cat ->
                        ListItem(
                            headlineContent = { Text(cat.name) },
                            supportingContent = { cat.description?.let { Text(it) } },
                            modifier = Modifier.clickable { onCategoryClick(cat.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultScreen(
    vm: SkillDiscoveryViewModel,
    categoryId: String?,
    onOfferClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(categoryId) { vm.onCategorySelected(categoryId) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Hasil Pencarian") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
        )
    }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = state.keyword,
                onValueChange = vm::onKeywordChange,
                label = { Text("Cari keterampilan...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            when {
                state.isLoading -> CircularProgressIndicator()
                state.error != null -> Text("Error: ${state.error}")
                state.offers.isEmpty() -> Text("Penawaran tidak ditemukan", Modifier.padding(16.dp))
                else -> LazyColumn {
                    items(state.offers) { offer ->
                        ListItem(
                            headlineContent = { Text(offer.title) },
                            supportingContent = { Text("oleh ${offer.ownerName}") },
                            modifier = Modifier.clickable { onOfferClick(offer.id) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferDetailScreen(
    vm: SkillDiscoveryViewModel,
    offerId: String,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(offerId) { vm.selectOffer(offerId) }
    val offer = state.selectedOffer

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Detail Penawaran") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            if (offer == null) {
                Text("Data tidak ditemukan")
            } else {
                Text(offer.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text("Pemilik: ${offer.ownerName}")
                Spacer(Modifier.height(16.dp))
                Text(offer.description)
            }
        }
    }
}