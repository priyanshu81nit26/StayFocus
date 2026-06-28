import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import { ALL_PUZZLES } from "./puzzleBank";

const db = admin.firestore();

export const seedChallengeBank = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const user = await admin.auth().getUser(context.auth.uid);
  if (!user.customClaims?.admin) {
    throw new functions.https.HttpsError("permission-denied", "Admin only");
  }

  const batch = db.batch();
  for (const puzzle of ALL_PUZZLES) {
    const ref = db.collection("challenges").doc(puzzle.id);
    batch.set(ref, {
      ...puzzle,
      active: true,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    }, { merge: true });
  }

  await batch.commit();
  return { seeded: ALL_PUZZLES.length };
});

// SECURITY: granting admin requires the caller to already be an admin, otherwise
// any authenticated user could escalate themselves. Bootstrap the very first admin
// manually via the Firebase console / Admin SDK (set custom claim { admin: true }).
// This function is intentionally NOT exported in index.ts.
export const createAdminUser = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  if (!context.auth.token?.admin) {
    throw new functions.https.HttpsError("permission-denied", "Admin only");
  }

  const email = typeof data.email === "string" ? data.email : "";
  if (!email) throw new functions.https.HttpsError("invalid-argument", "email required");

  const user = await admin.auth().getUserByEmail(email);
  await admin.auth().setCustomUserClaims(user.uid, { admin: true });

  return { success: true, uid: user.uid };
});
