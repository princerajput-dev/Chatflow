package com.example.chatflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message")
data class MessageEntity(
    @PrimaryKey
    val id : String,
    val chatId : String,
    val senderName : String,
    val text : String,
    val timeStamp : String,
    val isFromMe : Boolean,
    val imageUrl: String? = null ,
    val isRead: Boolean = false
)