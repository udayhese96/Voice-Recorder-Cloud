# Voice Uploader Android App

## Project Overview

This is a simple Android application built with Kotlin that allows users to select an audio file from their device and upload it to a Supabase cloud storage bucket. The app provides a clean, minimal user interface and gives visual feedback during the upload process.

## How It Works

1.  **Select a File**: The user taps the "Select Audio File" button, which opens the system's file picker.
2.  **Display Selection**: Once the user selects an audio file, its name is displayed in the app.
3.  **Upload**: The user taps the "Upload File" button to begin the upload to Supabase Storage.
4.  **Feedback**: While uploading, the "Upload File" button is disabled and an indeterminate progress bar appears to show that a network operation is in progress.
5.  **Result**: 
    - On **success**, a green snackbar appears with a success message and the path to the uploaded file. 
    - On **failure**, a red snackbar appears with the error message.
6.  **Reset**: After the operation is complete (either success or failure), the UI resets to its initial state, ready for another upload.

## Code Architecture and Thought Process

This app follows a simple, single-activity architecture, which is suitable for its focused functionality.

1.  **UI Layer (`MainActivity.kt` & `activity_main.xml`):**
    -   The entire user interface is defined in `activity_main.xml` using `ConstraintLayout` for a responsive and flat view hierarchy.
    -   `ViewBinding` is enabled to provide null-safe and type-safe access to the UI components (Buttons, TextViews, etc.). The `binding` variable in `MainActivity` is the single source of truth for all view interactions.

2.  **User Interaction (`MainActivity.kt`):
    -   The `registerForActivityResult(ActivityResultContracts.GetContent())` contract is used to handle the modern approach for picking a file, replacing the older, deprecated `startActivityForResult`.
    -   Click listeners are set up in `onCreate` to handle user taps on the "Select" and "Upload" buttons.

3.  **Asynchronous Operations (Kotlin Coroutines):
    -   The thought process here is to **never block the main UI thread**. Network operations like uploading a file can be slow and would cause the app to freeze or crash if run on the main thread.
    -   To solve this, the upload process is launched in a `lifecycleScope` coroutine using `Dispatchers.IO`. This ensures the entire network request happens on a background thread.
    -   Any UI updates that need to happen as a result of the background task (e.g., showing a Snackbar or hiding the progress bar) are safely posted back to the main thread using `withContext(Dispatchers.Main)`.

4.  **State Management:**
    -   The state is managed directly within `MainActivity`. The `selectedAudioUri` variable holds the URI of the chosen file.
    -   The UI state (e.g., whether the upload button is enabled, or the progress bar is visible) is manually controlled in response to user actions and the results of the upload task. For a larger app, a `ViewModel` would be introduced to handle this state, but for a single screen, this direct management is clear and efficient.

5.  **Error Handling:**
    -   A `try-catch` block is wrapped around the entire `uploadFile` function. This is a robust way to handle any potential failures during the process, whether it's reading the file from the device or a network error from Supabase. This prevents the app from crashing and allows us to show a helpful error message to the user.

## Technologies & Packages Used

- **Language**: [Kotlin](https://kotlinlang.org/)
- **Platform**: Android
- **UI Toolkit**: Android Views with ViewBinding for safe and easy access to UI components.
- **Asynchronous Operations**: Kotlin Coroutines (`lifecycleScope`) are used to perform the network upload on a background thread, preventing the UI from freezing.
- **Cloud Storage**: [Supabase Storage](https://supabase.com/docs/guides/storage)
  - `io.github.jan-tennert.supabase:storage-kt`: The official Kotlin client library for interacting with Supabase Storage.
- **Networking**: [Ktor](https://ktor.io/)
  - `io.ktor:ktor-client-android`: The underlying HTTP client used by the Supabase library to perform network requests.
- **UI Components**:
  - `com.google.android.material:material`: Provides modern Material Design components like `LinearProgressIndicator` and `Snackbar` for a polished user experience.

## File Structure

Here are the most important files in the project:

```
/VoiceUploader
├── app/
│   ├── build.gradle.kts  (Module-level Gradle file where all dependencies are defined)
│   └── src/
│       └── main/
│           ├── java/com/example/voiceuploader/
│           │   └── MainActivity.kt (The only screen in the app; contains all logic for UI, file picking, and uploading)
│           ├── res/
│           │   ├── layout/
│           │   │   └── activity_main.xml (Defines the UI layout for the main screen)
│           │   └── values/
│           │       ├── strings.xml (App strings)
│           │       └── themes.xml (App theme)
│           └── AndroidManifest.xml (App configuration, permissions, and launcher activity)
├── build.gradle.kts      (Project-level Gradle file for plugins)
└── README.md             (This file)
```

## Download APK

To install the app, you can download the debug APK file.

[Click here to download the APK](C:/Users/Admin/AndroidStudioProjects/VoiceUploader/app/build/outputs/apk/debug/app-debug.apk)
