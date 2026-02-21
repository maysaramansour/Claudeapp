# Task Priority Planner — Android App

An Android app that uses Claude AI (claude-opus-4-6) to analyze your tasks and generate a prioritized work plan with scheduling recommendations.

## Features

- **Add tasks** with title, description, deadline, estimated hours, category, and priority hint
- **Edit & delete tasks** with swipe-friendly action buttons
- **Claude AI integration** — sends your task list to Claude and receives a comprehensive:
  - Prioritized task ranking with reasoning
  - Day-by-day work schedule
  - Time allocation recommendations
  - Risk & dependency analysis
  - Productivity tips
- **Copy & Share** the generated plan
- **Offline task storage** — tasks persist between sessions

## Setup

### 1. Get a Claude API Key

1. Go to [console.anthropic.com](https://console.anthropic.com)
2. Create an account / sign in
3. Navigate to **API Keys** and create a new key (starts with `sk-ant-`)

### 2. Build with Android Studio

1. Clone/open this project in Android Studio (Electric Eel or newer)
2. Let Gradle sync complete
3. Run on a device or emulator (API 26+)

### 3. Enter your API Key

1. Launch the app
2. Tap the **⋮ menu → API Key Settings**
3. Enter your Claude API key and tap **Save**

### 4. Use the App

1. Tap **+** to add tasks with details
2. Tap **Generate Work Plan with Claude**
3. Claude analyzes all tasks and returns a prioritized plan
4. Copy or share the plan from the result screen

## Project Structure

```
app/src/main/
├── java/com/example/taskpriorityapp/
│   ├── Task.kt              # Data model
│   ├── TaskRepository.kt    # SharedPreferences storage
│   ├── ClaudeApiService.kt  # Claude API HTTP client
│   ├── TaskAdapter.kt       # RecyclerView adapter
│   ├── AddTaskDialog.kt     # Add/edit task dialog
│   ├── MainActivity.kt      # Task list screen
│   ├── PlanActivity.kt      # Plan display screen
│   └── SettingsActivity.kt  # API key settings
└── res/
    ├── layout/              # XML layouts
    ├── values/              # Colors, strings, themes
    └── drawable/            # Badge & spinner backgrounds
```

## Architecture

- **Language**: Kotlin
- **Minimum SDK**: API 26 (Android 8.0)
- **Networking**: OkHttp3 (direct REST calls to Claude API)
- **Async**: Kotlin Coroutines with `lifecycleScope`
- **Storage**: SharedPreferences + Gson for task persistence
- **UI**: Material Components, ViewBinding, RecyclerView with ListAdapter

## Security Note

The API key is stored in `SharedPreferences`. For a production app, consider using Android's `EncryptedSharedPreferences` or a backend proxy server to avoid exposing the key on-device.
