package com.example.stridesync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stridesync.data.model.*
import com.example.stridesync.viewmodel.ParticipantViewModel
import com.example.stridesync.viewmodel.RaceKitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitTrackerScreen(
    eventId: Long,
    raceKitViewModel: RaceKitViewModel,
    participantViewModel: ParticipantViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(eventId) {
        raceKitViewModel.selectEvent(eventId)
        participantViewModel.selectEvent(eventId)
    }

    val allKits      by raceKitViewModel.allKits.collectAsState()
    val participants by participantViewModel.participants.collectAsState()
    var selectedTab  by remember { mutableIntStateOf(0) }

    val collectedCount  = allKits.count { it.collectionStatus == KitCollectionStatus.COLLECTED }
    val deliveryCount   = allKits.count { it.collectionStatus == KitCollectionStatus.OUT_FOR_DELIVERY }
    val readyCount      = allKits.count { it.collectionStatus == KitCollectionStatus.READY_TO_COLLECT }

    val participantsWithoutKit = participants.filter { p ->
        allKits.none { it.participantId == p.participantId }
    }

    val tabs = listOf("All", "Ready", "Delivery", "Collected")
    val filteredKits = when (selectedTab) {
        1 -> allKits.filter { it.collectionStatus == KitCollectionStatus.READY_TO_COLLECT }
        2 -> allKits.filter { it.collectionStatus == KitCollectionStatus.OUT_FOR_DELIVERY }
        3 -> allKits.filter { it.collectionStatus == KitCollectionStatus.COLLECTED }
        else -> allKits
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kit Tracker") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KitStatCard("Total",     allKits.size.toString(),   Modifier.weight(1f))
                KitStatCard("Ready",     readyCount.toString(),     Modifier.weight(1f))
                KitStatCard("Delivery",  deliveryCount.toString(),  Modifier.weight(1f))
                KitStatCard("Collected", collectedCount.toString(), Modifier.weight(1f))
            }

            if (allKits.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("No kits issued yet.", style = MaterialTheme.typography.bodyLarge)
                        Text("Issue kits to all participants",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = {
                            participants.forEach { p ->
                                raceKitViewModel.issueKit(
                                    RaceKit(
                                        participantId = p.participantId,
                                        bibNumber = "R-${p.participantId.toString().padStart(5, '0')}",
                                        apparelSize = p.apparelSize,
                                        collectionStatus = KitCollectionStatus.ISSUED
                                    ),
                                    eventId
                                )
                            }
                        }) { Text("Issue Kits to All Participants") }
                    }
                }
            } else {
                if (participantsWithoutKit.isNotEmpty()) {
                    Button(
                        onClick = {
                            participantsWithoutKit.forEach { p ->
                                raceKitViewModel.issueKit(
                                    RaceKit(
                                        participantId = p.participantId,
                                        bibNumber = "R-${p.participantId.toString().padStart(5, '0')}",
                                        apparelSize = p.apparelSize,
                                        collectionStatus = KitCollectionStatus.ISSUED
                                    ),
                                    eventId
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) { Text("Issue Kits to ${participantsWithoutKit.size} New Participant(s)") }
                }

                ScrollableTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) })
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredKits, key = { it.kitId }) { kit ->
                        val participant = participants.find { it.participantId == kit.participantId }
                        AdminKitCard(
                            kit = kit,
                            participant = participant,
                            onMarkReady = {
                                raceKitViewModel.updateKitStatus(
                                    kit.kitId, KitCollectionStatus.READY_TO_COLLECT)
                            },
                            onMarkDelivery = { tracking ->
                                raceKitViewModel.updateTrackingInfo(kit.kitId, tracking, "")
                                raceKitViewModel.updateKitStatus(
                                    kit.kitId, KitCollectionStatus.OUT_FOR_DELIVERY)
                            },
                            onMarkCollected = {
                                raceKitViewModel.updateKitStatus(
                                    kit.kitId, KitCollectionStatus.COLLECTED)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KitStatCard(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
        }
    }
}

@Composable
fun AdminKitCard(
    kit: RaceKit,
    participant: Participant?,
    onMarkReady: () -> Unit,
    onMarkDelivery: (String) -> Unit,
    onMarkCollected: () -> Unit
) {
    var showTrackingDialog by remember { mutableStateOf(false) }
    var trackingInput      by remember { mutableStateOf(kit.trackingNumber) }

    val isPostage = participant?.kitDeliveryMethod == KitDeliveryMethod.POSTAGE

    val statusColor = when (kit.collectionStatus) {
        KitCollectionStatus.COLLECTED        -> MaterialTheme.colorScheme.secondary
        KitCollectionStatus.OUT_FOR_DELIVERY -> MaterialTheme.colorScheme.primary
        KitCollectionStatus.READY_TO_COLLECT -> MaterialTheme.colorScheme.tertiary
        else                                 -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusText = when (kit.collectionStatus) {
        KitCollectionStatus.ISSUED           -> "⏳ Issued"
        KitCollectionStatus.READY_TO_COLLECT -> "✅ Ready to Collect"
        KitCollectionStatus.OUT_FOR_DELIVERY -> "🚚 Out for Delivery"
        KitCollectionStatus.COLLECTED        -> "✅ Collected"
        KitCollectionStatus.UNCLAIMED        -> "❌ Unclaimed"
        KitCollectionStatus.NOT_ISSUED       -> "⚠️ Not Issued"
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(participant?.fullName ?: "Unknown", fontWeight = FontWeight.Bold)
                    Text("🎽 Bib: ${kit.bibNumber}", style = MaterialTheme.typography.bodyMedium)
                    Text("👕 Size: ${kit.apparelSize.name}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (isPostage) "🚚 Delivery" else "🏃 Self-collect",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPostage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isPostage && participant?.deliveryAddress?.isNotBlank() == true) {
                        Text("📍 ${participant.deliveryAddress}, " +
                                "${participant.deliveryPostcode} ${participant.deliveryCity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (kit.trackingNumber.isNotBlank()) {
                        Text("📦 Tracking: ${kit.trackingNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(statusText, color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall)
            }

            if (kit.collectionStatus != KitCollectionStatus.COLLECTED) {
                Spacer(Modifier.height(10.dp))
                if (isPostage) {
                    when (kit.collectionStatus) {
                        KitCollectionStatus.ISSUED -> {
                            Button(
                                onClick = { showTrackingDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("📦 Send Package", fontSize = 11.sp) }
                        }
                        KitCollectionStatus.OUT_FOR_DELIVERY -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                            ) {
                                Text(
                                    "⏳ Waiting for participant to confirm receipt",
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {}
                    }
                } else {
                    when (kit.collectionStatus) {
                        KitCollectionStatus.ISSUED -> {
                            Button(
                                onClick = onMarkReady,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("✅ Mark Ready to Collect", fontSize = 11.sp) }
                        }
                        KitCollectionStatus.READY_TO_COLLECT -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                            ) {
                                Text(
                                    "⏳ Waiting for participant to collect at venue",
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    if (showTrackingDialog) {
        AlertDialog(
            onDismissRequest = { showTrackingDialog = false },
            title = { Text("Enter Tracking Number") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter courier tracking number for ${participant?.fullName}:")
                    OutlinedTextField(
                        value = trackingInput,
                        onValueChange = { trackingInput = it },
                        label = { Text("Tracking Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onMarkDelivery(trackingInput)
                    showTrackingDialog = false
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showTrackingDialog = false }) { Text("Cancel") }
            }
        )
    }
}