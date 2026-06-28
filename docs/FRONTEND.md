# LearnGate - Frontend Specification

> **Last updated:** June 2026 - reflects actual implemented code

---

## 1. Overview

LearnGate has **two frontend clients** currently implemented:

| Client | User | Platform | Technology |
| --- | --- | --- | --- |
| **Android App** | Child (primary) + Parent (setup/dashboard) | Android 8+ | Kotlin + Jetpack Compose + Hilt + DataStore |
| **Chrome Extension** | Child | Chrome Browser | Manifest V3 + Vanilla JS |

---

## 2. Android App (Implemented)

### 2.1 Screen Map (Actual)

```text
+-- AuthScreen + AuthViewModel
|   (Firebase Auth for demo, JWT for full build)
|
+-- SetupScreen + SetupViewModel (first launch)
|   +-- Step 0: Set parent PIN (4-6 digits, salted SHA-256)
|   +-- Step 1: Add children (name + age, multi-child, "+ Add Another Child")
|   +-- Step 2: Block apps (defaults: Instagram, YouTube, TikTok, Snapchat)
|   +-- Step 3: Grant Usage Access permission
|   +-- Step 4: Enable Device Admin (tamper protection)
|
+-- ChildOnboardingScreen (after setup)
|   +-- Avatar picker (8 emoji avatars)
|   +-- "How It Works" explainer
|
+-- DashboardScreen + DashboardViewModel (main hub)
|   +-- XP bar + level display
|   +-- Streak counter + daily challenge stats
|   +-- Achievements grid
|   +-- Screen time saved
|   +-- Navigation to: Leaderboard, RewardsShop, Settings, ParentDashboard
|
+-- ChallengeOverlayActivity (overlay - shown when blocked app detected)
|   +-- Fetches 3 puzzles from backend
|   +-- Puzzle cards with answer input (number or choice)
|   +-- Hint system (with time penalty)
|   +-- Score tracking + XP awarding + leaderboard sync
|   +-- On pass: session pass (timed access)
|   +-- On fail: lockout
|
+-- LockoutOverlayActivity (cooldown timer)
|
+-- NudgeOverlayActivity (gentle break reminder after 20 min usage)
|
+-- BudgetExhaustedActivity (daily time budget reached)
|
+-- SettingsScreen + SettingsViewModel (PIN-protected)
|   +-- Blocked apps manager (toggle from installed apps list)
|   +-- Daily budget (enable/disable, set minutes)
|   +-- Session/lockout durations
|   +-- Monitoring toggle (parent can disable/enable)
|
+-- ParentDashboardScreen (PIN-gated)
|   +-- PIN entry gate
|   +-- Child selector (switch active child)
|   +-- Per-child stats preview
|   +-- Add new child
|
+-- LeaderboardScreen
|   +-- Top 50 global rankings
|   +-- Child's profile card (rank, XP, level, streak)
|
+-- RewardsShopScreen
    +-- Spend reward points for bonus screen time
```

### 2.2 Key Components

#### AppMonitorService (Core - Foreground Service)

Implementation:

- Uses `UsageStatsManager` (NOT AccessibilityService) - less restricted by Play Store
- Foreground service with persistent notification
- Polls foreground app every 1 second via `UsageStats`
- Compares against blocked apps list from `PrefsManager`
- Checks: monitoring enabled + app blocked + budget remaining + session pass + lockout
- Launches appropriate overlay activity

Lifecycle:

- `START_STICKY` - survives app kills
- `BootReceiver` restarts service on device reboot
- Parent can toggle monitoring on/off from `SettingsScreen`

#### LearnGateDeviceAdmin (Anti-Tamper)

Implementation:

- `DeviceAdminReceiver` subclass
- Prevents app uninstallation when Device Admin enabled
- Calls `DevicePolicyManager.lockNow()` on disable attempt
- Must be manually activated by parent during setup
- Cannot be programmatically enabled - requires user consent

#### ChallengeOverlayActivity (Full-Screen Overlay)

Flow:

1. Fetch 3 challenges from backend (by difficulty)
2. Present puzzles one at a time (GlassCard UI)
3. Child answers + validate via backend
4. Track hints used + penalty seconds deducted from session time
5. All correct -> grant session pass + award XP + submit leaderboard score
6. Any wrong -> lockout timer

XP Awarding (on pass):

- 10 XP per correct answer
- 25 XP for perfect score (all correct)
- 15 XP for no hints used
- 10 XP for speed bonus (<30s average)
- 5 XP for active streak

#### PrefsManager (DataStore - Local State Engine)

Responsibilities:

- Parent PIN: salted SHA-256 hash + random 16-byte salt
- Session pass: per-app timestamps
- Lockout state: timestamp-based cooldowns
- Blocked apps list: `Set<String>` of package names
- Multi-child: JSON-encoded children list, active child ID
- Per-child gamification: XP, level, streak, achievements, avatar
- Daily budget: enabled flag, remaining minutes
- Budget: 20-min usage reminder
- Screen time saved: accumulated minutes
- Monitoring toggle: parent can disable

### 2.3 Gamification System

| Feature | Implementation |
| --- | --- |
| **XP & Levels** | Level up at 100 + (level-1)*50 XP threshold |
| **Level Titles** | Beginner -> Learner -> Scholar -> Expert -> Master -> Champion -> Legend -> Grandmaster |
| **Achievements** | 14 badges: first_solve, streak_3/7/30, no_hint_5/20, perfect_10, level_5/10/20, voluntary_5, speed_demon_10, challenges_100/500 |
| **Reward Points** | Earned via no-hint solves (5), voluntary hacks (50), weekly streaks (25) |
| **Rewards Shop** | Spend points for bonus screen time (20 pts = 1 min) |
| **Leaderboard** | Top 50 global scores synced via backend |
| **Streaks** | Daily challenge completion, reset on miss |

### 2.4 Multi-Child Support

- Setup allows adding multiple children with "+ Add Another Child" button
- Children stored as JSON array in DataStore
- Parent Dashboard (PIN-gated) allows switching active child
- Each child has separate: blocked apps, XP, level, streak, achievements, avatar
- Active child ID persisted in DataStore

### 2.5 UI Theme (Dark Glass-Morphism)

```text
Background: #0F172A (Slate 900) - Dark, focused
Glass Cards: 16% white + 20% white border (blur effect)
Primary:    #818CF8 (Indigo 400) - Trust, intelligence
Success:    #34D399 (Emerald 400) - Achievement, correct answers
Error:      #FB7185 (Rose 400) - Lockout, wrong answers
Accent:     #FBBF24 (Amber 400) - Warmth, encouragement
```

### 2.6 Permissions Required

| Permission | Why | How Granted |
| --- | --- | --- |
| Usage Access | Detect foreground app via `UsageStatsManager` | System Settings (manual) |
| Overlay (`SYSTEM_ALERT_WINDOW`) | Show challenge screen over blocked apps | Runtime dialog |
| Internet | Backend communication (Firebase/REST) | Manifest (auto) |
| `POST_NOTIFICATIONS` | Foreground service notification | Runtime dialog |
| `RECEIVE_BOOT_COMPLETED` | Restart service after reboot | Manifest (auto) |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Monitoring service | Manifest (auto) |
| Device Admin | Prevent uninstallation | System dialog (manual) |

---

## 3. Chrome Extension (Implemented)

### 3.1 Current Features

- **Site-based blocking** with configurable domain list
- **Math challenge** required before access
- **3 reflection/confirmation questions** after puzzles
- **30-minute lockout** on puzzle failure (freezes all browsing)
- **Popup UI** for managing blocked sites
- **30-day removal cooldown** (prevents impulsive unblocking)
- **Incognito detection** (blocks if extension enabled in incognito)
- **10-minute session pass** on successful completion

### 3.2 Standalone Operation

The Chrome extension operates independently - it does not connect to the Android backend. It uses `chrome.storage` for all state. Future enhancement: sync with backend API.

---

## 4. Android App File Map

```text
app/src/main/java/app/learngate/
+-- LearnGateApp.kt                         # @HiltAndroidApp
+-- di/AppModule.kt                         # Hilt DI module
+-- data/
|   +-- PrefsManager.kt                     # DataStore + XP engine + PIN + multi-child
|   +-- FirebaseRepository.kt               # Demo: Firebase SDK calls
|   +-- ApiRepository.kt                    # Full: REST API calls (build-full only)
+-- service/
|   +-- AppMonitorService.kt                # Foreground service + UsageStatsManager
|   +-- BootReceiver.kt                     # Restart service on boot
|   +-- LearnGateDeviceAdmin.kt             # DeviceAdminReceiver (anti-tamper)
+-- ui/
|   +-- MainActivity.kt                     # Single-activity, Compose host
|   +-- theme/Theme.kt                      # Dark glass-morphism theme
|   +-- components/GlassCard.kt             # Reusable glass-morphism card
|   +-- navigation/NavHost.kt               # All routes: auth, setup, dashboard, settings, parent, child screens
|   +-- screens/
|       +-- auth/AuthScreen.kt + AuthViewModel.kt
|       +-- setup/SetupScreen.kt + SetupViewModel.kt
|       +-- dashboard/DashboardScreen.kt + DashboardViewModel.kt
|       +-- settings/SettingsScreen.kt + SettingsViewModel.kt
|       +-- parent/ParentDashboardScreen.kt
|       +-- child/ChildOnboardingScreen.kt
|       +-- child/LeaderboardScreen.kt
|       +-- child/RewardsShopScreen.kt
+-- overlay/
    +-- ChallengeOverlayActivity.kt
    +-- LockoutOverlayActivity.kt
    +-- NudgeOverlayActivity.kt
    +-- BudgetExhaustedActivity.kt
```

### Unit Tests

```text
app/src/test/java/app/learngate/data/
+-- PrefsManagerUnitTest.kt         # 16 tests: PIN, XP, levels, achievements
+-- ChildProfileTest.kt             # 5 tests: JSON serialization roundtrip
```

---

## 5. Play Store Compliance

- Uses `UsageStatsManager` (NOT AccessibilityService) - lower risk of rejection
- Clear disclosure dialog before requesting permissions
- No Device Admin abuse - optional, parent-initiated
- `FOREGROUND_SERVICE_SPECIAL_USE` with documented educational purpose
- Privacy policy + Terms of Service included (`PRIVACY_POLICY.md`, `TERMS_OF_SERVICE.md`)
- COPPA compliant - no child PII, parental consent required
- Store listing draft: `STORE_LISTING.md`
