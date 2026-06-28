import { Router, Response } from "express";
import { Prisma, PrismaClient } from "@prisma/client";
import { authMiddleware, AuthRequest } from "../middleware/auth";
import { AppError } from "../middleware/errorHandler";

// --- FIREBASE: uncomment to use Firebase Cloud Functions for challenge generation ---
// Instead of this Express route, deploy getChallenges/validateChallenges as Cloud Functions
// and call them from the Android app via FirebaseFunctions.getInstance()

const prisma = new PrismaClient();
export const challengesRouter = Router();

challengesRouter.use(authMiddleware);

const ALLOWED_SUBJECTS = ["math", "vocabulary", "gk"];
const SESSION_TTL_MS = 10 * 60 * 1000;

type StoredAnswer = { id: string; answer: string };

function randomInt(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function shuffle<T>(arr: T[]): T[] {
  for (let i = arr.length - 1; i > 0; i--) {
    const j = randomInt(0, i);
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function generateMathQ(difficulty: number) {
  const a = randomInt(5 * difficulty, 15 * difficulty);
  const b = randomInt(2, 10 * difficulty);
  const ops = [
    { q: `What is ${a} + ${b}?`, a: String(a + b) },
    { q: `What is ${a} - ${b}?`, a: String(a - b) },
    { q: `What is ${a} x ${b}?`, a: String(a * b) },
  ];
  const pick = ops[randomInt(0, ops.length - 1)];
  return {
    subject: "math",
    difficulty,
    question: pick.q,
    answer: pick.a,
    inputType: "number" as const,
    options: [] as string[],
    hints: [] as string[],
    timeLimit: 60 + difficulty * 10,
  };
}

challengesRouter.post("/session", async (req: AuthRequest, res: Response) => {
  const count = Math.min(Math.max(Number(req.body.count) || 3, 1), 10);
  const difficulty = Math.min(Math.max(Number(req.body.difficulty) || 3, 1), 10);
  const rawSubjects = Array.isArray(req.body.subjects) ? req.body.subjects : ["math"];
  const subjects = rawSubjects.filter((s: unknown) => typeof s === "string" && ALLOWED_SUBJECTS.includes(s));
  if (subjects.length === 0) subjects.push("math");

  // Prefer curated questions from the seeded challenge bank (covers vocab/GK and
  // ships hand-written hints); fall back to freshly generated math otherwise.
  const banked = shuffle(
    await prisma.challenge.findMany({
      where: {
        active: true,
        subject: { in: subjects },
        difficulty: { gte: Math.max(1, difficulty - 1), lte: Math.min(10, difficulty + 1) },
      },
      take: 50,
    })
  );

  const challenges: Array<Record<string, unknown>> = [];
  const sessionAnswers: StoredAnswer[] = [];

  for (let i = 0; i < count; i++) {
    if (i < banked.length) {
      const c = banked[i];
      challenges.push({
        id: c.id,
        subject: c.subject,
        difficulty: c.difficulty,
        question: c.question,
        inputType: c.inputType,
        options: c.options,
        hints: c.hints,
        timeLimit: 60 + c.difficulty * 10,
      });
      sessionAnswers.push({ id: c.id, answer: c.answer });
    } else {
      const q = generateMathQ(difficulty);
      const id = `gen_${i}_${randomInt(100000, 999999)}`;
      challenges.push({
        id,
        subject: q.subject,
        difficulty: q.difficulty,
        question: q.question,
        inputType: q.inputType,
        options: q.options,
        hints: q.hints,
        timeLimit: q.timeLimit,
      });
      sessionAnswers.push({ id, answer: q.answer });
    }
  }

  const session = await prisma.challengeSession.create({
    data: {
      userId: req.userId!,
      answers: sessionAnswers as unknown as Prisma.InputJsonValue,
      expiresAt: new Date(Date.now() + SESSION_TTL_MS),
    },
  });

  res.json({ sessionId: session.id, challenges });
});

challengesRouter.post("/validate", async (req: AuthRequest, res: Response) => {
  const { sessionId, answers, childId } = req.body;
  if (!sessionId || !Array.isArray(answers)) {
    throw new AppError(400, "sessionId and answers required");
  }

  const session = await prisma.challengeSession.findUnique({
    where: { id: String(sessionId) },
  });
  // Scope sessions to their owner so one user cannot validate another's session.
  if (!session || session.userId !== req.userId) {
    throw new AppError(404, "Session expired or not found");
  }
  if (session.expiresAt.getTime() < Date.now()) {
    await prisma.challengeSession.delete({ where: { id: session.id } }).catch(() => undefined);
    throw new AppError(410, "Session expired");
  }

  const stored = session.answers as unknown as StoredAnswer[];
  const correctMap = new Map(stored.map((a) => [a.id, a.answer]));

  let score = 0;
  const results = answers.map((a: { challengeId: string; answer: string }) => {
    const correct = correctMap.get(a.challengeId) || "";
    const isCorrect =
      String(a.answer ?? "").trim().toLowerCase() === correct.trim().toLowerCase();
    if (isCorrect) score++;
    return { challengeId: a.challengeId, correct: isCorrect, correctAnswer: correct };
  });

  const total = stored.length;
  const allCorrect = score === total;

  if (childId) {
    // Only adjust difficulty for a child that belongs to the authenticated parent.
    const child = await prisma.child.findFirst({
      where: { id: String(childId), parentId: req.userId },
    });
    if (child) {
      const adj = allCorrect ? 0.2 : -0.15;
      const newDiff = Math.max(1, Math.min(10, child.difficultyLevel + adj));
      await prisma.child.update({
        where: { id: child.id },
        data: { difficultyLevel: newDiff },
      });
    }
  }

  await prisma.challengeSession.delete({ where: { id: session.id } }).catch(() => undefined);
  res.json({ results, allCorrect, score, total });
});
