import { Router, Response } from "express";
import { PrismaClient } from "@prisma/client";
import { authMiddleware, AuthRequest } from "../middleware/auth";
import { AppError } from "../middleware/errorHandler";

// --- FIREBASE: uncomment to push real-time activity events to Firestore ---
// import * as admin from "firebase-admin";
// const db = admin.firestore();
// After inserting to Postgres, also write to Firestore for real-time dashboard:
// await db.collection("activities").add({ ...event });

const prisma = new PrismaClient();
export const activitiesRouter = Router();

activitiesRouter.use(authMiddleware);

const ALLOWED_ACTIVITY_TYPES = [
  "challenge_completed",
  "app_blocked",
  "confirm_rejected",
  "lockout_triggered",
  "tamper_detected",
  "session_started",
];
const MAX_BATCH_SIZE = 50;

activitiesRouter.post("/batch", async (req: AuthRequest, res: Response) => {
  const { events } = req.body;
  if (!Array.isArray(events) || events.length === 0) {
    throw new AppError(400, "events array required");
  }
  if (events.length > MAX_BATCH_SIZE) {
    throw new AppError(400, `Max ${MAX_BATCH_SIZE} events per batch`);
  }

  // Ensure every referenced child belongs to the authenticated parent.
  const childIds = Array.from(
    new Set(events.map((e: any) => e.childId).filter(Boolean).map(String))
  );
  if (childIds.length > 0) {
    const owned = await prisma.child.findMany({
      where: { id: { in: childIds }, parentId: req.userId },
      select: { id: true },
    });
    if (owned.length !== childIds.length) {
      throw new AppError(403, "Not authorized for one or more children");
    }
  }

  const data = events
    .filter(
      (e: any) =>
        ALLOWED_ACTIVITY_TYPES.includes(e.type) && e.childId && e.deviceId
    )
    .map((e: any) => {
      const ts = e.timestamp ? new Date(e.timestamp) : new Date();
      return {
        childId: String(e.childId),
        deviceId: String(e.deviceId),
        type: String(e.type),
        data: typeof e.data === "object" && e.data !== null ? e.data : {},
        timestamp: isNaN(ts.getTime()) ? new Date() : ts,
      };
    });

  if (data.length > 0) {
    await prisma.activity.createMany({ data });
  }
  res.json({ accepted: data.length });
});

activitiesRouter.get("/summary/:childId", async (req: AuthRequest, res: Response) => {
  const { childId } = req.params;
  const period = (req.query.period as string) || "today";

  const child = await prisma.child.findFirst({
    where: { id: childId, parentId: req.userId },
  });
  if (!child) throw new AppError(404, "Child not found");

  let fromDate: Date;
  const now = new Date();
  switch (period) {
    case "week":
      fromDate = new Date(now.getTime() - 7 * 86400000);
      break;
    case "month":
      fromDate = new Date(now.getTime() - 30 * 86400000);
      break;
    default:
      fromDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  }

  const activities = await prisma.activity.findMany({
    where: { childId, timestamp: { gte: fromDate } },
    orderBy: { timestamp: "desc" },
    take: 500,
  });

  let totalChallenges = 0;
  let correctAnswers = 0;
  let appsBlocked = 0;
  let turnedBack = 0;
  let lockouts = 0;

  for (const act of activities) {
    const d = act.data as any;
    switch (act.type) {
      case "challenge_completed":
        totalChallenges += d?.total || 0;
        correctAnswers += d?.score || 0;
        break;
      case "app_blocked":
        appsBlocked++;
        break;
      case "confirm_rejected":
        turnedBack++;
        break;
      case "lockout_triggered":
        lockouts++;
        break;
    }
  }

  res.json({
    period,
    totalChallenges,
    correctAnswers,
    accuracy: totalChallenges > 0 ? Math.round((correctAnswers / totalChallenges) * 100) : 0,
    appsBlocked,
    turnedBack,
    lockouts,
    totalEvents: activities.length,
  });
});

activitiesRouter.get("/:childId", async (req: AuthRequest, res: Response) => {
  const { childId } = req.params;
  const limit = Math.min(Math.max(parseInt(req.query.limit as string) || 50, 1), 200);
  const offset = Math.max(parseInt(req.query.offset as string) || 0, 0);

  const child = await prisma.child.findFirst({
    where: { id: childId, parentId: req.userId },
  });
  if (!child) throw new AppError(404, "Child not found");

  const activities = await prisma.activity.findMany({
    where: { childId },
    orderBy: { timestamp: "desc" },
    take: limit,
    skip: offset,
  });

  res.json({ activities, limit, offset });
});
