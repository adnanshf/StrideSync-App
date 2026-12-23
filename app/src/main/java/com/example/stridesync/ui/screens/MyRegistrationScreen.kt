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
import com.example.stridesync.data.model.Event
import com.example.stridesync.data.model.Participant
import com.example.stridesync.data.model.PaymentStatus
import com.example.stridesync.viewmodel.EventViewModel
import com.example.stridesync.viewmodel.ParticipantViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRegistrationsScreen(
    userId: String,
    participantViewModel: ParticipantViewModel,
    eventViewModel: EventViewModel,
    onBack: () -> Unit
) {
    val allEvents    by eventViewModel.allEvents.collectAsState()
    val myRegs       by participantViewModel.getParticipantsByUser(userId)
        .collectAsState(initial = emptyList())
    val now          = System.currentTimeMillis()
    var selectedTab  by remember { mutableIntStateOf(0) }

    val upcomingRegs = myRegs.filter { reg ->
        (allEvents.find { it.eventId == reg.eventId }?.eventDateMillis ?: 0L) >= now
    }
    val pastRegs = myRegs.filter { reg ->
        (allEvents.find { it.eventId == reg.eventId }?.eventDateMillis ?: 0L) < now
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Registrations") },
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
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Upcoming (${upcomingRegs.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Past (${pastRegs.size})") })
            }

            val displayRegs = if (selectedTab == 0) upcomingRegs else pastRegs

            if (displayRegs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (selectedTab == 0) "No upcoming registrations."
                            else "No past registrations.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text("Register for an event to get started!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(displayRegs, key = { it.participantId }) { reg ->
                        val event = allEvents.find { it.eventId == reg.eventId }
                        MyRegistrationCard(registration = reg, event = event)
                    }
                }
            }
        }
    }
}

@Composable
fun MyRegistrationCard(registration: Participant, event: Event?) {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val statusColor = when (registration.paymentStatus) {
        PaymentStatus.VERIFIED -> MaterialTheme.colorScheme.secondary
        PaymentStatus.REJECTED -> MaterialTheme.colorScheme.error
        PaymentStatus.PENDING  -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusIcon = when (registration.paymentStatus) {
        PaymentStatus.VERIFIED -> "✅"
        PaymentStatus.REJECTED -> "❌"
        PaymentStatus.PENDING  -> "⏳"
    }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            event?.let {
                Text(it.title, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text("📍 ${it.location}", style = MaterialTheme.typography.bodySmall)
                Text("🏁 ${formatter.format(Date(it.eventDateMillis))}",
                    style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(registration.selectedCategory, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text("RM ${registration.registrationPrice}", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary)
            }

            Text("👕 Size: ${registration.apparelSize.name}",
                style = MaterialTheme.typography.bodySmall)

            if (registration.paymentProofUri.isNotBlank()) {
                Text("📎 Proof of payment uploaded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            registration.bibNumber?.let {
                Text("🎽 Bib: $it", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(6.dp))
            Text("$statusIcon ${registration.paymentStatus.name}",
                color = statusColor, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}