# LearnGate - Database Schema

**Last updated:** June 2026 - reflects actual implemented code

**Full Build**: PostgreSQL 14+ with Prisma ORM  
**Demo Build**: Cloud Firestore (NoSQL)  
**Naming**: snake_case for DB columns, camelCase in application code

---

## 1. Full Build - Prisma Schema (Actual)

7 models implemented in `build-full/api/prisma/schema.prisma`:

### Prisma Schema (verbatim from code)

```prisma
generator client {
  provider = "prisma-client-js"
}

datasource db {
  provider = "postgresql"
  url      = env("DATABASE_URL")
}

model User {
  id           String         @id @default(cuid())
  email        String         @unique
  passwordHash String         @map("password_hash")
  name         String
  role         String         @default("parent")
  plan         String         @default("free")
  timezone     String         @default("UTC")
  createdAt    DateTime       @default(now()) @map("created_at")
  updatedAt    DateTime       @updatedAt @map("updated_at")

  children      Child[]
  devices       Device[]
  refreshTokens RefreshToken[]

  @@map("users")
}

model RefreshToken {
  id        String   @id @default(cuid())
  userId    String   @map("user_id")
  tokenHash String   @unique @map("token_hash")
  expiresAt DateTime @map("expires_at")
  revoked   Boolean  @default(false)
  createdAt DateTime @default(now()) @map("created_at")

  user User @relation(fields: [userId], references: [id], onDelete: Cascade)

  @@index([userId])
  @@map("refresh_tokens")
}

model Child {
  id              String     @id @default(cuid())
  parentId        String     @map("parent_id")
  name            String
  age             Int
  difficultyLevel Float      @default(3.0) @map("difficulty_level")
  streakCount     Int        @default(0) @map("streak_count")
  longestStreak   Int        @default(0) @map("longest_streak")
  createdAt       DateTime   @default(now()) @map("created_at")
  updatedAt       DateTime   @updatedAt @map("updated_at")

  parent     User       @relation(fields: [parentId], references: [id], onDelete: Cascade)
  devices    Device[]
  activities Activity[]

  @@index([parentId])
  @@map("children")
}

model Device {
  id         String    @id @default(cuid())
  childId    String    @map("child_id")
  parentId   String    @map("parent_id")
  model      String
  osVersion  String    @map("os_version")
  appVersion String    @map("app_version")
  fcmToken   String?   @map("fcm_token")
  status     String    @default("online")
  lastSeenAt DateTime  @default(now()) @map("last_seen_at")
  createdAt  DateTime  @default(now()) @map("created_at")

  child      Child        @relation(fields: [childId], references: [id], onDelete: Cascade)
  parent     User         @relation(fields: [parentId], references: [id], onDelete: Cascade)
  config     DeviceConfig?
  activities Activity[]

  @@index([childId])
  @@index([parentId])
  @@map("devices")
}

model DeviceConfig {
  id              String   @id @default(cuid())
  deviceId        String   @unique @map("device_id")
  blockedApps     String[] @map("blocked_apps")
  challengeCount  Int      @default(3) @map("challenge_count")
  subjects        String[] @default(["math"])
  difficulty      Int      @default(3)
  sessionDuration Int      @default(15) @map("session_duration_min")
  lockoutDuration Int      @default(30) @map("lockout_duration_min")
  version         Int      @default(1)
  updatedAt       DateTime @updatedAt @map("updated_at")

  device Device @relation(fields: [deviceId], references: [id], onDelete: Cascade)

  @@map("device_configs")
}

model Challenge {
  id         String   @id @default(cuid())
  subject    String
  difficulty Int
  question   String
  answer     String
  options    String[]
  inputType  String   @map("input_type")
  hints      String[] @default([])
  active     Boolean  @default(true)
  createdAt  DateTime @default(now()) @map("created_at")

  @@index([subject, difficulty])
  @@map("challenges")
}

model Activity {
  id        String   @id @default(cuid())
  childId   String   @map("child_id")
  deviceId  String   @map("device_id")
  type      String   @default("Q")
  data      Json
  timestamp DateTime
  createdAt DateTime @default(now()) @map("created_at")

  child  Child  @relation(fields: [childId], references: [id], onDelete: Cascade)
  device Device @relation(fields: [deviceId], references: [id], onDelete: Cascade)

  @@index([childId, timestamp])
  @@index([childId, type])
  @@map("activities")
}
```

**Note**: Unlike the aspirational schema, the actual implementation uses `String` types for role, plan, status, type, subject, and inputType (not Prisma enums). This simplifies migrations and client compatibility.

---

## 2. Demo Build - Firestore Collections

```text
users/{userId}
  - email: string
  - name: string
  - role: string ("parent" | "admin")
  - createdAt: Timestamp

children/{childId}
  - name: string
  - age: number
  - parentId: string (references users)
  - createdAt: Timestamp

challenges/{challengeId}
  - subject: string ("math" | "vocabulary" | "gk")
  - difficulty: number (1-7)
  - question: string
  - answer: string
  - inputType: string ("number" | "choice")
  - options: string[] (for choice type)
  - hints: string[]
  - timeLimit: number (seconds)
  - createdAt: Timestamp

devices/{deviceId}
  - model: string
  - osVersion: string
  - childId: string
  - parentId: string
  - status: string
  - config: map
  - pairedAt: Timestamp

activities/{activityId}
  - childId: string
  - deviceId: string
  - type: string
  - data: map
  - timestamp: Timestamp

leaderboard/{childId}
  - childName: string
  - xp: number
  - level: number
  - streak: number
  - avatar: string
  - parentId: string
  - updatedAt: Timestamp

pairingCodes/{codeId}
  - code: string (6-char)
  - parentId: string
  - childId: string
  - expiresAt: Timestamp
  - used: boolean
```

---

## 3. Indexes

### Full Build (PostgreSQL)

| Table | Index | Purpose |
|---|---|---|
| users | email (UNIQUE) | Login lookup |
| children | parent_id | List children per parent |
| devices | child_id | List devices per child |
| devices | parent_id | List devices per parent |
| device_configs | device_id (UNIQUE) | 1:1 device config |
| challenges | subject + difficulty | Challenge selection |
| activities | child_id + timestamp | Time-range queries |
| activities | child_id + type | Filter by event type |
| refresh_tokens | user_id | List tokens per user |
| refresh_tokens | token_hash (UNIQUE) | Token validation |

### Demo Build (Firestore)

Defined in `firestore.indexes.json`:
- activities: `childId` + `timestamp` (composite)
- challenges: `subject` + `difficulty` (composite)
- leaderboard: `xp` (descending, for top-N queries)

---

## 4. Key Differences: Schema vs Aspirational Design

| Feature | Aspirational (docs) | Actual (code) |
|---|---|---|
| **Enums** | Prisma enums (UserRole, Plan, etc.) | Plain string fields |
| **Subscriptions** | Full Subscription + Payment models | Not implemented (plan field on User) |
| **Notifications** | Notification model + types | Not implemented |
| **BlockedSites** | BlockedSite model | Not implemented (Chrome ext uses local storage) |
| **ChallengeLog** | Per-answer logging | Not implemented (activity logging instead) |
| **PairingCode** | Prisma model | Not in Prisma; handled in Firestore (demo) |
| **Gamification** | Not in schema | Managed client-side in DataStore (PrefsManager) |

---

## 5. Migration Strategy

- Prisma migrate for schema changes: `npx prisma migrate dev`
- Seed via `prisma/seed.ts`: `npm run prisma:seed`
- Production: `npx prisma migrate deploy`
