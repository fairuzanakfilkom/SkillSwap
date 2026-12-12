
@file:OptIn(ExperimentalMaterial3Api::class)

package com.filkom.skillswap.ui.learning_session

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus
import com.filkom.skillswap.ui.learning_session.components.StatusBadge
import com.filkom.skillswap.ui.learning_session.components.statusColors

@Composable
fun LearningSessionDetailScreen(
    sessionId: Long,
    viewModel: LearningSessionViewModel,
    onBack: () -> Unit,
    onReviewClick: (LearningSession) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    val session = state.selected?.takeIf { it.id == sessionId }

    var materials by remember(session?.learningMaterials) {
        mutableStateOf(session?.learningMaterials.orEmpty())
    }

    var confirmCancel by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    LaunchedEffect(sessionId) {
        viewModel.loadDetail(sessionId)
    }

    LaunchedEffect(state.message, state.error) {
        (state.message ?: state.error)?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessages()
        }
    }

    val actions = if (session == null) {
        emptyList()
    } else {
        session.status.nextOptions().filter {
            session.canChangeTo(it, viewModel.currentUserId)
        }
    }

    Scaffold(
        containerColor = cs.background,
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detail sesi",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cs.background
                )
            )
        },
        bottomBar = {
            if (session != null &&
                session.status == SessionStatus.COMPLETED
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.background)
                        .navigationBarsPadding()
                        .padding(20.dp)
                ) {
                    Button(
                        onClick = {
                            onReviewClick(session)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Beri Review")
                    }
                }
            } else if (session != null && actions.isNotEmpty()) {
                ActionBar(
                    actions = actions,
                    onAction = {
                        viewModel.changeStatus(session, it)
                    },
                    onCancel = {
                        confirmCancel = true
                    }
                )
            }
        }
    ) { padding ->

        if (session == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                Alignment.Center
            ) {
                if (state.error != null) {
                    Text(
                        state.error ?: "",
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    CircularProgressIndicator(
                        Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }

            return@Scaffold
        }

        Column(
            Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column {
                StatusBadge(session.status)

                Spacer(Modifier.height(10.dp))

                Text(
                    session.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )

                session.description
                    ?.takeIf { it.isNotBlank() }
                    ?.let {
                        Spacer(Modifier.height(6.dp))

                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
            }

            if (session.status == SessionStatus.CANCELLED) {
                val c = SessionStatus.CANCELLED.statusColors()

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = c.container
                ) {
                    Text(
                        "Sesi ini dibatalkan dan tidak bisa dijalankan lagi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.content,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }
            } else {
                StatusStepper(session.status)
            }

            InfoCard(session, viewModel.currentUserId)

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Materi belajar",
                    style = MaterialTheme.typography.titleSmall
                )

                OutlinedTextField(
                    value = materials,
                    onValueChange = {
                        materials = it
                    },
                    placeholder = {
                        Text(
                            "Tautan, ringkasan materi, atau hal yang perlu disiapkan"
                        )
                    },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = cs.surface,
                        unfocusedContainerColor = cs.surface,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedVisibility(
                    materials != session.learningMaterials.orEmpty()
                ) {
                    FilledTonalButton(
                        onClick = {
                            viewModel.saveMaterials(session, materials)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan materi")
                    }
                }
            }

            if (
                actions.isEmpty() &&
                session.status != SessionStatus.CANCELLED &&
                session.status != SessionStatus.COMPLETED
            ) {
                Text(
                    "Status sesi ini hanya bisa diubah oleh pengajar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        if (confirmCancel) {
            AlertDialog(
                onDismissRequest = {
                    confirmCancel = false
                },
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text("Batalkan sesi ini?")
                },
                text = {
                    Text("Sesi yang dibatalkan tidak bisa dibuka kembali.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            confirmCancel = false
                            viewModel.changeStatus(
                                session,
                                SessionStatus.CANCELLED
                            )
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = cs.error
                        )
                    ) {
                        Text("Batalkan sesi")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            confirmCancel = false
                        }
                    ) {
                        Text("Kembali")
                    }
                }
            )
        }
    }
}

@Composable
private fun StatusStepper(current: SessionStatus) {
    val cs = MaterialTheme.colorScheme
    val labels = listOf("Terjadwal", "Berlangsung", "Selesai")

    val idx = when (current) {
        SessionStatus.SCHEDULED -> 0
        SessionStatus.ONGOING -> 1
        else -> 2
    }

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        labels.forEachIndexed { i, label ->
            val reached = i <= idx

            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    i == 0 -> Color.Transparent
                                    reached -> cs.primary
                                    else -> cs.outlineVariant
                                }
                            )
                    )

                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (reached) cs.primary else cs.background
                            )
                            .border(
                                2.dp,
                                if (reached) cs.primary else cs.outline,
                                CircleShape
                            )
                    )

                    Box(
                        Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    i == labels.lastIndex -> Color.Transparent
                                    i < idx -> cs.primary
                                    else -> cs.outlineVariant
                                }
                            )
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (reached) {
                        cs.onSurface
                    } else {
                        cs.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoCard(
    session: LearningSession,
    userId: String
) {
    val cs = MaterialTheme.colorScheme

    val rows = buildList {
        add("Tanggal" to SessionFormat.fullDate(session.scheduledAt))
        add("Waktu" to SessionFormat.time(session.scheduledAt))

        session.durationMinutes?.let {
            add("Durasi" to "$it menit")
        }

        session.meetingLocation
            ?.takeIf { it.isNotBlank() }
            ?.let {
                add("Lokasi" to it)
            }

        add("Peran kamu" to session.roleOf(userId))

        session.startedAt?.let {
            add("Dimulai" to SessionFormat.dateTime(it))
        }

        session.completedAt?.let {
            add("Selesai" to SessionFormat.dateTime(it))
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainerHigh
    ) {
        Column(
            Modifier.padding(horizontal = 16.dp)
        ) {
            rows.forEachIndexed { i, (label, value) ->
                if (i > 0) {
                    HorizontalDivider(color = cs.outlineVariant)
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )

                    Spacer(Modifier.width(16.dp))

                    Text(
                        value,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionBar(
    actions: List<SessionStatus>,
    onAction: (SessionStatus) -> Unit,
    onCancel: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    val primary = actions.firstOrNull {
        it != SessionStatus.CANCELLED
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(cs.background)
    ) {
        HorizontalDivider(color = cs.outlineVariant)

        Column(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (primary != null) {
                Button(
                    onClick = {
                        onAction(primary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        if (primary == SessionStatus.ONGOING) {
                            "Mulai sesi"
                        } else {
                            "Selesaikan sesi"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (SessionStatus.CANCELLED in actions) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = cs.error
                    )
                ) {
                    Text("Batalkan sesi")
                }
            }
        }
    }
}
