# LearnGate - System Architecture

> **Last updated:** June 2026 - reflects actual implemented code

---

## 1. High-Level Architecture (Two Build Variants)

LearnGate ships as two build variants sharing the same Android UI:

```text
+==================================================================+
|                           CLIENT LAYER                           |
+==================================================================+
|                                                                  |
|  +----------------+  +------------------+                        |
|  | Android App    |  | Chrome Extension |                        |
|  | (Kotlin/Compose)| | (Manifest V3)    |                        |
|  |                |  |                  |                        |
|  | - UsageStats   |  | - Site Blocker   |                        |
|  |   Monitor      |  | - Challenge UI   |                        |
|  | - Challenge    |  | - Lockout Page   |                        |
|  |   Overlay      |  | - Popup Manager  |                        |
|  | - Gamification |  |                  |                        |
|  | - Tamper Protect| |                  |                        |
|  +----------------+  +------------------+                        |
|         |                    |                                    |
+---------+--------------------+------------------------------------+
          |                    |
     +----+----+          +----+----+
     | DEMO    |          | FULL    |
     | BUILD   |          | BUILD   |
     +---------+          +---------+
          |                    |
     +----+----+          +----+------------------+
     | Firebase|          | Express + PostgreSQL |
     | Demo    |          | API Backend          |
     +---------+          +----------------------+
```

```text
+==================================================================+
|                         BACKEND SERVICES                         |
+==================================================================+
|                                                                  |
|  +----------------+  +----------------+  +---------------------+  |
|  | Auth Service   |  | Challenge Svc  |  | Activity Service    |  |
|  |                |  |                |  |                     |  |
|  | - JWT tokens   |  | - Question gen |  | - Event logging     |  |
|  | - Parent signup|  | - Difficulty   |  | - Analytics         |  |
|  | - Device pairing| |   adjustment   |  | - Report gen        |  |
|  | - PIN management| | - Subject mgmt  |  | - Alert triggers    |  |
|  | - OAuth (Google)| | - AI integration| | - Streak tracking   |  |
|  +----------------+  +----------------+  +---------------------+  |
|          |                    |                    |              |
|  +----------------+  +----------------+  +---------------------+  |
|  | Device Service |  | Notification Svc| | Content Service     |  |
|  |                |  |                |  |                     |  |
|  | - Device registry| | - Push (FCM)   |  | - Question bank     |  |
|  | - Status sync  |  | - Email (SES)   |  | - AI generation     |  |
|  | - Config push  |  | - SMS alerts    |  | - Curriculum map    |  |
|  | - Tamper alerts|  | - Weekly digest |  | - Difficulty model  |  |
|  +----------------+  +----------------+  +---------------------+  |
|                                                                  |
+==================================================================+
                                |
                                v
+==================================================================+
|                            DATA LAYER                            |
+==================================================================+
|                                                                  |
|  +----------------+  +----------------+  +---------------------+  |
|  | PostgreSQL     |  | Redis          |  | S3 / Blob Storage   |  |
|  |                |  |                |  |                     |  |
|  | - Users        |  | - Session cache|  | - Challenge images  |  |
|  | - Devices      |  | - Rate limiting|  | - Report PDFs       |  |
|  | - Activities   |  | - Lockout state|  | - Certificates      |  |
|  | - Challenges   |  | - Real-time    |  | - App assets        |  |
|  | - Subscriptions|  |   pub/sub      |  |                     |  |
|  +----------------+  +----------------+  +---------------------+  |
|                                                                  |
+==================================================================+
                                |
                                v
+==================================================================+
|                         EXTERNAL SERVICES                        |
+==================================================================+
|                                                                  |
|  +----------------+  +----------------+  +---------------------+  |
|  | OpenAI / Gemini|  | Firebase (FCM) |  | Razorpay/Stripe     |  |
|  | (AI Questions) |  | (Push Notifs)  |  | (Payments)          |  |
|  +----------------+  +----------------+  +---------------------+  |
|  | SendGrid / SES |  | Google Play    |                         |
|  | (Email)        |  | (Distribution) |                         |
|  +----------------+  +----------------+                         |
|                                                                  |
+==================================================================+
```

---

## 2. Android App Architecture

```text
+==================================================================+
|                         ANDROID APP (Kotlin)                     |
+==================================================================+
|                                                                  |
|  PRESENTATION LAYER (Jetpack Compose)                            |
|  +----------------+  +----------------+  +---------------------+  |
|  | ChallengeScreen|  | SetupScreen    |  | LockoutScreen       |  |
|  | - PuzzleCard   |  | - AppSelector  |  | - Timer             |  |
|  | - ConfirmDialog|  | - PINSetup     |  | - MotivationQuote   |  |
|  | - ProgressBar  |  | - ParentLogin  |  |                     |  |
|  +----------------+  +----------------+  +---------------------+  |
|  +----------------+  +----------------+                         |
|  | StatsScreen    |  | SettingsScreen |                         |
|  | - DailyProgress|  | - BlockedApps  |                         |
|  | - Streaks      |  | - Difficulty   |                         |
|  | - Achievements |  | - Notifications|                         |
|  +----------------+  +----------------+                         |
|                                                                  |
|  DOMAIN LAYER                                                    |
|  +----------------+  +----------------+  +---------------------+  |
|  | ChallengeUseCase| | AppMonitorUseCase| | ActivityUseCase    |  |
|  | - Generate     |  | - DetectLaunch |  | - LogEvent          |  |
|  | - Validate     |  | - CheckPass    |  | - SyncToServer      |  |
|  | - AdjustLevel  |  | - GrantAccess  |  | - GetStats          |  |
|  +----------------+  +----------------+  +---------------------+  |
|                                                                  |
|  DATA LAYER                                                      |
|  +----------------+  +----------------+  +---------------------+  |
|  | Room DB (Local)|  | API Client     |  | SharedPreferences   |  |
|  | - ChallengeCache| | (Retrofit/Ktor)|  | - PIN hash          |  |
|  | - ActivityLog  |  | - Auth         |  | - Config            |  |
|  | - OfflineQueue |  | - Sync         |  | - Lockout state     |  |
|  +----------------+  +----------------+  +---------------------+  |
|                                                                  |
|  SYSTEM SERVICES                                                 |
|  +----------------+  +----------------+  +---------------------+  |
|  | AccessibilitySvc| | DeviceAdminRecv|  | AlarmManager        |  |
|  | - Detect app   |  | - Prevent      |  | - Session timeout   |  |
|  |   launches     |  |   uninstall    |  | - Lockout timer     |  |
|  | - Overlay UI   |  | - Wipe on      |  | - Sync scheduler    |  |
|  |                |  |   tamper       |  |                     |  |
|  +----------------+  +----------------+  +---------------------+  |
|                                                                  |
+==================================================================+
```

---

## 3. Backend Architecture

```text
+==================================================================+
|                         BACKEND (Node.js / NestJS)               |
+==================================================================+
|                                                                  |
| API LAYER (REST + WebSocket)                                     |
| +----------------+ +----------------+ +------------------------+  |
| | AuthController | | ChallengeCtrl  | | ActivityController     |  |
| | POST /auth/signup| GET /challenges| | POST /activities       |  |
| | POST /auth/login | POST /validate | | GET /activities        |  |
| | POST /auth/device| GET /subjects  | | GET /reports           |  |
| +----------------+ +----------------+ +------------------------+  |
| +----------------+ +----------------+ +------------------------+  |
| | DeviceController| | NotificationCtrl| | SubscriptionCtrl     |  |
| | POST /devices  | | POST /alerts   | | POST /subscribe        |  |
| | PUT /devices/:id| | GET /settings  | | GET /plans            |  |
| | GET /devices   | | PUT /settings  | | POST /webhook          |  |
| +----------------+ +----------------+ +------------------------+  |
|                                                                  |
| SERVICE LAYER                                                    |
| +----------------+ +----------------+ +------------------------+  |
| | AuthService    | | ChallengeService| | ActivityService       |  |
| | - bcrypt hashing| | - Question pool| | - Event ingestion     |  |
| | - JWT generation| | - AI generation| | - Aggregation         |  |
| | - Device pairing| | - Difficulty   | | - Report building     |  |
| | - OTP           | |   algorithm    | |                        |  |
| +----------------+ +----------------+ +------------------------+  |
| +----------------+ +----------------+                            |
| | DeviceService  | | NotifService   |                            |
| | - Registration | | - FCM push      |                            |
| | - Config sync  | | - Email digest  |                            |
| | - Status updates| | - Tamper alerts|                            |
| +----------------+ +----------------+                            |
|                                                                  |
| WORKERS (Background Jobs)                                        |
| +----------------+ +----------------+ +------------------------+  |
| | ReportWorker   | | ContentWorker  | | CleanupWorker          |  |
| | - Weekly digest| | - AI question  | | - Expired sessions     |  |
| | - Monthly cert | |   pre-generation| | - Old activity logs    |  |
| +----------------+ +----------------+ +------------------------+  |
|                                                                  |
+==================================================================+
```

---

## 4. Data Flow Diagrams

### 4.1 App Interception Flow

```text
Child taps Instagram
        |
        v
+----------------------+
| AccessibilityService |
| detects foreground   |
| app change           |
+----------------------+
        |
        v
+----------------------+
| Is app in blocked    |---NO---> Allow (do nothing)
| list?                |
+----------------------+
        | YES
        v
+----------------------+
| Is there a valid     |---YES--> Allow (pass still active)
| session pass?        |
+----------------------+
        | NO
        v
+----------------------+
| Is device in         |---YES--> Show Lockout Screen
| lockout mode?        |
+----------------------+
        | NO
        v
+----------------------+
| Show Challenge       |
| Screen (overlay)     |
+----------------------+
        |
        v
   +---------+
   | Solve   |
   +---------+
     |     |
     v     v
  SOLVED  FAILED (3x)
     |     |
     v     v
3 Confirm  Lockout 30min
Questions  (freeze all)
     |
     v
   +-----+
   |     |
   v     v
"Yes"   "No"
 x3     (go back)
   |      |
   v      v
Grant   Praise
15-min  screen
pass
```

### 4.2 Data Sync Flow

```text
Android App                         Backend                         Dashboard
    |                                  |                                |
    |--- POST /activities ------------>|                                |
    |    {event: "challenge_completed",|                                |
    |     subject: "math",             |                                |
    |     score: 4/5,                  |                                |
    |     app_attempted: "instagram"}  |                                |
    |                                  |--- WebSocket push ----------->|
    |                                  |    {new_activity}             |
    |                                  |                                |
    |                                  |--- FCM Push to parent ------->|
    |                                  |    "Child solved 5 math       |
    |                                  |     problems today!"          |
    |                                  |                                |
    |<-- GET /challenges --------------|                                |
    |    {questions: [...],            |                                |
    |     difficulty: "medium"}        |                                |
```

### 4.3 Device Pairing Flow

```text
Parent (Dashboard)              Backend                 Child (Android App)
      |                             |                              |
      |--- POST /devices/pair ----->|                              |
      |    {childName: "Arjun"}     |                              |
      |                             |                              |
      |<-- {pairingCode: "A7X9"} ---|                              |
      |                             |                              |
      |    (Parent tells child the code)                           |
      |                             |                              |
      |                             |<--- POST /devices/link -------|
      |                             |     {code: "A7X9",            |
      |                             |      deviceInfo: {...}}       |
      |                             |                              |
      |<-- WebSocket: paired! ------|-----> {config: {...}} ------->|
```

---

## 5. Technology Stack

### Android App

| Component | Technology | Why |
| --- | --- | --- |
| Language | Kotlin | Modern, concise, official Android language |
| UI Framework | Jetpack Compose | Declarative, modern UI toolkit |
| Architecture | MVVM + Clean Architecture | Testable, maintainable |
| DI | Hilt (Dagger) | Official Android DI |
| Local DB | Room | SQLite wrapper, offline support |
| Network | Retrofit + OkHttp | Industry standard HTTP client |
| Async | Kotlin Coroutines + Flow | Structured concurrency |
| App Interception | AccessibilityService | Detect app launches |
| Anti-tamper | DeviceAdminReceiver | Prevent uninstallation |
| Push | Firebase Cloud Messaging | Real-time notifications |

### Backend

| Component | Technology | Why |
| --- | --- | --- |
| Runtime | Node.js 20+ | Fast, async, huge ecosystem |
| Framework | NestJS | TypeScript, modular, scalable |
| Database | PostgreSQL 16 | Relational, reliable, JSON support |
| Cache | Redis 7 | Session cache, rate limiting, pub/sub |
| ORM | Prisma | Type-safe, migrations, intuitive |
| Auth | JWT + bcrypt | Stateless, secure |
| AI | OpenAI API / Google Gemini | Question generation |
| Push | Firebase Admin SDK | Send push to Android |
| Email | SendGrid / AWS SES | Transactional + digest emails |
| Jobs | BullMQ (Redis-backed) | Background job processing |
| Storage | AWS S3 / GCS | Images, PDFs, certificates |

### Web Dashboard

| Component | Technology | Why |
| --- | --- | --- |
| Framework | Next.js 14 (App Router) | SSR, API routes, fast |
| UI | React + Tailwind CSS + shadcn/ui | Modern, beautiful |
| State | Zustand / React Query | Simple, effective |
| Charts | Recharts / Activity visualization | Activity visualization |
| Auth | NextAuth.js | OAuth, session management |
| Real-time | WebSocket (Socket.io) | Live activity feed |

### Chrome Extension

| Component | Technology | Why |
| --- | --- | --- |
| Manifest | V3 | Current Chrome standard |
| Background | Service Worker | Event-driven |
| Storage | `chrome.storage` API | Synced, persistent |

### Infrastructure

| Component | Technology | Why |
| --- | --- | --- |
| Hosting | AWS / Railway / Render | Scalable, affordable |
| CDN | Cloudflare | Global, DDoS protection |
| CI/CD | GitHub Actions | Automated deploys |
| Monitoring | Sentry + Grafana | Error tracking, metrics |
| Analytics | PostHog (self-hosted) | Privacy-first analytics |

---

## 6. Security Architecture

```text
+==================================================================+
|                         SECURITY LAYERS                          |
+==================================================================+
|                                                                  |
| CLIENT SECURITY                                                  |
| +----------------+ +----------------+ +------------------------+  |
| | PIN Protection | | Certificate    | | Tamper Detection       |  |
| | - SHA-256 hash | | Pinning        | | - Heartbeat check      |  |
| | - Biometric opt| | - Prevent MITM | | - Integrity verify     |  |
| | - Brute-force  | |                | | - Alert on disable     |  |
| |   lockout      | |                | |                        |  |
| +----------------+ +----------------+ +------------------------+  |
|                                                                  |
| TRANSPORT SECURITY                                               |
| +----------------+ +----------------+                            |
| | TLS 1.3        | | API Key +      |                            |
| | (HTTPS only)   | | JWT Bearer     |                            |
| +----------------+ +----------------+                            |
|                                                                  |
| SERVER SECURITY                                                  |
| +----------------+ +----------------+ +------------------------+  |
| | Rate Limiting  | | Input Validation| | COPPA Compliance      |  |
| | - Per IP       | | - Zod schemas   | | - No child PII        |  |
| | - Per user     | | - SQL injection | | - Parental consent    |  |
| | - Per device   | |   prevention    | | - Data minimization   |  |
| +----------------+ +----------------+ +------------------------+  |
|                                                                  |
| DATA SECURITY                                                    |
| +----------------+ +----------------+ +------------------------+  |
| | Encryption at  | | Backup         | | Access Control        |  |
| | rest (AES-256) | | - Daily auto   | | - RBAC (parent,       |  |
| | Encryption in  | | - 30-day retain| |   child, admin)       |  |
| | transit (TLS)  | |                | | - Device-scoped       |  |
| +----------------+ +----------------+ +------------------------+  |
|                                                                  |
+==================================================================+
```

---

## 7. Scalability Considerations

| Concern | Strategy |
| --- | --- |
| **10K users** | Single server (4 vCPU, 8GB RAM) + managed PostgreSQL |
| **100K users** | Horizontal scaling with load balancer, read replicas |
| **1M users** | Microservices, dedicated challenge service, CDN for content |
| **Activity ingestion** | Batch writes, async queue (BullMQ), time-series optimization |
| **AI question generation** | Pre-generate and cache; fallback to local question bank |
| **Real-time dashboards** | WebSocket with Redis pub/sub; fan-out per family |
| **Offline support** | Local Room DB with sync queue; conflict resolution on reconnect |

---

## 8. Deployment Architecture

```text
                         Cloudflare (CDN + WAF)
                                  |
                                  v
                         +--------+--------+
                         |                 |
                   +-----+-----+     +-----+-----+
                   | Next.js   |     | NestJS    |
                   | Dashboard |     | API       |
                   | (Vercel)  |     | (Railway) |
                   +-----------+     +-----------+
                         |                 |
                         +--------+--------+
                                  |
                         +--------+--------+
                         |                 |
                   +-----+-----+     +-----+-----+
                   | PostgreSQL|     | Redis     |
                   | (Neon/    |     | (Upstash) |
                   | Supabase) |     |           |
                   +-----------+     +-----------+
```

**Estimated Monthly Infra Cost (MVP phase):**

- Vercel (dashboard): Free tier
- Railway (API): ~$5-20/mo
- Neon/Supabase (DB): Free tier -> $25/mo
- Upstash Redis: Free tier -> $10/mo
- SendGrid: Free tier (100 emails/day)
- Firebase: Free tier (FCM)
- **Total: $0-55/mo** for first 10K users
