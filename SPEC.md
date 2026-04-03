# FocusShield - Technical Specification

## 1. Project Overview

**Project Name:** FocusShield  
**Type:** Native Android Application (Kotlin)  
**Core Functionality:** A privacy-focused, free and open-source dopamine detox and app blocker that runs entirely offline. Provides scheduled blocking sessions, strict mode (un-cancellable), and surgical blocking of specific in-app features.

---

## 2. Technology Stack & Choices

### Framework & Language
- **Language:** Kotlin 1.9.x
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)
- **Compile SDK:** 34

### Architecture
- **Pattern:** MVVM + Clean Architecture
- **DI:** Hilt (Dagger-Hilt)
- **Async:** Kotlin Coroutines + Flow

### Key Libraries
- **UI:** Jetpack Compose with Material Design 3
- **Database:** Room (SQLite)
- **Background:** WorkManager + Foreground Services
- **Permissions:** ActivityResultContracts
- **Navigation:** Compose Navigation
- **Lifecycle:** AndroidX ViewModel, Lifecycle

### Android System APIs
- `AccessibilityService` - Surgical blocking (read UI elements)
- `SYSTEM_ALERT_WINDOW` - Overlay blocking screen
- `UsageStatsManager` - App usage statistics
- `DeviceAdminReceiver` - Strict mode (prevent disabling)
- `Foreground Services` - Persistent blocking service

---

## 3. Feature List

### Core Features
1. **Session Management**
   - Create/edit/delete blocking sessions with name, duration, and schedule
   - Predefined templates: "Work", "Study", "Pre-Sleep"
   - Custom routine creation

2. **App Selection & Blocking**
   - List all installed apps with icons
   - Select individual apps or entire categories to block
   - Category-based blocking (Social, Games, Entertainment, etc.)

3. **Overlay Blocking Screen**
   - Full-screen overlay when blocked app is opened
   - Shows motivational message and remaining time
   - Option to acknowledge and exit (or forced exit in strict mode)

4. **Strict Mode**
   - Once started, cannot be cancelled before timer expires
   - Prevents access to system settings to force-close app
   - Device admin activation for enhanced protection

5. **Usage Statistics**
   - Track time spent on apps (local only)
   - Track "cheat attempts" (blocked app open attempts)
   - Visual charts (bar charts, pie charts)

### Additional Features (v1.1+)
6. **Surgical Blocking** (Accessibility-based)
   - Block specific in-app screens (e.g., Instagram Reels, YouTube Shorts)
   - Allow partial app access (e.g., Instagram DMs only)

7. **Quick Widget**
   - Home screen widget for quick session start

---

## 4. UI/UX Design Direction

### Visual Style
- **Design System:** Material Design 3 (Material You)
- **Theme:** Clean, minimal, focus-oriented
- **Color Scheme:**
  - Primary: Deep Purple (#6750A4)
  - Secondary: Teal accent
  - Background: Light/Dark mode support
  - Error/Warning: Red for blocking states

### Layout Approach
- **Navigation:** Bottom Navigation Bar (4 tabs)
  - Home (Active sessions)
  - Apps (App selection)
  - Stats (Usage statistics)
  - Settings

### Key Screens
1. **Home Screen** - Active session card, quick start, upcoming sessions
2. **Apps Screen** - Searchable list with checkboxes, category filters
3. **Create Session Screen** - Name, duration picker, app selector
4. **Stats Screen** - Charts showing usage and attempts
5. **Settings Screen** - Strict mode toggle, permissions management, about

### Interaction Patterns
- Swipe to delete sessions
- Long-press for quick actions
- Modal bottom sheets for app selection
- Animated transitions between states

---

## 5. Data Models

### Core Entities
- **Session:** id, name, durationMinutes, strictMode, createdAt, scheduledTime
- **BlockedApp:** id, packageName, appName, sessionId
- **Category:** id, name, appCount
- **UsageLog:** id, packageName, durationMs, date
- **CheatAttempt:** id, packageName, sessionId, timestamp

---

## 6. Permissions Required

1. `android.permission.SYSTEM_ALERT_WINDOW` - Overlay
2. `android.permission.PACKAGE_USAGE_STATS` - Usage stats
3. `android.permission.BIND_ACCESSIBILITY_SERVICE` - Surgical blocking
4. `android.permission.BIND_DEVICE_ADMIN` - Strict mode
5. `android.permission.FOREGROUND_SERVICE` - Background service
6. `android.permission.POST_NOTIFICATIONS` - Notifications
7. `android.permission.RECEIVE_BOOT_COMPLETED` - Auto-start after reboot
