# ⚡ TaskFlow

**TaskFlow** is a modern, offline-first Android task management application built using **Jetpack Compose**, **Material 3**, **Clean Architecture**, **Room Database**, **Hilt Dependency Injection**, and **Retrofit**.

---

## 🌟 Highlights & Features

- 🎨 **Modern Jetpack Compose & Material 3 UI**: Clean, responsive layout with declarative UI components, Material 3 styling, and full edge-to-edge transparent system bar support.
- ✨ **Glassmorphic Animated Splash Screen**: Multi-orb ambient background glow rendered with Compose Canvas animations, frosted glass typography scrim, and smooth `Crossfade` transitions.
- 📱 **Offline-First Task Management**:
  - Add tasks with title & description.
  - Mark tasks as completed or pending.
  - Delete unwanted tasks.
  - Automatic local database storage so your data is always accessible offline.
- 🔄 **Remote Cloud Sync**: Seamlessly fetch and merge remote tasks from a REST API (`JSONPlaceholder`) into the local database while preventing duplicates via `remoteId` indexing.
- 🗃️ **Robust Database Migration**: Embedded SQLite schema migrations (v1 to v3) supporting task priorities, categories (`Personal`, `Work`, `Study`, `Health`, `Shopping`), due dates, completion timestamps, and user authentication tables.
- 👤 **Room User Persistence**: Integrated Room SQLite `users` table to securely store user registration and login state (Name, Email, Password, Onboarding status, and active session).
- 🤖 **Embedded Local AI Engine**: Parses natural language goals (e.g., *"Meeting tomorrow at 3pm urgent work"*) into structured tasks with titles, priorities, categories, deadlines, and scheduled alarm times.
- ⏰ **Local Exact Alarm Notifications**: Integrated Android `AlarmManager` and `NotificationChannel` (`TaskAlarmReceiver`) to deliver exact local alarm notifications with sound and vibration at scheduled task times.

---
## 📸 App Screenshots

### Start & Sign-in Flow
<p align="center">
  <img src="docs/screenshots/01-splash.png" width="22%" alt="Splash"/>
  <img src="docs/screenshots/02-onboarding.png" width="22%" alt="Onboarding"/>
  <img src="docs/screenshots/03-login.png" width="22%" alt="Login"/>
  <img src="docs/screenshots/04-signup.png" width="22%" alt="Sign Up"/>
</p>

### Core Experience
<p align="center">
  <img src="docs/screenshots/05-home.png" width="22%" alt="Home"/>
  <img src="docs/screenshots/06-ai-assistant.png" width="22%" alt="AI Assistant"/>
  <img src="docs/screenshots/07-new-task.png" width="22%" alt="New Task"/>
  <img src="docs/screenshots/08-task-detail.png" width="22%" alt="Task Detail"/>
</p>

### More Screens
<p align="center">
  <img src="docs/screenshots/09-focus.png" width="22%" alt="Focus Timer"/>
  <img src="docs/screenshots/10-insights.png" width="22%" alt="Insights"/>
  <img src="docs/screenshots/11-plan.png" width="22%" alt="Plan"/>
  <img src="docs/screenshots/12-all-tasks.png" width="22%" alt="All Tasks"/>
</p>
<p align="center">
  <img src="docs/screenshots/13-projects.png" width="22%" alt="Projects"/>
  <img src="docs/screenshots/14-profile.png" width="22%" alt="Profile & Settings"/>
</p>

## 🏗️ Architecture Overview

TaskFlow follows **Google's Recommended Android Architecture Guidelines** utilizing **Clean Architecture** principles combined with the **MVVM (Model-View-ViewModel)** pattern and **Repository Pattern**.

```
com.taskflow
├── data
│   ├── local          # Room Database (AppDatabase, TaskDao, TaskEntity, UserDao, UserEntity, Migrations)
│   ├── remote         # Retrofit API Service (TaskApiService, TodoDto)
│   └── repository     # Data repositories (TaskRepository, UserRepository, DefaultTaskRepository, DefaultUserRepository)
├── di                 # Dagger Hilt Modules (DatabaseModule, NetworkModule, RepositoryModule)
├── domain
│   └── model          # Business logic entities (Task, Priority, Category, User)
└── ui
    ├── Entry          # Splash, AI Onboarding, Login screens & AuthViewModel
    ├── task           # TaskScreen & TaskViewModel
    └── theme          # Material 3 Color schemes, Typography, and Themes
```

### Data Flow Diagram

```
[ Compose UI ] ◄──StateFlow── [ ViewModels ] ◄──Flow── [ Repositories ]
      │                                                     │         │
    User                                                 (Local)   (Remote)
   Action                                                   │         │
      ▼                                                     ▼         ▼
[ ViewModels ] ────────────────────────────────────► [ Room DB ] ◄── [ Retrofit API ]
```

---

## 🛠️ Tech Stack & Libraries

| Category | Technology / Library | Description |
| :--- | :--- | :--- |
| **Language** | [Kotlin](https://kotlinlang.org/) | 100% Idiomatic Kotlin with Coroutines & Flow |
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) | Declarative UI toolkit with Material 3 |
| **Dependency Injection** | [Hilt (Dagger)](https://dagger.dev/hilt/) | Modern dependency injection framework |
| **Local Database** | [Room Persistence Library](https://developer.android.com/training/data-storage/room) | SQLite ORM storing Tasks & Users with Kotlin Coroutines & Flow |
| **Networking** | [Retrofit 2](https://square.github.io/retrofit/) & [OkHttp 3](https://square.github.io/okhttp/) | Type-safe REST client for remote synchronization |
| **JSON Parser** | [Gson](https://github.com/google/gson) | JSON conversion for network DTOs |
| **Code Generation** | [KSP (Kotlin Symbol Processing)](https://kotlinlang.org/docs/ksp-overview.html) | High-performance annotation compiler for Room & Hilt |

---

## 💾 Database Schema & Migrations //

The database (`task_flow_database`) uses **Room** to store tasks and user account details locally.

### Schema Evolution (v1 ➔ v2 ➔ v3)
- **v1**: Contained basic task attributes (`id`, `title`, `description`, `isCompleted`).
- **v2**: Upgraded table structure to support task priorities, categories, due dates, timestamps, and remote IDs (`MIGRATION_1_2`).
- **v3**: Added `users` table (`MIGRATION_2_3`) for persistent user account storage (`name`, `email`, `passwordHash`, `isLoggedIn`, `hasCompletedOnboarding`, `createdAt`).

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Ladybug (2024.2.1) or newer
- **JDK**: Java 11 or higher
- **Android SDK**: Compile SDK 37, Min SDK 24 (Android 7.0+)

### Building and Running

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/nithishTech15/TaskFlow.git
   cd TaskFlow
   ```

2. **Open in Android Studio**:
   Open Android Studio and select **Open**, then navigate to the cloned project folder.

3. **Build the Project**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run on Device/Emulator**:
   Select your target emulator or physical device in Android Studio and press **Run (Shift + F10)**.

---

## 🧪 Testing

TaskFlow includes standard unit and instrumentation test setups:
- **Local Unit Tests**: Run via `./gradlew test`
- **Android Instrumentation Tests**: Run via `./gradlew connectedAndroidTest`

---

## 📄 License

```text
Copyright 2025 TaskFlow Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License.
See the LICENSE file for details.
```
