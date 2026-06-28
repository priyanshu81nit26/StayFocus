# LearnGate - Backend Specification

---

## 1. Overview

The backend is a **NestJS (TypeScript)** API server that handles authentication, device management, challenge content delivery, activity tracking, notifications, and subscription management. It follows a modular monolith pattern that can be decomposed into microservices as scale demands.

---

## 2. Project Structure

```text
learngate-api/
├── src/
│   ├── main.ts                              # App bootstrap
│   ├── app.module.ts                        # Root module
│   ├── common/                              # Shared utilities
│   │   ├── decorators/                      # Custom decorators (@CurrentUser, @Roles)
│   │   ├── filters/                         # Exception filters
│   │   ├── guards/                          # Auth guards (JWT, API Key, Role)
│   │   ├── interceptors/                    # Logging, transform interceptors
│   │   ├── pipes/                           # Validation pipes (Zod)
│   │   ├── constants.ts                     # App-wide constants
│   │   └── types.ts                         # Shared TypeScript types
│   │
│   ├── modules/
│   │   ├── auth/
│   │   │   ├── auth.module.ts
│   │   │   ├── auth.controller.ts           # POST /auth/signup, /login, /refresh, /device-token
│   │   │   ├── auth.service.ts              # JWT, bcrypt, OTP generation
│   │   │   ├── strategies/                  # Passport strategies (JWT, Local)
│   │   │   └── dto/                         # SignupDto, LoginDto, RefreshDto
│   │   │
│   │   ├── users/
│   │   │   ├── users.module.ts
│   │   │   ├── users.controller.ts          # GET /users/me, PUT /users/me
│   │   │   ├── users.service.ts             # User CRUD, profile management
│   │   │   └── dto/
│   │   │
│   │   ├── devices/
│   │   │   ├── devices.module.ts
│   │   │   ├── devices.controller.ts        # POST /devices, /devices/pair, /devices/:id/config
│   │   │   ├── devices.service.ts           # Device registration, pairing, config sync
│   │   │   └── dto/
│   │   │
│   │   ├── children/
│   │   │   ├── children.module.ts
│   │   │   ├── children.controller.ts       # POST /children, GET /children, PUT /children/:id
│   │   │   ├── children.service.ts          # Child profile management
│   │   │   └── dto/
│   │   │
│   │   ├── challenges/
│   │   │   ├── challenges.module.ts
│   │   │   ├── challenges.controller.ts     # GET /challenges, POST /challenges/validate
│   │   │   ├── challenges.service.ts        # Question generation, validation, difficulty
│   │   │   ├── generators/                  # Math, Vocabulary, GK, Science generators
│   │   │   │   ├── math.generator.ts
│   │   │   │   ├── vocabulary.generator.ts
│   │   │   │   ├── gk.generator.ts
│   │   │   │   └── ai.generator.ts          # AI-powered question generation
│   │   │   └── dto/
│   │   │
│   │   ├── activities/
│   │   │   ├── activities.module.ts
│   │   │   ├── activities.controller.ts     # POST /activities, GET /activities
│   │   │   ├── activities.service.ts        # Event ingestion, aggregation
│   │   │   └── dto/
│   │   │
│   │   ├── reports/
│   │   │   ├── reports.module.ts
│   │   │   ├── reports.controller.ts        # GET /reports/daily, /reports/weekly
│   │   │   ├── reports.service.ts           # Report generation, PDF export
│   │   │
│   │   ├── notifications/
│   │   │   ├── notifications.module.ts
│   │   │   ├── notifications.service.ts     # FCM push, email, SMS
│   │   │   └── templates/                    # Email/push templates
│   │   │
│   │   ├── subscriptions/
│   │   │   ├── subscriptions.module.ts
│   │   │   ├── subscriptions.controller.ts  # POST /subscriptions, webhooks
│   │   │   ├── subscriptions.service.ts     # Plan management, Razorpay/Stripe
│   │   │   └── dto/
│   │   │
│   │   ├── admin/
│   │   │   ├── admin.module.ts
│   │   │   ├── admin.controller.ts          # Admin endpoints (content management, user management)
│   │   │   └── admin.service.ts
│   │   │
│   │   └── workers/
│   │       ├── report.worker.ts             # Weekly report generation job
│   │       ├── content.worker.ts            # AI question pre-generation job
│   │       ├── cleanup.worker.ts            # Expired data cleanup job
│   │       └── notification.worker.ts       # Batch notification job
│   │
│   ├── prisma/
│   │   ├── schema.prisma                    # Database schema
│   │   ├── migrations/                      # Migration files
│   │   └── seed.ts                          # Seed data (subjects, question banks)
│   │
│   ├── test/                                # Integration tests
│   ├── .env.example                         # Environment template
│   ├── docker-compose.yml                   # Local dev services
│   ├── Dockerfile                           # Production build
│   ├── package.json
│   └── tsconfig.json
```

---

## 3. Module Details

### 3.1 Auth Module

**Purpose**: Handle user registration, login, JWT token management, and device authentication.

**Endpoints**:

| Method | Path | Description | Auth |
|---|---|---|---|
| POST | `/auth/signup` | Register parent account | Public |
| POST | `/auth/login` | Login with email/password | Public |
| POST | `/auth/refresh` | Refresh access token | Refresh token |
| POST | `/auth/google` | OAuth with Google | Public |
| POST | `/auth/device-token` | Exchange pairing code for device JWT | Public |
| POST | `/auth/forgot-password` | Send password reset email | Public |
| POST | `/auth/reset-password` | Reset password with token | Public |

**Token Strategy**:
- **Access token**: 15-minute expiry, contains `userId`, role
- **Refresh token**: 7-day expiry, stored in DB (revocable)
- **Device token**: Long-lived (90 days), contains `deviceId` + `parentId`, auto-refresh

**Security**:
- bcrypt with salt rounds = 12
- Rate limit: 5 login attempts per 15 minutes per IP
- Account lockout after 10 failed attempts

### 3.2 Devices Module

**Purpose**: Register child devices, manage pairing, push configuration updates.

**Endpoints**:

| Method | Path | Description | Auth |
|---|---|---|---|
| POST | `/devices/pair` | Generate pairing code | Parent JWT |
| POST | `/devices/link` | Link device with pairing code | Public (code-based) |
| GET | `/devices` | List all parent's devices | Parent JWT |
| GET | `/devices/:id` | Get device details + config | Parent JWT or Device JWT |
| PUT | `/devices/:id/config` | Update device configuration | Parent JWT |
| DELETE | `/devices/:id` | Remove device | Parent JWT |
| POST | `/devices/:id/heartbeat` | Device health check | Device JWT |

**Pairing Flow**:
1. Parent creates pairing code (6-char alphanumeric, 10-min expiry)
2. Child enters code in Android app
3. Device registers with backend, receives device JWT
4. Device pulls configuration (blocked apps, challenge settings)

**Configuration Push**:
- When parent updates settings on dashboard
- Backend sends FCM push to device with `type: "CONFIG_UPDATE"`
- Device fetches latest config from `/devices/:id/config`

### 3.3 Challenges Module

**Purpose**: Generate, serve, and validate educational challenges.

**Endpoints**:

| Method | Path | Description | Auth |
|---|---|---|---|
| GET | `/challenges` | Get challenge set (3-5 questions) | Device JWT |
| POST | `/challenges/validate` | Validate answers | Device JWT |
| GET | `/challenges/subjects` | List available subjects | Parent JWT |
| PUT | `/challenges/config` | Update challenge preferences | Parent JWT |

**Challenge Generation Pipeline**:

```text
Request for challenges
        |
        v
+---------------------+
| Check cached pool   |---HIT---> Return cached questions
| (Redis)             |
+---------------------+
        |
        | MISS
        v
+---------------------+
| Check DB question   |---HIT---> Return + cache
| bank                |
+---------------------+
        |
        | INSUFFICIENT
        v
+---------------------+
| AI Generation       |------> Generate + store + cache
| (OpenAI/Gemini)     |
+---------------------+
```

**Difficulty Algorithm**:

```text
difficulty_score = base_level
  + (correct_streak * 0.1)
  - (incorrect_streak * 0.15)
  + (age_factor * 0.2)

Clamped to range [1, 10]
Mapped to grade-appropriate content
```

### 3.4 API Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/v1/auth/signup` | No | Create parent account |
| POST | `/v1/auth/login` | No | Login, get JWT tokens |
| POST | `/v1/auth/refresh` | No | Refresh access token |
| GET | `/v1/children` | JWT | List parent's children |
| POST | `/v1/children` | JWT | Add child profile |
| GET | `/v1/children/:id` | JWT | Get child details |
| PUT | `/v1/children/:id` | JWT | Update child |
| POST | `/v1/challenges/session` | JWT | Generate challenge set |
| POST | `/v1/challenges/validate` | JWT | Validate answers |
| POST | `/v1/activities/batch` | JWT | Log activity events |
| GET | `/v1/activities/summary/:childId` | JWT | Activity summary |
| GET | `/v1/activities/:childId` | JWT | List activities |
| POST | `/v1/devices/pairing-code` | JWT | Generate 6-digit pairing code |
| POST | `/v1/devices/link` | JWT | Link device to child |
| GET | `/v1/devices` | JWT | List devices |
| PUT | `/v1/devices/:id/config` | JWT | Update device config |
| POST | `/v1/devices/:id/heartbeat` | JWT | Device heartbeat ping |

### 3.5 Auth Strategy

- **Access token**: 15-minute expiry, contains `userId`
- **Refresh token**: 7-day expiry, stored in DB (revocable)
- **Password hashing**: bcryptjs with 12 salt rounds
- **Rate limiting**: 20 req/15min on auth endpoints, 200 req/15min global

### 3.6 Security Middleware

- **Helmet**: Security headers (`X-Frame-Options`, HSTS, etc.)
- **CORS**: Whitelisted origins from `CORS_ORIGINS` env var
- **express-rate-limit**: Per-IP rate limiting
- **Zod**: Request body validation

### 3.7 Database Schema (Prisma)

7 models - see `docs/SCHEMA.md` for full details:

- `User` - parent account (email, passwordHash, name)
- `RefreshToken` - revocable JWT refresh tokens
- `Child` - child profile (name, age)
- `Device` - paired Android device
- `DeviceConfig` - per-device blocked apps, subjects, timers
- `Challenge` - question bank (subject, difficulty, answer)
- `Activity` - event log (childId, deviceId, type, data, timestamp)

### 3.8 Firebase Migration Path

Every source file contains `--- FIREBASE:` comments showing what to uncomment to switch:

- `server.ts`: Firebase Admin SDK initialization
- `middleware/auth.ts`: Firebase ID token verification instead of JWT
- `routes/auth.ts`: Firebase Auth instead of bcryptjs
- `routes/children.ts`: Firestore dual-write after Prisma
- `routes/challenges.ts`: Cloud Functions instead of Express routes

---

## 4. Seed Data

Both backends ship with the same 15 seed challenges:

| Subject | Difficulty | Count | Input Type |
|---|---:|---:|---|
| Math | 1-7 | 10 | number |
| Vocabulary | 2-3 | 2 | choice (4 options) |
| General Knowledge | 2-3 | 3 | choice (4 options) |

Topics: arithmetic, multiplication, division, sequences, square roots, BODMAS, synonyms, antonyms, geography, science.

---

## 5. Error Handling

### Full Build (Express)

Global error handler in `middleware/errorHandler.ts` catches all unhandled errors and returns structured JSON.

### Demo Build (Firebase)

Functions throw `HttpsError` with standard codes:

- `unauthenticated` - missing or invalid auth
- `permission-denied` - wrong user role
- `not-found` - resource doesn't exist
- `invalid-argument` - bad request data

---

## 6. Environment Variables

### Demo Build

No `.env` needed - Firebase CLI handles project config. Just run `firebase use <project-id>`.

### Full Build (`.env.example`)

```env
NODE_ENV=development
PORT=3000
DATABASE_URL=postgresql://user:pass@localhost:5432/learngate
JWT_ACCESS_SECRET=<random-256-bit>
JWT_REFRESH_SECRET=<random-256-bit>
JWT_ACCESS_EXPIRY=15m
JWT_REFRESH_EXPIRY=7d
BCRYPT_SALT_ROUNDS=12
CORS_ORIGINS=http://localhost:3000,http://10.0.2.2:3000

# Commented placeholders for future integrations:
# FIREBASE_PROJECT_ID=
# OPENAI_API_KEY=
# SENDGRID_API_KEY=
# RAZORPAY_KEY_ID=
```
