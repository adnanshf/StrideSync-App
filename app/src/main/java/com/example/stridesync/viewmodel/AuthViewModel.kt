package com.example.stridesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stridesync.data.firebase.FirebaseAuthRepository
import com.example.stridesync.data.model.User
import com.example.stridesync.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val currentUser: User? = null,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val repository = FirebaseAuthRepository()

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState

    val isAdmin get() = _authState.value.currentUser?.role == UserRole.ADMIN
    val currentUser get() = _authState.value.currentUser

    val allUsers = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun login(email: String, password: String) = viewModelScope.launch {
        _authState.value = AuthState(isLoading = true)
        repository.login(email, password)
            .onSuccess { user ->
                _authState.value = AuthState(currentUser = user, isLoggedIn = true)
            }
            .onFailure { e ->
                _authState.value = AuthState(error = e.message)
            }
    }

    fun register(
        fullName: String, email: String, phone: String,
        password: String, adminCode: String = ""
    ) = viewModelScope.launch {
        _authState.value = AuthState(isLoading = true)
        repository.register(fullName, email, phone, password, adminCode)
            .onSuccess { user ->
                _authState.value = AuthState(currentUser = user, isLoggedIn = true)
            }
            .onFailure { e ->
                _authState.value = AuthState(error = e.message)
            }
    }

    fun logout() {
        repository.logout()
        _authState.value = AuthState()
    }

    fun promoteUser(userId: String) = viewModelScope.launch {
        repository.promoteToAdmin(userId)
    }

    fun demoteUser(userId: String) = viewModelScope.launch {
        repository.demoteToUser(userId)
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }
}