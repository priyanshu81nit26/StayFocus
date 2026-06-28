import { Router, Request, Response, NextFunction } from "express";
import { PrismaClient } from "@prisma/client";
import bcrypt from "bcryptjs";
import jwt from "jsonwebtoken";
import crypto from "crypto";
import { z } from "zod";
import { AppError } from "../middleware/errorHandler";

function asyncHandler(fn: (req: Request, res: Response, next: NextFunction) => Promise<any>) {
  return (req: Request, res: Response, next: NextFunction) => {
    fn(req, res, next).catch(next);
  };
}

// --- FIREBASE: uncomment to use Firebase Auth instead of custom JWT ---
// import * as admin from "firebase-admin";
// POST /signup -> create Firebase user, then store in Postgres
// async function signupWithFirebase(req: Request, res: Response) {
//   const { email, password, name } = req.body;
//   const fbUser = await admin.auth().createUser({ email, password, displayName: name });
//   await prisma.user.create({ data: { id: fbUser.uid, email, passwordHash: "", name } });
//   res.json({ uid: fbUser.uid });
// }
// POST /login -> client sends Firebase ID token, server verifies
// async function loginWithFirebase(req: Request, res: Response) {
//   const { idToken } = req.body;
//   const decoded = await admin.auth().verifyIdToken(idToken);
//   const user = await prisma.user.findUnique({ where: { id: decoded.uid } });
//   res.json({ user });
// }

const prisma = new PrismaClient();
export const authRouter = Router();

const ACCESS_SECRET = process.env.JWT_ACCESS_SECRET || "dev-secret";
const REFRESH_SECRET = process.env.JWT_REFRESH_SECRET || "dev-refresh-secret";
const REFRESH_TTL_MS = 7 * 24 * 60 * 60 * 1000;

const signupSchema = z.object({
  email: z.string().email().max(254),
  password: z.string().min(8).max(128)
    .regex(/[A-Z]/, "Password must contain an uppercase letter")
    .regex(/[0-9]/, "Password must contain a number"),
  name: z.string().min(1).max(100),
});

const loginSchema = z.object({
  email: z.string().email(),
  password: z.string().min(1).max(128),
});

const refreshSchema = z.object({
  refreshToken: z.string().min(1),
});

function hashToken(token: string): string {
  return crypto.createHash("sha256").update(token).digest("hex");
}

// Issues a short-lived access token plus a refresh token whose hash is persisted
// so it can be revoked (logout) and rotated (single-use) server-side.
async function issueTokens(userId: string) {
  const accessToken = jwt.sign({ sub: userId }, ACCESS_SECRET, {
    expiresIn: "15m",
    algorithm: "HS256",
  });
  const refreshToken = jwt.sign({ sub: userId }, REFRESH_SECRET, {
    expiresIn: "7d",
    algorithm: "HS256",
  });

  await prisma.refreshToken.create({
    data: {
      userId,
      tokenHash: hashToken(refreshToken),
      expiresAt: new Date(Date.now() + REFRESH_TTL_MS),
    },
  });

  return { accessToken, refreshToken };
}

authRouter.post("/signup", asyncHandler(async (req: Request, res: Response) => {
  const parsed = signupSchema.safeParse(req.body);
  if (!parsed.success) throw new AppError(400, "Invalid input");

  const { email, password, name } = parsed.data;
  const normalizedEmail = email.toLowerCase();

  const existing = await prisma.user.findUnique({ where: { email: normalizedEmail } });
  if (existing) throw new AppError(409, "Email already registered");

  const rounds = parseInt(process.env.BCRYPT_SALT_ROUNDS || "12");
  const passwordHash = await bcrypt.hash(password, rounds);

  const user = await prisma.user.create({
    data: { email: normalizedEmail, passwordHash, name },
  });

  const tokens = await issueTokens(user.id);
  res.status(201).json({ user: { id: user.id, email: user.email, name: user.name }, ...tokens });
}));

authRouter.post("/login", asyncHandler(async (req: Request, res: Response) => {
  const parsed = loginSchema.safeParse(req.body);
  if (!parsed.success) throw new AppError(400, "Invalid input");

  const { email, password } = parsed.data;

  const user = await prisma.user.findUnique({ where: { email: email.toLowerCase() } });
  if (!user) throw new AppError(401, "Invalid credentials");

  const valid = await bcrypt.compare(password, user.passwordHash);
  if (!valid) throw new AppError(401, "Invalid credentials");

  const tokens = await issueTokens(user.id);
  res.json({ user: { id: user.id, email: user.email, name: user.name }, ...tokens });
}));

authRouter.post("/refresh", asyncHandler(async (req: Request, res: Response) => {
  const parsed = refreshSchema.safeParse(req.body);
  if (!parsed.success) throw new AppError(400, "Refresh token required");

  const { refreshToken } = parsed.data;

  let payload: { sub: string };
  try {
    payload = jwt.verify(refreshToken, REFRESH_SECRET, { algorithms: ["HS256"] }) as { sub: string };
  } catch {
    throw new AppError(401, "Invalid refresh token");
  }

  const tokenHash = hashToken(refreshToken);
  const stored = await prisma.refreshToken.findUnique({ where: { tokenHash } });
  if (
    !stored ||
    stored.revoked ||
    stored.userId !== payload.sub ||
    stored.expiresAt.getTime() < Date.now()
  ) {
    throw new AppError(401, "Invalid refresh token");
  }

  // Rotate: invalidate the presented token and issue a fresh pair.
  await prisma.refreshToken.update({
    where: { id: stored.id },
    data: { revoked: true },
  });

  const tokens = await issueTokens(payload.sub);
  res.json(tokens);
}));

authRouter.post("/logout", asyncHandler(async (req: Request, res: Response) => {
  const refreshToken = typeof req.body?.refreshToken === "string" ? req.body.refreshToken : "";
  if (refreshToken) {
    await prisma.refreshToken.updateMany({
      where: { tokenHash: hashToken(refreshToken) },
      data: { revoked: true },
    });
  }
  res.json({ success: true });
}));
