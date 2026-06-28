import { Router, Response } from "express";
import { PrismaClient } from "@prisma/client";
import { z } from "zod";
import { authMiddleware, AuthRequest } from "../middleware/auth";
import { AppError } from "../middleware/errorHandler";

// --- FIREBASE: uncomment to sync child data to Firestore for real-time access ---
// import * as admin from "firebase-admin";
// const db = admin.firestore();
// After creating child in Postgres, also write to Firestore:
// await db.collection("children").doc(child.id).set({ ...child });

const prisma = new PrismaClient();
export const childrenRouter = Router();

childrenRouter.use(authMiddleware);

const createChildSchema = z.object({
  name: z.string().min(1),
  age: z.number().int().min(3).max(18),
  grade: z.string().optional(),
});

childrenRouter.get("/", async (req: AuthRequest, res: Response) => {
  const children = await prisma.child.findMany({
    where: { parentId: req.userId },
    orderBy: { createdAt: "desc" },
  });
  res.json({ children });
});

childrenRouter.post("/", async (req: AuthRequest, res: Response) => {
  const parsed = createChildSchema.safeParse(req.body);
  if (!parsed.success) throw new AppError(400, "Invalid input");

  const child = await prisma.child.create({
    data: {
      parentId: req.userId,
      name: parsed.data.name,
      age: parsed.data.age,
    },
  });

  // --- FIREBASE: uncomment to sync ---
  // await db.collection("children").doc(child.id).set({
  //   id: child.id, parentId: child.parentId, name: child.name,
  //   age: child.age, difficultyLevel: 3.0, streakCount: 0, longestStreak: 0,
  //   createdAt: admin.firestore.FieldValue.serverTimestamp(),
  // });

  res.status(201).json({ child });
});

childrenRouter.get("/:id", async (req: AuthRequest, res: Response) => {
  const child = await prisma.child.findFirst({
    where: { id: req.params.id, parentId: req.userId },
  });
  if (!child) throw new AppError(404, "Child not found");
  res.json({ child });
});

childrenRouter.put("/:id", async (req: AuthRequest, res: Response) => {
  const child = await prisma.child.findFirst({
    where: { id: req.params.id, parentId: req.userId },
  });
  if (!child) throw new AppError(404, "Child not found");

  const updated = await prisma.child.update({
    where: { id: child.id },
    data: {
      name: req.body.name ?? child.name,
      age: req.body.age ?? child.age,
    },
  });
  res.json({ child: updated });
});
