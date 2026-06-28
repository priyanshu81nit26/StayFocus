import { Router, Response } from "express";
import { PrismaClient } from "@prisma/client";
import { z } from "zod";
import { authMiddleware, AuthRequest } from "../middleware/auth";
import { AppError } from "../middleware/errorHandler";

// --- FIREBASE: uncomment to sync device configs to Firestore for real-time push ---
// import * as admin from "firebase-admin";
// const db = admin.firestore();
// After updating config in Postgres, push to Firestore:
// await db.collection("deviceConfigs").doc(deviceId).set({ ...config });
// Send FCM push to notify device of config change:
// await admin.messaging().send({ token: device.fcmToken, data: { type: "config_update" } });

const prisma = new PrismaClient();
export const devicesRouter = Router();

devicesRouter.use(authMiddleware);

function generateCode(): string {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

const configSchema = z.object({
  blockedApps: z.array(z.string().max(255)).max(200).optional(),
  challengeCount: z.number().int().min(1).max(10).optional(),
  subjects: z.array(z.enum(["math", "vocabulary", "gk"])).min(1).optional(),
  difficulty: z.number().int().min(1).max(10).optional(),
  sessionDurationMin: z.number().int().min(1).max(180).optional(),
  lockoutDurationMin: z.number().int().min(1).max(720).optional(),
});

const deviceInfoSchema = z.object({
  model: z.string().max(120).optional(),
  osVersion: z.string().max(60).optional(),
  appVersion: z.string().max(30).optional(),
  fcmToken: z.string().max(512).optional(),
});

devicesRouter.post("/pairing-code", async (req: AuthRequest, res: Response) => {
  const { childId } = req.body;
  if (!childId) throw new AppError(400, "childId required");

  const child = await prisma.child.findFirst({
    where: { id: childId, parentId: req.userId },
  });
  if (!child) throw new AppError(404, "Child not found");

  const code = generateCode();
  const expiresAt = new Date(Date.now() + 600_000);

  // Persist the code so /link can verify it later (single instance or many).
  await prisma.pairingCode.create({
    data: { code, parentId: req.userId!, childId, expiresAt },
  });

  res.json({ code, expiresAt: expiresAt.toISOString(), childId });
});

devicesRouter.post("/link", async (req: AuthRequest, res: Response) => {
  const { pairingCode } = req.body;
  const parsedInfo = deviceInfoSchema.safeParse(req.body?.deviceInfo ?? {});
  if (!pairingCode || typeof pairingCode !== "string" || !parsedInfo.success) {
    throw new AppError(400, "pairingCode and valid deviceInfo required");
  }
  const deviceInfo = parsedInfo.data;

  const pairing = await prisma.pairingCode.findUnique({
    where: { code: String(pairingCode) },
  });
  if (!pairing) throw new AppError(404, "Invalid pairing code");
  if (pairing.used) throw new AppError(409, "Code already used");
  if (pairing.expiresAt.getTime() < Date.now()) throw new AppError(410, "Code expired");

  const device = await prisma.device.create({
    data: {
      childId: pairing.childId,
      parentId: pairing.parentId,
      model: deviceInfo.model || "Unknown",
      osVersion: deviceInfo.osVersion || "Unknown",
      appVersion: deviceInfo.appVersion || "1.0.0",
      fcmToken: deviceInfo.fcmToken || null,
    },
  });

  const config = await prisma.deviceConfig.create({
    data: {
      deviceId: device.id,
      blockedApps: [
        "com.instagram.android",
        "com.google.android.youtube",
        "com.zhiliaoapp.musically",
        "com.snapchat.android",
      ],
    },
  });

  await prisma.pairingCode.update({
    where: { code: pairing.code },
    data: { used: true },
  });

  res.status(201).json({ device, config });
});

devicesRouter.get("/", async (req: AuthRequest, res: Response) => {
  const devices = await prisma.device.findMany({
    where: { parentId: req.userId },
    include: { config: true, child: true },
    orderBy: { createdAt: "desc" },
  });
  res.json({ devices });
});

devicesRouter.put("/:id/config", async (req: AuthRequest, res: Response) => {
  const device = await prisma.device.findFirst({
    where: { id: req.params.id, parentId: req.userId },
  });
  if (!device) throw new AppError(404, "Device not found");

  const parsed = configSchema.safeParse(req.body);
  if (!parsed.success) throw new AppError(400, "Invalid config");
  const body = parsed.data;

  const config = await prisma.deviceConfig.update({
    where: { deviceId: device.id },
    data: {
      blockedApps: body.blockedApps,
      challengeCount: body.challengeCount,
      subjects: body.subjects,
      difficulty: body.difficulty,
      sessionDuration: body.sessionDurationMin,
      lockoutDuration: body.lockoutDurationMin,
      version: { increment: 1 },
    },
  });

  res.json({ config });
});

devicesRouter.post("/:id/heartbeat", async (req: AuthRequest, res: Response) => {
  const device = await prisma.device.findFirst({
    where: { id: req.params.id, parentId: req.userId },
    include: { config: true },
  });
  if (!device) throw new AppError(404, "Device not found");

  const status = req.body.isServiceEnabled === false ? "tampered" : "online";
  await prisma.device.update({
    where: { id: device.id },
    data: { lastSeenAt: new Date(), status, appVersion: req.body.appVersion || device.appVersion },
  });

  if (status === "tampered") {
    await prisma.activity.create({
      data: {
        childId: device.childId,
        deviceId: device.id,
        type: "tamper_detected",
        data: { reason: "service_disabled" },
        timestamp: new Date(),
      },
    });
  }

  res.json({
    configVersion: device.config?.version || 1,
    config: device.config,
  });
});
