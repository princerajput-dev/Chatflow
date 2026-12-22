package com.example.chatflow.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatflow.data.local.entity.MessageEntity
import com.example.chatflow.data.remote.FirebaseFirestoreDataSource
import com.example.chatflow.domain.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository,
    private val chatId: String
) : ViewModel() {
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // 1. Private mutable state (only the ViewModel can change this)
    private val _uiState = MutableStateFlow(ChatUiState())

    // 2. Public read-only state (the UI observes this)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        // 1. Automatically observe messages from Room SQLite database on startup!
        observeMessages()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            repository.getMessage(chatId).collect { messageEntities ->
                val uiMessages = messageEntities.map { entity ->
                    MessageSample(
                        id = entity.id,
                        text = entity.text,
                        timestamp = entity.timeStamp,
                        isFromMe = entity.isFromMe ,
                        imageUrl = entity.imageUrl
                    )
                }

                _uiState.update { currentState ->
                    currentState.copy(message = uiMessages)
                }
                // Automatically clear unread badges as soon as messages load!
                markMessageAsRead()
            }
        }
    }

    // 3. User action: When typing in the text field
    fun onInputTextType(newText: String) {
        _uiState.update { currentState ->
            currentState.copy(inputText = newText)
        }
    }

    // 4. User action: When tapping the Send button
    fun sendMessage() {
        val currentText = _uiState.value.inputText.trim()
        // format current time dynamically
        val currentTimeFormatted = java.text.SimpleDateFormat(
            "hh:mm a",
            java.util.Locale.getDefault()
        ).format(java.util.Date())
        if (currentText.isEmpty()) return
        //create our new message
        val newMessageEntity = MessageEntity(
            id = System.currentTimeMillis().toString(),
            chatId = chatId,
            senderName = currentUserId,
            text = currentText,
            timeStamp = currentTimeFormatted,
            isFromMe = true
        )
        // 2. Save message into Room SQLite database in background coroutine
        viewModelScope.launch {
            repository.sendMessage(newMessageEntity)
        }
        _uiState.update { currentState ->
            currentState.copy(
                inputText = "" // clear input field
            )
        }
    }

    fun sendImageMessage(uri: android.net.Uri) {
        val currentTimeFormatted = java.text.SimpleDateFormat(
            "hh:mm a",
            java.util.Locale.getDefault()
        ).format(java.util.Date())

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val firestoreDataSource = FirebaseFirestoreDataSource()
                val imageUrl = firestoreDataSource.uploadImage(uri)

                val newMessageEntity = MessageEntity(
                    id = System.currentTimeMillis().toString(),
                    chatId = chatId,
                    senderName = currentUserId,
                    text = "",
                    timeStamp = currentTimeFormatted,
                    isFromMe = true,
                    imageUrl = imageUrl
                )
                repository.sendMessage(newMessageEntity)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }


    init {
        observeMessages()
        markMessageAsRead()
    }
    fun markMessageAsRead()
    {
        viewModelScope.launch {
            repository.markMessageAsRead(chatId ,currentUserId)
        }
    }

}