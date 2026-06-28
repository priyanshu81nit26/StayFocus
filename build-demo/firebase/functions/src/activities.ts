import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

const db = admin.firestore();

const ALLOWED_ACTIVITY_TYPES = [
  "challenge_completed",
  "app_blocked",
  "confirm_rejected",
  "lockout_triggered",
  "tamper_detected",
  "session_started",
] as const;

const MAX_BATCH_SIZE = 50;

export const logActivities = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const { events } = data;
  if (!Array.isArray(events) || events.length === 0) {
    throw new functions.https.HttpsError("invalid-argument", "events array required");
  }
  if (events.length > MAX_BATCH_SIZE) {
    throw new functions.https.HttpsError("invalid-argument", `Max ${MAX_BATCH_SIZE} events per batch`);
  }

  const uid = context.auth.uid;

  const childIdMap: Record<string, true> = {};
  for (const event of events) {
    if (event.childId) childIdMap[String(event.childId)] = true;
  }
  const childIds = Object.keys(childIdMap);
  const childDocs = await Promise.all(
    childIds.map((childId) => db.collection("children").doc(childId).get())
  );
  for (const childDoc of childDocs) {
    if (!childDoc.exists || childDoc.data()?.parentId !== uid) {
      throw new functions.https.HttpsError("permission-denied", "Not authorized for this child");
    }
  }

  const batch = db.batch();
  for (const event of events) {
    const type = String(event.type || "");
    if (ALLOWED_ACTIVITY_TYPES.indexOf(type as any) === -1) continue;

    const ref = db.collection("activities").doc();
    batch.set(ref, {
      childId: String(event.childId || ""),
      deviceId: String(event.deviceId || ""),
      type,
      data: typeof event.data === "object" && event.data !== null ? event.data : {},
      timestamp: event.timestamp || new Date().toISOString(),
      userId: uid,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });
  }

  await batch.commit();

  return { accepted: events.length };
});

export const getActivitySummary = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const childId = typeof data.childId === "string" ? data.childId.substring(0, 128) : "";
  const period = typeof data.period === "string" ? data.period : "today";
  if (!childId) throw new functions.https.HttpsError("invalid-argument", "childId required");

  const childDoc = await db.collection("children").doc(childId).get();
  if (!childDoc.exists || childDoc.data()?.parentId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this child");
  }

  let fromDate: Date;
  const now = new Date();
  switch (period) {
    case "week":
      fromDate = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
      break;
    case "month":
      fromDate = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);
      break;
    default:
      fromDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  }

  const snapshot = await db
    .collection("activities")
    .where("childId", "==", childId)
    .where("timestamp", ">=", fromDate.toISOString())
    .orderBy("timestamp", "desc")
    .limit(500)
    .get();

  let totalChallenges = 0;
  let correctAnswers = 0;
  let appsBlocked = 0;
  let turnedBack = 0;
  let lockouts = 0;
  const appCounts: Record<string, number> = {};
  const subjectCounts: Record<string, { solved: number; correct: number }> = {};

  for (const doc of snapshot.docs) {
    const act = doc.data();
    switch (act.type) {
      case "challenge_completed":
        totalChallenges += act.data?.total || 0;
        correctAnswers += act.data?.score || 0;
        if (act.data?.subject) {
          if (!subjectCounts[act.data.subject]) {
            subjectCounts[act.data.subject] = { solved: 0, correct: 0 };
          }
          subjectCounts[act.data.subject].solved += act.data.total || 0;
          subjectCounts[act.data.subject].correct += act.data.score || 0;
        }
        break;
      case "app_blocked":
        appsBlocked++;
        if (act.data?.app) {
          appCounts[act.data.app] = (appCounts[act.data.app] || 0) + 1;
        }
        break;
      case "confirm_rejected":
        turnedBack++;
        break;
      case "lockout_triggered":
        lockouts++;
        break;
    }
  }

  return {
    period: period || "today",
    totalChallenges,
    correctAnswers,
    accuracy: totalChallenges > 0 ? Math.round((correctAnswers / totalChallenges) * 100) : 0,
    appsBlocked,
    turnedBack,
    lockouts,
    subjectBreakdown: subjectCounts,
    appBreakdown: appCounts,
    totalEvents: snapshot.size,
  };
});
