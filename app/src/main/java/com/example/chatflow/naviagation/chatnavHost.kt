package com.example.chatflow.naviagation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.chatflow.data.remote.FirebaseAuthDataSource
import com.example.chatflow.naviagation.NavKey.*
import com.example.chatflow.presentation.auth.LoginScreen
import com.example.chatflow.presentation.auth.WelcomeScreen
import com.example.chatflow.presentation.chat.ChatDetailScreen
import com.example.chatflow.presentation.chat.ChatListScreen
import com.example.chatflow.presentation.notification.NotificationScreen
import com.example.chatflow.presentation.profile.ContactProfileScreen
import com.example.chatflow.presentation.profile.ProfileScreen
import com.example.chatflow.presentation.settings.SettingsScreen

@Composable
fun ChatNavHost() {
    // Determine initial screen instantly on launch
    val currentUser = remember { FirebaseAuthDataSource().currentUser }
    val initialKey = if (currentUser != null) NavKey.ChatList else NavKey.Welcome

    val backstack = remember { mutableStateListOf<NavKey>(initialKey) }

    NavDisplay(
        backStack = backstack,
        onBack = {
            if (backstack.size > 1) {
                backstack.removeAt(backstack.size - 1)
            }
        },
        entryProvider = { key ->
            NavEntry(key = key) {
                when (key) {
                    is NavKey.Welcome -> {
                        WelcomeScreen(
                            onGetStartedClick = { backstack.add(NavKey.Register) },
                            onLoginClick = { backstack.add(NavKey.Login) }
                        )
                    }

                    is NavKey.ChatList -> {
                        ChatListScreen(
                            onChatClick = { chatId, recipientName ->
                                backstack.add(ChatDetail(chatId, recipientName))
                            },
                            onProfileClick = {
                                backstack.add(NavKey.Profile)
                            },
                            onContactProfileClick = { userId, userName, userEmail ->
                                backstack.add(ContactProfile(userId, userName, userEmail))
                            },
                            onNotificationClick = {
                                backstack.add(NavKey.Notifications)
                            },
                            onSettingsClick = {
                                backstack.add(NavKey.Settings)
                            },
                            onLogoutClick = {
                                FirebaseAuthDataSource().signOut()
                                backstack.clear()
                                backstack.add(NavKey.Welcome)
                            }
                        )
                    }

                    is NavKey.ChatDetail -> {
                        ChatDetailScreen(
                            chatId = key.chatId,
                            recipientName = key.recipientName,
                            onBackClick = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                }
                            },
                            onContactProfileClick = { userId, userName, userEmail ->
                                backstack.add(ContactProfile(userId, userName, userEmail))
                            }
                        )
                    }

                    is NavKey.Login -> {
                        LoginScreen(
                            isRegisterMode = false,
                            onAuthSuccess = {
                                backstack.clear()
                                backstack.add(NavKey.ChatList)
                            },
                            onBackClick = { if (backstack.size > 1) backstack.removeAt(backstack.size - 1) }
                        )
                    }

                    is NavKey.Register -> {
                        LoginScreen(
                            isRegisterMode = true,
                            onAuthSuccess = {
                                backstack.clear()
                                backstack.add(NavKey.ChatList)
                            },
                            onBackClick = { if (backstack.size > 1) backstack.removeAt(backstack.size - 1) }
                        )
                    }

                    is NavKey.Profile -> {
                        ProfileScreen(
                            onBackClick = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                }
                            },
                            onLogoutClick = {
                                FirebaseAuthDataSource().signOut()
                                backstack.clear()
                                backstack.add(NavKey.Welcome)
                            }
                        )
                    }

                    is NavKey.ContactProfile -> {
                        ContactProfileScreen(
                            userId = key.userId,
                            userName = key.userName,
                            userEmail = key.userEmail,
                            onBackClick = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                }
                            },
                            onStartChatClick = { chatId, recipientName ->
                                backstack.add(ChatDetail(chatId, recipientName))
                            }
                        )
                    }

                    is NavKey.Notifications -> {
                        NotificationScreen(
                            onBackClick = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                }
                            }
                        )
                    }

                    is NavKey.Settings -> {
                        SettingsScreen(
                            onBackClick = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                }
                            },
                            onProfileClick = {
                                backstack.add(NavKey.Profile)
                            },
                            onLogoutClick = {
                                FirebaseAuthDataSource().signOut()
                                backstack.clear()
                                backstack.add(NavKey.Welcome)
                            }
                        )
                    }

                    else -> {}
                }
            }
        }
    )
}
