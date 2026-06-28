# LearnGate - API Specification

> **Note:** This document describes the **aspirational full API surface**. The currently implemented endpoints are a subset. See `docs/BACKEND.md` for the list of implemented endpoints. Features like reports, notifications, subscriptions, and WebSocket events are planned but not yet built.

**Base URL:** `https://api.learngate.app/v1`  
**Content-Type:** `application/json`  
**Authentication:** Bearer JWT in `Authorization` header

---

## 1. Authentication

### POST `/auth/signup`

Register a new parent account.

**Request:**

```json
{
  "email": "parent@example.com",
  "password": "SecureP@ss123",
  "name": "Rajesh Kumar",
  "timezone": "Asia/Kolkata"
}
```

**Response** (201):

```json
{
  "user": {
    "id": "usr_abc123",
    "email": "parent@example.com",
    "name": "Rajesh Kumar",
    "role": "parent",
    "plan": "free",
    "createdAt": "2026-06-22T12:00:00Z"
  },
  "tokens": {
    "accessToken": "eyJhbG...",
    "refreshToken": "eyJhbG...",
    "expiresIn": 900
  }
}
```

**Errors:**

| Code | Reason |
| --- | --- |
| 409 | Email already registered |
| 422 | Validation error (weak password, invalid email) |

---

### POST `/auth/login`

Login with email and password.

**Request:**

```json
{
  "email": "parent@example.com",
  "password": "SecureP@ss123"
}
```

**Response** (200):

```json
{
  "user": {
    "id": "usr_abc123",
    "email": "parent@example.com",
    "name": "Rajesh Kumar",
    "role": "parent",
    "plan": "family"
  },
  "tokens": {
    "accessToken": "eyJhbG...",
    "refreshToken": "eyJhbG...",
    "expiresIn": 900
  }
}
```

**Errors:** 401 (invalid credentials), 423 (account locked)

---

### POST `/auth/refresh`

Refresh access token.

**Request:**

```json
{
  "refreshToken": "eyJhbG..."
}
```

**Response** (200):

```json
{
  "accessToken": "eyJhbG...",
  "refreshToken": "eyJhbG...",
  "expiresIn": 900
}
```

---

### POST `/auth/google`

OAuth login/signup with Google.

**Request:**

```json
{
  "idToken": "google_id_token_here"
}
```

**Response:** Same as `/auth/signup` response.

---

### POST `/auth/device-token`

Exchange pairing code for a device JWT.

**Request:**

```json
{
  "pairingCode": "A7X9K2",
  "deviceInfo": {
    "model": "Samsung Galaxy A54",
    "os": "Android 14",
    "appVersion": "1.0.0"
  }
}
```

**Response** (200):

```json
{
  "deviceToken": "eyJhbG...",
  "deviceId": "dev_xyz789",
  "childId": "child_456",
  "config": {
    "blockedApps": ["com.instagram.android", "com.google.android.youtube"],
    "challengeCount": 3,
    "subjects": ["math", "vocabulary"],
    "difficulty": 4,
    "sessionDurationMin": 15,
    "lockoutDurationMin": 30,
    "bedtime": { "start": "22:00", "end": "07:00" }
  },
  "expiresIn": 7776000
}
```

**Errors:** 404 (invalid code), 410 (code expired)

---

## 2. Children

### POST `/children`

Add a child profile.

**Auth:** Parent JWT

**Request:**

```json
{
  "name": "Arjun",
  "age": 12,
  "grade": "7th",
  "avatar": "avatar_boy_1"
}
```

**Response** (201):

```json
{
  "id": "child_456",
  "name": "Arjun",
  "age": 12,
  "grade": "7th",
  "avatar": "avatar_boy_1",
  "parentId": "usr_abc123",
  "createdAt": "2026-06-22T12:00:00Z"
}
```

---

### GET `/children`

List all children for the authenticated parent.

**Auth:** Parent JWT

**Response** (200):

```json
{
  "children": [
    {
      "id": "child_456",
      "name": "Arjun",
      "age": 12,
      "grade": "7th",
      "avatar": "avatar_boy_1",
      "stats": {
        "todayChallenges": 8,
        "currentStreak": 7,
        "lastActive": "2026-06-22T11:45:00Z"
      },
      "devices": [
        { "id": "dev_xyz789", "model": "Samsung Galaxy A54", "lastSeen": "2026-06-22T11:50:00Z" }
      ]
    }
  ]
}
```

---

### PUT `/children/:childId`

Update child profile.

**Auth:** Parent JWT

**Request:**

```json
{
  "name": "Arjun",
  "age": 13,
  "grade": "8th"
}
```

---

## 3. Devices

### POST `/devices/pair`

Generate a pairing code for a new device.

**Auth:** Parent JWT

**Request:**

```json
{
  "childId": "child_456"
}
```

**Response** (201):

```json
{
  "pairingCode": "A7X9K2",
  "expiresAt": "2026-06-22T12:10:00Z",
  "childName": "Arjun"
}
```

---

### GET `/devices`

List all devices.

**Auth:** Parent JWT

**Response** (200):

```json
{
  "devices": [
    {
      "id": "dev_xyz789",
      "childId": "child_456",
      "childName": "Arjun",
      "model": "Samsung Galaxy A54",
      "os": "Android 14",
      "appVersion": "1.0.0",
      "status": "online",
      "lastSeen": "2026-06-22T11:50:00Z",
      "config": {
        "blockedApps": ["com.instagram.android", "com.google.android.youtube"],
        "challengeCount": 3,
        "subjects": ["math", "vocabulary"],
        "difficulty": 4,
        "sessionDurationMin": 15
      }
    }
  ]
}
```

---

### PUT `/devices/:deviceId/config`

Update device configuration (pushes config to device via FCM).

**Auth:** Parent JWT

**Request:**

```json
{
  "blockedApps": ["com.instagram.android", "com.google.android.youtube", "com.zhiliaoapp.musically"],
  "challengeCount": 5,
  "subjects": ["math", "vocabulary", "gk"],
  "difficulty": 5,
  "sessionDurationMin": 10,
  "lockoutDurationMin": 30,
  "bedtime": { "start": "21:30", "end": "07:00" }
}
```

**Response** (200):

```json
{
  "success": true,
  "configPushed": true,
  "message": "Configuration updated and pushed to device"
}
```

---

### POST `/devices/:deviceId/heartbeat`

Device health check (sent every 30 min by Android app).

**Auth:** Device JWT

**Request:**

```json
{
  "batteryLevel": 75,
  "isAccessibilityEnabled": true,
  "isDeviceAdminEnabled": true,
  "appVersion": "1.0.0",
  "timestamp": "2026-06-22T11:50:00Z"
}
```

**Response** (200):

```json
{
  "configVersion": 3,
  "shouldUpdateConfig": true,
  "serverTime": "2026-06-22T11:50:01Z"
}
```

---

## 4. Challenges

### GET `/challenges`

Get a set of challenges for the current session.

**Auth:** Device JWT

**Query Params:**

| Param | Type | Default | Description |
| --- | --- | --- | --- |
| count | int | 3 | Number of challenges |
| subject | string | auto | Subject filter (math, vocabulary, gk, science, coding) |
| difficulty | int | auto | Override difficulty (1-10) |

**Response** (200):

```json
{
  "sessionId": "sess_abc123",
  "challenges": [
    {
      "id": "ch_001",
      "type": "math",
      "difficulty": 4,
      "question": "What is 47 + 86?",
      "inputType": "number",
      "timeLimit": 60,
      "hints": []
    },
    {
      "id": "ch_002",
      "type": "vocabulary",
      "difficulty": 3,
      "question": "What is a synonym for 'brave'?",
      "inputType": "choice",
      "options": ["Timid", "Courageous", "Lazy", "Quiet"],
      "timeLimit": 30,
      "hints": ["Think about someone who faces danger without fear"]
    },
    {
      "id": "ch_003",
      "type": "math",
      "difficulty": 5,
      "question": "What comes next in the sequence: 3, 7, 15, 31, ?",
      "inputType": "number",
      "timeLimit": 90,
      "hints": ["Look at the differences between consecutive numbers"]
    }
  ],
  "meta": {
    "childDifficulty": 4,
    "adjustedDifficulty": 4,
    "subjectsIncluded": ["math", "vocabulary"]
  }
}
```

---

### POST `/challenges/validate`

Validate challenge answers.

**Auth:** Device JWT

**Request:**

```json
{
  "sessionId": "sess_abc123",
  "answers": [
    { "challengeId": "ch_001", "answer": "133", "timeSpent": 15 },
    { "challengeId": "ch_002", "answer": "Courageous", "timeSpent": 8 },
    { "challengeId": "ch_003", "answer": "63", "timeSpent": 45 }
  ],
  "attemptedApp": "com.instagram.android"
}
```

**Response** (200):

```json
{
  "results": [
    { "challengeId": "ch_001", "correct": true, "correctAnswer": "133" },
    { "challengeId": "ch_002", "correct": true, "correctAnswer": "Courageous" },
    { "challengeId": "ch_003", "correct": true, "correctAnswer": "63" }
  ],
  "allCorrect": true,
  "score": 3,
  "total": 3,
  "difficultyAdjustment": 0.2,
  "newDifficulty": 4.2,
  "message": "Great job! All correct! 🎉"
}
```

---

## 5. Activities

### POST `/activities`

Log activity events (batch).

**Auth:** Device JWT

**Request:**

```json
{
  "events": [
    {
      "type": "app_blocked",
      "app": "com.instagram.android",
      "timestamp": "2026-06-22T14:30:00Z"
    },
    {
      "type": "challenge_completed",
      "sessionId": "sess_abc123",
      "subject": "math",
      "score": 3,
      "total": 3,
      "difficulty": 4,
      "timeSpent": 68,
      "timestamp": "2026-06-22T14:31:00Z"
    },
    {
      "type": "confirm_rejected",
      "confirmStep": 2,
      "timestamp": "2026-06-22T14:31:30Z"
    }
  ]
}
```

**Response** (202):

```json
{
  "accepted": 3,
  "rejected": 0
}
```

---

### GET `/activities`

Query activities with filters.

**Auth:** Parent JWT

**Query Params:**

| Param | Type | Default | Description |
| --- | --- | --- | --- |
| childId | string | required | Child to query |
| from | ISO date | 24h ago | Start date |
| to | ISO date | now | End date |
| type | string | all | Filter by event type |
| limit | int | 50 | Max results |
| offset | int | 0 | Pagination offset |

**Response** (200):

```json
{
  "activities": [
    {
      "id": "act_001",
      "type": "challenge_completed",
      "childId": "child_456",
      "deviceId": "dev_xyz789",
      "data": {
        "subject": "math",
        "score": 3,
        "total": 3,
        "difficulty": 4,
        "app": "com.instagram.android"
      },
      "timestamp": "2026-06-22T14:31:00Z"
    }
  ],
  "total": 127,
  "hasMore": true
}
```

---

### GET `/activities/summary`

Aggregated statistics.

**Auth:** Parent JWT

**Query Params:** `childId`, `period` (today, week, month, all)

**Response** (200):

```json
{
  "period": "week",
  "stats": {
    "totalChallenges": 47,
    "correctAnswers": 39,
    "accuracy": 82.9,
    "appsBlocked": 26,
    "turnedBack": 8,
    "lockouts": 2,
    "totalLearningMinutes": 156,
    "screenTimeSaved": 245,
    "currentStreak": 7,
    "longestStreak": 12,
    "subjectBreakdown": {
      "math": { "solved": 28, "accuracy": 85.7 },
      "vocabulary": { "solved": 12, "accuracy": 75.0 },
      "gk": { "solved": 7, "accuracy": 85.7 }
    },
    "appBreakdown": {
      "com.instagram.android": { "attempts": 15, "label": "Instagram" },
      "com.google.android.youtube": { "attempts": 8, "label": "YouTube" },
      "com.zhiliaoapp.musically": { "attempts": 3, "label": "TikTok" }
    },
    "dailyTrend": [
      { "date": "2026-06-16", "challenges": 5, "accuracy": 80 },
      { "date": "2026-06-17", "challenges": 7, "accuracy": 86 },
      { "date": "2026-06-18", "challenges": 8, "accuracy": 88 },
      { "date": "2026-06-19", "challenges": 6, "accuracy": 83 },
      { "date": "2026-06-20", "challenges": 9, "accuracy": 78 },
      { "date": "2026-06-21", "challenges": 5, "accuracy": 80 },
      { "date": "2026-06-22", "challenges": 7, "accuracy": 86 }
    ]
  }
}
```

---

## 6. Reports

### GET `/reports/weekly`

Get weekly digest data.

**Auth:** Parent JWT

**Query Params:** `childId`, `weekOf` (ISO date, defaults to current week)

**Response** (200):

```json
{
  "childName": "Arjun",
  "weekOf": "2026-06-16",
  "highlights": {
    "challengesSolved": 47,
    "changeFromLastWeek": 12,
    "topSubject": "math",
    "accuracy": 82.9,
    "screenTimeSaved": "4h 5m",
    "voluntaryTurnBacks": 8,
    "lockouts": 2
  },
  "dailyData": [],
  "recommendations": [
    "Arjun is excelling in Math! Consider enabling Science challenges.",
    "2 lockouts this week - consider discussing healthy boundaries."
  ],
  "certificateUrl": null
}
```

---

## 7. Subscriptions

### GET `/subscriptions/plans`

List available plans.

**Auth:** None

**Response** (200):

```json
{
  "plans": [
    {
      "id": "plan_free",
      "name": "Free",
      "price": 0,
      "currency": "INR",
      "interval": null,
      "features": {
        "maxDevices": 1,
        "subjects": ["math"],
        "challengesPerDay": 5,
        "dashboard": false,
        "emailReports": false,
        "aiTutor": false
      }
    },
    {
      "id": "plan_family",
      "name": "Family",
      "price": 299,
      "currency": "INR",
      "interval": "month",
      "features": {
        "maxDevices": 3,
        "subjects": ["math", "vocabulary", "gk", "science"],
        "challengesPerDay": -1,
        "dashboard": true,
        "emailReports": true,
        "aiTutor": false
      }
    },
    {
      "id": "plan_family_pro",
      "name": "Family Pro",
      "price": 499,
      "currency": "INR",
      "interval": "month",
      "features": {
        "maxDevices": 5,
        "subjects": ["math", "vocabulary", "gk", "science", "coding", "language"],
        "challengesPerDay": -1,
        "dashboard": true,
        "emailReports": true,
        "aiTutor": true
      }
    }
  ]
}
```

---

### POST `/subscriptions/create`

Create a new subscription.

**Auth:** Parent JWT

**Request:**

```json
{
  "planId": "plan_family",
  "paymentMethod": "razorpay",
  "couponCode": "LAUNCH50"
}
```

**Response** (200):

```json
{
  "subscriptionId": "sub_abc123",
  "orderId": "order_xyz789",
  "paymentUrl": "https://checkout.razorpay.com/...",
  "amount": 149,
  "currency": "INR",
  "discount": 150,
  "couponApplied": "LAUNCH50"
}
```

---

## 8. WebSocket Events

**Connection:** `wss://api.learngate.app/v1/ws?token=<parent_jwt>`

### Server -> Client Events

```json
// New activity event
{
  "event": "activity",
  "data": {
    "childId": "child_456",
    "childName": "Arjun",
    "type": "challenge_completed",
    "subject": "math",
    "score": 3,
    "timestamp": "2026-06-22T14:31:00Z"
  }
}

// Lockout triggered
{
  "event": "lockout",
  "data": {
    "childId": "child_456",
    "childName": "Arjun",
    "deviceId": "dev_xyz789",
    "duration": 30,
    "expiresAt": "2026-06-22T15:01:00Z"
  }
}

// Tamper alert
{
  "event": "tamper",
  "data": {
    "childId": "child_456",
    "childName": "Arjun",
    "deviceId": "dev_xyz789",
    "type": "accessibility_disabled",
    "timestamp": "2026-06-22T14:00:00Z"
  }
}

// Device status change
{
  "event": "device_status",
  "data": {
    "deviceId": "dev_xyz789",
    "status": "offline",
    "lastSeen": "2026-06-22T13:50:00Z"
  }
}
```

---

## 9. Rate Limits

| Endpoint Group | Limit | Window |
| --- | --- | --- |
| Auth (login/signup) | 5 requests | 15 min |
| Challenge fetch | 30 requests | 1 min |
| Activity POST | 10 requests | 1 min |
| Dashboard queries | 60 requests | 1 min |
| Device heartbeat | 5 requests | 30 min |

**Headers returned:**

```text
X-RateLimit-Limit: 60
X-RateLimit-Remaining: 45
X-RateLimit-Reset: 1719057600
```

---

## 10. Error Response Format

All errors follow a consistent format:

```json
{
  "statusCode": 422,
  "error": "VALIDATION_ERROR",
  "message": "Invalid request body",
  "details": [
    { "field": "email", "message": "Must be a valid email address" },
    { "field": "password", "message": "Must be at least 8 characters" }
  ],
  "requestId": "req_abc123",
  "timestamp": "2026-06-22T12:00:00Z"
}
```

**Standard Error Codes:**

| HTTP | Error Code | Description |
| --- | --- | --- |
| 400 | BAD_REQUEST | Malformed request |
| 401 | UNAUTHORIZED | Missing/invalid token |
| 403 | FORBIDDEN | Insufficient permissions or plan limit |
| 404 | NOT_FOUND | Resource not found |
| 409 | CONFLICT | Duplicate resource |
| 410 | GONE | Resource expired (pairing code) |
| 422 | VALIDATION_ERROR | Invalid input data |
| 429 | RATE_LIMITED | Too many requests |
| 500 | INTERNAL_ERROR | Server error |
