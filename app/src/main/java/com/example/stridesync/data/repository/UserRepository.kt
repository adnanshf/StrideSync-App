package com.example.stridesync.data.repository

import com.example.stridesync.data.firebase.FirebaseAuthRepository
import com.example.stridesync.data.model.User
import com.example.stridesync.data.model.UserRole
import kotlinx.coroutines.flow.Flow

class UserRepository {

    private val firebaseRepo = FirebaseAuthRepository()

    fun getAllUsers(): Flow<List<User>> = firebaseRepo.getAllUsers()

    suspend fun login(email: String, password: String): Result<User> =
        firebaseRepo.login(email, password)

    suspend fun register(
        fullName: String, email: String, phone: String,
        password: String, adminCode: String = ""
    ): Result<User> = firebaseRepo.register(fullName, email, phone, password, adminCode)

    fun logout() = firebaseRepo.logout()

    suspend fun promoteToAdmin(userId: String) = firebaseRepo.promoteToAdmin(userId)

    suspend fun demoteToUser(userId: String) = firebaseRepo.demoteToUser(userId)
}