package com.example.chatflow.presentation.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.chatflow.data.local.ChatDatabase
import com.example.chatflow.data.remote.FirebaseFirestoreDataSource
import com.example.chatflow.presentation.profile.UserProfileSheet

val ChatGlassBg = Brush.verticalGradient(
    colors = listOf(Color(0xFF262933), Color(0xFF14151A), Color(0xFF0F1013))
)
val TimeGreen = Color(0xFF4CD964)

data class MessageSample(
    val id: String,
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val imageUrl: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chatId: String,
    recipientName: String,
    onBackClick: () -> Unit,
    onContactProfileClick: (userId: String, userName: String, userEmail: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val database = remember { ChatDatabase.getDatabase(context) }
    val firestoreDataSource = remember { FirebaseFirestoreDataSource() }
    val repository = remember {
        com.example.chatflow.data.repository.ChatRepositoryImpl(
            database.messageDao(),
            firestoreDataSource
        )
    }

    val viewModel: ChatViewModel = viewModel(
        key = chatId,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatViewModel(repository, chatId = chatId) as T
            }
        }
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { viewModel.sendImageMessage(it) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Track initial load state per chat (Fixes initial open flickering)
    var isInitialLoad by remember(chatId) {
        mutableStateOf(true)
    }

    // Real-time Contact Profile Modal Sheet state
    var showProfileSheet by remember { mutableStateOf(false) }

    // Real-Time Online Status & Last Seen for the recipient
    val userStatus by remember(chatId) {
        firestoreDataSource.observeUserStatus(chatId)
    }.collectAsState(initial = FirebaseFirestoreDataSource.UserStatus())

    // Smart Scroll: Instant jump on initial load, smooth scroll on new messages
    LaunchedEffect(uiState.message.size) {
        if (uiState.message.isNotEmpty()) {
            if (isInitialLoad) {
                listState.scrollToItem(uiState.message.size - 1)
                isInitialLoad = false
            } else {
                listState.animateScrollToItem(uiState.message.size - 1)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatGlassBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // Clean, Spacious Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                GlassIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    size = 36.dp
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Clickable Contact Info Group (Avatar + Name)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onContactProfileClick(chatId, recipientName, "$recipientName@chatflow.com") }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar with real-time Online Green / Gray Dot
                    Box(
                        modifier = Modifier.size(38.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF383C46))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = recipientName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (userStatus.isOnline) TimeGreen else Color(0xFF8E8E93))
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Username & Subtitle Column
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = recipientName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (chatId.startsWith("comm_")) "Community Group" else userStatus.lastSeenFormatted,
                            color = if (userStatus.isOnline) TimeGreen else Color(0xFF8E8E93),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Compact Right Action Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassIconButton(
                        icon = Icons.Default.Call,
                        contentDescription = "Call",
                        onClick = {},
                        size = 36.dp
                    )
                    GlassIconButton(
                        icon = Icons.Default.Videocam,
                        contentDescription = "Video",
                        onClick = {},
                        size = 36.dp
                    )
                    GlassIconButton(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "More",
                        onClick = { showProfileSheet = true },
                        size = 36.dp
                    )
                }
            }

            // Message List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dynamic Timestamp Header
                if (uiState.message.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.message.firstOrNull()?.timestamp ?: "Today",
                                color = TimeGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                items(uiState.message) { message ->
                    GlassMessageBubble(message = message, recipientName = recipientName)
                }
            }

            // Glassmorphic Input Bar
            GlassMessageInputBar(
                text = uiState.inputText,
                onTextChange = { viewModel.onInputTextType(it) },
                onSendClick = { viewModel.sendMessage() },
                onAttachImageClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.navigationBarsPadding()
            )
        }

        // Clickable Contact Profile Modal Sheet
        if (showProfileSheet) {
            UserProfileSheet(
                user = FirebaseFirestoreDataSource.UserItem(
                    uid = chatId,
                    email = "$recipientName@chatflow.com",
                    displayName = recipientName
                ),
                userStatus = userStatus,
                onDismissRequest = { showProfileSheet = false },
                onStartChatClick = { showProfileSheet = false }
            )
        }

        // Loading Overlay while Uploading Photo
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = TimeGreen,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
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
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun GlassMessageBubble(
    message: MessageSample,
    recipientName: String
) {
    val alignment = if (message.isFromMe) Alignment.CenterEnd else Alignment.CenterStart

    val bubbleBrush = if (message.isFromMe) {
        Brush.horizontalGradient(listOf(Color(0xFF3D4452), Color(0xFF2D323C)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF282B34), Color(0xFF1E2027)))
    }

    val borderAlpha = if (message.isFromMe) 0.2f else 0.1f

    val bubbleShape = if (message.isFromMe) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            if (!message.isFromMe) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF383C46))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = recipientName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(bubbleBrush)
                    .border(1.dp, Color.White.copy(alpha = borderAlpha), bubbleShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (!message.isFromMe) {
                    Text(
                        text = recipientName,
                        color = Color(0xFFA0A5B1),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                if (!message.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = message.imageUrl,
                        contentDescription = "Shared Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    if (message.text.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.timestamp,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp
                    )
                    if (message.isFromMe) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = TimeGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassMessageInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachImageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Multi-line Scrollable Glass Capsule Input Field
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Type here", color = Color(0xFF8E8E93)) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp, max = 120.dp), // Dynamically expands & scrolls when text is long
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            IconButton(onClick = onAttachImageClick) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Camera",
                    tint = Color(0xFF8E8E93)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF4C505C), Color(0xFF343844))))
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = if (text.isNotBlank()) onSendClick else onAttachImageClick
            ) {
                Icon(
                    imageVector = if (text.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Add,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
