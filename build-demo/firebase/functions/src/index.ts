import * as admin from "firebase-admin";
import * as functions from "firebase-functions";

admin.initializeApp();

export { onUserCreated } from "./auth";
export { getChallenges, getHint, validateChallenges } from "./challenges";
export { logActivities, getActivitySummary } from "./activities";
export { createPairingCode, linkDevice, deviceHeartbeat } from "./devices";
export { seedChallengeBank } from "./seed";
export { getLeaderboard, submitScore } from "./leaderboard";

const db = admin.firestore();

export const cleanupExpiredSessions = functions.pubsub
  .schedule("every 6 hours")
  .onRun(async () => {
    const now = new Date();
    const expired = await db
      .collection("challengeSessions")
      .where("expiresAt", "<=", now)
      .limit(200)
      .get();

    if (expired.empty) return;

    const batch = db.batch();
    for (const doc of expired.docs) {
      batch.delete(doc.ref);
    }
    await batch.commit();
    console.log(`Cleaned up ${expired.size} expired challenge sessions`);
  });

export const cleanupExpiredPairingCodes = functions.pubsub
  .schedule("every 24 hours")
  .onRun(async () => {
    const cutoff = new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString();
    const expired = await db
      .collection("pairingCodes")
      .where("expiresAt", "<=", cutoff)
      .limit(200)
      .get();

    if (expired.empty) return;

    const batch = db.batch();
    for (const doc of expired.docs) {
      batch.delete(doc.ref);
    }
    await batch.commit();
    console.log(`Cleaned up ${expired.size} expired pairing codes`);
  });
