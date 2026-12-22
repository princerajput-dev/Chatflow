package com.example.chatflow.data.repository

import com.example.chatflow.data.local.dao.MessageDao
import com.example.chatflow.data.local.entity.MessageEntity
import com.example.chatflow.data.remote.FirebaseFirestoreDataSource
import com.example.chatflow.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ChatRepositoryImpl(
    private val messageDao: MessageDao ,
    private  val firestoreDataSource: FirebaseFirestoreDataSource
) : ChatRepository {
    override fun getMessage(chatId: String): Flow<List<MessageEntity>> {
        return firestoreDataSource.observeMessages(chatId)
    }

    override suspend fun sendMessage(message: MessageEntity) {
        // 3. Send message to Firestore (which updates all listeners in real-time)
        firestoreDataSource.sendMessage(message.chatId ,message)
        messageDao.insertMessage(message)
       // Optional: Also cache locally in Room if offline caching is needed
        // messageDao.insertMessage(message)
    }

    override suspend fun markMessageAsRead(chatId: String, currentUserId: String) {
        firestoreDataSource.markMessageAsRead(chatId ,currentUserId)
    }

}
