package com.example.chatflow.presentation.chat

data class ChatUiState(
    val message : List<MessageSample> = emptyList() ,
    val inputText: String ="" ,
    val isLoading : Boolean = false
)

