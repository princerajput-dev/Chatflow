package com.example.chatflow.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser?> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmailAndPassword(email: String, password: String): Result<FirebaseUser?> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user

            // Save user info to Firestore asynchronously (doesn't block sign up)
            Log.d("Auth", "Success ! User UID : ${user?.uid}")
            if (user != null) {
                try {
                    saveUserToFirestore(user) // Saves in background without freezing UI
                } catch (e: Exception) {
                    e.printStackTrace() // Log Firestore error if any, but let user sign up
                }
            }

            Result.success(user)
        } catch (e: Exception) {
            Log.e("AUTH", "Registration failed: ${e.localizedMessage}", e)
            Result.failure(e)
        }
    }

    private fun saveUserToFirestore(user: FirebaseUser) {
        val userMap = mapOf(
            "uid" to user.uid,
            "email" to (user.email ?: ""),
            "displayName" to (user.email?.substringBefore("@") ?: "User"),
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        firestore.collection("users")
            .document(user.uid)
            .set(userMap)
    }

    fun signOut() {

        val currentUid = firebaseAuth.currentUser?.uid
        if(currentUid != null)
        {
            // Set user OFFLINE in Firestore BEFORE clearing the auth session!
            val statusMap = mapOf<String, Any>(
                "isOnline" to false,
                "lastSeen" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            firestore.collection("users").document(currentUid).update(statusMap)
        }
        firebaseAuth.signOut()
    }
}