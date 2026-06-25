package com.example.stridesync.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stridesync.data.model.Event
import com.example.stridesync.data.model.EventCategory
import com.example.stridesync.viewmodel.EventViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDashboardScreen(
    eventViewModel: EventViewModel,
    onEventClick: (Long) -> Unit,
    onAdminClick: (Long) -> Unit,
    onKitTrackerClick: (Long) -> Unit,
    isAdmin: Boolean = false,
    onLogout: () -> Unit = {},
    onUserManagement: () -> Unit = {},
    onMyRegistrations: () -> Unit = {},
    onMyKit: () -> Unit = {}
) {
    val events by eventViewModel.activeEvents.collectAsState()
    val now = System.currentTimeMillis()
    val upcomingEvents = events.filter { it.eventDateMillis >= now }
    val pastEvents     = events.filter { it.eventDateMillis < now }

    var showAddDialog by remember { mutableStateOf(false) }
    var showMenu      by remember { mutableStateOf(false) }
    var selectedTab   by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StrideSync", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, "Menu",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        if (isAdmin) {
                            DropdownMenuItem(
                                text = { Text("User Management") },
                                onClick = { showMenu = false; onUserManagement() }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("My Registrations") },
                            onClick = { showMenu = false; onMyRegistrations() }
                        )
                        DropdownMenuItem(
                            text = { Text("My Race Kits") },
                            onClick = { showMenu = false; onMyKit() }
                        )
                        DropdownMenuItem(
                            text = { Text("Logout") },
                            onClick = { showMenu = false; onLogout() }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, "Add Event")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                    text = { Text("Upcoming (${upcomingEvents.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                    text = { Text("Past (${pastEvents.size})") })
            }

            val displayEvents = if (selectedTab == 0) upcomingEvents else pastEvents

            if (displayEvents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (selectedTab == 0) "No upcoming events."
                            else "No past events.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (isAdmin && selectedTab == 0) {
                            Text("Tap + to create the first event.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayEvents, key = { it.eventId }) { event ->
                        EventCard(
                            event = event,
                            isAdmin = isAdmin,
                            onRegisterClick   = { onEventClick(event.eventId) },
                            onAdminClick      = { onAdminClick(event.eventId) },
                            onKitTrackerClick = { onKitTrackerClick(event.eventId) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEventDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { event ->
                eventViewModel.addEvent(event)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun EventCard(
    event: Event,
    isAdmin: Boolean,
    onRegisterClick: () -> Unit,
    onAdminClick: () -> Unit,
    onKitTrackerClick: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val now = System.currentTimeMillis()
    val isExpired   = event.eventDateMillis < now
    val isRegClosed = event.registrationDeadlineMillis < now

    val gson = Gson()
    val categories: List<EventCategory> = runCatching {
        val type = object : TypeToken<List<EventCategory>>() {}.type
        gson.fromJson<List<EventCategory>>(event.categoriesJson, type) ?: emptyList()
    }.getOrDefault(emptyList())

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                when {
                    isExpired ->
                        Badge(containerColor = MaterialTheme.colorScheme.outline) {
                            Text("Past", modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    isRegClosed ->
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text("Reg. Closed", modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    else ->
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("Open", modifier = Modifier.padding(horizontal = 4.dp))
                        }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text("📍 ${event.location}", style = MaterialTheme.typography.bodyMedium)
            Text("🏁 Event Date: ${formatter.format(Date(event.eventDateMillis))}",
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("📝 Reg. Deadline: ${formatter.format(Date(event.registrationDeadlineMillis))}",
                style = MaterialTheme.typography.bodySmall,
                color = if (isRegClosed) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant)
            Text("👥 Max: ${event.maxParticipants} runners",
                style = MaterialTheme.typography.bodySmall)

            if (categories.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))
                Text("Categories & Pricing:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary)
                categories.forEach { cat ->
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("  • ${cat.distance}",
                            style = MaterialTheme.typography.bodySmall)
                        Text("RM ${cat.price}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isAdmin && !isRegClosed && !isExpired) {
                    Button(onClick = onRegisterClick, modifier = Modifier.weight(1f)) {
                        Text("Register", fontSize = 12.sp)
                    }
                }
                if (isAdmin) {
                    OutlinedButton(onClick = onAdminClick, modifier = Modifier.weight(1f)) {
                        Text("Admin", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onKitTrackerClick, modifier = Modifier.weight(1f)) {
                        Text("Kits", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventDialog(onDismiss: () -> Unit, onConfirm: (Event) -> Unit) {
    var title             by remember { mutableStateOf("") }
    var location          by remember { mutableStateOf("") }
    var description       by remember { mutableStateOf("") }
    var maxPax            by remember { mutableStateOf("200") }
    var categories        by remember { mutableStateOf(mutableListOf<EventCategory>()) }
    var newDistance       by remember { mutableStateOf("") }
    var newPrice          by remember { mutableStateOf("") }
    var duitnowId         by remember { mutableStateOf("") }
    var qrCodeUri         by remember { mutableStateOf("") }
    var paymentNotes      by remember { mutableStateOf("") }
    var selectedTab       by remember { mutableIntStateOf(0) }
    var dateError         by remember { mutableStateOf("") }

    var eventDateMillis       by remember { mutableStateOf<Long?>(null) }
    var regDeadlineMillis     by remember { mutableStateOf<Long?>(null) }
    var showEventDatePicker   by remember { mutableStateOf(false) }
    var showRegDeadlinePicker by remember { mutableStateOf(false) }

    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    var price5km  by remember { mutableStateOf("") }
    var price10km by remember { mutableStateOf("") }
    var price21km by remember { mutableStateOf("") }
    var price42km by remember { mutableStateOf("") }
    var priceFun  by remember { mutableStateOf("") }

    val predefinedDistances = listOf("5km", "10km", "21km", "42km", "Fun Run")

    fun getPriceFor(dist: String) = when (dist) {
        "5km" -> price5km; "10km" -> price10km; "21km" -> price21km
        "42km" -> price42km; "Fun Run" -> priceFun; else -> ""
    }

    fun setPriceFor(dist: String, v: String) {
        when (dist) {
            "5km"     -> price5km  = v
            "10km"    -> price10km = v
            "21km"    -> price21km = v
            "42km"    -> price42km = v
            "Fun Run" -> priceFun  = v
        }
    }

    fun isSelected(dist: String) = categories.any { it.distance == dist }

    fun toggleCategory(dist: String) {
        val updated = categories.toMutableList()
        if (updated.any { it.distance == dist }) {
            updated.removeAll { it.distance == dist }
        } else {
            updated.add(EventCategory(dist, getPriceFor(dist).toDoubleOrNull() ?: 0.0))
        }
        categories = updated
    }

    fun updateCategoryPrice(dist: String, price: String) {
        val updated = categories.toMutableList()
        val i = updated.indexOfFirst { it.distance == dist }
        if (i >= 0) {
            updated[i] = updated[i].copy(price = price.toDoubleOrNull() ?: 0.0)
            categories = updated
        }
    }

    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
            }
            qrCodeUri = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Event") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        text = { Text("Details", fontSize = 12.sp) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        text = { Text("Categories", fontSize = 12.sp) })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        text = { Text("Payment", fontSize = 12.sp) })
                }

                when (selectedTab) {
                    0 -> {
                        OutlinedTextField(value = title, onValueChange = { title = it },
                            label = { Text("Event Title *") },
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = location, onValueChange = { location = it },
                            label = { Text("Location *") },
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(value = maxPax, onValueChange = { maxPax = it },
                            label = { Text("Max Participants") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth())

                        Text("Event Date *",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold)
                        OutlinedButton(
                            onClick = { showEventDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (eventDateMillis != null)
                                "🗓️ ${dateFormatter.format(Date(eventDateMillis!!))}"
                            else "🗓️ Select Event Date")
                        }

                        Text("Registration Deadline *",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold)
                        OutlinedButton(
                            onClick = { showRegDeadlinePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (regDeadlineMillis != null)
                                "🗓️ ${dateFormatter.format(Date(regDeadlineMillis!!))}"
                            else "🗓️ Select Registration Deadline")
                        }

                        if (dateError.isNotBlank()) {
                            Text(dateError, color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    1 -> {
                        Text("Select categories and set price:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)

                        predefinedDistances.forEach { dist ->
                            val selected = isSelected(dist)
                            Card(colors = CardDefaults.cardColors(
                                containerColor = if (selected)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = selected,
                                            onCheckedChange = { toggleCategory(dist) })
                                        Text(dist, fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f))
                                        if (selected) {
                                            Text("RM ${getPriceFor(dist).ifBlank { "0" }}",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    if (selected) {
                                        OutlinedTextField(
                                            value = getPriceFor(dist),
                                            onValueChange = { v ->
                                                setPriceFor(dist, v)
                                                updateCategoryPrice(dist, v)
                                            },
                                            label = { Text("Entry Fee (RM) *") },
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(start = 8.dp))
                                    }
                                }
                            }
                        }

                        HorizontalDivider()
                        Text("Custom distance:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newDistance,
                                onValueChange = { newDistance = it },
                                label = { Text("Distance") },
                                modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = newPrice,
                                onValueChange = { newPrice = it },
                                label = { Text("RM") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f), singleLine = true)
                            Button(onClick = {
                                if (newDistance.isNotBlank() && newPrice.isNotBlank()) {
                                    val updated = categories.toMutableList()
                                    updated.removeAll { it.distance == newDistance }
                                    updated.add(EventCategory(newDistance,
                                        newPrice.toDoubleOrNull() ?: 0.0))
                                    categories = updated
                                    newDistance = ""; newPrice = ""
                                }
                            }) { Text("Add") }
                        }

                        if (categories.isNotEmpty()) {
                            HorizontalDivider()
                            Text("Summary:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary)
                            categories.forEach { cat ->
                                Row(modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("✓ ${cat.distance}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold)
                                    Text("RM ${cat.price}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    2 -> {
                        Text("DuitNow / Online Banking",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = duitnowId,
                            onValueChange = { duitnowId = it },
                            label = { Text("DuitNow ID / Account Number") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider()
                        Text("QR Code (optional)",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary)

                        if (qrCodeUri.isNotBlank()) {
                            AsyncImage(
                                model = qrCodeUri,
                                contentDescription = "QR Code",
                                modifier = Modifier
                                    .size(150.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }

                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("📷 Upload QR Code Image") }

                        HorizontalDivider()
                        OutlinedTextField(
                            value = paymentNotes,
                            onValueChange = { paymentNotes = it },
                            label = { Text("Additional Payment Notes") },
                            modifier = Modifier.fillMaxWidth(), minLines = 2
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    title.isBlank() || location.isBlank() ->
                        dateError = "Please fill in title and location."
                    eventDateMillis == null ->
                        dateError = "Please select an event date."
                    regDeadlineMillis == null ->
                        dateError = "Please select a registration deadline."
                    regDeadlineMillis!! >= eventDateMillis!! ->
                        dateError = "Deadline must be before event date."
                    else -> {
                        val gson = Gson()
                        onConfirm(Event(
                            title = title, description = description, location = location,
                            eventDateMillis = eventDateMillis!!,
                            registrationDeadlineMillis = regDeadlineMillis!!,
                            maxParticipants = maxPax.toIntOrNull() ?: 200,
                            categoriesJson = gson.toJson(categories),
                            duitnowId = duitnowId,
                            qrCodeImagePath = qrCodeUri,
                            paymentNotes = paymentNotes
                        ))
                    }
                }
            }) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showEventDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = eventDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEventDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    eventDateMillis = datePickerState.selectedDateMillis
                    showEventDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEventDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showRegDeadlinePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = regDeadlineMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showRegDeadlinePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    regDeadlineMillis = datePickerState.selectedDateMillis
                    showRegDeadlinePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showRegDeadlinePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}