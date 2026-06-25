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
import com.example.stridesync.data.model.User
import com.example.stridesync.data.model.UserRole
import com.example.stridesync.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val users by authViewModel.allUsers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Management") },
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
        if (users.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No users registered yet.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(users, key = { it.userId }) { user ->
                    UserCard(
                        user = user,
                        onPromote = { authViewModel.promoteUser(user.userId) },
                        onDemote  = { authViewModel.demoteUser(user.userId) }
                    )
                }
            }
        }
    }
}

@Composable
fun UserCard(user: User, onPromote: () -> Unit, onDemote: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(user.fullName, fontWeight = FontWeight.Bold)
                Text(user.email, style = MaterialTheme.typography.bodySmall)
                Text(user.phone, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Badge(containerColor = if (user.role == UserRole.ADMIN)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondaryContainer) {
                    Text(user.role.name, modifier = Modifier.padding(horizontal = 6.dp),
                        color = if (user.role == UserRole.ADMIN)
                            MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            if (user.role == UserRole.USER) {
                Button(onClick = onPromote, modifier = Modifier.padding(start = 8.dp)) {
                    Text("Make Admin")
                }
            } else {
                OutlinedButton(onClick = onDemote, modifier = Modifier.padding(start = 8.dp)) {
                    Text("Demote")
                }
            }
        }
    }
}