package com.tendulkargd.gallerycleaner

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.ContentValues
import android.content.IntentSender
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.text.DateFormat
import java.util.Date

private val Ink = Color(0xFF101426)
private val Panel = Color(0xFF1B2340)
private val Violet = Color(0xFF9B8CFF)
private val Mint = Color(0xFF8FE0C0)

data class MediaEntry(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val isVideo: Boolean,
)

data class PersonDraft(
    val id: Int,
    val name: String,
    val references: List<Uri>,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GalleryCleanerApp() }
    }
}

@Composable
private fun GalleryCleanerApp() {
    val context = LocalContext.current
    val activity = context as Activity
    var selectedTab by remember { mutableStateOf(0) }
    var media by remember { mutableStateOf<List<MediaEntry>>(emptyList()) }
    val selected = remember { mutableStateListOf<Uri>() }
    var scanning by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Your photos stay on this device.") }
    var people by remember { mutableStateOf<List<PersonDraft>>(emptyList()) }
    var nextPersonId by remember { mutableStateOf(1) }

    val permissions = remember {
        if (Build.VERSION.SDK_INT >= 34) arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        ) else if (Build.VERSION.SDK_INT >= 33) arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
        ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    fun hasMediaPermission(): Boolean = permissions.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    fun scanGallery() {
        scanning = true
        val found = mutableListOf<MediaEntry>()
        val resolver = context.contentResolver
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
        )
        val collections = listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI to false,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI to true,
        )
        for ((collection, isVideo) in collections) {
            try {
                resolver.query(
                    collection, projection, null, null,
                    "${MediaStore.MediaColumns.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idColumn)
                        val uri = ContentUris.withAppendedId(collection, id)
                        found += MediaEntry(
                            uri = uri,
                            name = cursor.getString(nameColumn) ?: "Untitled media",
                            sizeBytes = cursor.getLong(sizeColumn).coerceAtLeast(0),
                            isVideo = isVideo,
                        )
                    }
                }
            } catch (_: SecurityException) {
                // Android 14+ may grant access only to user-selected media.
            }
        }
        media = found.sortedByDescending { it.sizeBytes }
        selected.clear()
        scanning = false
        message = "Found ${media.size} photos and videos you can review."
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) scanGallery()
        else message = "Media access was not granted. You can still use the reference-photo picker."
    }

    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            message = "Android confirmed the deletion."
            if (hasMediaPermission()) scanGallery()
        } else {
            message = "Deletion cancelled. Your selected items were kept."
        }
        selected.clear()
    }

    fun requestDelete() {
        val targets = media.filter { it.uri in selected }.map { it.uri }
        if (targets.isEmpty()) return
        if (Build.VERSION.SDK_INT >= 30) {
            val request = MediaStore.createDeleteRequest(context.contentResolver, targets)
            deleteLauncher.launch(IntentSenderRequest.Builder(request.intentSender).build())
        } else {
            message = "This Android version needs its system recovery confirmation flow. No files were deleted."
        }
    }

    val referencePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val person = PersonDraft(nextPersonId, "Person $nextPersonId", uris)
            people = people + person
            nextPersonId += 1
            message = "${uris.size} reference photo(s) added for ${person.name}. Identity matching is not connected yet."
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            secondary = Mint,
            background = Ink,
            surface = Panel,
            onPrimary = Ink,
            onBackground = Color(0xFFF4F3FF),
            onSurface = Color(0xFFF4F3FF),
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null) },
                        label = { Text("Clean") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.People, contentDescription = null) },
                        label = { Text("People") },
                    )
                }
            },
        ) { padding ->
            when (selectedTab) {
                0 -> GalleryScreen(
                    modifier = Modifier.padding(padding),
                    media = media,
                    selected = selected,
                    scanning = scanning,
                    message = message,
                    onScan = {
                        if (hasMediaPermission()) scanGallery()
                        else permissionLauncher.launch(permissions)
                    },
                    onToggle = { uri ->
                        if (uri in selected) selected.remove(uri) else selected.add(uri)
                    },
                    onDelete = ::requestDelete,
                )
                else -> PeopleScreen(
                    modifier = Modifier.padding(padding),
                    people = people,
                    message = message,
                    onAdd = {
                        referencePicker.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun GalleryScreen(
    modifier: Modifier,
    media: List<MediaEntry>,
    selected: List<Uri>,
    scanning: Boolean,
    message: String,
    onScan: () -> Unit,
    onToggle: (Uri) -> Unit,
    onDelete: () -> Unit,
) {
    val totalBytes = media.sumOf { it.sizeBytes }
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Gallery Cleaner", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("A calmer, safer way to make room.", color = Color(0xFFB8BED8))
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR LIBRARY", color = Violet, style = MaterialTheme.typography.labelLarge)
                Text("${media.size} items", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Listed size: ${formatBytes(totalBytes)}", color = Color(0xFFB8BED8))
                Text("This is the size of scanned media, not total phone storage.", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8BED8))
                Button(onClick = onScan, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Collections, contentDescription = null)
                    Text(if (scanning) "Scanning…" else "Scan gallery")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Review media", style = MaterialTheme.typography.titleLarge)
            Text("${selected.size} selected", color = Violet)
        }
        if (media.isEmpty()) {
            Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = Violet, modifier = Modifier.size(30.dp))
                    Text("Your gallery is ready to scan", fontWeight = FontWeight.SemiBold)
                    Text("Gallery Cleaner only lists media you allow it to access.", color = Color(0xFFB8BED8))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(media, key = { it.uri.toString() }) { entry ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = entry.uri in selected, onCheckedChange = { onToggle(entry.uri) })
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, maxLines = 1, fontWeight = FontWeight.Medium)
                                Text(if (entry.isVideo) "Video • ${formatBytes(entry.sizeBytes)}" else "Photo • ${formatBytes(entry.sizeBytes)}", color = Color(0xFFB8BED8), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        Text(message, color = Color(0xFFB8BED8), style = MaterialTheme.typography.bodySmall)
        Button(onClick = onDelete, enabled = selected.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
            Text("Delete selected with Android confirmation")
        }
    }
}

@Composable
private fun PeopleScreen(
    modifier: Modifier,
    people: List<PersonDraft>,
    message: String,
    onAdd: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("People Finder", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Gather photos of the people who matter.", color = Color(0xFFB8BED8))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.People, tint = Violet, modifier = Modifier.size(34.dp), contentDescription = null)
                Text("Create a person profile", style = MaterialTheme.typography.titleLarge)
                Text("Choose several clear reference pictures. They stay on this device; no upload is performed by this app.", color = Color(0xFFB8BED8))
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Choose reference photos") }
            }
        }
        Text("Your people", style = MaterialTheme.typography.titleLarge)
        if (people.isEmpty()) {
            Text("No reference profiles yet.", color = Color(0xFFB8BED8))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(people, key = { it.id }) { person ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.People, tint = Mint, contentDescription = null)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(person.name, fontWeight = FontWeight.SemiBold)
                                Text("${person.references.size} reference photo(s)", color = Color(0xFFB8BED8), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            "Next stage: on-device face detection and identity matching. Reference selection works now; matching and album organization are not yet implemented.",
            color = Color(0xFFB8BED8),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(message, color = Violet, style = MaterialTheme.typography.bodySmall)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "${bytes} B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    return String.format("%.2f GB", mb / 1024.0)
}
