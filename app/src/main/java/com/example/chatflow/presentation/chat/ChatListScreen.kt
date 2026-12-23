package com.example.chatflow.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chatflow.data.remote.AppNotificationDataSource
import com.example.chatflow.data.remote.FirebaseAuthDataSource
import com.example.chatflow.data.remote.FirebaseFirestoreDataSource

val GlassBackground = Brush.verticalGradient(
    colors = listOf(Color(0xFF262933), Color(0xFF14151A), Color(0xFF0F1013))
)
val GlassCard = Color(0xFF262932)
val GlassDockBg = Color(0xFF22242B)
val OnlineGreen = Color(0xFF34C759)
val LiveRed = Color(0xFFFF3B30)

val ActiveTabGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFFD1BD), Color(0xFFFBE4E8), Color(0xFFD6EAFF))
)

data class CommunityGroup(
    val id: String,
    val title: String,
    val description: String,
    val memberCount: String,
    val iconEmoji: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onChatClick: (chatId: String, recipientName: String) -> Unit,
    onProfileClick: () -> Unit = {},
    onContactProfileClick: (userId: String, userName: String, userEmail: String) -> Unit = { _, _, _ -> },
    onNotificationClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val currentUserId = remember { FirebaseAuthDataSource().currentUser?.uid ?: "" }
    val currentUserName =
        remember { FirebaseAuthDataSource().currentUser?.email?.substringBefore("@") ?: "Me" }
    val firestoreDataSource = remember { FirebaseFirestoreDataSource() }
    val notificationDataSource = remember { AppNotificationDataSource() }

    val userList by firestoreDataSource.observeUsers(currentUserId)
        .collectAsState(initial = emptyList())

    // Observe unread notifications count
    val notificationList by notificationDataSource.observeNotifications(currentUserId)
        .collectAsState(initial = emptyList())
    val unreadNotificationsCount = remember(notificationList) { notificationList.count { !it.isRead } }

    var selectedFilter by remember { mutableStateOf("All") }
    var selectedDockTab by remember { mutableIntStateOf(0) } // 0: Chats, 1: Calls, 2: Community
    val filterCategories = listOf("All", "Favorites", "Work", "Groups")

    // Single Official Community
    val communityList = listOf(
        CommunityGroup(
            id = "comm_1",
            title = "ChatFlow Official Community",
            description = "All members • In Progress 🚀",
            memberCount = "Active",
            iconEmoji = "💬"
        )
    )

    val filteredUsers = remember(userList, selectedFilter) {
        when (selectedFilter) {
            "Favorites" -> userList.take(2)
            "Work" -> userList.drop(1)
            "Groups" -> emptyList()
            else -> userList
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (selectedDockTab) {
                        1 -> "Calls"
                        2 -> "Community"
                        else -> "Chats"
                    },
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Search Icon
                    GlassIconButton(
                        icon = Icons.Default.Search,
                        contentDescription = "Search",
                        onClick = {}
                    )

                    // Notification Bell Icon with Red Unread Badge Dot
                    Box {
                        GlassIconButton(
                            icon = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            onClick = onNotificationClick
                        )
                        if (unreadNotificationsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(LiveRed)
                            )
                        }
                    }

                    // Settings Icon
                    GlassIconButton(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "Settings",
                        onClick = onSettingsClick
                    )
                }
            }

            // Show Content based on selected dock tab
            when (selectedDockTab) {
                1 -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recent calls",
                            color = Color(0xFF8E8E93),
                            fontSize = 15.sp
                        )
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Official Community",
                                color = Color(0xFF8E8E93),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        items(communityList) { group ->
                            CommunityGroupRow(
                                group = group,
                                onClick = { onChatClick(group.id, group.title) }
                            )
                        }
                    }
                }

                else -> {
                    // Chats Tab Content
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        item {
                            StoryAvatarItem(
                                name = currentUserName,
                                isMe = true,
                                isOnline = true,
                                onAvatarClick = onProfileClick
                            )
                        }

                        items(userList) { user ->
                            StoryAvatarItemWithStatus(
                                user = user,
                                firestoreDataSource = firestoreDataSource,
                                onAvatarClick = { onContactProfileClick(user.uid, user.displayName, user.email) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(filterCategories) { category ->
                            val isSelected = category == selectedFilter
                            val chipBackground = if (isSelected) {
                                Brush.verticalGradient(listOf(Color(0xFF4E5260), Color(0xFF343844)))
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.07f),
                                        Color.White.copy(alpha = 0.04f)
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(chipBackground)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.25f) else Color.White.copy(
                                            alpha = 0.08f
                                        ),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedFilter = category }
                                    .padding(horizontal = 20.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = category,
                                    color = if (isSelected) Color.White else Color(0xFF8E8E93),
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    if (filteredUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (userList.isEmpty()) "No registered users found" else "No chats in '$selectedFilter'",
                                color = Color(0xFF8E8E93),
                                fontSize = 15.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(bottom = 95.dp)
                        ) {
                            items(filteredUsers) { user ->
                                val chatId = firestoreDataSource.getChatId(currentUserId, user.uid)
                                UserChatItemRow(
                                    user = user,
                                    chatId = chatId,
                                    firestoreDataSource = firestoreDataSource,
                                    onClick = { onChatClick(chatId, user.displayName) },
                                    onAvatarClick = { onContactProfileClick(user.uid, user.displayName, user.email) }
                                )
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.06f),
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Glass Bottom Dock (Chats, Calls, Community)
        FloatingGlassBottomDock(
            selectedTab = selectedDockTab,
            onTabSelect = { selectedDockTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun StoryAvatarItemWithStatus(
    user: FirebaseFirestoreDataSource.UserItem,
    firestoreDataSource: FirebaseFirestoreDataSource,
    onAvatarClick: () -> Unit
) {
    val userStatus by remember(user.uid) {
        firestoreDataSource.observeUserStatus(user.uid)
    }.collectAsState(initial = FirebaseFirestoreDataSource.UserStatus())

    StoryAvatarItem(
        name = user.displayName,
        isMe = false,
        isOnline = userStatus.isOnline,
        onAvatarClick = onAvatarClick
    )
}

@Composable
private fun CommunityGroupRow(
    group: CommunityGroup,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(GlassCard)
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = group.iconEmoji,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = group.description,
                color = Color(0xFF8E8E93),
                fontSize = 13.sp
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF8E8E93),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun StoryAvatarItem(
    name: String,
    isMe: Boolean,
    isOnline: Boolean,
    onAvatarClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(62.dp)
            .clickable(onClick = onAvatarClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GlassCard)
                    .border(
                        width = if (isOnline) 2.dp else 1.dp,
                        color = if (isOnline) OnlineGreen else Color.White.copy(alpha = 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            if (isMe) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(LiveRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Story",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else if (isOnline) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(OnlineGreen)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = name,
            color = Color(0xFFC7C7CC),
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun UserChatItemRow(
    user: FirebaseFirestoreDataSource.UserItem,
    chatId: String,
    firestoreDataSource: FirebaseFirestoreDataSource,
    onClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val lastMessageInfo by remember(chatId) {
        firestoreDataSource.observeLastMessage(chatId)
    }.collectAsState(initial = null)

    // Real-Time Online Status
    val userStatus by remember(user.uid) {
        firestoreDataSource.observeUserStatus(user.uid)
    }.collectAsState(initial = FirebaseFirestoreDataSource.UserStatus())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Clickable Avatar Box
        Box(
            modifier = Modifier.clickable(onClick = onAvatarClick)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(GlassCard)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.displayName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            if (userStatus.isOnline) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF14151A))
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(OnlineGreen)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.displayName,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DoneAll,
                    contentDescription = null,
                    tint = Color(0xFF8E8E93),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = lastMessageInfo?.text ?: "No messages yet",
                    color = Color(0xFF8E8E93),
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = lastMessageInfo?.timeStamp?.ifEmpty { "Just now" } ?: "",
                color = Color(0xFF8E8E93),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (lastMessageInfo != null && lastMessageInfo!!.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(LiveRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${lastMessageInfo!!.unreadCount}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomDock(
    selectedTab: Int,
    onTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple("Chats", Icons.Default.ChatBubble, 0),
        Triple("Calls", Icons.Default.Call, 1),
        Triple("Community", Icons.Default.Groups, 2)
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(GlassDockBg)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(32.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (label, icon, index) ->
            val isSelected = selectedTab == index
            DockTabItemWithName(
                label = label,
                icon = icon,
                isSelected = isSelected,
                onClick = { onTabSelect(index) }
            )
        }
    }
}

@Composable
private fun DockTabItemWithName(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    if (isSelected) {
        Row(
            modifier = Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ActiveTabGradient)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF14151A),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = Color(0xFF14151A),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        Row(
            modifier = Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF8E8E93),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = Color(0xFF8E8E93),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
