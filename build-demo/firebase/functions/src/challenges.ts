import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import { pickRandomPuzzles, HINT_PENALTY_SECONDS, MAX_HINTS_PER_PUZZLE } from "./puzzleBank";

const db = admin.firestore();

export const getChallenges = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const count = Math.min(Math.max(Number(data.count) || 3, 1), 10);
  const allowedSubjects = ["math", "vocabulary", "gk"];
  const rawSubjects = Array.isArray(data.subjects) ? data.subjects : ["math", "vocabulary", "gk"];
  const subjects = rawSubjects.filter((s: any) => typeof s === "string" && allowedSubjects.indexOf(s) !== -1);
  if (subjects.length === 0) throw new functions.https.HttpsError("invalid-argument", "At least one valid subject required");
  const difficulty = Math.min(Math.max(Number(data.difficulty) || 3, 1), 10);

  const puzzles = pickRandomPuzzles(count, subjects, difficulty);

  if (puzzles.length === 0) {
    throw new functions.https.HttpsError("not-found", "No puzzles available for this configuration");
  }

  const sessionId = db.collection("_tmp").doc().id;

  await db.collection("challengeSessions").doc(sessionId).set({
    userId: context.auth.uid,
    challenges: puzzles.map((p) => ({
      id: p.id,
      answer: p.answer,
      hints: p.hints,
    })),
    hintsUsed: {},
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
    expiresAt: new Date(Date.now() + 10 * 60 * 1000),
  });

  const sanitized = puzzles.map(({ answer, hints, ...rest }) => ({
    ...rest,
    hintCount: hints.length,
  }));

  return {
    sessionId,
    challenges: sanitized,
    hintPenaltySeconds: HINT_PENALTY_SECONDS,
    maxHintsPerPuzzle: MAX_HINTS_PER_PUZZLE,
  };
});

export const getHint = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const sessionId = typeof data.sessionId === "string" ? data.sessionId.substring(0, 128) : "";
  const challengeId = typeof data.challengeId === "string" ? data.challengeId.substring(0, 64) : "";
  const hintIndex = Number(data.hintIndex);

  if (!sessionId || !challengeId || isNaN(hintIndex)) {
    throw new functions.https.HttpsError("invalid-argument", "sessionId, challengeId, and hintIndex required");
  }

  if (hintIndex < 0 || hintIndex >= MAX_HINTS_PER_PUZZLE) {
    throw new functions.https.HttpsError("invalid-argument", `hintIndex must be 0-${MAX_HINTS_PER_PUZZLE - 1}`);
  }

  const sessionDoc = await db.collection("challengeSessions").doc(sessionId).get();
  if (!sessionDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Session not found or expired");
  }

  const session = sessionDoc.data()!;

  if (session.userId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this session");
  }

  if ((session.expiresAt && new Date(session.expiresAt.toDate ? session.expiresAt.toDate() : session.expiresAt) < new Date())) {
    await db.collection("challengeSessions").doc(sessionId).delete();
    throw new functions.https.HttpsError("deadline-exceeded", "Session expired");
  }

  const challenge = session.challenges.find((c: any) => c.id === challengeId);
  if (!challenge) {
    throw new functions.https.HttpsError("not-found", "Challenge not found in session");
  }

  if (!challenge.hints || hintIndex >= challenge.hints.length) {
    throw new functions.https.HttpsError("not-found", "Hint not available");
  }

  const hintsUsed = session.hintsUsed || {};
  const challengeHints: number[] = hintsUsed[challengeId] || [];

  if (challengeHints.indexOf(hintIndex) !== -1) {
    return {
      hint: challenge.hints[hintIndex],
      penaltySeconds: 0,
      totalHintsUsed: challengeHints.length,
      alreadyRevealed: true,
    };
  }

  if (hintIndex > 0 && challengeHints.indexOf(hintIndex - 1) === -1) {
    throw new functions.https.HttpsError("failed-precondition", "Must reveal previous hints first");
  }

  challengeHints.push(hintIndex);
  hintsUsed[challengeId] = challengeHints;

  await db.collection("challengeSessions").doc(sessionId).update({ hintsUsed });

  return {
    hint: challenge.hints[hintIndex],
    penaltySeconds: HINT_PENALTY_SECONDS,
    totalHintsUsed: challengeHints.length,
    alreadyRevealed: false,
  };
});

export const validateChallenges = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const sessionId = typeof data.sessionId === "string" ? data.sessionId.substring(0, 128) : "";
  const answers = Array.isArray(data.answers) ? data.answers : null;
  if (!sessionId || !answers || answers.length === 0 || answers.length > 20) {
    throw new functions.https.HttpsError("invalid-argument", "sessionId and answers array required (max 20)");
  }

  for (const a of answers) {
    if (typeof a.challengeId !== "string" || typeof a.answer !== "string") {
      throw new functions.https.HttpsError("invalid-argument", "Each answer must have challengeId and answer strings");
    }
    if (a.answer.length > 500) {
      throw new functions.https.HttpsError("invalid-argument", "Answer too long");
    }
  }

  const sessionDoc = await db.collection("challengeSessions").doc(sessionId).get();
  if (!sessionDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Session not found or expired");
  }

  const session = sessionDoc.data()!;

  if (session.userId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this session");
  }

  if (session.expiresAt && new Date(session.expiresAt.toDate ? session.expiresAt.toDate() : session.expiresAt) < new Date()) {
    await db.collection("challengeSessions").doc(sessionId).delete();
    throw new functions.https.HttpsError("deadline-exceeded", "Session expired");
  }

  const correctMap: Record<string, string> = {};
  for (const ch of session.challenges) {
    correctMap[ch.id] = String(ch.answer);
  }

  let score = 0;
  const results = answers.map((a: { challengeId: string; answer: string }) => {
    const correctAnswer = correctMap[String(a.challengeId)] || "";
    const userAnswer = String(a.answer || "").trim().toLowerCase();
    const isCorrect = userAnswer === correctAnswer.trim().toLowerCase();
    if (isCorrect) score++;
    return {
      challengeId: a.challengeId,
      correct: isCorrect,
      correctAnswer,
    };
  });

  const total = session.challenges.length;
  const allCorrect = score === total;

  const hintsUsed = session.hintsUsed || {};
  let totalHintsUsed = 0;
  for (const key of Object.keys(hintsUsed)) {
    totalHintsUsed += (hintsUsed[key] as number[]).length;
  }

  const hintPenaltyTotalSeconds = totalHintsUsed * HINT_PENALTY_SECONDS;

  const childId = typeof data.childId === "string" ? data.childId.substring(0, 128) : "";
  if (childId) {
    const childRef = db.collection("children").doc(childId);
    const childDoc = await childRef.get();
    // Only adjust difficulty for a child owned by the authenticated parent.
    if (childDoc.exists && childDoc.data()!.parentId === context.auth.uid) {
      const child = childDoc.data()!;
      const currentDiff = child.difficultyLevel || 3;
      const adjustment = allCorrect ? 0.2 : -0.15;
      const newDifficulty = Math.max(1, Math.min(10, currentDiff + adjustment));
      await childRef.update({ difficultyLevel: newDifficulty });
    }
  }

  await db.collection("challengeSessions").doc(sessionId).delete();

  return {
    results,
    allCorrect,
    score,
    total,
    totalHintsUsed,
    hintPenaltyTotalSeconds,
  };
});
