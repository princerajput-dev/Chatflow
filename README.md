<p align="center">
  <img src="docs/previews/banner.jpg" alt="ChatFlow Banner" width="100%" />
</p>

<p align="center">
  <strong>Fast, modern, glassmorphic real-time messaging for Android.</strong><br />
  Built with Kotlin, Jetpack Compose, Material 3, Navigation 3, Room, and Firebase.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20Storage-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase" />
  <img src="https://img.shields.io/badge/Room-2.8.5-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Room" />
  <img src="https://img.shields.io/badge/Navigation%203-1.2.2-0F9D58?style=for-the-badge&logo=android&logoColor=white" alt="Navigation 3" />
  <img src="https://img.shields.io/badge/Min%20SDK-26-34C759?style=for-the-badge&logo=android&logoColor=white" alt="Min SDK 26" />
  <img src="https://img.shields.io/badge/Target%20SDK-37-1A73E8?style=for-the-badge&logo=android&logoColor=white" alt="Target SDK 37" />
</p>

---

## ✨ About ChatFlow

**ChatFlow** is an Android messaging app designed around a sleek **dark glassmorphic UI** (`#262933` → `#14151A` → `#0F1013` gradients, translucent frosted surfaces, subtle hairline borders, and vivid `#4CD964` presence accents).

Under the hood, it combines **Firebase Authentication**, **Cloud Firestore**, and **Firebase Storage** for real-time messaging, image sharing, chat invitations, and online/last-seen presence, alongside **Room** for local message persistence and **Jetpack Navigation 3** with `@Serializable` type-safe routes.

---

## 📸 Previews

### Concept Showcase

<p align="center">
  <img src="docs/previews/showcase.jpg" alt="ChatFlow UI Showcase — Welcome, Chat List, and Chat Detail" width="100%" />
</p>

### Live Compose UI Renders

> Rendered directly from the project's Jetpack Compose screens.

| Splash Screen | Welcome Screen | Chat Bubbles | Settings Screen |
| :---: | :---: | :---: | :---: |
| <img src="docs/previews/splash.png" alt="Splash Screen Preview" width="210" /> | <img src="docs/previews/welcome.png" alt="Welcome Screen Preview" width="210" /> | <img src="docs/previews/chat_bubbles.png" alt="WhatsApp-Style Chat Bubbles Preview" width="210" /> | <img src="docs/previews/settings.png" alt="Settings Screen Preview" width="210" /> |
| Frosted glass logo & tagline | Ambient glow onboarding | Green sent & white received bubbles | Account, preferences & sign-out |

---

## 🚀 Key Features

- **🔐 Authentication & Onboarding**
  - Email/Password **Sign In** and **Create Account** powered by Firebase Auth.
  - Auto-routes returning users straight to `ChatList` and signed-out users to `Welcome`.
  - Frosted glass inputs with password visibility toggle and inline error badges.
  - Official Android 12+ Splash Screen API (`androidx.core:core-splashscreen`) + custom glassmorphic splash composable.
- **💬 Real-Time Messaging**
  - Live one-on-one chat streams via Firestore `callbackFlow` snapshot listeners.
  - Deterministic chat IDs (`user1_user2`) so both participants always share the same conversation document.
  - Unread message counts, last-message previews, and automatic mark-as-read on conversation open.
- **🖼️ Image Sharing**
  - Upload photos to **Firebase Storage** (`chat_images/`) and render them smoothly inside chat bubbles with **Coil**.
- **🟢 Real-Time Presence & Last Seen**
  - Lifecycle-aware presence tracking in `MainActivity` (`onResume` → online, `onPause` → offline + server timestamp).
  - Live online status dots and formatted `"Last seen at hh:mm a"` indicators across the chat list, contact profile, and bottom sheet.
  - Automatically sets users offline before clearing their Firebase Auth session on sign-out.
- **📩 Chat Invitations & In-App Notifications**
  - Send chat invitations by email from a contact's profile.
  - Real-time notification feed supporting `invitation`, `feature`, `theme`, and `settings` notification types.
  - **Accept / Decline** actions that establish mutual contact relationships in both users' Firestore accounts.
- **👥 Profiles & Contact Info**
  - Dedicated `ProfileScreen` for the current user's account details.
  - `ContactProfileScreen` and modal `UserProfileSheet` displaying avatar, live presence, email, invitation action, and quick-message button.
- **🗄️ Local Database Layer (Room)**
  - Singleton `ChatDatabase` (`chatFlow_database`) with `MessageEntity` and `MessageDao` using KSP annotation processing.
  - Sent messages are written to both Firestore and the local Room database via `ChatRepositoryImpl`.
- **🧭 Type-Safe Navigation 3**
  - Built on `androidx.navigation3` (`NavDisplay` + `NavEntry`) with `@Serializable` `NavKey` destinations and Kotlinx Serialization.
- **🎨 Glassmorphic Dark Design System**
  - Edge-to-edge layout (`enableEdgeToEdge()`) with IME-aware padding.
  - Consistent frosted-glass cards, pill buttons, floating bottom dock, and circular icon buttons.

---

## 🏗️ Architecture

ChatFlow follows a layered **MVVM + Repository** architecture separating UI, state management, domain contracts, and local/remote data sources.

```mermaid
flowchart TD
    UI["Jetpack Compose Screens\n(Welcome, Login, ChatList, ChatDetail,\nProfile, ContactProfile, Notifications, Settings)"]
    NAV["Jetpack Navigation 3\n(ChatNavHost & @Serializable NavKey)"]
    VM["ViewModels & StateFlow\n(AuthViewModel, ChatViewModel)"]
    REPO["ChatRepository\n(Domain Interface)"]
    IMPL["ChatRepositoryImpl\n(Data Layer)"]
    ROOM["Room Database\n(ChatDatabase, MessageDao, MessageEntity)"]
    FB["Firebase Services\n(Auth, Cloud Firestore, Storage)"]
    NOTIF["AppNotificationDataSource\n(Invitations & Alerts)"]

    NAV --> UI
    UI --> VM
    UI --> NOTIF
    VM --> REPO
    REPO --> IMPL
    IMPL --> ROOM
    IMPL --> FB
    NOTIF --> FB
```

### Design Tokens

| Role | Value | Usage |
| :--- | :--- | :--- |
| **Background Gradient** | `#262933` → `#14151A` → `#0F1013` | Full-screen glassmorphic canvas |
| **Frosted Glass Surface** | `Color.White.copy(alpha = 0.06f–0.08f)` | Cards, pills, input bars, icon buttons |
| **Glass Border** | `Color.White.copy(alpha = 0.10f–0.20f)` | Subtle hairline strokes |
| **Online / Active Accent** | `#4CD964` | Presence indicators, accept buttons, timestamps |
| **Brand Logo Accent** | `#FFCC00` | Overlapping golden speech bubble in app icon |
| **Muted Text** | `#8E8E93` | Subtitles, metadata, placeholders |
| **Destructive Action** | `#FF3B30` / `#FF453A` | Error badges and Sign Out button |

---

## 📂 Project Structure

```text
Chatflow/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/chatflow/
│       │   ├── MainActivity.kt                  # Edge-to-edge host, splash API, online/offline lifecycle
│       │   ├── data/
│       │   │   ├── local/
│       │   │   │   ├── ChatDatabase.kt          # Room singleton database
│       │   │   │   ├── dao/MessageDao.kt        # Insert & observe messages
│       │   │   │   └── entity/MessageEntity.kt  # Room entity schema
│       │   │   ├── remote/
│       │   │   │   ├── FirebaseAuthDataSource.kt
│       │   │   │   ├── FirebaseFirestoreDataSource.kt
│       │   │   │   └── AppNotificationDataSource.kt
│       │   │   └── repository/
│       │   │       └── ChatRepositoryImpl.kt
│       │   ├── domain/
│       │   │   └── repository/
│       │   │       └── ChatRepository.kt
│       │   ├── naviagation/
│       │   │   ├── navkey.kt                    # @Serializable Navigation 3 routes
│       │   │   └── chatnavHost.kt               # NavDisplay backstack & entry provider
│       │   ├── presentation/
│       │   │   ├── auth/                        # WelcomeScreen, LoginScreen, AuthViewModel
│       │   │   ├── chat/                        # ChatListScreen, ChatDetailsScreen, ChatViewModel, ChatUiState
│       │   │   ├── notification/                # NotificationScreen
│       │   │   ├── profile/                     # Profile.kt, ContactProfileScreen, UserProfileSheet
│       │   │   ├── settings/                    # SettingsScreen
│       │   │   └── splash/                      # SplashScreen
│       │   └── ui/theme/                        # Color.kt, Theme.kt, Type.kt
│       └── res/
│           ├── drawable/ic_chatflow_logo.xml
│           └── values/ (colors.xml, strings.xml, themes.xml)
├── docs/previews/                               # README banner, showcase & rendered Compose previews
├── gradle/libs.versions.toml                    # Centralized dependency version catalog
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 🛠️ Tech Stack

| Category | Library / Tool | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.2.10` |
| **Build System** | Android Gradle Plugin (AGP) | `9.5.3` |
| **UI Framework** | Jetpack Compose BOM / Material 3 | `2026.02.01` |
| **Icons** | Material Icons Extended | BOM-managed |
| **Navigation** | Jetpack Navigation 3 (`ui` & `runtime`) | `1.2.2` |
| **Serialization** | Kotlinx Serialization JSON | `1.8.0` |
| **Local Database** | Room (`runtime`, `ktx`, `compiler` via KSP) | `2.8.5` |
| **Annotation Processing** | KSP | `2.2.10-2.0.2` |
| **Backend & Cloud** | Firebase BOM (`auth`, `firestore`, `analytics`, `storage`) | `33.9.0` |
| **Image Loading** | Coil Compose | `2.6.0` |
| **Splash Screen** | AndroidX Core SplashScreen | `1.0.1` |
| **SDK Levels** | `minSdk` 26 / `compileSdk` 37 / `targetSdk` 37 | Java 11 |

---

## ⚡ Getting Started

### Prerequisites

- **Android Studio** (latest stable supporting AGP 9.5+ and API 37)
- **JDK 11+**
- A **Firebase Project**

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/Chatflow.git
   cd Chatflow
   ```

2. **Configure Firebase**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Register an Android app with package name `com.example.chatflow`.
   - Download `google-services.json` and place it inside `app/`.
   - Enable the following services:
     - **Authentication** → Email/Password provider
     - **Cloud Firestore** → Database (collections used: `users`, `users/{uid}/contacts`, `users/{uid}/notifications`, `chats/{chatId}/messages`)
     - **Firebase Storage** → Default bucket (used for `chat_images/`)

3. **Build & Run**
   - Open the project in Android Studio and let Gradle sync.
   - Run the `app` configuration on an emulator or physical device running **Android 8.0 (API 26)** or higher.
   - Or build from the command line:
     ```bash
     ./gradlew :app:assembleDebug
     ```

---

## 🗺️ Roadmap

- [ ] Wire **Push Notifications** (FCM) and persist the toggle in Settings
- [ ] Persist **Read Receipts** preference and display double-check indicators inside bubbles
- [ ] Full offline-first read fallback from Room when disconnected from Firestore
- [ ] Add unit & Compose UI tests for ViewModels, repository, and key screens
- [ ] Migrate `ProfileScreen` to match the dark glassmorphic visual language across the rest of the app
- [ ] Group / Community real-time messaging rooms

---

## 📝 Notes

- `app/google-services.json` is intentionally not tracked in version control — be sure to supply your own before building.
- App status is currently **v1.0.0 (In Progress)** as reflected in the in-app Settings screen.

---

<p align="center">
  Made with ❤️ using <strong>Kotlin</strong> &amp; <strong>Jetpack Compose</strong>
</p>
