import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

const db = admin.firestore();

function generateCode(): string {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

export const createPairingCode = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const { childId } = data;
  if (!childId) throw new functions.https.HttpsError("invalid-argument", "childId required");

  const childDoc = await db.collection("children").doc(String(childId)).get();
  if (!childDoc.exists || childDoc.data()?.parentId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this child");
  }

  const code = generateCode();
  const expiresAt = new Date(Date.now() + 10 * 60 * 1000);

  await db.collection("pairingCodes").doc(code).set({
    parentId: context.auth.uid,
    childId,
    code,
    used: false,
    expiresAt: expiresAt.toISOString(),
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  return { code, expiresAt: expiresAt.toISOString() };
});

export const linkDevice = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const { pairingCode, deviceInfo } = data;
  if (!pairingCode || !deviceInfo) {
    throw new functions.https.HttpsError("invalid-argument", "pairingCode and deviceInfo required");
  }

  const codeDoc = await db.collection("pairingCodes").doc(pairingCode).get();
  if (!codeDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Invalid pairing code");
  }

  const codeData = codeDoc.data()!;
  if (codeData.used) {
    throw new functions.https.HttpsError("already-exists", "Code already used");
  }
  if (new Date(codeData.expiresAt) < new Date()) {
    throw new functions.https.HttpsError("deadline-exceeded", "Code expired");
  }

  const deviceRef = db.collection("devices").doc();
  const deviceId = deviceRef.id;

  await deviceRef.set({
    id: deviceId,
    childId: codeData.childId,
    parentId: codeData.parentId,
    model: deviceInfo.model || "Unknown",
    osVersion: deviceInfo.osVersion || "Unknown",
    appVersion: deviceInfo.appVersion || "1.0.0",
    fcmToken: deviceInfo.fcmToken || null,
    status: "online",
    lastSeenAt: new Date().toISOString(),
    pairedAt: new Date().toISOString(),
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  const configRef = db.collection("deviceConfigs").doc(deviceId);
  await configRef.set({
    deviceId,
    blockedApps: [
      "com.instagram.android",
      "com.google.android.youtube",
      "com.zhiliaoapp.musically",
      "com.snapchat.android",
    ],
    challengeCount: 3,
    subjects: ["math"],
    difficulty: 3,
    sessionDurationMin: 15,
    lockoutDurationMin: 30,
    bedtimeStart: null,
    bedtimeEnd: null,
    version: 1,
    updatedAt: new Date().toISOString(),
  });

  await db.collection("pairingCodes").doc(pairingCode).update({ used: true });

  const config = (await configRef.get()).data();
  return { deviceId, config };
});

export const deviceHeartbeat = functions.https.onCall(async (data: any, context: any) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");

  const { deviceId, batteryLevel, isServiceEnabled, appVersion } = data;
  if (!deviceId) throw new functions.https.HttpsError("invalid-argument", "deviceId required");

  const deviceRef = db.collection("devices").doc(deviceId);
  const deviceDoc = await deviceRef.get();
  if (!deviceDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Device not found");
  }

  const deviceData = deviceDoc.data()!;
  if (deviceData.parentId !== context.auth.uid) {
    throw new functions.https.HttpsError("permission-denied", "Not authorized for this device");
  }

  const updates: Record<string, unknown> = {
    lastSeenAt: new Date().toISOString(),
    status: "online",
  };

  if (appVersion) updates.appVersion = appVersion;
  if (batteryLevel !== undefined) updates.batteryLevel = batteryLevel;

  if (isServiceEnabled === false) {
    updates.status = "tampered";
    const device = deviceDoc.data()!;
    await db.collection("activities").add({
      childId: device.childId,
      deviceId,
      type: "tamper_detected",
      data: { reason: "service_disabled" },
      timestamp: new Date().toISOString(),
      userId: device.parentId,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });
  }

  await deviceRef.update(updates);

  const configDoc = await db.collection("deviceConfigs").doc(deviceId).get();
  return {
    configVersion: configDoc.exists ? configDoc.data()!.version : 1,
    config: configDoc.exists ? configDoc.data() : null,
  };
});
