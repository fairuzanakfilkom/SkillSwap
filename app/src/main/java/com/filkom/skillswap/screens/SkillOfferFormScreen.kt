
package com.filkom.skillswap.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.filkom.skillswap.model.SkillOffer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillOfferFormScreen(
    isLoading: Boolean,
    errorMessage: String?,
    initialOffer: SkillOffer? = null,
    onBackClick: () -> Unit,
    onSaveClick: (String, String, String, String) -> Unit
) {
    var title by remember(initialOffer?.id) {
        mutableStateOf(initialOffer?.title ?: "")
    }

    var description by remember(initialOffer?.id) {
        mutableStateOf(initialOffer?.description ?: "")
    }

    var skillLevel by remember(initialOffer?.id) {
        mutableStateOf(initialOffer?.skillLevel ?: "beginner")
    }

    var offerType by remember(initialOffer?.id) {
        mutableStateOf(initialOffer?.offerType ?: "teach")
    }

    var levelExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (initialOffer == null)
                            "Buat Penawaran Skill"
                        else
                            "Edit Penawaran Skill"
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                if (initialOffer == null)
                    "Bagikan keterampilan yang kamu kuasai!"
                else
                    "Perbarui informasi keterampilanmu."
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul keterampilan") },
                placeholder = { Text("Contoh: Desain UI/UX") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi") },
                placeholder = {
                    Text("Jelaskan keterampilan yang ditawarkan...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            ExposedDropdownMenuBox(
                expanded = levelExpanded,
                onExpandedChange = {
                    levelExpanded = !levelExpanded
                }
            ) {
                OutlinedTextField(
                    value = when (skillLevel) {
                        "beginner" -> "Pemula"
                        "intermediate" -> "Menengah"
                        "advanced" -> "Mahir"
                        else -> skillLevel
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Level kemampuan") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = levelExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = levelExpanded,
                    onDismissRequest = {
                        levelExpanded = false
                    }
                ) {
                    listOf(
                        "beginner" to "Pemula",
                        "intermediate" to "Menengah",
                        "advanced" to "Mahir"
                    ).forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                skillLevel = value
                                levelExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = {
                    typeExpanded = !typeExpanded
                }
            ) {
                OutlinedTextField(
                    value = when (offerType) {
                        "teach" -> "Mengajar"
                        "exchange" -> "Bertukar Skill"
                        else -> offerType
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipe penawaran") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = typeExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = {
                        typeExpanded = false
                    }
                ) {
                    listOf(
                        "teach" to "Mengajar",
                        "exchange" to "Bertukar Skill"
                    ).forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                offerType = value
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = "Gagal menyimpan: $errorMessage"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onSaveClick(
                        title,
                        description,
                        skillLevel,
                        offerType
                    )
                },
                enabled = !isLoading &&
                        title.isNotBlank() &&
                        description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        isLoading -> "Menyimpan..."
                        initialOffer == null -> "Simpan Penawaran"
                        else -> "Simpan Perubahan"
                    }
                )
            }
        }
    }
}
