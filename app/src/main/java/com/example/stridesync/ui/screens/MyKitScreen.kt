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
import androidx.compose.ui.unit.dp
import com.example.stridesync.data.model.*
import com.example.stridesync.viewmodel.EventViewModel
import com.example.stridesync.viewmodel.ParticipantViewModel
import com.example.stridesync.viewmodel.RaceKitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyKitScreen(
    userId: String,
    participantViewModel: ParticipantViewModel,
    raceKitViewModel: RaceKitViewModel,
    eventViewModel: EventViewModel,
    onBack: () -> Unit
) {
    val allEvents    by eventViewModel.allEvents.collectAsState()
    val myRegs       by participantViewModel.getParticipantsByUser(userId)
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Race Kits") },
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
        if (myRegs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No registrations found.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myRegs, key = { it.participantId }) { participant ->
                    val event = allEvents.find { it.eventId == participant.eventId }
                    val kitFlow = raceKitViewModel.getKitForParticipant(participant.participantId)
                    val kit by kitFlow.collectAsState(initial = null)
                    UserKitCard(
                        participant = participant,
                        kit = kit,
                        event = event,
                        onConfirmCollected = {
                            kit?.let { k ->
                                raceKitViewModel.updateKitStatus(
                                    k.kitId, KitCollectionStatus.COLLECTED, "user_confirmed")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UserKitCard(
    participant: Participant,
    kit: RaceKit?,
    event: com.example.stridesync.data.model.Event?,
    onConfirmCollected: () -> Unit
) {
    var showDeliveryInfo by remember { mutableStateOf(false) }

    val statusColor = when (kit?.collectionStatus) {
        KitCollectionStatus.COLLECTED        -> MaterialTheme.colorScheme.secondary
        KitCollectionStatus.OUT_FOR_DELIVERY -> MaterialTheme.colorScheme.primary
        KitCollectionStatus.READY_TO_COLLECT -> MaterialTheme.colorScheme.tertiary
        else                                 -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusText = when (kit?.collectionStatus) {
        null                                  -> "⏳ Kit not issued yet"
        KitCollectionStatus.NOT_ISSUED        -> "⏳ Kit not issued yet"
        KitCollectionStatus.ISSUED            -> "⏳ Kit being prepared"
        KitCollectionStatus.READY_TO_COLLECT  -> "✅ Ready to collect at venue!"
        KitCollectionStatus.OUT_FOR_DELIVERY  -> "🚚 Out for delivery!"
        KitCollectionStatus.COLLECTED         -> "✅ Collected"
        KitCollectionStatus.UNCLAIMED         -> "❌ Unclaimed"
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            event?.let {
                Text(it.title, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            }

            if (kit != null) {
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("🎽 Bib Number", style = MaterialTheme.typography.bodyMedium)
                    Text(kit.bibNumber, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium)
                }
                Text("👕 Size: ${kit.apparelSize.name}",
                    style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(6.dp))

            // Delivery method info
            Card(colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        if (participant.kitDeliveryMethod == KitDeliveryMethod.POSTAGE)
                            "🚚 Delivery to your address"
                        else "🏃 Self-collect at venue",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (participant.kitDeliveryMethod == KitDeliveryMethod.POSTAGE) {
                        Text("${participant.deliveryAddress}",
                            style = MaterialTheme.typography.bodySmall)
                        Text("${participant.deliveryPostcode} ${participant.deliveryCity}, ${participant.deliveryState}",
                            style = MaterialTheme.typography.bodySmall)
                        if (kit?.trackingNumber?.isNotBlank() == true) {
                            Spacer(Modifier.height(4.dp))
                            Text("📦 Tracking: ${kit.trackingNumber}",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(statusText, color = statusColor,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge)

            // User can confirm collection
            if (kit?.collectionStatus == KitCollectionStatus.READY_TO_COLLECT ||
                kit?.collectionStatus == KitCollectionStatus.OUT_FOR_DELIVERY) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onConfirmCollected,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text(
                        if (participant.kitDeliveryMethod == KitDeliveryMethod.POSTAGE)
                            "✅ I Have Received My Package"
                        else "✅ I Have Collected My Kit",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}