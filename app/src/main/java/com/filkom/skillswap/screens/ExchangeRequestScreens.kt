package com.filkom.skillswap.screens


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.filkom.skillswap.model.ExchangeRequestItem
import com.filkom.skillswap.model.ExchangeStatus
import com.filkom.skillswap.viewmodel.ExchangeRequestViewModel

// ---------------------------------------------------------------------------
// 1. HALAMAN DAFTAR PERMINTAAN (Diterima / Dikirim)
// ---------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeRequestListScreen(
    viewModel: ExchangeRequestViewModel,
    onOpenDetail: (Long) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val uid = viewModel.currentUserId

    LaunchedEffect(state.infoMessage, state.errorMessage) {
        val msg = state.infoMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.messageShown()
        }
    }

    val received = state.items.filter { it.request.receiverId == uid }
    val sent = state.items.filter { it.request.requesterId == uid }
    val shown = if (selectedTab == 0) received else sent

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permintaan Pertukaran") },
                navigationIcon = {
                    if (onBack != null) TextButton(onClick = onBack) { Text("Kembali") }
                },
                actions = { TextButton(onClick = viewModel::loadRequests) { Text("Muat ulang") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Diterima (${received.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Dikirim (${sent.size})") })
            }

            when {
                state.isLoading && state.items.isEmpty() -> Box(
                    Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                shown.isEmpty() -> Box(
                    Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (selectedTab == 0) "Belum ada permintaan masuk"
                        else "Kamu belum mengirim permintaan",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.request.id }) { item ->
                        ExchangeRequestCard(
                            item = item,
                            isReceiver = item.request.receiverId == uid,
                            onClick = { onOpenDetail(item.request.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExchangeRequestCard(
    item: ExchangeRequestItem,
    isReceiver: Boolean,
    onClick: () -> Unit
) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.offerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(item.request.status)
            }
            Text(
                if (isReceiver) "Dari: ${item.requesterName}" else "Kepada: ${item.receiverName}",
                style = MaterialTheme.typography.bodyMedium
            )
            item.request.message?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val (label, color) = when (status) {
        ExchangeStatus.PENDING -> "Menunggu" to MaterialTheme.colorScheme.secondaryContainer
        ExchangeStatus.APPROVED -> "Disetujui" to MaterialTheme.colorScheme.primaryContainer
        ExchangeStatus.REJECTED -> "Ditolak" to MaterialTheme.colorScheme.errorContainer
        else -> "Dibatalkan" to MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(color = color, shape = RoundedCornerShape(50)) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

// ---------------------------------------------------------------------------
// 2. HALAMAN DETAIL + 3. KONFIRMASI TINDAKAN (dialog)
// ---------------------------------------------------------------------------
private enum class PendingAction(val title: String, val confirmText: String) {
    APPROVE("Setujui permintaan?", "Setujui"),
    REJECT("Tolak permintaan?", "Tolak"),
    CANCEL("Batalkan permintaan?", "Batalkan")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeRequestDetailScreen(
    requestId: Long,
    viewModel: ExchangeRequestViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingAction by remember { mutableStateOf<PendingAction?>(null) }
    val uid = viewModel.currentUserId
    val item = state.items.firstOrNull { it.request.id == requestId }

    LaunchedEffect(state.infoMessage, state.errorMessage) {
        val msg = state.infoMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Permintaan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (item == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.isLoading) CircularProgressIndicator()
                else Text("Permintaan tidak ditemukan")
            }
            return@Scaffold
        }

        val r = item.request
        val isReceiver = r.receiverId == uid
        val isRequester = r.requesterId == uid
        val isPending = r.status == ExchangeStatus.PENDING

        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(item.offerTitle, style = MaterialTheme.typography.headlineSmall)
            StatusChip(r.status)
            DetailRow("Pemohon", item.requesterName)
            DetailRow("Pemilik penawaran", item.receiverName)
            DetailRow("Pesan", r.message?.takeIf { it.isNotBlank() } ?: "-")
            r.createdAt?.let { DetailRow("Dikirim", it.take(10)) }

            Box(Modifier.weight(1f))

            // Aturan peran: penerima -> setujui/tolak, pemohon -> batalkan, hanya saat pending.
            if (isPending && isReceiver) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { pendingAction = PendingAction.APPROVE },
                        enabled = !state.isActionRunning,
                        modifier = Modifier.weight(1f)
                    ) { Text("Setujui") }
                    OutlinedButton(
                        onClick = { pendingAction = PendingAction.REJECT },
                        enabled = !state.isActionRunning,
                        modifier = Modifier.weight(1f)
                    ) { Text("Tolak") }
                }
            }
            if (isPending && isRequester) {
                OutlinedButton(
                    onClick = { pendingAction = PendingAction.CANCEL },
                    enabled = !state.isActionRunning,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Batalkan permintaan") }
            }
        }
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text(action.title) },
            text = { Text("Tindakan ini tidak dapat diurungkan.") },
            confirmButton = {
                TextButton(onClick = {
                    when (action) {
                        PendingAction.APPROVE -> viewModel.approve(requestId)
                        PendingAction.REJECT -> viewModel.reject(requestId)
                        PendingAction.CANCEL -> viewModel.cancel(requestId)
                    }
                    pendingAction = null
                }) { Text(action.confirmText) }
            },
            dismissButton = { TextButton(onClick = { pendingAction = null }) { Text("Kembali") } }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

// ---------------------------------------------------------------------------
// 4. DIALOG KIRIM PERMINTAAN (dipakai di halaman detail penawaran milik Fairuz)
// ---------------------------------------------------------------------------
@Composable
fun SendExchangeRequestDialog(
    offerTitle: String,
    onDismiss: () -> Unit,
    onSend: (message: String) -> Unit
) {
    var message by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajukan pertukaran") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(offerTitle, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Pesan (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSend(message); onDismiss() }) { Text("Kirim") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
