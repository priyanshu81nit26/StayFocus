# LearnGate Full Build - Complete Setup Guide

> **Backend**: Express + Prisma + PostgreSQL (with Firebase migration path)
> **Android**: Kotlin + Jetpack Compose + Hilt + Datastore
> **Target**: Production / scale to 10,000+ users

---

## Prerequisites

| Tool | Version | Check |
|------|---------|-------|
| Node.js | 20+ | `node -v` |
| npm | 9+ | `npm -v` |
| PostgreSQL | 14+ | `psql --version` |
| Java JDK | 17 | `java -version` |
| Android Studio | Hedgehog+ | Must include SDK 35 |
| Git | any | `git --version` |
| Physical Android device or emulator | API 26+ (Android 8.0+) | Required for overlay + usage stats |

---

## Step 1: PostgreSQL Database Setup

### 1.1 Install PostgreSQL

**Windows:**
- Download from [postgresql.org](https://www.postgresql.org/download/windows/)
- During install, set password for `postgres` user
- Ensure `psql` is in your PATH

**macOS:**
```bash
brew install postgresql@14
brew services start postgresql@14
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update && sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

### 1.2 Create Database

```bash
psql -U postgres
```

```sql
CREATE USER learngate WITH PASSWORD 'password';
CREATE DATABASE learngate OWNER learngate;
GRANT ALL PRIVILEGES ON DATABASE learngate TO learngate;
\q
```

### 1.3 Verify Connection

```bash
psql -U learngate -d learngate -h localhost
# Should connect successfully
\q
```

---

## Step 2: API Server Setup

### 2.1 Install Dependencies

```bash
cd build-full/api
npm install
```

### 2.2 Configure Environment

```bash
cp .env.example .env
```

Edit `.env` with your actual values:

```env
NODE_ENV=development
PORT=3000
DATABASE_URL=postgresql://learngate:password@localhost:5432/learngate
JWT_ACCESS_SECRET=your-random-256-bit-secret-here
JWT_REFRESH_SECRET=your-different-256-bit-secret-here
JWT_ACCESS_EXPIRY=15m
JWT_REFRESH_EXPIRY=7d
BCRYPT_SALT_ROUNDS=12
CORS_ORIGINS=http://localhost:3000,http://10.0.2.2:3000
```

> **IMPORTANT**: Generate real secrets for JWT. Use:

```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

### 2.3 Generate Prisma Client & Run Migrations

```bash
npx prisma generate
npx prisma migrate dev --name init
```

This creates all tables: `users`, `refresh_tokens`, `children`, `devices`, `device_configs`, `challenges`, `activities`.

### 2.4 Seed Challenge Bank

```bash
npm run prisma:seed
```

Seeds 15 challenges across math, vocabulary, and general knowledge (difficulties 1-7).

### 2.5 Start Development Server

```bash
npm run dev
```

Server starts on `http://localhost:3000`. Verify:

```bash
curl http://localhost:3000/health
# Should return: {"status":"ok","timestamp":"..."}
```

### 2.6 Verify API Endpoints

Test signup:

```bash
curl -X POST http://localhost:3000/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Test1234!","name":"Test Parent"}'
```

Should return `accessToken`, `refreshToken`, and `user` object.

---

## Step 3: Android App Setup

### 3.1 Copy UI Code from Demo Build

The full build's Android app shares UI code with the demo build. The only difference is the data layer - `ApiRepository.kt` (REST) instead of `FirebaseRepository.kt` (Firebase SDK).

Copy all UI files from demo build:

```bash
# From project root
cp -r build-demo/android/app/src/main/java/app/learngate/ui build-full/android/app/src/main/java/app/learngate/ui
cp -r build-demo/android/app/src/main/java/app/learngate/service build-full/android/app/src/main/java/app/learngate/service
cp -r build-demo/android/app/src/main/java/app/learngate/di build-full/android/app/src/main/java/app/learngate/di
cp build-demo/android/app/src/main/java/app/learngate/LearnGateApp.kt build-full/android/app/src/main/java/app/learngate/
cp build-demo/android/app/src/main/java/app/learngate/data/PrefsManager.kt build-full/android/app/src/main/java/app/learngate/data/
cp -r build-demo/android/app/src/main/res build-full/android/app/src/main/res
cp build-demo/android/app/src/main/AndroidManifest.xml build-full/android/app/src/main/
```

### 3.2 Update DI Module for ApiRepository

In the full build, the DI module must provide `ApiRepository` instead of `FirebaseRepository`. Update `AppModule.kt`:

```kotlin
// Replace FirebaseRepository with ApiRepository in any @Provides methods
// The ApiRepository is already @Singleton @Inject, so Hilt auto-provides it
```

### 3.3 Update NavHost and Screens

Replace `FirebaseRepository` references with `ApiRepository` in:
- `NavHost.kt` - parameter type
- `MainActivity.kt` - injected field
- `DashboardViewModel.kt` - constructor parameter
- `ParentDashboardScreen.kt` - parameter type

Or rename `ApiRepository` to match `FirebaseRepository`'s interface.

### 3.4 Gradle Setup

Copy the Gradle files from demo build if not present:

```bash
cp build-demo/android/build.gradle.kts build-full/android/
cp build-demo/android/settings.gradle.kts build-full/android/
cp build-demo/android/gradle.properties build-full/android/
cp build-demo/android/app/build.gradle.kts build-full/android/app/
```

**Remove Firebase dependencies** from `app/build.gradle.kts` since full build uses REST:

Remove these lines:

```kotlin
// Remove:
id("com.google.gms.google-services")
implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")
implementation("com.google.firebase:firebase-functions-ktx")
implementation("com.google.firebase:firebase-messaging-ktx")
implementation("com.google.android.gms:play-services-auth:21.2.0")
```

Remove from root `build.gradle.kts`:

```kotlin
// Remove:
classpath("com.google.gms:google-services:4.4.2")
```

> **No `google-services.json` needed** - the full build uses REST API, not Firebase SDK.

### 3.5 Set API Base URL

In `ApiRepository.kt`, update the base URL:

```kotlin
// For emulator:
private var baseUrl = "http://10.0.2.2:3000/v1"

// For physical device (use your machine's LAN IP):
private var baseUrl = "http://192.168.x.x:3000/v1"
```

### 3.6 Build & Run

1. Open `build-full/android/` in Android Studio
2. Sync Gradle
3. Ensure the API server is running (`npm run dev`)
4. Run the app on device/emulator

---

## Step 4: First Launch Walkthrough

### 4.1 Parent Setup Flow

1. **Auth Screen** -> Sign up with email + password (goes to REST API, not Firebase)
2. **Step 1: Set PIN** -> 4-6 digit parent passcode
3. **Step 2: Add Children** -> Enter name + age for each child
4. **Step 3: Block Apps** -> Confirm default blocked apps
5. **Step 4: Permissions** -> Grant Usage Access
6. **Step 5: Tamper Protection** -> Enable Device Admin (optional)
7. **Finish Setup**

### 4.2 Test Core Loop

1. Open a blocked app -> Challenge overlay appears
2. Solve puzzles -> Earn XP + timed access
3. Fail -> Lockout timer
4. Check dashboard for stats

---

## Step 5: Production Deployment

### 5.1 API Deployment (Node.js)

Build for production:

```bash
cd build-full/api
npm run build
```

Deploy to any Node.js host:
- **Railway** / **Render** / **Fly.io** (recommended for quick deploy)
- **AWS EC2** / **GCP Cloud Run** / **Azure App Service** (for scale)

Set production environment variables:

```env
NODE_ENV=production
DATABASE_URL=postgresql://user:pass@your-db-host:5432/learngate
JWT_ACCESS_SECRET=<production-secret>
JWT_REFRESH_SECRET=<production-secret>
CORS_ORIGINS=https://yourdomain.com
```

### 5.2 Database Deployment

Use a managed PostgreSQL service:
- **Supabase** (free tier: 500MB)
- **Neon** (free tier: 512MB)
- **AWS RDS** / **GCP Cloud SQL** (for scale)

Run migrations on production:

```bash
DATABASE_URL=<production_url> npx prisma migrate deploy
DATABASE_URL=<production_url> npm run prisma:seed
```

### 5.3 Android APK/AAB

Generate signed release build:
1. Android Studio -> **Build -> Generate Signed Bundle / APK**
2. Create keystore (first time) or use existing
3. Select **release** build type
4. Upload to Google Play Console

Update `ApiRepository.kt` base URL to production API:

```kotlin
private var baseUrl = "https://api.learngate.app/v1"
```

---

## API Endpoints Reference

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/v1/auth/signup` | No | Create parent account |
| `POST` | `/v1/auth/login` | No | Login, get JWT tokens |
| `POST` | `/v1/auth/refresh` | No | Refresh access token |
| `GET` | `/v1/children` | JWT | List parent's children |
| `POST` | `/v1/children` | JWT | Add child profile |
| `GET` | `/v1/children/:id` | JWT | Get child details |
| `PUT` | `/v1/children/:id` | JWT | Update child |
| `POST` | `/v1/challenges/session` | JWT | Generate challenge set |
| `POST` | `/v1/challenges/validate` | JWT | Submit + validate answers |
| `POST` | `/v1/activities/batch` | JWT | Log activity events |
| `GET` | `/v1/activities/summary/:childId` | JWT | Get activity summary |
| `GET` | `/v1/activities/:childId` | JWT | List activities |
| `POST` | `/v1/devices/pairing-code` | JWT | Generate 6-digit pairing code |
| `POST` | `/v1/devices/link` | JWT | Link device to child |
| `GET` | `/v1/devices` | JWT | List devices |
| `PUT` | `/v1/devices/:id/config` | JWT | Update device config |
| `POST` | `/v1/devices/:id/heartbeat` | JWT | Device heartbeat ping |

---

## Firebase Migration Path

Every source file has `--- FIREBASE:` comments showing exactly what to change:

| Component | Current | Firebase Migration |
|-----------|---------|--------------------|
| **Auth** | JWT (bcryptjs) | Uncomment Firebase Admin SDK token verification |
| **Data** | Prisma + PostgreSQL | Add Firestore writes after Postgres writes (dual-write) |
| **Challenges** | Express route | Deploy as Cloud Function |
| **Notifications** | Not implemented | Add FCM for push notifications |
| **Android** | `ApiRepository` (REST) | Switch to `FirebaseRepository` (SDK) |

To migrate:
1. Uncomment Firebase blocks in `.env`, `server.ts`, `middleware/auth.ts`
2. Add `google-services.json` to Android app
3. Swap `ApiRepository` -> `FirebaseRepository` in DI module

---

## Project Structure

```text
build-full/
+-- SETUP.md                      <-- you are here
+-- api/
|   +-- .env.example              <-- copy to .env, fill in secrets
|   +-- .gitignore
|   +-- package.json              <-- Express + Prisma + Zod + JWT
|   +-- tsconfig.json
|   +-- prisma/
|   |   +-- schema.prisma         <-- 7 models: User, Child, Device, Challenge, etc.
|   |   +-- seed.ts               <-- Seeds 15 challenges
|   +-- src/
|       +-- server.ts             <-- Express app with helmet, CORS, rate limiting
|       +-- middleware/
|       |   +-- auth.ts           <-- JWT auth middleware (Firebase commented)
|       |   +-- errorHandler.ts   <-- Global error handler
|       +-- routes/
|           +-- auth.ts           <-- Signup/login/refresh
|           +-- children.ts       <-- CRUD child profiles
|           +-- challenges.ts     <-- Generate + validate
|           +-- activities.ts     <-- Log + summarize
|           +-- devices.ts        <-- Pairing + heartbeat + config
+-- android/
    +-- app/src/main/java/app/learngate/data/
        +-- ApiRepository.kt      <-- REST client (Firebase SDK commented)
```

---

## Troubleshooting

| Issue | Fix |
|-------|-----|
| `ECONNREFUSED` on Android | API server not running, or wrong base URL in `ApiRepository.kt` |
| Prisma migration fails | Check `DATABASE_URL` in `.env`, ensure PostgreSQL is running |
| `relation does not exist` | Run `npx prisma migrate dev` to create tables |
| Android cannot reach localhost | Emulator uses `10.0.2.2`; physical device needs LAN IP |
| JWT expired | Access tokens last 15min; app should call `/v1/auth/refresh` |
| Challenges empty | Run `npm run prisma:seed` to populate question bank |
| CORS error | Add your Android device's origin to `CORS_ORIGINS` in `.env` |
| Gradle sync fails | Ensure JDK 17 is set in Android Studio settings |

---

## Security Checklist (Production)

- [ ] Generate unique JWT secrets (256-bit random)
- [ ] Set `NODE_ENV=production`
- [ ] Use HTTPS for API (TLS certificate)
- [ ] Restrict `CORS_ORIGINS` to your domain only
- [ ] Enable PostgreSQL SSL connections
- [ ] Set `BCRYPT_SALT_ROUNDS=12` (default)
- [ ] Rate limiting is active (200 req/15min global, 20 req/15min auth)
- [ ] Helmet security headers enabled
- [ ] Android uses ProGuard in release builds
- [ ] Parent PIN uses salted SHA-256 hashing

---

## Tech Stack Summary

| Layer | Technology |
|-------|------------|
| **API** | Express 4, TypeScript |
| **Database** | PostgreSQL 14+, Prisma ORM |
| **Auth** | JWT (access + refresh tokens), bcryptjs |
| **Validation** | Zod schemas |
| **Security** | Helmet, CORS, express-rate-limit |
| **Android** | Kotlin, Jetpack Compose, Hilt DI, Datastore |
| **Architecture** | MVVM, Repository pattern, single-activity |
| **Min Android** | API 26 (Android 8.0 Oreo) |
| **Target SDK** | 35 (Android 15) |
