package com.example.stridesync.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stridesync.data.model.Participant
import com.example.stridesync.data.model.PaymentStatus
import com.example.stridesync.viewmodel.EventViewModel
import com.example.stridesync.viewmodel.ParticipantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControllerScreen(
    eventId: Long,
    participantViewModel: ParticipantViewModel,
    eventViewModel: EventViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(eventId) { participantViewModel.selectEvent(eventId) }

    val participants by participantViewModel.participants.collectAsState()
    val events       by eventViewModel.allEvents.collectAsState()
    val event        = events.find { it.eventId == eventId }
    val searchQuery  by participantViewModel.searchQuery.collectAsState()
    var deleteTarget by remember { mutableStateOf<Participant?>(null) }
    var showDeleteEventDialog by remember { mutableStateOf(false) }
    var selectedTab  by remember { mutableIntStateOf(0) }

    // CR-001: export the participant list as a CSV file chosen by the admin
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = participantViewModel.buildParticipantCsv(participants)
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            Toast.makeText(
                context,
                if (ok) "Exported ${participants.size} participants" else "Export failed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val tabs = listOf("All", "Pending", "Verified", "Rejected")
    val filtered = when (selectedTab) {
        1 -> participants.filter { it.paymentStatus == PaymentStatus.PENDING }
        2 -> participants.filter { it.paymentStatus == PaymentStatus.VERIFIED }
        3 -> participants.filter { it.paymentStatus == PaymentStatus.REJECTED }
        else -> participants
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(event?.title ?: "Admin Controller") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = {
                        val name = (event?.title ?: "event").replace(Regex("[^A-Za-z0-9]+"), "_")
                        exportLauncher.launch("${name}_participants.csv")
                    }) {
                        Icon(Icons.Default.FileDownload, "Export CSV",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = { showDeleteEventDialog = true }) {
                        Icon(Icons.Default.Delete, "Delete Event",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { participantViewModel.setSearchQuery(it) },
                label = { Text("Search by name or IC") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val pending  = participants.count { it.paymentStatus == PaymentStatus.PENDING }
                val verified = participants.count { it.paymentStatus == PaymentStatus.VERIFIED }
                MiniStatCard("Total", participants.size.toString(), Modifier.weight(1f))
                MiniStatCard("Pending", pending.toString(), Modifier.weight(1f))
                MiniStatCard("Verified", verified.toString(), Modifier.weight(1f))
            }

            Spacer(Modifier.height(8.dp))

            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index },
                        text = { Text(title) })
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No participants found.")
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.participantId }) { p ->
                        ParticipantAdminCard(
                            participant = p,
                            onDelete = { deleteTarget = p },
                            onVerify = {
                                participantViewModel.updateParticipant(p.copy(paymentStatus = PaymentStatus.VERIFIED))
                            },
                            onReject = {
                                participantViewModel.updateParticipant(p.copy(paymentStatus = PaymentStatus.REJECTED))
                            }
                        )
                    }
                }
            }
        }
    }

    deleteTarget?.let { p ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Remove Participant") },
            text  = { Text("Remove ${p.fullName} from this event?") },
            confirmButton = {
                Button(onClick = { participantViewModel.deleteParticipant(p); deleteTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }

    if (showDeleteEventDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteEventDialog = false },
            title = { Text("Delete Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("What do you want to do with \"${event?.title}\"?")
                    Text("⚠️ Deleting will remove all participant registrations too.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(onClick = {
                    event?.let { eventViewModel.deleteEvent(it) }
                    showDeleteEventDialog = false
                    onBack()
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("🗑️ Delete Event") }
            },
            dismissButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        event?.let { eventViewModel.deactivateEvent(it.eventId) }
                        showDeleteEventDialog = false
                        onBack()
                    }, modifier = Modifier.fillMaxWidth()) { Text("⏸️ Deactivate (Hide from users)") }
                    TextButton(onClick = { showDeleteEventDialog = false },
                        modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
fun MiniStatCard(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ParticipantAdminCard(
    participant: Participant,
    onDelete: () -> Unit,
    onVerify: () -> Unit,
    onReject: () -> Unit
) {
    val context = LocalContext.current
    val statusColor = when (participant.paymentStatus) {
        PaymentStatus.VERIFIED -> MaterialTheme.colorScheme.secondary
        PaymentStatus.REJECTED -> MaterialTheme.colorScheme.error
        PaymentStatus.PENDING  -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(participant.fullName, fontWeight = FontWeight.Bold)
                    Text("IC: ${participant.icOrPassport}", style = MaterialTheme.typography.bodySmall)
                    Text("📧 ${participant.email}", style = MaterialTheme.typography.bodySmall)
                    Text("🏃 ${participant.selectedCategory} | 👕 ${participant.apparelSize.name}",
                        style = MaterialTheme.typography.bodySmall)
                    Text("💰 RM${participant.registrationPrice}",
                        style = MaterialTheme.typography.bodySmall)

                    if (participant.paymentProofUri.isNotBlank()) {
                        val context = LocalContext.current
                        var showOpenError by remember { mutableStateOf(false) }

                        TextButton(
                            onClick = {
                                try {
                                    val uri = android.net.Uri.parse(participant.paymentProofUri)
                                    val mimeType = context.contentResolver.getType(uri) ?: "*/*"
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, mimeType)
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    showOpenError = true
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) { Text("📎 View Proof of Payment", style = MaterialTheme.typography.bodySmall) }

                        if (showOpenError) {
                            AlertDialog(
                                onDismissRequest = { showOpenError = false },
                                title = { Text("Cannot Open File") },
                                text = { Text("This file was uploaded from a different device and cannot be opened here. Ask the participant to show proof directly, or view it on the device used to register.") },
                                confirmButton = {
                                    Button(onClick = { showOpenError = false }) { Text("OK") }
                                }
                            )
                        }
                    }

                    participant.bibNumber?.let {
                        Text("🎽 Bib: $it", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    Text("Payment: ${participant.paymentStatus.name}", color = statusColor,
                        fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (participant.paymentStatus == PaymentStatus.PENDING) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onVerify, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) { Text("✅ Verify") }
                    OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f)) { Text("❌ Reject") }
                }
            }
        }
    }
}