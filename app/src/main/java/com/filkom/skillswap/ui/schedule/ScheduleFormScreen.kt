
package com.filkom.skillswap.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.model.Schedule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleFormScreen(
    viewModel: ScheduleViewModel,
    onBack: () -> Unit
) {
    // Mengambil state dari ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // State form
    var selectedRequestId by remember {
        mutableStateOf<Long?>(null)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var scheduledAt by remember {
        mutableStateOf("")
    }

    var duration by remember {
        mutableStateOf("60")
    }

    var meetingLocation by remember {
        mutableStateOf("")
    }

    var notes by remember {
        mutableStateOf("")
    }

    var validationMessage by remember {
        mutableStateOf<String?>(null)
    }

    // Mengambil Exchange Request yang approved
    LaunchedEffect(Unit) {
        viewModel.loadApprovedExchangeRequests()
    }

    // Tampilan form
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            text = "Tambah Jadwal",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Pilih Exchange Request",
            style = MaterialTheme.typography.titleMedium
        )

        // Dropdown Exchange Request
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                expanded = !expanded
            }
        ) {

            OutlinedTextField(
                value = selectedRequestId?.let {
                    "Exchange #$it"
                } ?: "",
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Exchange Request")
                },
                placeholder = {
                    Text("Pilih Exchange Request")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                uiState.approvedRequests.forEach { request ->

                    DropdownMenuItem(
                        text = {
                            Text("Exchange #${request.id}")
                        },
                        onClick = {
                            selectedRequestId = request.id
                            expanded = false
                        }
                    )
                }
            }
        }

        if (
            uiState.approvedRequests.isEmpty() &&
            !uiState.isLoading
        ) {
            Text(
                text = "Belum ada Exchange Request berstatus approved.",
                color = MaterialTheme.colorScheme.error
            )
        }

        // Input tanggal dan waktu
        OutlinedTextField(
            value = scheduledAt,
            onValueChange = {
                scheduledAt = it
            },
            label = {
                Text("Tanggal dan Waktu")
            },
            placeholder = {
                Text("2026-11-30T14:00:00+07:00")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input durasi
        OutlinedTextField(
            value = duration,
            onValueChange = {
                duration = it
            },
            label = {
                Text("Durasi (menit)")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input lokasi
        OutlinedTextField(
            value = meetingLocation,
            onValueChange = {
                meetingLocation = it
            },
            label = {
                Text("Lokasi Pertemuan")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Input catatan
        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
            },
            label = {
                Text("Catatan (opsional)")
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Pesan validasi
        if (!validationMessage.isNullOrBlank()) {
            Text(
                text = validationMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        // Pesan error dari ViewModel
        if (!uiState.errorMessage.isNullOrBlank()) {
            Text(
                text = uiState.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        // Tombol simpan
        Button(
            onClick = {
                val requestId = selectedRequestId
                val durationValue = duration.toIntOrNull()

                validationMessage = when {
                    requestId == null ->
                        "Pilih Exchange Request terlebih dahulu."

                    scheduledAt.isBlank() ->
                        "Tanggal dan waktu harus diisi."

                    durationValue == null || durationValue <= 0 ->
                        "Durasi harus berupa angka lebih dari 0."

                    meetingLocation.isBlank() ->
                        "Lokasi pertemuan harus diisi."

                    else -> null
                }

                if (validationMessage == null) {
                    viewModel.createSchedule(
                        Schedule(
                            exchangeRequestId = requestId!!,
                            scheduledAt = scheduledAt,
                            durationMinutes = durationValue!!,
                            meetingLocation = meetingLocation,
                            notes = notes.ifBlank {
                                null
                            }
                        )
                    )
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan Jadwal")
        }

        // Tombol kembali
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }

        // Pesan berhasil
        if (!uiState.successMessage.isNullOrBlank()) {
            Text(
                text = uiState.successMessage ?: "",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
