package com.example.chatflow.domain.repository

import com.example.chatflow.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface ChatRepository
{
    // 1. Observe messages saved in Room SQLite database
    fun getMessage(chatId : String): Flow<List<MessageEntity>>

    //2. save a message into room SQLite database
    suspend fun sendMessage(message: MessageEntity)

    suspend fun markMessageAsRead(chatId: String ,currentUserId : String)
}