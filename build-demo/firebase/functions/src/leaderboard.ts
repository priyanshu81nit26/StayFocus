import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

const db = admin.firestore();

export const submitScore = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const childId = typeof data.childId === "string" ? data.childId.substring(0, 128) : "";
  if (!childId) throw new functions.https.HttpsError("invalid-argument", "childId required");

  const childDoc = await db.collection("children").doc(childId).get();
  if (!childDoc.exists || childDoc.data()?.parentId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this child");
  }

  const scoreData = data.data;
  if (!scoreData || typeof scoreData !== "object") {
    throw new functions.https.HttpsError("invalid-argument", "data object required");
  }

  const level = Math.min(Math.max(Number(scoreData.level) || 1, 1), 999);
  const totalXp = Math.min(Math.max(Number(scoreData.totalXp) || 0, 0), 9999999);
  const streak = Math.min(Math.max(Number(scoreData.streak) || 0, 0), 999999);
  const totalSolved = Math.min(Math.max(Number(scoreData.totalSolved) || 0, 0), 999999);
  const accuracy = Math.min(Math.max(Number(scoreData.accuracy) || 0, 0), 100);
  const name = typeof scoreData.name === "string" ? scoreData.name.substring(0, 50) : "Player";
  const avatar = typeof scoreData.avatar === "string" ? scoreData.avatar.substring(0, 10) : "\uD83E\uDDD1\u200D\uD83D\uDCBB";

  await db.collection("leaderboard").doc(childId).set({
    childId,
    parentId: context.auth.uid,
    name,
    avatar,
    level,
    totalXp,
    streak,
    totalSolved,
    accuracy,
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  }, { merge: true });

  return { success: true };
});

export const getLeaderboard = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const snapshot = await db.collection("leaderboard")
    .orderBy("totalXp", "desc")
    .limit(50)
    .get();

  const leaderboard = snapshot.docs.map((doc: any) => {
    const d = doc.data();
    return {
      name: d.name || "Player",
      avatar: d.avatar || "\uD83E\uDDD1\u200D\uD83D\uDCBB",
      level: d.level || 1,
      totalXp: d.totalXp || 0,
      streak: d.streak || 0,
      isCurrentUser: d.parentId === context.auth!.uid,
    };
  });

  return { leaderboard };
});
