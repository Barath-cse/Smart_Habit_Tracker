# 🏆 Smart Habit Tracker — AI-Based Recommendations

> **A production-grade Android application** built in **Java** with **Firebase** backend.  
> Designed for final-year project submissions, internship showcases, and portfolio presentations.

---

## 📱 Features

| Feature | Description |
|---|---|
| 🔐 User Authentication | Register, Login, Forgot Password via Firebase Auth |
| ✅ Habit Management | Add, Edit, Delete habits with 5 categories |
| 🔥 Streak Tracking | Auto streak calculation, missed-day detection, longest streak |
| ⏰ Reminders | Daily AlarmManager notifications at custom times |
| 📊 Progress Dashboard | Bar chart (weekly), Pie chart (by category), Line chart (streaks) |
| ✨ AI Recommendations | Interactive, rule-based engine suggesting best habit timing & consistency tips |
| 👤 Profile Management | View/update name, sign out |
| 💎 Premium Branding | Hexagonal Glassmorphic Adaptive Icon for modern UX |
| 🔔 Exact Reminders | Precision notifications using `AlarmManager.setExactAndAllowWhileIdle` |

---

## 🗂️ Project Structure

```
app/src/main/java/com/habittracker/app/
├── activities/
│   ├── SplashActivity.java         ← Auto-login check, 2s splash
│   ├── LoginActivity.java          ← Firebase email/password login
│   ├── RegisterActivity.java       ← New account creation
│   ├── ForgotPasswordActivity.java ← Password reset email
│   ├── MainActivity.java           ← Bottom nav host
│   ├── AddHabitActivity.java       ← Create new habit
│   ├── EditHabitActivity.java      ← Update existing habit
│   ├── HabitDetailActivity.java    ← Streak stats + 7-day chart
│   ├── ProfileActivity.java        ← View/edit profile, sign out
│   └── AIRecommendationActivity.java ← Full AI suggestion list
├── adapters/
│   ├── HabitAdapter.java           ← RecyclerView adapter for habits
│   └── CategoryAdapter.java        ← Horizontal category chip selector
├── fragments/
│   ├── HomeFragment.java           ← Today's habits list (main tab)
│   ├── AnalyticsFragment.java      ← Charts and statistics
│   └── AIFragment.java             ← AI preview + link to full list
├── models/
│   ├── User.java                   ← User profile model
│   ├── Habit.java                  ← Habit model with streaks
│   └── HabitLog.java               ← Daily completion log
├── notifications/
│   ├── NotificationHelper.java     ← Channel + AlarmManager scheduling
│   ├── ReminderBroadcastReceiver.java ← Fires reminders + boot reschedule
│   └── MyFirebaseMessagingService.java ← FCM push notifications
└── utils/
    ├── FirebaseHelper.java         ← All Firestore CRUD + callbacks
    ├── StreakCalculator.java        ← Streak math (increment / reset)
    ├── AIRecommendationEngine.java ← Rule-based AI recommendation engine
    ├── PreferenceManager.java      ← SharedPreferences wrapper
    └── DateUtils.java              ← Date formatting helpers
```

---

## 🔥 Firebase Setup (Step-by-Step)

### Step 1 — Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click **Add project** → Name it `SmartHabitTracker`
3. Disable Google Analytics (optional) → **Create project**

### Step 2 — Register Android App

1. Click **Android** icon in project overview
2. Set **Package name**: `com.habittracker.app`
3. Set **App nickname**: `Smart Habit Tracker`
4. Click **Register app**
5. **Download `google-services.json`**
6. **Replace** `app/google-services.json` with the downloaded file

### Step 3 — Enable Authentication

1. In Firebase Console → **Build → Authentication**
2. Click **Get Started**
3. Enable **Email/Password** sign-in method
4. Click **Save**

### Step 4 — Enable Firestore

1. In Firebase Console → **Build → Firestore Database**
2. Click **Create database**
3. Choose **Start in production mode**
4. Select a region close to your users
5. Click **Done**

### Step 5 — Deploy Security Rules

1. In Firestore → **Rules** tab
2. Replace the default rules with the contents of `firestore.rules`
3. Click **Publish**

### Step 6 — Open Project in Android Studio

1. Open Android Studio → **File → Open** → select the `Smart Habit Tracker` folder
2. Wait for Gradle sync to finish
3. Connect a physical Android device (API 24+) or start an emulator
4. Click ▶ **Run**

> **Note**: If you see "classpath" errors or the Gradle wrapper is missing, run `gradle wrapper` in the root directory to regenerate the required build scripts.

---

## 🗄️ Firestore Database Schema

```
users/
  {uid}/
    ├── name: "John Doe"
    ├── email: "john@example.com"
    ├── profileImageUrl: ""
    └── createdAt: 1714000000000

    habits/
      {habitId}/
        ├── id: "auto-generated"
        ├── userId: "{uid}"
        ├── name: "Read 20 pages"
        ├── description: "Daily reading habit"
        ├── category: "Reading"
        ├── reminderTime: "21:00"
        ├── reminderEnabled: true
        ├── currentStreak: 7
        ├── longestStreak: 14
        ├── totalCompletions: 42
        ├── lastCompletedDate: "2026-04-28"
        └── createdAt: 1714000000000

        logs/
          {logId}/
            ├── habitId: "{habitId}"
            ├── date: "2026-04-28"
            ├── completed: true
            ├── completedHour: 21
            └── timestamp: 1714000000000
```

---

## 🤖 AI Recommendation Engine

The AI engine (`AIRecommendationEngine.java`) is **100% offline and rule-based** — no API calls required. It:

1. **Analyses past HabitLog records** — finds the hour of day at which the user most frequently completes each habit
2. **Generates time-scheduling suggestions** — *"You complete this habit most often at 9:00 PM. Schedule it at this time for best results."*
3. **Detects broken streaks** — fires a consistency alert when a streak resets to zero
4. **Category-specific advice**:
   - 📚 Study → "Evening study (6–9 PM) improves memory retention"
   - 🏋️ Fitness → "Morning workouts (6–8 AM) boost metabolism"
   - 📖 Reading → "Reading before bed improves sleep quality"
   - ⚡ Productivity → "Peak focus window: 9 AM – 12 PM"
   - 💊 Health → "Link health habits to meal times"

---

## 📊 Charts (MPAndroidChart)

| Chart | Location | Data |
|---|---|---|
| **Bar Chart** | AnalyticsFragment | Completions per day (last 7 days) |
| **Pie Chart** | AnalyticsFragment | Habits grouped by category |
| **Line Chart** | AnalyticsFragment | Current streak per habit |
| **Bar Chart** | HabitDetailActivity | 7-day completion history (0/1) |

---

## 🔔 Notification Architecture (Android 12+ Optimized)

The app uses a high-precision scheduling system to ensure reminders arrive exactly on time, even in low-power modes.

```
User sets reminder time (HH:mm)
        ↓
NotificationHelper.scheduleReminder()
        ↓
AlarmManager.setExactAndAllowWhileIdle() ← Ensures precision
        ↓
ReminderBroadcastReceiver.onReceive()
        ↓
NotificationHelper.showReminderNotification()
        ↓
Receiver schedules next day's alarm ← Maintains "repeating" behavior
```

After device reboot, `BOOT_COMPLETED` triggers `ReminderBroadcastReceiver` which re-fetches all habits from Firestore and reschedules all active reminders.

---

## 📦 Dependencies

```gradle
// Firebase
firebase-bom:32.7.0
firebase-auth
firebase-firestore
firebase-messaging

// Charts
MPAndroidChart:v3.1.0 (PhilJay)

// UI
material:1.11.0
constraintlayout:2.1.4
circleimageview:3.1.0 (hdodenhof)
glide:4.16.0

// Animations
lottie:6.3.0
```

---

## 🚀 Build & Run

```bash
# Debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Release APK (requires signing config)
./gradlew assembleRelease
```

---

## 🧑‍💻 Habit Categories

| Emoji | Category | Color |
|---|---|---|
| 💊 | Health | Green `#4CAF50` |
| 📚 | Study | Blue `#2196F3` |
| 🏋️ | Fitness | Deep Orange `#FF5722` |
| ⚡ | Productivity | Purple `#9C27B0` |
| 📖 | Reading | Orange `#FF9800` |

---

## 📝 License

This project is open-source and available for educational use.  
**Built for final year project / internship showcase / portfolio demonstration.**
