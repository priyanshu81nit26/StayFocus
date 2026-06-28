# LearnGate – Project Structure

> **Last updated:** June 2026 – auto-generated from actual filesystem

---

## Overview

The repository contains **three products** in a single repo:

| Product | Location | Technology |
|---------|----------|------------|
| Chrome Extension | Root (`/`) | Manifest V3 + Vanilla JS |
| Demo Build | `build-demo/` | Firebase + Kotlin/Compose |
| Full Build | `build-full/` | Express/PostgreSQL + Kotlin/Compose |

---

## Complete File Tree

```text
chromeex/
├── manifest.json                  # Chrome Extension - Manifest V3
├── background.js                  # Extension service worker (site blocking engine)
├── package.json                   # Root workspace config
├── pnpm-workspace.yaml            # Workspace definition
├── turbo.json                     # Turborepo config
├── README.md                      # Chrome extension README
│
├── popup/                         # Extension - Popup UI
│   ├── popup.html                 # Blocked sites manager interface
│   └── popup.js                   # Add/remove sites, cooldown logic
│
├── challenge/                     # Extension - Challenge UI
│   ├── challenge.html             # 3 math puzzles + 3 confirmation questions
│   └── challenge.js               # Puzzle generation, validation, scoring
│
├── lockout/                       # Extension - Lockout UI
│   └── lockout.html               # 30-minute lockout countdown page
│
├── styles/                        # Extension - Shared CSS
│   └── common.css                 # Dark theme, glass-morphism, animations
│
└── icons/                         # Extension - Icon generation
    ├── create-icons.js            # Canvas-based icon generator script
    └── generate-icons.html        # Browser-based icon generator

packages/
└── shared/                        # Shared workspace packages
    ├── package.json
    ├── tsconfig.json
    └── src/
        └── index.ts               # Shared types (placeholder)

docs/                              # Project documentation
├── IDEA.md                        # Product vision, market analysis, USP
├── ARCHITECTURE.md                # System design, data flows, tech stack
├── BACKEND.md                     # Dual backend spec (Firebase + Express)
├── FRONTEND.md                    # Android app + extension spec
├── APIS.md                        # REST API endpoint reference (aspirational)
├── SCHEMA.md                      # Prisma schema + Firestore collections
├── ENV.md                         # Environment variables, setup, project structure
├── BUILD_PLAN.md                  # Sprint status, roadmap, risks
└── PROJECT_STRUCTURE.md           # This file

build-demo/                        # ────── DEMO BUILD (Firebase) ──────
├── README.md                      # Demo build overview + setup
├── SETUP.md                       # Comprehensive setup guide
├── PRIVACY_POLICY.md              # Redirect to android/ canonical copy
│
├── puzzles/                       # Puzzle bank reference docs
│   ├── BEGINNER.md                #   Difficulty 1-2 puzzles
│   ├── MEDIUM.md                  #   Difficulty 3-4 puzzles
│   ├── INTERMEDIATE.md            #   Difficulty 5-6 puzzles
│   └── HEAVY.md                   #   Difficulty 7+ puzzles
│
├── firebase/                      # Firebase backend
│   ├── firebase.json              # Project config (Firestore + Functions)
│   ├── firestore.rules            # Security rules (parent-scoped access)
│   ├── firestore.indexes.json     # Composite query indexes
│   └── functions/
│       ├── package.json           # firebase-admin, firebase-functions
│       ├── tsconfig.json          # TypeScript config (ES2020)
│       └── src/
│           ├── index.ts           # Entry point - exports all functions
│           ├── auth.ts            # createUserProfile (Auth trigger)
│           ├── challenges.ts      # getChallenges, validateChallenges, getHint
│           ├── activities.ts      # logActivities, getActivitySummary
│           ├── devices.ts         # generatePairingCode, linkDevice
│           ├── leaderboard.ts     # getLeaderboard, submitScore
│           ├── seed.ts            # seedChallengeBank (admin, one-time)
│           └── puzzleBank.ts      # 60K+ chars of curated puzzle data
│
└── android/                       # Android app (Firebase variant)
    ├── build.gradle.kts           # Root Gradle config
    ├── settings.gradle.kts        # Project settings
    ├── gradle.properties          # Gradle JVM + AndroidX flags
    ├── PRIVACY_POLICY.md          # ★ Canonical - COPPA compliant
    ├── TERMS_OF_SERVICE.md        # Play Store ToS
    ├── STORE_LISTING.md           # Play Store metadata draft
    └── app/
        ├── build.gradle.kts       # App-level deps (Compose, Hilt, Firebase)
        ├── proguard-rules.pro     # ProGuard/R8 rules
        └── src/
            ├── main/
            │   ├── AndroidManifest.xml
            │   ├── res/
            │   │   ├── drawable/
            │   │   │   └── ic_shield.xml
            │   │   ├── values/
            │   │   │   ├── strings.xml
            │   │   │   └── themes.xml
            │   │   └── xml/
            │   │       ├── device_admin_policies.xml
            │   │       └── network_security_config.xml
            │   └── java/app/learngate/
            │       ├── LearnGateApp.kt            # @HiltAndroidApp entry
            │       │
            │       ├── di/
            │       │   └── AppModule.kt           # Hilt DI bindings
            │       │
            │       ├── data/
            │       │   ├── PrefsManager.kt        # DataStore: PIN, XP, levels,
            │       │   │                          # achievements, multi-child,
            │       │   │                          # blocked apps, budgets, streaks
            │       │   └── FirebaseRepository.kt  # Firebase SDK callable functions
            │       │
            │       ├── service/
            │       │   ├── AppMonitorService.kt   # Foreground svc + UsageStatsManager
            │       │   ├── BootReceiver.kt        # Restart service on boot
            │       │   └── LearnGateDeviceAdmin.kt# DeviceAdminReceiver (anti-tamper)
            │       │
            │       ├── ui/
            │       │   ├── MainActivity.kt        # Single-activity Compose host
            │       │   │
            │       │   ├── theme/
            │       │   │   └── Theme.kt           # Dark glass-morphism theme
            │       │   │
            │       │   ├── components/
            │       │   │   └── GlassCard.kt       # Reusable glass-morphism card
            │       │   │
            │       │   ├── navigation/
            │       │   │   └── NavHost.kt         # All Compose routes
            │       │   │
            │       │   └── screens/
            │       │       ├── auth/
            │       │       │   ├── AuthScreen.kt
            │       │       │   └── AuthViewModel.kt
            │       │       ├── setup/
            │       │       │   ├── SetupScreen.kt         # PIN -> children -> apps -> perms
            │       │       │   └── SetupViewModel.kt
            │       │       ├── dashboard/
            │       │       │   ├── DashboardScreen.kt     # XP, streaks, achievements
            │       │       │   └── DashboardViewModel.kt
            │       │       ├── settings/
            │       │       │   ├── SettingsScreen.kt      # Blocked apps, budget, timers
            │       │       │   └── SettingsViewModel.kt
            │       │       ├── parent/
            │       │       │   └── ParentDashboardScreen.kt # PIN-gated, child switcher
            │       │       ├── child/
            │       │       │   ├── ChildOnboardingScreen.kt # Avatar picker
            │       │       │   ├── LeaderboardScreen.kt     # Top 50 global
            │       │       │   └── RewardsShopScreen.kt     # Spend points
            │       │       └── overlay/
            │       │           ├── ChallengeOverlayActivity.kt # 3 puzzles + hints + XP
            │       │           ├── LockoutOverlayActivity.kt   # Cooldown timer
            │       │           ├── NudgeOverlayActivity.kt     # Break reminder (20+ min)
            │       │           └── BudgetExhaustedActivity.kt  # Daily limit reached
            │       │
            │       └── test/java/app/learngate/data/
            │           ├── PrefsManagerUnitTest.kt  # 16 tests: PIN, XP, levels, achievements
            │           └── ChildProfileTest.kt      # 5 tests: JSON serialization roundtrip
            │
build-full/                        # ────── FULL BUILD (Express + PostgreSQL) ──────
├── README.md                      # Full build overview + setup
├── SETUP.md                       # Comprehensive setup guide
│
├── api/                           # Express REST API
│   ├── package.json               # express, prisma, bcryptjs, jsonwebtoken, zod
│   ├── tsconfig.json              # ES2020, strict
│   ├── prisma/
│   │   ├── schema.prisma          # 7 models (User, Child, Device, etc.)
│   │   └── seed.ts                # Seeds 15 challenges (math, vocab, GK)
│   └── src/
│       ├── server.ts              # Express app: helmet, cors, rate-limit, routes
│       ├── middleware/
│       │   ├── auth.ts            # JWT verification (Firebase Auth commented)
│       │   └── errorHandler.ts    # Global error handler
│       └── routes/
│           ├── auth.ts            # POST /v1/auth/signup, /login, /refresh
│           ├── children.ts        # GET/POST /v1/children, GET/PUT /:id
│           ├── challenges.ts      # POST /v1/challenges/session, /validate
│           ├── activities.ts      # POST /v1/activities/batch, GET /summary
│           └── devices.ts         # POST /v1/devices/pairing-code, /link, etc.
│
└── android/                       # Android app (REST variant)
    └── app/src/main/java/app/learngate/data/
        └── ApiRepository.kt       # REST API calls (HttpURLConnection)
                                   # Shares ALL other UI code with demo build

                                   ## File Counts

| Component | Files | Lines (approx) |
|-----------|-------|----------------|
| Chrome Extension | 8 | ~1,500 |
| Firebase Functions | 8 | ~5,000 |
| Android App (demo) | 27 Kotlin + 5 XML | ~12,000 |
| Android App (full) | 1 Kotlin (data layer only) | ~300 |
| Express API | 8 TypeScript | ~2,500 |
| Documentation | 9 Markdown | ~3,000 |
| Play Store docs | 3 Markdown | ~500 |
| Unit Tests | 2 Kotlin | ~500 |
| **Total** | **~71 source files** | **~25,000** |

---

## Key Architecture Decisions

| Decision | Choice | Why |
|----------|--------|-----|
| App interception | UsageStatsManager | Play Store safe (not AccessibilityService) |
| Local storage | DataStore Preferences | Modern, coroutine-friendly (not Room or SharedPrefs) |
| DI framework | Hilt | Standard for Compose apps |
| Backend (demo) | Firebase Cloud Functions | Zero-infra, free tier, fast deployment |
| Backend (full) | Express + Prisma | Simpler than NestJS for MVP, type-safe ORM |
| Auth (full) | JWT + bcryptjs | Self-hosted, no vendor lock-in |
| Gamification | Client-side (DataStore) | No backend dependency, instant feedback |
| Extension ↔ Backend | Not connected | Extension is standalone; sync is future work |