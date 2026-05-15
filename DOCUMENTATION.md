# 🏆 Smart Habit Tracker — Comprehensive Project Documentation

## 1. Executive Summary
**Smart Habit Tracker** is a production-grade Android application designed to help users build and maintain consistent daily habits. By leveraging a rule-based AI recommendation engine and a robust Firebase backend, the app provides personalized insights, streak tracking, and automated reminders to ensure long-term behavioral change.

---

## 2. Core Features
- **Smart Authentication**: Secure email/password login and registration powered by Firebase Authentication.
- **Dynamic Habit Management**: Create, edit, and categorize habits into five key life domains (Health, Study, Fitness, Productivity, Reading).
- **Intelligent Streak Tracking**: Automated calculation of daily streaks, longest streaks, and total completions with missed-day detection.
- **Visual Analytics**: Interactive dashboards using `MPAndroidChart` to visualize weekly progress, category distribution, and streak trends.
- **AI Recommendation Engine**: An offline, privacy-first engine that analyzes past completion patterns to suggest optimal scheduling times with interactive action buttons.
- **Smart Reminders**: Precision daily notifications scheduled via `AlarmManager.setExactAndAllowWhileIdle`, with auto-rescheduling for persistent reliability.
- **Premium Branding**: Modern hexagonal glassmorphic adaptive icon system.

---

## 3. Technology Stack
- **Platform**: Android (Min SDK 24, Target SDK 34)
- **Language**: Java
- **Backend**: Firebase (Firestore Database, Authentication, Cloud Messaging)
- **UI Components**: Material Design 3, Lottie Animations, Glide (Image Loading)
- **Data Visualization**: MPAndroidChart
- **Architecture**: Model-View-Controller (MVC) / Fragment-based Navigation

---

## 4. Technical Architecture

### 4.1. Directory Structure
```
app/src/main/java/com/habittracker/app/
├── activities/         ← Screen controllers (Splash, Login, Main, etc.)
├── adapters/           ← RecyclerView & UI list management
├── fragments/          ← Dashboard tabs (Home, Analytics, AI)
├── models/             ← Data entities (User, Habit, HabitLog)
├── notifications/      ← AlarmManager & FCM logic
└── utils/              ← Business logic (AI Engine, Streak Calc, Firebase Helper)
```

### 4.2. Database Schema (Firestore)
The app uses a hierarchical NoSQL structure:
- **`users/{uid}`**: User profiles and metadata.
- **`habits/{habitId}`**: Habit definitions, current/longest streaks.
- **`logs/{logId}`**: Detailed daily completion history for AI analysis.

---

## 5. 🤖 Smart AI Engine Logic
The `AIRecommendationEngine` is a core differentiator. It operates 100% offline using the following rules:

1. **Temporal Analysis**: Analyzes the `completedHour` of past `HabitLog` entries to identify the user's "natural rhythm" for a specific habit.
2. **Contextual Advice**: Provides science-backed tips based on the habit category (e.g., "Evening study improves memory retention").
3. **Consistency Monitoring**: Detects broken streaks and proactively suggests restart strategies.
4. **Habit Stacking**: Recommends linking new habits to existing high-performing ones to improve success rates.

---

## 6. 🎨 Branding & Visual Identity
### 6.1. Color Palette
| Color | Hex Code | Usage |
|---|---|---|
| **Primary** | `#6C63FF` | Main UI elements, branding |
| **Accent** | `#FF6B6B` | Success highlights, call-to-actions |
| **Success** | `#4CAF50` | Habit completion |
| **Background** | `#F8F7FF` | Clean, modern app surface |

### 6.2. Application Icon
The application features a premium **Hexagonal Glassmorphic Icon** that represents the interconnected nature of habit-building. The design uses a cluster of 7 hexagons with category-specific colors and a central checkmark symbolizing consistency and achievement. The background is a sleek dark navy (`#1A1A2E`).

---

## 7. Setup & Installation
1. **Firebase**: Create a project, download `google-services.json`, and place it in the `app/` directory.
2. **Authentication**: Enable Email/Password in the Firebase Console.
3. **Firestore**: Initialize a database in production mode and deploy `firestore.rules`.
4. **Build**: Open in Android Studio, sync Gradle, and run on an API 24+ device.

---

## 8. Future Roadmap
- **Social Challenges**: Group habit tracking with friends.
- **Google Fit Integration**: Automate health and fitness habit completion.
- **Dark Mode Support**: Full adaptive UI for night usage.
- **Advanced AI**: Integration of Gemini API for natural language habit coaching.

---
**Built with ❤️ for educational excellence and personal productivity.**
