# Expense Tracker - Android App

## Features
- Add expenses with Amount, Description, and Category
- Filter expenses by date range (From/To)
- View expenses in a table: Date | Description | Category | Amount
- Total amount shown at the bottom
- Data stored locally using SQLite (no internet needed)

## How to Build APK

### Requirements
- Android Studio (latest version: Hedgehog or newer)
- Java 8 or higher
- Android SDK (API 21+)

### Steps

1. **Open in Android Studio**
   - Launch Android Studio
   - Click "Open" and select this `ExpenseTracker` folder
   - Wait for Gradle sync to complete

2. **Build Debug APK**
   - Go to **Build → Build Bundle(s) / APK(s) → Build APK(s)**
   - Wait for build to finish
   - APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

3. **Install on Device**
   - Connect your Android phone via USB with USB Debugging enabled
   - Click **Run → Run 'app'** (green play button)
   - OR manually copy the APK to your phone and install it

### Enable Unknown Sources on Phone (for manual APK install)
- Go to Settings → Security → Enable "Unknown Sources" or "Install unknown apps"

## App Structure
```
ExpenseTracker/
├── app/src/main/
│   ├── java/com/expensetracker/
│   │   ├── MainActivity.java      - Main screen logic
│   │   ├── DatabaseHelper.java    - SQLite database operations
│   │   ├── Expense.java           - Data model
│   │   └── ExpenseAdapter.java    - RecyclerView adapter
│   ├── res/layout/
│   │   ├── activity_main.xml      - Main screen UI
│   │   └── item_expense.xml       - List row UI
│   └── AndroidManifest.xml
└── build.gradle
```
