# LearnGate - Environment & Infrastructure

> **Last updated:** June 2026 - reflects actual implemented code

---

## 1. Environment Variables

### 1.1 Full Build - API Server (`build-full/api/.env`)

Based on `build-full/api/.env.example`:

```bash
# ============================================================
# APP
# ============================================================
NODE_ENV=development
PORT=3000

# ============================================================
# DATABASE
# ============================================================
DATABASE_URL=postgresql://user:password@localhost:5432/learngate

# ============================================================
# AUTHENTICATION
# ============================================================
JWT_ACCESS_SECRET=your-256-bit-secret-access-key-here
JWT_REFRESH_SECRET=your-256-bit-secret-refresh-key-here
JWT_ACCESS_EXPIRY=15m
JWT_REFRESH_EXPIRY=7d
BCRYPT_SALT_ROUNDS=12

# ============================================================
# CORS
# ============================================================
CORS_ORIGINS=http://localhost:3000,http://10.0.2.2:3000

# ============================================================
# FUTURE INTEGRATIONS (commented placeholders)
# ============================================================
# FIREBASE_PROJECT_ID=
# FIREBASE_PRIVATE_KEY=
# FIREBASE_CLIENT_EMAIL=
# OPENAI_API_KEY=
# SENDGRID_API_KEY=
# EMAIL_FROM=
# RAZORPAY_KEY_ID=
# RAZORPAY_KEY_SECRET=
```

### 1.2 Demo Build - Firebase

No `.env` file needed. Configuration is managed by Firebase CLI:

```bash
firebase use <project-id>      # Select Firebase project
firebase deploy --only functions  # Deploy Cloud Functions
```

Required: `google-services.json` in `build-demo/android/app/` (downloaded from Firebase Console).

### 1.3 Android App

| Build | Configuration | Where |
| --- | --- | --- |
| Demo | `google-services.json` | `build-demo/android/app/` |
| Full | API base URL | Hardcoded in `ApiRepository.kt` as `http://10.0.2.2:3000/v1` (emulator) |

### 1.4 Chrome Extension

No environment variables. All state stored in `chrome.storage`. The extension operates standalone and does not connect to any backend.

---

## 2. Development Setup

### 2.1 Prerequisites

| Tool | Version | Needed For |
| --- | --- | --- |
| Node.js | 20 LTS | Firebase Functions + Full API |
| npm | 9+ | Package management |
| Android Studio | Ladybug+ | Android app |
| JDK | 17 | Android build (Kotlin JVM target 17) |
| Chrome | Latest | Extension testing |
| Git | Latest | Version control |
| PostgreSQL | 14+ | Full build only |
| Firebase CLI | Latest | Demo build only |

### 2.2 Demo Build Setup

```bash
# 1. Firebase backend
cd build-demo/firebase
npm install
firebase login
firebase use <project-id>
firebase deploy --only firestore:rules
cd functions && npm install && cd ..
firebase deploy --only functions

# 2. Seed challenge bank (one-time)
# Call the seedChallengeBank function from Firebase Console

# 3. Android app
# Open build-demo/android/ in Android Studio
# Place google-services.json in app/
# Sync Gradle + Run on emulator/device
```

### 2.3 Full Build Setup

```bash
# 1. PostgreSQL database
createdb learngate
# Or: psql -c "CREATE DATABASE learngate;"

# 2. API server
cd build-full/api
cp .env.example .env          # Edit DATABASE_URL + JWT secrets
npm install
npx prisma migrate dev        # Run migrations
npm run prisma:seed           # Seed 15 challenges
npm run dev                   # Start on :3000

# 3. Android app
# Open build-full/android/ in Android Studio
# Sync Gradle + Run on emulator (10.0.2.2:3000 auto-resolves)
```

See `build-demo/SETUP.md` and `build-full/SETUP.md` for comprehensive guides.

---

## 3. Project Structure (Actual)

```text
chromeex/                                  # Root repository
+-- README.md                              # Chrome extension README
+-- manifest.json                          # Chrome extension manifest V3
+-- background.js                          # Extension service worker
+-- popup/                                 # Extension popup UI
+-- challenge/                             # Extension challenge UI
+-- lockout/                               # Extension lockout UI
|
+-- build-demo/                            # Demo build (Firebase backend)
|   +-- README.md
|   +-- SETUP.md                           # Comprehensive setup guide
|   +-- PRIVACY_POLICY.md
|   +-- firebase/
|   |   +-- firebase.json
|   |   +-- firestore.rules
|   |   +-- firestore.indexes.json
|   |   +-- functions/
|   |       +-- package.json
|   |       +-- tsconfig.json
|   |       +-- src/                        # Cloud Functions (TypeScript)
|   +-- android/
|       +-- app/
|           +-- build.gradle.kts
|           +-- src/main/java/app/learngate/
|               +-- data/FirebaseRepository.kt
|               +-- data/PrefsManager.kt
|               +-- service/AppMonitorService.kt
|               +-- ui/screens/...
|       +-- PRIVACY_POLICY.md
|       +-- TERMS_OF_SERVICE.md
|       +-- STORE_LISTING.md
|
+-- build-full/                            # Full build (Express + PostgreSQL)
|   +-- README.md
|   +-- SETUP.md                           # Comprehensive setup guide
|   +-- api/
|   |   +-- package.json
|   |   +-- tsconfig.json
|   |   +-- .env.example
|   |   +-- prisma/
|   |   |   +-- schema.prisma
|   |   |   +-- seed.ts
|   |   +-- src/
|   |       +-- server.ts
|   |       +-- middleware/
|   |       +-- routes/
|   +-- android/
|       +-- app/
|           +-- src/main/java/app/learngate/
|               +-- data/ApiRepository.kt
|               +-- (shares all other UI code with demo)
|
+-- docs/                                  # Documentation
    +-- IDEA.md
    +-- ARCHITECTURE.md
    +-- BACKEND.md
    +-- FRONTEND.md
    +-- APIS.md
    +-- SCHEMA.md
    +-- ENV.md
    +-- BUILD_PLAN.md
```

**Note:** This is NOT a monorepo with shared packages. The `build-demo/` and `build-full/` folders are independent builds sharing the same Android UI code. The only difference is the data layer (`FirebaseRepository` vs `ApiRepository`).
