# LearnGate - Build Plan & Final Decision

> **Last updated:** June 2026 - reflects actual build status

---

## Executive Summary

**Product**: LearnGate - "Learn to Earn your Screen Time"
**Core Idea**: Intercept distracting apps on a child's device, require educational challenges before granting access.
**Rating**: 9/10 as a SaaS product - strong problem-market fit, emotional buyer, unique mechanism, clear monetization.

---

## Build Status

### Sprint 0 - DONE ✅

- Chrome Extension MVP (site blocking, puzzles, lockout, popup manager)
- Full product documentation suite

### Sprint 1 - Backend (DONE ✅)

**Two backends built**: Firebase (demo) + Express/Prisma/PostgreSQL (full).

| Task | Status | Notes |
|---|---|---|
| Express API with TypeScript | ✅ | `build-full/api/` (not NestJS - simpler for MVP) |
| PostgreSQL + Prisma schema (7 models) | ✅ | User, RefreshToken, Child, Device, DeviceConfig, Challenge, Activity |
| Auth (signup, login, JWT refresh) | ✅ | bcryptjs + jsonwebtoken |
| Children CRUD | ✅ | |
| Devices (pairing, config, heartbeat) | ✅ | |
| Challenges (session generation, validation) | ✅ | |
| Activities (batch logging, summary, list) | ✅ | |
| Seed question bank (15 challenges) | ✅ | Math, vocab, GK |
| Rate limiting + Helmet + CORS | ✅ | |
| Firebase Cloud Functions (demo backend) | ✅ | `build-demo/firebase/functions/` |
| Firestore security rules | ✅ | |
| Firebase migration path (commented code) | ✅ | Every Express file has `--- FIREBASE:` comments |

### Sprint 2 - Android App (DONE ✅)

**Full app built** with both demo and full build variants.

| Task | Status | Notes |
|---|---|---|
| Kotlin + Compose + Hilt project setup | ✅ | Min SDK 26, Target SDK 35, JVM 17 |
| UsageStatsManager (app detection) | ✅ | Foreground service (NOT AccessibilityService) |
| Challenge overlay (3 puzzles + hints) | ✅ | GlassCard UI, XP awarding |
| Lockout overlay | ✅ | Timer-based cooldown |
| Nudge overlay (break reminder) | ✅ | After 20+ min usage |
| Budget exhausted overlay | ✅ | Daily time budget enforcement |
| Session pass management | ✅ | Per-app, with hint penalty |
| Settings screen (PIN-protected) | ✅ | Blocked apps, budget, durations |
| Blocked app selector | ✅ | Toggle from installed apps list |
| DeviceAdminReceiver (anti-uninstall) | ✅ | |
| Firebase SDK integration (demo) | ✅ | FirebaseRepository.kt |
| REST API integration (full) | ✅ | ApiRepository.kt (HttpURLConnection) |
| Multi-child support | ✅ | JSON-encoded in DataStore, child switcher |
| Parent dashboard (PIN-gated) | ✅ | Child selector, per-child stats |
| Gamification engine | ✅ | XP, levels, achievements, streaks, reward points |
| Leaderboard | ✅ | Top 50 global, synced via backend |
| Rewards shop | ✅ | Spend points for bonus screen time |
| Child onboarding | ✅ | Avatar picker, welcome flow |
| Auth screens | ✅ | Firebase Auth (demo), JWT (full) |
| Unit tests | ✅ | PrefsManager (16 tests), ChildProfile (5 tests) |

### Sprint 3 - Play Store Readiness (DONE ✅)

| Task | Status | Notes |
|---|---|---|
| Privacy Policy | ✅ | `build-demo/android/PRIVACY_POLICY.md` |
| Terms of Service | ✅ | `build-demo/android/TERMS_OF_SERVICE.md` |
| Store listing metadata | ✅ | `build-demo/android/STORE_LISTING.md` |
| SETUP.md (demo) | ✅ | Comprehensive setup guide |
| SETUP.md (full) | ✅ | Comprehensive setup guide |

### Sprint 4 - Not Started (Future)

| Task | Priority | Notes |
|---|---|---|
| Web parent dashboard (Next.js) | P1 | Currently parent dashboard is in-app only |
| Chrome extension + backend sync | P1 | Extension is standalone |
| Email notification templates | P2 | |
| Payment integration (Razorpay/Stripe) | P2 | Plan field exists but no billing |
| AI question generation (OpenAI) | P2 | Placeholder env vars ready |
| Production deployment | P1 | |

---

## Post-Launch Roadmap

### Month 3-4: Engagement & Retention

- AI-powered question generation (OpenAI integration)
- Weekly email digest for parents
- Bedtime mode (time-based blocking)
- More subjects: Science, Coding, Language

### Month 5-6: Growth

- Web parent dashboard (Next.js)
- AI tutor (explain wrong answers)
- School pilot program
- Multi-language (Hindi)
- iOS companion (Screen Time integration)

### Month 7-12: Platform

- Challenge marketplace (teachers create content)
- School admin portal
- Desktop app (Windows)
- Enterprise API
- Subscription billing (Razorpay + Stripe)

---

## Key Risks & Mitigations

| # | Risk | Probability | Impact | Mitigation |
|---|---|---|---|---|
| 1 | Google Play rejects app | Low | Critical | Uses UsageStatsManager (NOT AccessibilityService); proper disclosures; COPPA compliance |
| 2 | Kids bypass by disabling service | Medium | High | DeviceAdmin prevents uninstall; START_STICKY; BootReceiver restarts |
| 3 | Low question quality | Medium | Medium | 15 curated seed questions; AI generation planned; expandable bank |
| 4 | Competitor copies concept | Low | Medium | Move fast; build brand; content library moat |
| 5 | COPPA/privacy compliance | Low | High | No child PII; parental consent; privacy-first; Privacy Policy included |

---

## Success Criteria (3 months post-launch)

| Metric | Target |
|---|---:|
| Play Store installs | 5,000+ |
| DAU (children using daily) | 1,000+ |
| Paid subscribers | 200+ |
| Play Store rating | 4.0+ stars |
| Parent NPS | 50+ |
| MRR | ₹60,000+ (~$750) |

---

## Documents

| Document | Path | Status |
|---|---|---|
| Product Vision | `docs/IDEA.md` | Up to date |
| Architecture | `docs/ARCHITECTURE.md` | Updated to reflect actual code |
| Backend Spec | `docs/BACKEND.md` | Updated (dual backend: Firebase + Express) |
| Frontend Spec | `docs/FRONTEND.md` | Updated (actual screens, gamification, multi-child) |
| API Spec | `docs/APIS.md` | Aspirational (full API surface, not all endpoints built yet) |
| DB Schema | `docs/SCHEMA.md` | Updated (actual Prisma schema + Firestore collections) |
| Environment | `docs/ENV.md` | Updated (actual project structure, no monorepo) |
| Build Plan | `docs/BUILD_PLAN.md` | This file - updated with build status |
| Demo Setup | `build-demo/SETUP.md` | Complete setup guide |
| Full Setup | `build-full/SETUP.md` | Complete setup guide |
| Privacy Policy | `build-demo/android/PRIVACY_POLICY.md` | Play Store ready |
| Terms of Service | `build-demo/android/TERMS_OF_SERVICE.md` | Play Store ready |
| Store Listing | `build-demo/android/STORE_LISTING.md` | Play Store metadata |
