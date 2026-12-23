package com.example.stridesync.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.stridesync.data.model.*
import com.example.stridesync.viewmodel.EventViewModel
import com.example.stridesync.viewmodel.ParticipantViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    eventId: Long,
    participantViewModel: ParticipantViewModel,
    eventViewModel: EventViewModel,
    onBack: () -> Unit,
    currentUserId: String = ""
) {
    val events by eventViewModel.allEvents.collectAsState()
    val event = events.find { it.eventId == eventId }

    val gson = Gson()
    val categories: List<EventCategory> = runCatching {
        val type = object : TypeToken<List<EventCategory>>() {}.type
        gson.fromJson<List<EventCategory>>(event?.categoriesJson ?: "[]", type) ?: emptyList()
    }.getOrDefault(emptyList())

    var fullName          by remember { mutableStateOf("") }
    var ic                by remember { mutableStateOf("") }
    var email             by remember { mutableStateOf("") }
    var phone             by remember { mutableStateOf("") }
    var nationality       by remember { mutableStateOf("Malaysian") }
    var emergencyName     by remember { mutableStateOf("") }
    var emergencyPhone    by remember { mutableStateOf("") }
    var emergencyRel      by remember { mutableStateOf("") }
    var selectedCat       by remember { mutableStateOf<EventCategory?>(null) }
    var selectedSize      by remember { mutableStateOf(ApparelSize.M) }
    var selectedGender    by remember { mutableStateOf(Gender.MALE) }
    var kitDeliveryMethod by remember { mutableStateOf(KitDeliveryMethod.SELF_COLLECT) }
    var deliveryAddress   by remember { mutableStateOf("") }
    var deliveryPostcode  by remember { mutableStateOf("") }
    var deliveryCity      by remember { mutableStateOf("") }
    var deliveryState     by remember { mutableStateOf("") }
    var proofUri          by remember { mutableStateOf("") }
    var proofFileName     by remember { mutableStateOf("") }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var errorMsg          by remember { mutableStateOf("") }

    LaunchedEffect(categories) {
        if (selectedCat == null && categories.isNotEmpty()) selectedCat = categories.first()
    }

    val context = LocalContext.current
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
            }
            proofUri = it.toString()
            proofFileName = getFileName(context, it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Runner Registration") },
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
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            event?.let {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(it.title, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                        Text("📍 ${it.location}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            SectionHeader("Personal Information")
            OutlinedTextField(value = fullName, onValueChange = { fullName = it },
                label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ic, onValueChange = { ic = it },
                label = { Text("IC / Passport No. *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it },
                label = { Text("Email *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it },
                label = { Text("Phone Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nationality, onValueChange = { nationality = it },
                label = { Text("Nationality") }, modifier = Modifier.fillMaxWidth())

            SectionHeader("Gender")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Gender.values().forEach { gender ->
                    FilterChip(selected = selectedGender == gender,
                        onClick = { selectedGender = gender },
                        label = { Text(gender.name) })
                }
            }

            SectionHeader("Race Category")
            if (categories.isEmpty()) {
                Text("No categories available for this event.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        Card(
                            onClick = { selectedCat = cat },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedCat == cat)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface),
                            border = if (selectedCat == cat)
                                CardDefaults.outlinedCardBorder() else null
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(cat.distance, fontWeight = FontWeight.SemiBold)
                                Text("RM ${cat.price}", fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            SectionHeader("T-Shirt Size")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()) {
                ApparelSize.values().forEach { size ->
                    FilterChip(selected = selectedSize == size,
                        onClick = { selectedSize = size },
                        label = { Text(size.name) })
                }
            }

            SectionHeader("Emergency Contact")
            OutlinedTextField(value = emergencyName, onValueChange = { emergencyName = it },
                label = { Text("Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it },
                label = { Text("Phone *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = emergencyRel, onValueChange = { emergencyRel = it },
                label = { Text("Relationship *") }, modifier = Modifier.fillMaxWidth())

            // ── Payment Information (shown upfront) ────────────────────
            SectionHeader("Payment Information")
            if (event?.duitnowId?.isNotBlank() == true) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📱 Pay via DuitNow", fontWeight = FontWeight.Bold)
                        Text("ID: ${event.duitnowId}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold)

                        if (event.qrCodeImagePath.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AsyncImage(
                                model = event.qrCodeImagePath,
                                contentDescription = "Payment QR Code",
                                modifier = Modifier.size(180.dp)
                            )
                        }
                        if (event.paymentNotes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(event.paymentNotes,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                Text("Please contact the organizer for payment details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error)
            }

            // ── Upload Proof of Payment ─────────────────────────────────
            SectionHeader("Upload Proof of Payment")
            Text("Upload a screenshot or PDF of your payment receipt.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedButton(
                onClick = { filePicker.launch("*/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (proofFileName.isNotBlank()) "📎 $proofFileName"
                else "📎 Choose File (PDF/PNG/JPG)")
            }

            if (proofUri.isNotBlank() &&
                (proofFileName.endsWith(".png", true) ||
                        proofFileName.endsWith(".jpg", true) ||
                        proofFileName.endsWith(".jpeg", true))) {
                AsyncImage(
                    model = proofUri,
                    contentDescription = "Payment proof",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)
                )
            }

            // ── Race Kit Delivery ────────────────────────────────────────
            SectionHeader("Race Kit Delivery")
            Text("How would you like to receive your race kit?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = kitDeliveryMethod == KitDeliveryMethod.SELF_COLLECT,
                    onClick  = { kitDeliveryMethod = KitDeliveryMethod.SELF_COLLECT },
                    label    = { Text("🏃 Self-collect") }
                )
                FilterChip(
                    selected = kitDeliveryMethod == KitDeliveryMethod.POSTAGE,
                    onClick  = { kitDeliveryMethod = KitDeliveryMethod.POSTAGE },
                    label    = { Text("🚚 Delivery (+RM10)") }
                )
            }

            if (kitDeliveryMethod == KitDeliveryMethod.SELF_COLLECT) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text("📍 Collect your kit at the event venue or designated collection point.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text("🚚 Kit will be posted to your address. Additional RM10 postage fee applies.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text("Street Address *") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = deliveryPostcode,
                    onValueChange = { deliveryPostcode = it },
                    label = { Text("Postcode *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = deliveryCity,
                    onValueChange = { deliveryCity = it },
                    label = { Text("City *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = deliveryState,
                    onValueChange = { deliveryState = it },
                    label = { Text("State *") }, modifier = Modifier.fillMaxWidth())
            }

            // ── Price Summary ────────────────────────────────────────────
            selectedCat?.let { cat ->
                val deliveryFee = if (kitDeliveryMethod == KitDeliveryMethod.POSTAGE) 10.0 else 0.0
                val total = cat.price + deliveryFee
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Registration Fee")
                            Text("RM ${cat.price}")
                        }
                        if (deliveryFee > 0) {
                            Row(modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Postage Fee")
                                Text("RM $deliveryFee")
                            }
                            HorizontalDivider()
                        }
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", fontWeight = FontWeight.Bold)
                            Text("RM $total", fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            if (errorMsg.isNotBlank()) {
                Text(errorMsg, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    when {
                        fullName.isBlank() || ic.isBlank() ||
                                email.isBlank() || phone.isBlank() ->
                            errorMsg = "Please fill in all personal details."
                        emergencyName.isBlank() || emergencyPhone.isBlank() ||
                                emergencyRel.isBlank() ->
                            errorMsg = "Please fill in emergency contact details."
                        selectedCat == null ->
                            errorMsg = "Please select a race category."
                        proofUri.isBlank() ->
                            errorMsg = "Please upload your proof of payment."
                        kitDeliveryMethod == KitDeliveryMethod.POSTAGE &&
                                (deliveryAddress.isBlank() || deliveryPostcode.isBlank() ||
                                        deliveryCity.isBlank() || deliveryState.isBlank()) ->
                            errorMsg = "Please fill in your delivery address."
                        else -> {
                            participantViewModel.registerParticipant(
                                Participant(
                                    eventId = eventId,
                                    userId = currentUserId,
                                    fullName = fullName,
                                    icOrPassport = ic,
                                    email = email,
                                    phoneNumber = phone,
                                    gender = selectedGender,
                                    dateOfBirthMillis = 0L,
                                    nationality = nationality,
                                    selectedCategory = selectedCat!!.distance,
                                    registrationPrice = selectedCat!!.price,
                                    apparelSize = selectedSize,
                                    emergencyContactName = emergencyName,
                                    emergencyContactPhone = emergencyPhone,
                                    emergencyContactRelation = emergencyRel,
                                    paymentProofUri = proofUri,
                                    kitDeliveryMethod = kitDeliveryMethod,
                                    deliveryAddress = deliveryAddress,
                                    deliveryPostcode = deliveryPostcode,
                                    deliveryCity = deliveryCity,
                                    deliveryState = deliveryState,
                                    deliveryFee = if (kitDeliveryMethod ==
                                        KitDeliveryMethod.POSTAGE) 10.0 else 0.0
                                )
                            )
                            showPaymentDialog = true
                            errorMsg = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Submit Registration", fontWeight = FontWeight.Bold) }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false; onBack() },
            title = { Text("Registration Submitted! 🎉") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Thank you, $fullName!")
                    val deliveryFee = if (kitDeliveryMethod == KitDeliveryMethod.POSTAGE) 10.0 else 0.0
                    Text("Total: RM ${(selectedCat?.price ?: 0.0) + deliveryFee}",
                        fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text("Your registration is PENDING until payment is verified by the organizer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(onClick = { showPaymentDialog = false; onBack() }) { Text("Done") }
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Spacer(Modifier.height(4.dp))
    Text(text = title, style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    HorizontalDivider()
}

fun getFileName(context: android.content.Context, uri: android.net.Uri): String {
    var name = "file"
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0) name = it.getString(index)
        }
    }
    return name
}