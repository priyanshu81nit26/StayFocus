# LearnGate - Full Build

Scalable version: Express + Prisma + PostgreSQL backend with Firebase integration commented out for future migration. Target: 10K users.

## Features

All features from the demo build, plus production-grade backend:
- **Multi-child support** - add multiple children, switch active child from PIN-gated parent dashboard
- **Gamification** - XP engine, 8 level titles, 14 achievement badges, reward points, leaderboard
- **Rewards shop** - spend earned points for bonus screen time
- **Daily budget** - configurable daily time limit
- **JWT auth** - bcryptjs password hashing, access + refresh tokens
- **Prisma ORM** - type-safe database access with PostgreSQL
- **Firebase migration path** - every file has commented Firebase code

## Structure

```
build-full/
|-- api/
|   |-- package.json
|   |-- tsconfig.json
|   |-- .env.example
|   |-- prisma/
|   |   |-- schema.prisma
|   |   `-- seed.ts
|   `-- src/
|       |-- server.ts
|       |-- middleware/
|       |   |-- auth.ts              (JWT auth - Firebase Auth commented)
|       |   `-- errorHandler.ts
|       `-- routes/
|           |-- auth.ts              (signup/login - Firebase Auth commented)
|           |-- children.ts          (CRUD - Firestore sync commented)
|           |-- challenges.ts        (generate/validate - Cloud Functions commented)
|           |-- activities.ts        (log/summary - Firestore commented)
|           `-- devices.ts           (pairing/heartbeat - FCM commented)
`-- android/app/src/main/java/app/learngate/data/
    `-- ApiRepository.kt             (REST API - Firebase SDK commented)
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | /v1/auth/signup | Create account |
| POST | /v1/auth/login | Login |
| POST | /v1/auth/refresh | Refresh JWT |
| GET | /v1/children | List children |
| POST | /v1/children | Add child |
| GET | /v1/children/:id | Get child |
| PUT | /v1/children/:id | Update child |
| POST | /v1/challenges/session | Get challenges |
| POST | /v1/challenges/validate | Submit answers |
| POST | /v1/activities/batch | Log events |
| GET | /v1/activities/summary/:childId | Activity summary |
| GET | /v1/activities/:childId | Activity list |
| POST | /v1/devices/pairing-code | Generate pairing code |
| POST | /v1/devices/link | Link device |
| GET | /v1/devices | List devices |
| PUT | /v1/devices/:id/config | Update config |
| POST | /v1/devices/:id/heartbeat | Device heartbeat |

## Setup

```bash
cd build-full/api
cp .env.example .env
# Edit .env with your PostgreSQL URL

npm install
npx prisma generate
npx prisma migrate dev --name init
npm run prisma:seed
npm run dev
```

## Firebase Migration

Every file has `--- FIREBASE:` comments showing exactly what to uncomment and how to wire.

1. **Auth**: Switch from JWT to Firebase ID token verification
2. **Data sync**: After Postgres writes, also write to Firestore for real-time
3. **Challenges**: Deploy as Cloud Functions instead of Express routes
4. **Notifications**: Use FCM to push config changes and alerts
5. **Android**: Switch `ApiRepository` to use Firebase SDK (commented code provided)

## Android App

The Android app in `build-full/android/` uses `ApiRepository.kt` which calls the REST API.
It shares the same UI code as the demo build. To switch to Firebase:
- Replace `ApiRepository` with `FirebaseRepository` (from `build-demo`)
- Add `google-services.json` and Firebase dependencies
- All commented blocks in `ApiRepository.kt` show the Firebase equivalent

## Tech Stack

- **Runtime**: Node.js + Express + TypeScript
- **Database**: PostgreSQL + Prisma ORM
- **Auth**: JWT (bcryptjs) -> Firebase Auth (commented)
- **Validation**: Zod
- **Security**: Helmet, CORS, rate limiting
- **Android**: Kotlin + Compose + Hilt + MVVM
