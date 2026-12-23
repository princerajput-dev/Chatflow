package com.example.chatflow.naviagation

import kotlinx.serialization.Serializable

sealed interface NavKey {
    @Serializable
    data object Welcome : NavKey

    @Serializable
    data object Login : NavKey

    @Serializable
    data object Register : NavKey

    @Serializable
    data object ChatList : NavKey

    @Serializable
    data class ChatDetail(val chatId: String, val recipientName: String) : NavKey

    @Serializable
    data object Profile : NavKey

    @Serializable
    data class ContactProfile(val userId: String, val userName: String, val userEmail: String) : NavKey

    @Serializable
    data object Settings : NavKey

    @Serializable
    data object Notifications : NavKey

    @Serializable
    data object Splash : NavKey
}
