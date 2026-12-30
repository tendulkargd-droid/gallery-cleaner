package com.tendulkargd.gallerycleaner.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * First-pass People Finder screen.
 *
 * The host screen should connect the callbacks to Android Photo Picker,
 * a local scan use case, and an approval-gated MediaStore organizer.
 * No scanning or file operations are performed by this UI component.
 */
@Composable
fun PeopleFinderScreen(
    state: PeopleFinderUiState,
    onAddPerson: () -> Unit,
    onAddReferencePhotos: (personId: String) -> Unit,
    onStartScan: () -> Unit,
    onOpenMatches: (personId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("People Finder", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Find photos of the people who matter, then organize them into albums.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Private by design", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Reference photos and matching are intended to stay on this device. " +
                            "You review every result before it is organized.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = onAddPerson,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (state.people.isEmpty()) "Add a person" else "Add another person")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Your people", style = MaterialTheme.typography.titleLarge)
                Text("${state.people.size} profiles", style = MaterialTheme.typography.labelMedium)
            }

            if (state.people.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("No people added yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Add one or more clear reference photos to create your first person profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.people, key = { it.id }) { person ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(person.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${person.referenceCount} reference photos • ${person.matchedPhotoCount} possible matches",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onAddReferencePhotos(person.id) }) {
                                        Text("Add references")
                                    }
                                    OutlinedButton(onClick = { onOpenMatches(person.id) }) {
                                        Text("Review matches")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.statusMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }

            state.scanProgress?.let {
                Text("Scan progress: ${(it.coerceIn(0f, 1f) * 100).toInt()}%")
            }

            Button(
                onClick = onStartScan,
                enabled = state.people.isNotEmpty() && !state.isScanning,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.isScanning) "Scanning…" else "Scan my gallery")
            }

            Text(
                "Nothing is moved or deleted until you review and approve the results.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
