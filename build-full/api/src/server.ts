import dotenv from "dotenv";
dotenv.config();

import express from "express";
// Patches Express 4 so rejected promises in async route handlers are forwarded
// to the error middleware instead of hanging the request.
import "express-async-errors";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import { authRouter } from "./routes/auth";
import { childrenRouter } from "./routes/children";
import { challengesRouter } from "./routes/challenges";
import { activitiesRouter } from "./routes/activities";
import { devicesRouter } from "./routes/devices";
import { errorHandler } from "./middleware/errorHandler";

// --- FIREBASE: uncomment when migrating to Firebase Auth verification ---
// import * as admin from "firebase-admin";
// admin.initializeApp({
//   credential: admin.credential.cert({
//     projectId: process.env.FIREBASE_PROJECT_ID,
//     privateKey: process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, "\n"),
//     clientEmail: process.env.FIREBASE_CLIENT_EMAIL,
//   }),
// });

// Fail fast in production if signing secrets are missing, instead of silently
// falling back to insecure development defaults.
if (process.env.NODE_ENV === "production") {
  const missing = ["JWT_ACCESS_SECRET", "JWT_REFRESH_SECRET"].filter(
    (key) => !process.env[key]
  );
  if (missing.length > 0) {
    throw new Error(
      `Missing required environment variables in production: ${missing.join(", ")}`
    );
  }
}

const app = express();
const PORT = process.env.PORT || 3000;

app.use(helmet());

const allowedOrigins = (process.env.CORS_ORIGINS || "http://localhost:3000").split(",");
app.use(cors({
  origin: (origin, callback) => {
    if (!origin || allowedOrigins.includes(origin)) {
      callback(null, true);
    } else {
      callback(new Error("Not allowed by CORS"));
    }
  },
  credentials: true,
}));

const globalLimiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  max: 200,
  standardHeaders: true,
  legacyHeaders: false,
  message: { error: { message: "Too many requests, try again later" } },
});
app.use(globalLimiter);

const authLimiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  max: 20,
  message: { error: { message: "Too many auth attempts, try again later" } },
});

app.use(express.json({ limit: "100kb" }));

app.get("/health", (_req, res) => {
  res.json({ status: "ok", timestamp: new Date().toISOString() });
});

app.use("/v1/auth", authLimiter, authRouter);
app.use("/v1/children", childrenRouter);
app.use("/v1/challenges", challengesRouter);
app.use("/v1/activities", activitiesRouter);
app.use("/v1/devices", devicesRouter);

app.use(errorHandler);

app.listen(PORT, () => {
  console.log(`LearnGate API running on port ${PORT}`);
});

export default app;
