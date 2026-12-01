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
- 🗃️ **Robust Database Migration**: Embedded SQLite schema migrations (v1 to v2) supporting task priorities, categories (`Personal`, `Work`, `Study`, `Health`, `Shopping`), due dates, and completion timestamps.
- ⚙️ **User Preferences**: Integrated **Jetpack DataStore Preferences** to manage user settings such as custom user names, theme modes (Light/Dark/System), and dynamic color toggle.

---

## 🏗️ Architecture Overview

TaskFlow follows **Google's Recommended Android Architecture Guidelines** utilizing **Clean Architecture** principles combined with the **MVVM (Model-View-ViewModel)** pattern and **Repository Pattern**.

```
com.taskflow
├── data
│   ├── local          # Room Database (AppDatabase, TaskDao, TaskEntity, Migrations)
│   ├── remote         # Retrofit API Service (TaskApiService, TodoDto)
│   ├── preferences    # Jetpack DataStore (UserPreferencesRepository)
│   └── repository     # Data repositories (TaskRepository, DefaultTaskRepository)
├── di                 # Dagger Hilt Modules (DatabaseModule, NetworkModule, PreferencesModule, RepositoryModule)
├── domain
│   └── model          # Business logic entities (Task, Priority, Category)
└── ui
    ├── task           # Compose screens & ViewModels (TaskScreen, TaskViewModel, SplashScreen)
    └── theme          # Material 3 Color schemes, Typography, and Themes
```

### Data Flow Diagram

```
[ Compose UI ] ◄──StateFlow── [ TaskViewModel ] ◄──Flow── [ DefaultTaskRepository ]
      │                                                           │          │
    User                                                       (Local)    (Remote)
   Action                                                         │          │
      ▼                                                           ▼          ▼
[ ViewModel ] ────────────────────────────────────────────► [ Room DB ] ◄── [ Retrofit API ]
```

---

## 🛠️ Tech Stack & Libraries

| Category | Technology / Library | Description |
| :--- | :--- | :--- |
| **Language** | [Kotlin](https://kotlinlang.org/) | 100% Idiomatic Kotlin with Coroutines & Flow |
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) | Declarative UI toolkit with Material 3 |
| **Dependency Injection** | [Hilt (Dagger)](https://dagger.dev/hilt/) | Modern dependency injection framework |
| **Local Database** | [Room Persistence Library](https://developer.android.com/training/data-storage/room) | SQLite ORM with Kotlin Coroutines & Flow support |
| **Preferences** | [Jetpack DataStore](https://developer.android.com/topic/libraries/architecture/datastore) | Asynchronous key-value storage replacing SharedPreferences |
| **Networking** | [Retrofit 2](https://square.github.io/retrofit/) & [OkHttp 3](https://square.github.io/okhttp/) | Type-safe REST client for remote synchronization |
| **JSON Parser** | [Gson](https://github.com/google/gson) | JSON conversion for network DTOs |
| **Code Generation** | [KSP (Kotlin Symbol Processing)](https://kotlinlang.org/docs/ksp-overview.html) | High-performance annotation compiler for Room & Hilt |

---

## 💾 Database Schema & Migrations

The database (`task_flow_database`) uses **Room** to store tasks locally.

### Schema Evolution (v1 ➔ v2)
- **v1**: Contained basic task attributes (`id`, `title`, `description`, `isCompleted`).
- **v2**: Upgraded table structure to support:
  - `priority` (LOW, MEDIUM, HIGH)
  - `category` (PERSONAL, WORK, STUDY, HEALTH, SHOPPING)
  - `dueDate` (Epoch day timestamp)
  - `createdAt` & `completedAt` timestamps
  - `remoteId` (Unique index for API synchronization)

The migration logic is safely handled by `MIGRATION_1_2` using SQLite table reconstruction to preserve user data.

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
