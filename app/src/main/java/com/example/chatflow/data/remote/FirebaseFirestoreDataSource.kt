package com.example.chatflow.data.remote

import android.net.Uri
import com.example.chatflow.data.local.entity.MessageEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseFirestoreDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    // Upload an image Uri to Firebase Storage and return download URL
    suspend fun uploadImage(uri: Uri): String {
        val fileName = "chat_images/${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child(fileName)
        storageRef.putFile(uri).await()
        return storageRef.downloadUrl.await().toString()
    }

    // Observe messages for a specific chat in real-time from Firestore
    fun observeMessages(chatId: String): Flow<List<MessageEntity>> = callbackFlow {
        val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val listener = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        val id = doc.id
                        val text = doc.getString("text") ?: ""
                        val senderName = doc.getString("senderName") ?: "Unknown"
                        val timeStamp = doc.getString("timeStamp") ?: "Just now"
                        val imageUrl = doc.getString("imageUrl")
                        val isFromMe = (senderName == currentUid)

                        MessageEntity(
                            id = id,
                            chatId = chatId,
                            senderName = senderName,
                            text = text,
                            timeStamp = timeStamp,
                            isFromMe = isFromMe,
                            imageUrl = imageUrl
                        )
                    }
                    trySend(messages)
                }
            }

        awaitClose { listener.remove() }
    }

    // Send a message (text or image) to Firestore
    suspend fun sendMessage(chatId: String, message: MessageEntity) {
        val messageMap = mutableMapOf<String, Any?>(
            "id" to message.id,
            "senderName" to message.senderName,
            "text" to message.text,
            "timeStamp" to message.timeStamp,
            "isFromMe" to message.isFromMe,
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        if (message.imageUrl != null) {
            messageMap["imageUrl"] = message.imageUrl
        }
        firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(message.id)
            .set(messageMap)
            .await()
    }

    data class UserItem(
        val uid: String = "",
        val email: String = "",
        val displayName: String = ""
    )

    // Observe all registered users except current user
    fun observeUsers(currentUserId: String): Flow<List<UserItem>> = callbackFlow {
        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val userList = snapshot.documents.mapNotNull { doc ->
                        val uid = doc.getString("uid") ?: doc.id
                        val email = doc.getString("email") ?: ""
                        val displayName = doc.getString("displayName") ?: email.substringBefore("@")

                        UserItem(uid = uid, email = email, displayName = displayName)
                    }.filter { it.uid != currentUserId }

                    trySend(userList)
                }
            }

        awaitClose { listener.remove() }
    }

    fun getChatId(user1Id: String, user2Id: String): String {
        return if (user1Id < user2Id) "${user1Id}_${user2Id}" else "${user2Id}_${user1Id}"
    }

    // Data class for holding the dynamic latest message preview & unread count
    data class LastMessageInfo(
        val text: String = "",
        val timeStamp: String = "",
        val unreadCount: Int = 0
    )
    // Mark all incoming messages for this chat as read in Firestore

    suspend fun markMessageAsRead(chatId: String ,currentUserId: String)
    {
        try {
            val unreadDocs = firestore.collection("chats")
                .document(chatId)
                .collection("messages")
                .whereNotEqualTo("senderName" ,currentUserId)
                .get()
                .await()

            for(doc in unreadDocs.documents)
            {
                val sender = doc.getString("senderName")?:""
                val isRead = doc.getBoolean("isRead")?:false
                // Mark as read if the message was sent by the other person and isn't read yet
                if(sender != currentUserId && ! isRead)
                {
                    doc.reference.update("isRead",true)
                }
            }
        } catch (
            e : Exception
        )
        {
            e.printStackTrace()
        }
    }

    // Observe the latest message & unread count for a given chat in real-time
    fun observeLastMessage(chatId: String): Flow<LastMessageInfo?> = callbackFlow {
        val currentUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val listener = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val lastDoc = snapshot.documents.first()
                    val text = lastDoc.getString("text")?.ifEmpty { "📷 Photo" }
                        ?: if (lastDoc.getString("imageUrl") != null) "📷 Photo" else ""
                    val timeStamp = lastDoc.getString("timeStamp") ?: ""

                    // Dynamic Unread Count (messages sent by the other user)
                    val unreadCount = snapshot.documents.count { doc ->
                        val isRead = doc.getBoolean("isRead")?:false
                        doc.getString("senderName") != currentUid && !isRead
                    }

                    trySend(
                        LastMessageInfo(
                            text = text,
                            timeStamp = timeStamp,
                            unreadCount = unreadCount
                        )
                    )
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }


    // Data class holding presence information
    data class UserStatus(
        val isOnline: Boolean = false,
        val lastSeenFormatted: String = "Offline"
    )

    // Update current user's online status in Firestore
    fun setUserOnlineStatus(isOnline: Boolean) {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        val statusMap = mapOf(
            "isOnline" to isOnline,
            "lastSeen" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid).update(statusMap)
    }

    // Observe any user's real-time online status & last seen timestamp
    fun observeUserStatus(userId: String): Flow<UserStatus> = callbackFlow {
        val listener = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val isOnline = snapshot.getBoolean("isOnline") ?: false
                    val timestamp = snapshot.getTimestamp("lastSeen")?.toDate()
                    val formattedTime = if (timestamp != null) {
                        java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                            .format(timestamp)
                    } else "recently"

                    trySend(
                        UserStatus(
                            isOnline = isOnline,
                            lastSeenFormatted = if (isOnline) "Online" else "Last seen at $formattedTime"
                        )
                    )
                } else {
                    trySend(UserStatus(isOnline = false, lastSeenFormatted = "Offline"))
                }
            }

        awaitClose { listener.remove() }
    }
}



