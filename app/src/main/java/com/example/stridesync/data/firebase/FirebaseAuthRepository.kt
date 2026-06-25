package com.example.stridesync.data.firebase

import com.example.stridesync.data.model.User
import com.example.stridesync.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    companion object {
        const val ADMIN_SECRET = "STRIDE2026"
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
                ?: return Result.failure(Exception("Login failed: no user returned"))

            val doc = db.collection("users").document(uid).get().await()

            val roleStr = doc.getString("role") ?: "USER"
            val role = try { UserRole.valueOf(roleStr) } catch (e: Exception) { UserRole.USER }

            val user = User(
                userId   = uid,
                fullName = doc.getString("fullName") ?: "",
                email    = doc.getString("email") ?: email,
                phone    = doc.getString("phone") ?: "",
                role     = role
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Login failed"))
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        adminCode: String = ""
    ): Result<User> {
        return try {
            if (adminCode.isNotBlank() && adminCode != ADMIN_SECRET) {
                return Result.failure(Exception("Invalid admin code"))
            }

            val usersSnap = db.collection("users").get().await()
            val isFirstUser = usersSnap.isEmpty

            val role = when {
                isFirstUser               -> UserRole.ADMIN
                adminCode == ADMIN_SECRET -> UserRole.ADMIN
                else                      -> UserRole.USER
            }

            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
                ?: return Result.failure(Exception("Registration failed: no user returned"))

            val userMap = hashMapOf(
                "userId"   to uid,
                "fullName" to fullName,
                "email"    to email,
                "phone"    to phone,
                "role"     to role.name,
                "passwordHash" to "",
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("users").document(uid).set(userMap).await()

            val user = User(
                userId   = uid,
                fullName = fullName,
                email    = email,
                phone    = phone,
                role     = role
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Registration failed"))
        }
    }

    fun logout() = auth.signOut()

    fun getAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = db.collection("users")
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val users = snap?.documents?.mapNotNull { doc ->
                    try {
                        val roleStr = doc.getString("role") ?: "USER"
                        val role = try { UserRole.valueOf(roleStr) }
                        catch (e: Exception) { UserRole.USER }
                        User(
                            userId   = doc.getString("userId") ?: doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            email    = doc.getString("email") ?: "",
                            phone    = doc.getString("phone") ?: "",
                            role     = role
                        )
                    } catch (e: Exception) { null }
                } ?: emptyList()
                trySend(users)
            }
        awaitClose { listener.remove() }
    }

    suspend fun promoteToAdmin(userId: String) {
        try {
            db.collection("users").document(userId)
                .update("role", UserRole.ADMIN.name).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun demoteToUser(userId: String) {
        try {
            db.collection("users").document(userId)
                .update("role", UserRole.USER.name).await()
        } catch (e: Exception) { /* ignore */ }
    }
}