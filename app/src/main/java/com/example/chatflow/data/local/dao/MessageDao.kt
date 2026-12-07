package com.example.chatflow.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.chatflow.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao
{
    // 1. Insert a message (uses coroutines `suspend`)
    // if a message with the same ID already exists, replace it (prevents duplicate crash bugs).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
    // 1. Insert a message (uses coroutines `suspend`)
    @Query("SELECT * FROM message WHERE chatId = :chatId")
    fun observeMessages(chatId : String) : Flow<List<MessageEntity>>
}