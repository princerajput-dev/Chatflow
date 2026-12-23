package com.example.chatflow.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Data class for App-Level Notifications
data class AppNotification(
    val id: String = "",
    val type: String = "invitation", // "invitation", "feature", "theme", "settings"
    val title: String = "",
    val message: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val timestamp: String = "",
    val isRead: Boolean = false
)

class AppNotificationDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // Deterministic ChatId Generator
    private fun getChatId(user1Id: String, user2Id: String): String {
        return if (user1Id < user2Id) "${user1Id}_${user2Id}" else "${user2Id}_${user1Id}"
    }

    // Send Invitation Request to target user by Email
    suspend fun sendInvitation(targetEmail: String): Result<Boolean> {
        return try {
            val currentUid = firebaseAuth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))
            val currentEmail = firebaseAuth.currentUser?.email ?: ""
            val currentName = currentEmail.substringBefore("@")

            // Search user document matching target email
            val userQuery = firestore.collection("users")
                .whereEqualTo("email", targetEmail.trim())
                .get()
                .await()

            val targetUserDoc = userQuery.documents.firstOrNull()
                ?: return Result.failure(Exception("No user registered with email: $targetEmail"))
            val targetUid = targetUserDoc.id

            val notificationId = System.currentTimeMillis().toString()
            val notificationMap = mapOf(
                "id" to notificationId,
                "type" to "invitation",
                "title" to "Chat Invitation",
                "message" to "$currentName wants to connect with you!",
                "senderUid" to currentUid,
                "senderName" to currentName,
                "timestamp" to java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date()),
                "isRead" to false,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            firestore.collection("users")
                .document(targetUid)
                .collection("notifications")
                .document(notificationId)
                .set(notificationMap)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Observe real-time App Notifications (Invitations, Features, Settings)
    fun observeNotifications(userId: String): Flow<List<AppNotification>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val notifications = snapshot.documents.mapNotNull { doc ->
                        AppNotification(
                            id = doc.id,
                            type = doc.getString("type") ?: "invitation",
                            title = doc.getString("title") ?: "",
                            message = doc.getString("message") ?: "",
                            senderUid = doc.getString("senderUid") ?: "",
                            senderName = doc.getString("senderName") ?: "",
                            timestamp = doc.getString("timestamp") ?: "",
                            isRead = doc.getBoolean("isRead") ?: false
                        )
                    }
                    trySend(notifications)
                }
            }

        awaitClose { listener.remove() }
    }

    // Accept Invitation (Establishes Connected Contact relationship in both accounts)
    suspend fun acceptInvitation(notification: AppNotification) {
        val currentUid = firebaseAuth.currentUser?.uid ?: return
        val currentEmail = firebaseAuth.currentUser?.email ?: ""
        val currentName = currentEmail.substringBefore("@")

        val chatId = getChatId(currentUid, notification.senderUid)

        // Save connected contact for receiver
        firestore.collection("users").document(currentUid)
            .collection("contacts").document(notification.senderUid)
            .set(mapOf("uid" to notification.senderUid, "name" to notification.senderName, "chatId" to chatId))

        // Save connected contact for sender
        firestore.collection("users").document(notification.senderUid)
            .collection("contacts").document(currentUid)
            .set(mapOf("uid" to currentUid, "name" to currentName, "chatId" to chatId))

        // Remove accepted notification
        firestore.collection("users").document(currentUid)
            .collection("notifications").document(notification.id)
            .delete()
            .await()
    }

    // Decline Invitation
    suspend fun declineInvitation(notificationId: String) {
        val currentUid = firebaseAuth.currentUser?.uid ?: return
        firestore.collection("users").document(currentUid)
            .collection("notifications").document(notificationId)
            .delete()
            .await()
    }
}