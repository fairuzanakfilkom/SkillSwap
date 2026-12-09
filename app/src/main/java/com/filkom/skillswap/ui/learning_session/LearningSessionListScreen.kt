@file:OptIn(ExperimentalMaterial3Api::class)

package com.filkom.skillswap.ui.learning_session

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus
import com.filkom.skillswap.ui.learning_session.components.StatusBadge

@Composable
fun LearningSessionListScreen(
    viewModel: LearningSessionViewModel,
    onSessionClick: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val waiting = state.sessions.count { it.status == SessionStatus.SCHEDULED || it.status == SessionStatus.ONGOING }

    // Error saat refresh (data lama masih tampil) cukup lewat snackbar
    LaunchedEffect(state.error) {
        if (state.error != null && state.sessions.isNotEmpty()) {
            snackbar.showSnackbar(state.error ?: "")
            viewModel.consumeMessages()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 14.dp)) {
                Text("Sesi belajar", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        state.sessions.isEmpty() -> "Belum ada sesi"
                        waiting > 0 -> "$waiting sesi menunggu kamu"
                        else -> "Semua sesi sudah selesai"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FilterRow(selected = state.filter, onSelect = viewModel::setFilter)
            Spacer(Modifier.height(12.dp))

            PullToRefreshBox(
                isRefreshing = state.isLoading && state.sessions.isNotEmpty(),
                onRefresh = { viewModel.loadSessions() },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    state.isLoading && state.sessions.isEmpty() ->
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.5.dp)
                        }
                    state.error != null && state.sessions.isEmpty() ->
                        ErrorState(state.error ?: "", onRetry = { viewModel.loadSessions() })
                    state.visibleSessions.isEmpty() -> EmptyState(state.filter)
                    else -> SessionList(
                        sessions = state.visibleSessions,
                        grouped = state.filter == null,
                        userId = viewModel.currentUserId,
                        onClick = onSessionClick
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterRow(selected: SessionStatus?, onSelect: (SessionStatus?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { FilterPill("Semua", selected == null) { onSelect(null) } }
        items(SessionStatus.values().toList()) { s ->
            FilterPill(s.label, selected == s) { onSelect(s) }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) cs.primary else Color.Transparent,
        contentColor = if (selected) cs.onPrimary else cs.onSurface,
        border = if (selected) null else BorderStroke(1.dp, cs.outline)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SessionList(
    sessions: List<LearningSession>,
    grouped: Boolean,
    userId: String,
    onClick: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!grouped) {
            items(sessions, key = { it.id }) { SessionCard(it, userId) { onClick(it.id) } }
            return@LazyColumn
        }
        val groups = listOf(
            "Sedang berlangsung" to sessions.filter { it.status == SessionStatus.ONGOING },
            "Akan datang" to sessions.filter { it.status == SessionStatus.SCHEDULED },
            "Riwayat" to sessions
                .filter { it.status == SessionStatus.COMPLETED || it.status == SessionStatus.CANCELLED }
                .sortedByDescending { it.scheduledAt }
        )
        groups.forEach { (title, items) ->
            if (items.isNotEmpty()) {
                item(key = "header_$title") {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                }
                items(items, key = { it.id }) { SessionCard(it, userId) { onClick(it.id) } }
            }
        }
    }
}

@Composable
private fun SessionCard(session: LearningSession, userId: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ongoing = session.status == SessionStatus.ONGOING
    val finished = session.status == SessionStatus.COMPLETED || session.status == SessionStatus.CANCELLED

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (ongoing) cs.primaryContainer else cs.surfaceContainerHigh,
        border = if (ongoing) BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f)) else null
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            DateBlock(session.scheduledAt, muted = finished)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (finished) cs.onSurfaceVariant else cs.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val role = if (userId == session.teacherId) "Kamu mengajar" else "Kamu belajar"
                Text(
                    "$role, pukul ${SessionFormat.time(session.scheduledAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                StatusBadge(session.status)
            }
        }
    }
}

@Composable
private fun DateBlock(iso: String, muted: Boolean) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .size(width = 56.dp, height = 64.dp)
            .background(if (muted) cs.outlineVariant else cs.primary, RoundedCornerShape(14.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val fg = if (muted) cs.onSurfaceVariant else cs.onPrimary
        Text(SessionFormat.day(iso), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = fg)
        Text(SessionFormat.monthShort(iso), style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
private fun EmptyState(filter: SessionStatus?) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (filter == null) "Belum ada sesi" else "Tidak ada sesi ${filter.label.lowercase()}",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (filter == null) "Sesi muncul di sini setelah permintaan pertukaran disetujui dan dijadwalkan."
            else "Pilih filter lain untuk melihat sesi yang lain.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sesi tidak bisa dimuat", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(12.dp)) { Text("Muat ulang") }
    }
}
