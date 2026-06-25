package com.example.stridesync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stridesync.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val authState   by authViewModel.authState.collectAsState()
    var fullName    by remember { mutableStateOf("") }
    var email       by remember { mutableStateOf("") }
    var phone       by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var adminCode   by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }
    var showAdminCode by remember { mutableStateOf(false) }
    var isAdminSignup by remember { mutableStateOf(false) }
    var localError  by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Join StrideSync 🏃",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            Text("Create your account",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            Text("Account Type", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = !isAdminSignup,
                    onClick  = { isAdminSignup = false; adminCode = "" },
                    label    = { Text("🏃 Runner") }
                )
                FilterChip(
                    selected = isAdminSignup,
                    onClick  = { isAdminSignup = true },
                    label    = { Text("🛡️ Organizer / Admin") }
                )
            }

            if (isAdminSignup) {
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text(
                        "⚠️ Admin accounts require a secret code from your organization.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            HorizontalDivider()

            OutlinedTextField(value = fullName,
                onValueChange = { fullName = it; localError = "" },
                label = { Text("Full Name *") }, singleLine = true,
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email,
                onValueChange = { email = it; localError = ""; authViewModel.clearError() },
                label = { Text("Email *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password,
                onValueChange = { password = it; localError = "" },
                label = { Text("Password *") }, singleLine = true,
                visualTransformation = if (showPass) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showPass = !showPass }) {
                        Icon(if (showPass) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility, null)
                    }
                }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = confirmPass,
                onValueChange = { confirmPass = it; localError = "" },
                label = { Text("Confirm Password *") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth())

            if (isAdminSignup) {
                OutlinedTextField(value = adminCode,
                    onValueChange = { adminCode = it; localError = "" },
                    label = { Text("Admin Secret Code *") }, singleLine = true,
                    visualTransformation = if (showAdminCode) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showAdminCode = !showAdminCode }) {
                            Icon(if (showAdminCode) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility, null)
                        }
                    }, modifier = Modifier.fillMaxWidth())
            }

            val errorToShow = localError.ifBlank { authState.error ?: "" }
            if (errorToShow.isNotBlank()) {
                Text(errorToShow, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        fullName.isBlank() || email.isBlank() || phone.isBlank() ->
                            localError = "Please fill in all fields."
                        password.length < 6 ->
                            localError = "Password must be at least 6 characters."
                        password != confirmPass ->
                            localError = "Passwords do not match."
                        isAdminSignup && adminCode.isBlank() ->
                            localError = "Please enter the admin secret code."
                        else -> authViewModel.register(
                            fullName  = fullName.trim(),
                            email     = email.trim(),
                            phone     = phone.trim(),
                            password  = password,
                            adminCode = adminCode.trim()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !authState.isLoading
            ) {
                if (authState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text(if (isAdminSignup) "Create Admin Account" else "Create Account",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}