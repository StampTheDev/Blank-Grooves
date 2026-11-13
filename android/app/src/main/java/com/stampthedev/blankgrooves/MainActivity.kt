/* AI Usage Statement
*AI statements for other portions of this project are available in their sections*

The majority of the code for this app was generated with assistance from AI, and all the code
was monitored by AI for mistakes, improvements, and suggestions. However, this was entirely
under my supervision and direction. The AI took no major steps that were not approved by me,
though it did propose certain ideas that made it into the final design.
I always read through the AI's code before launching the app, which helped me understand what the
code was doing and predict errors before they occurred.
This would've been very difficult to do without AI, as someone with only hours of Kotlin experience
and no frontend experience with the language. However, I was quickly able to liken it to React concepts,
and that made co-development much easier to understand.
My AI use was entirely with ChatGPT (GPT-6)

After completing a rough FastAPI file (details in file), I drafted several rough sketches of what I wanted the UI to
look like. I fed these digital sketches into ChatGPT, and it walked me through how to translate those designs into code. I had
to steer it in the right direction and adjust poor design choices, but the AI was very effective in implementing my design.
It also helped me hook up the first few endpoints, which made the rest quite intuitive. After the first few routes in BlankGroovesAPI.kt,
I was largely able to implement the rest.
Using those two sketches to make one functional page, we incrementally added features. Since this was a setup I was already familiar
with, the operations I wanted to have were already pretty clear. I also knew certain features I wanted, such as being able to scan the
NFC records from your phone. Other features, such as handling the built-in "Back" action on phones, were added at my discretion.
First, we implemented the basic CRUD functionalities, and then added accessory features (such as swap) and polish, and the collection
report came at the end once I knew what I was doing, where I walked it through the filters I wanted and the rough layout.

Between features, I always re-launched the app on my phone to test the features to ensure that they worked well and the UI
was in a pleasant state. I also always checked the database to verify the proper state.
I always tested manually, and the only AI assistance with testing was by helping me identify error codes and causes from error messages

ChatGPT also definitely helped me out with some technical issues. Most prominently, USB forwarding to my Pixel 8 device.
Given my laptop's lower specs, running an emulator on my laptop caused frequent freezes and even one crash, so using my
actual phone was an obvious solution. However, it disrupted the connection to my endpoints in FastAPI. ChatGPT walked me through
how to set it up so that my phone could actually connect to the endpoints and the database.

Given the complexity (evidenced by the number of imports, most new features required several new imports) of the project,
using ChatGPT made development exponentially easier while still allowing me to build a quality product - a product that
I will actually use in my real life and may continue development into a real commercial product.
For development up to CS 348 Project Phase 2, I estimate the frontend (and its associated difficulties) took 18 hours to finish.
*/

package com.stampthedev.blankgrooves

import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.RangeSlider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

import com.stampthedev.blankgrooves.ui.theme.BlankGroovesTheme

import java.time.Instant
import java.time.temporal.ChronoUnit
import java.security.MessageDigest
import java.util.Locale

import kotlin.math.roundToInt
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var scannedUid by mutableStateOf<String?>(null)
    private val nfcAdapter by lazy {
        NfcAdapter.getDefaultAdapter(this)
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableReaderMode(this, { tag ->
                val uid = tag.id.joinToString("") {
                    "%02X".format(it.toInt() and 0xFF)
                }
                runOnUiThread {
                    scannedUid = uid
                }
            },
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK, null
        )
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlankGroovesTheme(darkTheme = true) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RecordsScreen(
                        modifier = Modifier.padding(innerPadding),
                        scannedUid = scannedUid,
                        onStartRegistration = { scannedUid = null }
                    )
                }
            }
        }
    }
}

fun getDiscColor(name: String?): Color {
    return when (name) {
        "Black" -> Color.Black
        "White" -> Color.White
        "Red" -> Color.Red
        "Orange" -> Color(0xFFFF9800)
        "Yellow" -> Color.Yellow
        "Green" -> Color.Green
        "Blue" -> Color.Blue
        "Purple" -> Color(0xFF9C27B0)
        "Pink" -> Color(0xFFE91E63)
        "Brown" -> Color(0xFF795548)
        else -> Color.Gray
    }
}

fun parseDuration(input: String): Int? {
    val parts = input.split(":")
    if (parts.size != 2) return null

    val minutes = parts[0].toIntOrNull() ?: return null
    val seconds = parts[1].toIntOrNull() ?: return null
    if (minutes < 0 || seconds !in 0..59) return null

    val totalMilliseconds = (minutes.toLong() * 60 + seconds) * 1000
    if (totalMilliseconds == 0L || totalMilliseconds > Int.MAX_VALUE) {
        return null
    }
    return totalMilliseconds.toInt()
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

fun generateManualTrackId(
    title: String,
    artist: String,
    durationMs: Int
): String {
    val normalizedTitle = title.trim().lowercase(Locale.ROOT)
    val normalizedArtist = artist.trim().lowercase(Locale.ROOT)
    val metadata = listOf(
        normalizedTitle,
        normalizedArtist,
        durationMs.toString()
    ).joinToString("\u0000")
    val hash = MessageDigest.getInstance("SHA-256")
        .digest(metadata.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    return "MAN${hash.take(19)}"
}

@Composable
fun CollectionGraphic() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-35).dp, y = (-8).dp)
                .size(115.dp)
                .background(Color.DarkGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(Color(0xFF527DAA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.White, CircleShape)
                )
            }
        }

        Box(
            modifier = Modifier
                .offset(x = 35.dp, y = 8.dp)
                .size(115.dp)
                .background(Color.DarkGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(55.dp)
                    .background(Color(0xFFD38B52), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.White, CircleShape)
                )
            }
        }
    }
}

@Composable
fun RecordsScreen(
    modifier: Modifier = Modifier,
    scannedUid: String? = null,
    onStartRegistration: () -> Unit = {}
) {
    var selectedRecord by remember { mutableStateOf<Record?>(null) }
    var showCollectionReport by remember { mutableStateOf(false) }
    val records = remember { mutableStateListOf<Record>() }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableStateOf(0) }
    var showRegisterDialog by remember { mutableStateOf(false) }
    var newRecordName by remember { mutableStateOf("") }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renamedRecordName by remember { mutableStateOf("") }
    var isRenaming by remember { mutableStateOf(false) }
    var renameError by remember { mutableStateOf<String?>(null) }
    var isRegistering by remember { mutableStateOf(false) }
    var registrationError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var showAddSongDialog by remember { mutableStateOf(false) }
    var newSongTitle by remember { mutableStateOf("") }
    var newSongArtist by remember { mutableStateOf("") }
    var newSongDuration by remember { mutableStateOf("") }
    var isAddingSong by remember { mutableStateOf(false) }
    var addSongError by remember { mutableStateOf<String?>(null) }
    var songRefreshKey by remember { mutableStateOf(0) }
    var isSwapMode by remember { mutableStateOf(false) }
    val selectedSwapIds = remember { mutableStateListOf<String>() }
    var showSwapDialog by remember { mutableStateOf(false) }
    var isSwapping by remember { mutableStateOf(false) }
    var swapError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    BackHandler(
        enabled = showCollectionReport || selectedRecord != null
    ) {
        if (showCollectionReport) {
            showCollectionReport = false
        }
        selectedRecord = null
    }

    LaunchedEffect(refreshKey) {
        isLoading = true
        try {
            val response = ApiClient.service.getRecords()
            records.clear()
            records.addAll(response)
            errorMessage = null
        } catch (e: Exception) {
            android.util.Log.e("BlankGrooves", "Failed to fetch records", e)
            errorMessage = e.message ?: "Failed to load records."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        AppHeader(
            onRegisterRecord = {
                newRecordName = ""
                registrationError = null
                onStartRegistration()
                showRegisterDialog = true
            },
            onCollectionReport = {
                showCollectionReport = true
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (showCollectionReport) {
            CollectionReportScreen(
                onBack = {
                    showCollectionReport = false
                    selectedRecord = null
                },
                records = records,
                songRefreshKey = songRefreshKey,
                onRenameRecord = { recordId ->
                    records.find { it.record_id == recordId }?.let { record ->
                        selectedRecord = record
                        renamedRecordName = record.name
                        renameError = null
                        showRenameDialog = true
                    }
                },
                onDeleteRecord = { recordId ->
                    records.find { it.record_id == recordId }?.let { record ->
                        selectedRecord = record
                        deleteError = null
                        showDeleteDialog = true
                    }
                },
                onAddSongToRecord = { recordId ->
                    records.find { it.record_id == recordId }?.let { record ->
                        selectedRecord = record
                        newSongTitle = ""
                        newSongArtist = ""
                        newSongDuration = ""
                        addSongError = null
                        showAddSongDialog = true
                    }
                }
            )
        } else if (selectedRecord == null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CollectionGraphic()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Your Collection",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isLoading)
                        "Loading..."
                    else
                        "${records.size} ${if (records.size == 1) "record" else "records"} registered",
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Records",
                    fontWeight = FontWeight.Bold
                )

                if (records.size >= 2 || isSwapMode) {
                    TextButton(
                        onClick = {
                            if (!isSwapMode) {
                                isSwapMode = true
                                selectedSwapIds.clear()
                            } else if (selectedSwapIds.size == 2) {
                                swapError = null
                                showSwapDialog = true
                            } else {
                                isSwapMode = false
                                selectedSwapIds.clear()
                            }
                        }
                    ) {
                        Text(
                            text = when {
                                !isSwapMode -> "Swap"
                                selectedSwapIds.size == 2 -> "Swap (2)"
                                else -> "Cancel"
                            },
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = {
                    if (!isLoading) {
                        refreshKey++
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        isLoading && records.isEmpty() -> {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Loading records...",
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }

                        errorMessage != null && records.isEmpty() -> {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Unable to load records",
                                            color = Color(0xFFFF8080)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Pull down to try again",
                                            color = Color.LightGray,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        records.isEmpty() -> {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text("No records yet")

                                        Text(
                                            text = "Register a disc to get started",
                                            color = Color.LightGray
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            items(records) { record ->
                                RecordRow(
                                    name = record.name,
                                    color = getDiscColor(record.color),
                                    isSwapMode = isSwapMode,
                                    isSelected = record.record_id in selectedSwapIds,
                                    onClick = {
                                        if (isSwapMode) {
                                            if (record.record_id in selectedSwapIds) {
                                                selectedSwapIds.remove(record.record_id)
                                            } else if (selectedSwapIds.size < 2) {
                                                selectedSwapIds.add(record.record_id)
                                            }
                                        } else {
                                            selectedRecord = record
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

        } else {
            val record = selectedRecord!!

            RecordDetailView(
                recordId = record.record_id,
                songRefreshKey = songRefreshKey,
                name = record.name,
                color = getDiscColor(record.color),
                onBack = { selectedRecord = null },
                onRename = {
                    renamedRecordName = record.name
                    renameError = null
                    showRenameDialog = true
                },
                onDelete = {
                    deleteError = null
                    showDeleteDialog = true
                },
                onAddSong = {
                    newSongTitle = ""
                    newSongArtist = ""
                    newSongDuration = ""
                    showAddSongDialog = true
                    addSongError = null
                }
            )
        }
    }
    if (showRegisterDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isRegistering) showRegisterDialog = false
            },
            title = {
                Text("Register Record")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = newRecordName,
                        onValueChange = { newRecordName = it },
                        label = { Text("Record name") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("NFC UID")

                    Text(
                        text = scannedUid ?: "Scan a disc with your phone"
                    )

                    if (registrationError != null) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = registrationError ?: "",
                            color = Color(0xFFFF8080)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scannedUid?.let { uid ->
                            scope.launch {
                                isRegistering = true
                                registrationError = null

                                try {
                                    ApiClient.service.createRecord(
                                        CreateRecordRequest(
                                            name = newRecordName,
                                            nfc_uid = uid
                                        )
                                    )

                                    val updatedRecords = ApiClient.service.getRecords()

                                    records.clear()
                                    records.addAll(updatedRecords)

                                    errorMessage = null
                                    showRegisterDialog = false

                                } catch (e: Exception) {
                                    registrationError = when {
                                        e is retrofit2.HttpException && e.code() == 409 ->
                                            "This record is already registered."

                                        e is retrofit2.HttpException ->
                                            "Registration failed (HTTP ${e.code()})."

                                        else ->
                                            e.message ?: "Registration failed."
                                    }
                                } finally {
                                    isRegistering = false
                                }
                            }
                        }
                    },
                    enabled = !isRegistering &&
                            newRecordName.isNotBlank() &&
                            newRecordName.length <= 100 &&
                            newRecordName == newRecordName.trim() &&
                            scannedUid?.matches(Regex("^[0-9A-F]{14}$")) == true
                ) {
                    Text(if (isRegistering) "Registering..." else "Register")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRegisterDialog = false },
                    enabled = !isRegistering
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isRenaming) showRenameDialog = false
            },
            title = {
                Text("Rename Record")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = renamedRecordName,
                        onValueChange = { renamedRecordName = it },
                        label = { Text("Record name") },
                        singleLine = true
                    )

                    if (renameError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = renameError ?: "",
                            color = Color.Red
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val record = selectedRecord ?: return@TextButton

                        scope.launch {
                            isRenaming = true
                            renameError = null

                            try {
                                ApiClient.service.updateRecord(
                                    recordId = record.record_id,
                                    request = UpdateRecordRequest(
                                        name = renamedRecordName
                                    )
                                )

                                val updatedRecords = ApiClient.service.getRecords()
                                records.clear()
                                records.addAll(updatedRecords)

                                selectedRecord = updatedRecords.find {
                                    it.record_id == record.record_id
                                }

                                showRenameDialog = false
                            } catch (e: Exception) {
                                renameError = e.message ?: "Failed to rename record."
                            } finally {
                                isRenaming = false
                            }
                        }
                    },
                    enabled = !isRenaming &&
                            renamedRecordName.isNotBlank() &&
                            renamedRecordName.length <= 100 &&
                            renamedRecordName == renamedRecordName.trim()
                ) {
                    Text(if (isRenaming) "Saving..." else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRenameDialog = false },
                    enabled = !isRenaming
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) showDeleteDialog = false
            },
            title = {
                Text("Delete Record?")
            },
            text = {
                Column {
                    Text(
                        "Are you sure you want to delete " +
                                "\"${selectedRecord?.name}\" and its associated playlist? " +
                                "This cannot be undone."
                    )

                    if (deleteError != null) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = deleteError ?: "",
                            color = Color.Red
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val record = selectedRecord ?: return@TextButton
                        scope.launch {
                            isDeleting = true
                            deleteError = null
                            try {
                                ApiClient.service.deleteRecord(record.record_id)
                                records.removeAll {
                                    it.record_id == record.record_id
                                }
                                selectedRecord = null
                                showDeleteDialog = false
                            } catch (e: Exception) {
                                deleteError = e.message ?: "Failed to delete record."
                            } finally {
                                isDeleting = false
                            }
                        }
                    },
                    enabled = !isDeleting
                ) {
                    Text(
                        text = if (isDeleting) "Deleting..." else "Delete",
                        color = Color(0xFFFF8080)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !isDeleting
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showAddSongDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isAddingSong) showAddSongDialog = false
            },
            title = { Text("Add Song") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = newSongTitle,
                        onValueChange = { newSongTitle = it },
                        label = { Text("Song title") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newSongArtist,
                        onValueChange = { newSongArtist = it },
                        label = { Text("Artist") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newSongDuration,
                        onValueChange = { newSongDuration = it },
                        label = { Text("Duration (MM:SS)") },
                        placeholder = { Text("3:45") },
                        singleLine = true
                    )
                    if (addSongError != null) {
                        Text(
                            text = addSongError ?: "",
                            color = Color.Red
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val record = selectedRecord ?: return@TextButton
                        val durationMs = parseDuration(newSongDuration)
                            ?: return@TextButton
                        scope.launch {
                            isAddingSong = true
                            addSongError = null

                            try {
                                ApiClient.service.addSong(
                                    recordId = record.record_id,
                                    request = CreateSongRequest(
                                        track_id = generateManualTrackId(newSongTitle, newSongArtist, durationMs),
                                        song_title = newSongTitle.trim(),
                                        artist_name = newSongArtist.trim(),
                                        duration_ms = durationMs
                                    )
                                )
                                songRefreshKey++
                                showAddSongDialog = false
                            } catch (e: Exception) {
                                if (e is retrofit2.HttpException) {
                                    val errorBody = e.response()?.errorBody()?.string()

                                    android.util.Log.e(
                                        "BlankGrooves",
                                        "Add song failed: HTTP ${e.code()}: $errorBody"
                                    )

                                    addSongError = errorBody ?: "HTTP ${e.code()}"
                                } else {
                                    android.util.Log.e("BlankGrooves", "Add song failed", e)
                                    addSongError = e.message ?: "Failed to add song."
                                }

                            } finally {
                                isAddingSong = false
                            }
                        }
                    },
                    enabled = !isAddingSong &&
                            newSongTitle.isNotBlank() &&
                            newSongArtist.isNotBlank() &&
                            parseDuration(newSongDuration) != null
                ) {
                    Text(if (isAddingSong) "Adding..." else "Add")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddSongDialog = false
                    },
                    enabled = !isAddingSong
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showSwapDialog) {
        val firstRecord = records.find {
            it.record_id == selectedSwapIds.getOrNull(0)
        }

        val secondRecord = records.find {
            it.record_id == selectedSwapIds.getOrNull(1)
        }

        AlertDialog(
            onDismissRequest = {
                if (!isSwapping) showSwapDialog = false
            },
            title = {
                Text("Swap Playlists?")
            },
            text = {
                Column {
                    Text(
                        "Exchange the names and playlists of " +
                                "\"${firstRecord?.name}\" and \"${secondRecord?.name}\"?"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (swapError != null) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = swapError ?: "",
                            color = Color(0xFFFF8080)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val firstId = firstRecord?.record_id ?: return@TextButton
                        val secondId = secondRecord?.record_id ?: return@TextButton

                        scope.launch {
                            isSwapping = true
                            swapError = null

                            try {
                                ApiClient.service.swapPlaylists(
                                    SwapPlaylistsRequest(
                                        first_record_id = firstId,
                                        second_record_id = secondId
                                    )
                                )

                                // Refresh the collection
                                val updatedRecords = ApiClient.service.getRecords()
                                records.clear()
                                records.addAll(updatedRecords)

                                // Reset the selection interface
                                selectedSwapIds.clear()
                                isSwapMode = false
                                showSwapDialog = false

                            } catch (e: Exception) {
                                swapError = e.message ?: "Failed to swap playlists."
                            } finally {
                                isSwapping = false
                            }
                        }
                    },
                    enabled = !isSwapping &&
                            firstRecord != null &&
                            secondRecord != null
                ) {
                    Text("Swap")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSwapDialog = false
                        swapError = null
                    },
                    enabled = !isSwapping
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RecordRow(
    name: String,
    color: Color,
    onClick: () -> Unit,
    isSwapMode: Boolean = false,
    isSelected: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) Color(0xFF47566A)
                else Color.DarkGray,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Record color square
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(color, RoundedCornerShape(6.dp))
            )

            // Selection indicator (space reserved in both modes)
            Box(
                modifier = Modifier.size(20.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSwapMode) {
                    Icon(
                        imageVector = if (isSelected)
                            Icons.Filled.CheckCircle
                        else
                            Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isSelected)
                            "Selected"
                        else
                            "Not selected",
                        tint = if (isSelected) Color.White else Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecordDetailView(
    recordId: String,
    songRefreshKey: Int,
    name: String,
    color: Color,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onAddSong: () -> Unit
) {
    val songs = remember(recordId) { mutableStateListOf<RecordSong>() }
    var isLoadingSongs by remember(recordId) { mutableStateOf(true) }
    var songsError by remember(recordId) { mutableStateOf<String?>(null) }
    var isChangingSong by remember { mutableStateOf(false) }
    var songActionError by remember { mutableStateOf<String?>(null) }
    val songScope = rememberCoroutineScope()
    val totalDurationMs = songs.sumOf { it.duration_ms.toLong() }
    val totalMinutes = totalDurationMs / 60_000
    val totalSeconds = (totalDurationMs / 1000) % 60

    LaunchedEffect(recordId, songRefreshKey) {
        isLoadingSongs = true

        try {
            val response = ApiClient.service.getRecordSongs(recordId)

            songs.clear()
            songs.addAll(response)
            songsError = null
        } catch (e: Exception) {
            songsError = e.message ?: "Failed to load songs."
        } finally {
            isLoadingSongs = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "← Back",
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(vertical = 12.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .background(Color.DarkGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color.DarkGray, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = name,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onRename) {
                    Text("Rename")
                }

                TextButton(onClick = onDelete) {
                    Text("Delete", color = Color(0xFFFF8080))
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Playlist",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${songs.size} ${if (songs.size == 1) "song" else "songs"} · " +
                            "$totalMinutes:${totalSeconds.toString().padStart(2, '0')}",
                    color = Color.LightGray
                )
            }

            IconButton(onClick = onAddSong) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add song"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (songActionError != null) {
            Text(
                text = songActionError ?: "",
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoadingSongs && songs.isEmpty()) {
                item {
                    CircularProgressIndicator()
                }
            } else if (songsError != null) {
                item {
                    Text("Error: $songsError")
                }
            } else if (songs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No songs yet")

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Tap + to add your first song",
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(songs) { index, song ->
                    SongRow(
                        title = song.song_title,
                        artist = song.artist_name,
                        duration = formatDuration(song.duration_ms.toLong()),

                        canMoveUp = index > 0 && !isChangingSong,
                        canMoveDown = index < songs.lastIndex && !isChangingSong,

                        onMoveUp = {
                            if (!isChangingSong) {
                                songScope.launch {
                                    isChangingSong = true
                                    songActionError = null

                                    try {
                                        ApiClient.service.moveSong(
                                            recordId,
                                            song.playlist_position,
                                            "up"
                                        )

                                        val updated = ApiClient.service.getRecordSongs(recordId)
                                        songs.clear()
                                        songs.addAll(updated)

                                    } catch (e: Exception) {
                                        songActionError = e.message ?: "Failed to move song."
                                    } finally {
                                        isChangingSong = false
                                    }
                                }
                            }
                        },

                        onMoveDown = {
                            if (!isChangingSong) {
                                songScope.launch {
                                    isChangingSong = true
                                    songActionError = null

                                    try {
                                        ApiClient.service.moveSong(
                                            recordId,
                                            song.playlist_position,
                                            "down"
                                        )

                                        val updated = ApiClient.service.getRecordSongs(recordId)
                                        songs.clear()
                                        songs.addAll(updated)

                                    } catch (e: Exception) {
                                        songActionError = e.message ?: "Failed to move song."
                                    } finally {
                                        isChangingSong = false
                                    }
                                }
                            }
                        },
                        canRemove = !isChangingSong,
                        onRemove = {
                            if (!isChangingSong) {
                                songScope.launch {
                                    isChangingSong = true
                                    songActionError = null

                                    try {
                                        ApiClient.service.removeSong(
                                            recordId,
                                            song.playlist_position
                                        )

                                        val updated = ApiClient.service.getRecordSongs(recordId)
                                        songs.clear()
                                        songs.addAll(updated)

                                    } catch (e: Exception) {
                                        songActionError = e.message ?: "Failed to remove song."
                                    } finally {
                                        isChangingSong = false
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CollectionReportScreen(
    onBack: () -> Unit,
    songRefreshKey: Int,
    records: List<Record>,
    onRenameRecord: (String) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onAddSongToRecord: (String) -> Unit
) {
    var report by remember { mutableStateOf<CollectionReport?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableStateOf(0) }
    var minSongs by remember { mutableStateOf("") }
    var maxSongs by remember { mutableStateOf("") }
    var minDuration by remember { mutableStateOf("") }
    var maxDuration by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf("name_asc") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf<String?>(null) }
    var colorMenuExpanded by remember { mutableStateOf(false) }
    var availableColors by remember { mutableStateOf<List<String>>(emptyList()) }
    var requiredSong by remember { mutableStateOf("") }
    var requiredArtist by remember { mutableStateOf("") }
    var filtersExpanded by remember { mutableStateOf(false) }
    var identityRange by remember { mutableStateOf(0f..8f) }
    var openedReportRecord by remember { mutableStateOf<ReportRecord?>(null) }

    LaunchedEffect(records.size, openedReportRecord?.record_id) {
        val openedId = openedReportRecord?.record_id

        if (openedId != null && records.none { it.record_id == openedId }) {
            openedReportRecord = null
            refreshKey++
        }
    }

    BackHandler(enabled = openedReportRecord != null) {
        openedReportRecord = null
        refreshKey++
    }

    val identityOptions = listOf(
        "Now", "24 Hours", "3 days", "7 days", "30 days",
        "90 days", "180 days", "1 year", "Any time"
    )

    val identityDays = listOf(0L, 1L, 3L, 7L, 30L, 90L, 180L, 365L)

    LaunchedEffect(Unit) {
        try {
            availableColors = ApiClient.service.getReportColors()
        } catch (e: Exception) {
            android.util.Log.e("BlankGrooves", "Failed to load report colors", e)
        }
    }

    LaunchedEffect(refreshKey) {
        isLoading = true
        errorMessage = null

        try {
            val newestIndex = identityRange.start.roundToInt()
            val oldestIndex = identityRange.endInclusive.roundToInt()

            val now = Instant.now()
            val identityAfter = if (oldestIndex == 8) {
                null
            } else {
                now.minus(identityDays[oldestIndex], ChronoUnit.DAYS).toString()
            }

            val identityBefore = if (newestIndex == 0) {
                null
            } else {
                now.minus(identityDays[newestIndex], ChronoUnit.DAYS).toString()
            }

            report = ApiClient.service.getCollectionReport(
                minSongs = minSongs.toIntOrNull(),
                maxSongs = maxSongs.toIntOrNull(),
                minDuration = minDuration.toLongOrNull()?.times(60_000),
                maxDuration = maxDuration.toLongOrNull()?.times(60_000),
                identityAfter = identityAfter,
                identityBefore = identityBefore,
                sort = sortOption,
                color = selectedColor,
                requiredSong = requiredSong.trim().ifBlank { null },
                requiredArtist = requiredArtist.trim().ifBlank { null }
            )
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to load report."
        } finally {
            isLoading = false
        }
    }

    if (openedReportRecord != null) {
        val record = openedReportRecord!!

        RecordDetailView(
            recordId = record.record_id,
            songRefreshKey = songRefreshKey,
            name = records.find { it.record_id == record.record_id }?.name ?: record.name,
            color = getDiscColor(record.color),
            onBack = {
                openedReportRecord = null
                refreshKey++
            },
            onRename = { onRenameRecord(record.record_id) },
            onDelete = { onDeleteRecord(record.record_id) },
            onAddSong = { onAddSongToRecord(record.record_id) }
        )
    } else {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "← Back",
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 12.dp)
            )

            Text(
                text = "Collection Report",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            when {
                isLoading && report == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading report...", color = Color.LightGray)
                    }
                }

                errorMessage != null && report == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Unable to load report",
                                color = Color(0xFFFF8080)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                errorMessage ?: "",
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                report != null -> {
                    val currentReport = report!!

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = Color(0xFFFF8080)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReportStatCard(
                            title = "Records",
                            value = currentReport.total_records.toString(),
                            modifier = Modifier.weight(1f)
                        )

                        ReportStatCard(
                            title = "Songs",
                            value = currentReport.total_songs.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { filtersExpanded = !filtersExpanded }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filters",
                            fontWeight = FontWeight.Bold
                        )

                        Text(if (filtersExpanded) "Hide ▲" else "Show ▼")
                    }

                    if (filtersExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Record color", color = Color.LightGray)

                                Box {
                                    TextButton(
                                        onClick = { colorMenuExpanded = true },
                                        enabled = availableColors.isNotEmpty()
                                    ) {
                                        Text(selectedColor ?: "All Colors")
                                    }

                                    DropdownMenu(
                                        expanded = colorMenuExpanded,
                                        onDismissRequest = { colorMenuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("All Colors") },
                                            onClick = {
                                                selectedColor = null
                                                colorMenuExpanded = false
                                                refreshKey++
                                            }
                                        )

                                        availableColors.forEach { color ->
                                            DropdownMenuItem(
                                                text = { Text(color) },
                                                onClick = {
                                                    selectedColor = color
                                                    colorMenuExpanded = false
                                                    refreshKey++
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Song count", color = Color.LightGray)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = minSongs,
                                    onValueChange = { minSongs = it },
                                    label = { Text("Min") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = maxSongs,
                                    onValueChange = { maxSongs = it },
                                    label = { Text("Max") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Playlist duration (minutes)", color = Color.LightGray)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = minDuration,
                                    onValueChange = { minDuration = it },
                                    label = { Text("Min") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = maxDuration,
                                    onValueChange = { maxDuration = it },
                                    label = { Text("Max") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Last identity change",
                                color = Color.LightGray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(identityOptions[identityRange.start.roundToInt()])
                                Text(identityOptions[identityRange.endInclusive.roundToInt()])
                            }

                            RangeSlider(
                                value = identityRange,
                                onValueChange = { newRange ->
                                    val newest = newRange.start.roundToInt().coerceIn(0, 7)
                                    val oldest = newRange.endInclusive.roundToInt().coerceIn(1, 8)

                                    if (newest < oldest) {
                                        identityRange = newest.toFloat()..oldest.toFloat()
                                    }
                                },
                                valueRange = 0f..8f,
                                steps = 7,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Filter by when a record was last renamed or swapped.",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Playlist contents", color = Color.LightGray)

                            OutlinedTextField(
                                value = requiredSong,
                                onValueChange = { requiredSong = it },
                                label = { Text("Contains song") },
                                placeholder = { Text("Song title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = requiredArtist,
                                onValueChange = { requiredArtist = it },
                                label = { Text("Contains artist") },
                                placeholder = { Text("Artist name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        minSongs = ""
                                        maxSongs = ""
                                        minDuration = ""
                                        maxDuration = ""
                                        requiredSong = ""
                                        requiredArtist = ""
                                        selectedColor = null
                                        identityRange = 0f..8f
                                        sortOption = "name_asc"

                                        refreshKey++
                                        filtersExpanded = false
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text("Clear Filters")
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                TextButton(
                                    onClick = {
                                        refreshKey++
                                        filtersExpanded = false
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text("Apply Filters")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sort by", color = Color.LightGray)

                                Box {
                                    TextButton(
                                        onClick = { sortMenuExpanded = true }
                                    ) {
                                        Text(
                                            when (sortOption) {
                                                "name_asc" -> "Name (A–Z)"
                                                "name_desc" -> "Name (Z–A)"
                                                "most_songs" -> "Most Songs"
                                                "longest_duration" -> "Longest Playlist"
                                                "newest_identity" -> "Recently Updated"
                                                else -> "Name (A–Z)"
                                            }
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = sortMenuExpanded,
                                        onDismissRequest = { sortMenuExpanded = false }
                                    ) {
                                        val options = listOf(
                                            "name_asc" to "Name (A–Z)",
                                            "name_desc" to "Name (Z–A)",
                                            "most_songs" to "Most Songs",
                                            "longest_duration" to "Longest Playlist",
                                            "newest_identity" to "Recently Updated"
                                        )

                                        options.forEach { (value, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    sortOption = value
                                                    sortMenuExpanded = false
                                                    refreshKey++
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Matching Records",
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = { refreshKey++ },
                            enabled = !isLoading
                        ) {
                            Text("Refresh")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (currentReport.records.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No matching records",
                                        color = Color.LightGray
                                    )
                                }
                            }
                        } else {
                            items(currentReport.records) { record ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Color.DarkGray,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            openedReportRecord = record
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(
                                                getDiscColor(record.color),
                                                CircleShape
                                            )
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            record.name,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            "${record.song_count} songs",
                                            color = Color.LightGray
                                        )
                                    }

                                    Text(
                                        formatDuration(record.duration_ms),
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                Color.DarkGray,
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = title,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SongRow(
    title: String,
    artist: String,
    duration: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    canRemove: Boolean,
    onRemove: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.DarkGray, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Album artwork placeholder
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color.Gray, RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Song information
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = artist,
                color = Color.LightGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = duration,
            color = Color.LightGray
        )
        Box {
            IconButton(
                onClick = { menuExpanded = true }
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Song options"
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Move Up") },
                    enabled = canMoveUp,
                    onClick = {
                        menuExpanded = false
                        onMoveUp()
                    }
                )

                DropdownMenuItem(
                    text = { Text("Move Down") },
                    enabled = canMoveDown,
                    onClick = {
                        menuExpanded = false
                        onMoveDown()
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            "Remove from Playlist",
                            color = Color(0xFFFF8080)
                        )
                    },
                    enabled = canRemove,
                    onClick = {
                        menuExpanded = false
                        onRemove()
                    }
                )
            }
        }
    }
}

@Composable
fun AppHeader(onRegisterRecord: () -> Unit, onCollectionReport: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Blank Grooves",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Box(
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open menu"
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Register Record") },
                    onClick = { menuExpanded = false
                                onRegisterRecord() }
                )

                DropdownMenuItem(
                    text = { Text("Collection Report") },
                    onClick = {
                        menuExpanded = false
                        onCollectionReport()
                    }
                )
            }
        }
    }
}