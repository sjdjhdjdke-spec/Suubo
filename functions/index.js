const {onCall, HttpsError} = require("firebase-functions/v2/https");
const {initializeApp} = require("firebase-admin/app");
const {getDatabase} = require("firebase-admin/database");
const crypto = require("crypto");

initializeApp({databaseURL: "https://koscheat-keygen-default-rtdb.firebaseio.com"});
const db = getDatabase();
const region = "asia-south1";
const ADMIN_EMAIL = "jiten6490@gmail.com";
const allowedDurations = [1, 7, 15, 30, 60, 90, 0];

function requireAdmin(req) {
  if (!req.auth || String(req.auth.token.email || "").toLowerCase() !== ADMIN_EMAIL) {
    throw new HttpsError("permission-denied", "Admin access required.");
  }
}

exports.verifyLicense = onCall({region}, async (req) => {
  const key = String(req.data.key || "").trim().toUpperCase();
  if (!key) throw new HttpsError("invalid-argument", "License key required.");
  if (!req.auth) throw new HttpsError("unauthenticated", "Sign-in required.");
  const uid = req.auth.uid;
  const ref = db.ref("yah/keys/" + key);
  let reason = "not-found";
  const result = await ref.transaction((current) => {
    if (!current) { reason = "not-found"; return; }
    if (current.status !== "ACTIVE") { reason = "disabled"; return; }
    if (current.expiresAt && Number(current.expiresAt) < Date.now()) { reason = "expired"; return; }
    const devices = Array.isArray(current.deviceUids) ? current.deviceUids : [];
    if (!devices.includes(uid) && devices.length >= Number(current.deviceLimit || 1)) {
      reason = "device-limit";
      return;
    }
    reason = "valid";
    if (!devices.includes(uid)) {
      current.deviceUids = devices.concat(uid);
      current.deviceCount = current.deviceUids.length;
    }
    current.lastVerifiedAt = Date.now();
    return current;
  }, undefined, false);
  if (!result.committed || reason !== "valid") return {valid:false, reason};
  const license = result.snapshot.val();
  return {valid:true, expiresAt:license.expiresAt || null};
});

exports.createLicense = onCall({region}, async (req) => {
  requireAdmin(req);
  const days = Number(req.data.days);
  if (!allowedDurations.includes(days)) throw new HttpsError("invalid-argument", "Unsupported duration.");
  const key = "CA-" + (days === 0 ? "LIFE" : days + "D") + "-" + crypto.randomBytes(4).toString("hex").toUpperCase();
  const now = Date.now();
  const record = {
    key, days, status: "ACTIVE", createdAt: now,
    expiresAt: days === 0 ? null : now + days * 86400000,
    deviceLimit: 1, deviceUids: [], deviceCount: 0
  };
  const updates = {};
  updates["keys/" + key] = record;
  updates["licenses/" + key] = record;
  updates["generatedKeys/" + key] = record;
  await db.ref("yah").update(updates);
  return {key, ...record};
});

exports.listLicenses = onCall({region}, async (req) => {
  requireAdmin(req);
  const snap = await db.ref("yah/keys").orderByChild("createdAt").limitToLast(200).once("value");
  const licenses = [];
  snap.forEach(child => licenses.push(child.val()));
  licenses.sort((a,b) => Number(b.createdAt || 0) - Number(a.createdAt || 0));
  return {licenses};
});

exports.setLicenseStatus = onCall({region}, async (req) => {
  requireAdmin(req);
  const key = String(req.data.key || "").trim().toUpperCase();
  const status = String(req.data.status || "");
  if (!key || !["ACTIVE", "DISABLED"].includes(status)) {
    throw new HttpsError("invalid-argument", "Invalid key or status.");
  }
  const ref = db.ref("yah/keys/" + key);
  const snap = await ref.once("value");
  if (!snap.exists()) throw new HttpsError("not-found", "License not found.");
  const updates = {};
  updates["keys/" + key + "/status"] = status;
  updates["licenses/" + key + "/status"] = status;
  updates["generatedKeys/" + key + "/status"] = status;
  await db.ref("yah").update(updates);
  return {ok:true};
});

exports.resetLicenseDevices = onCall({region}, async (req) => {
  requireAdmin(req);
  const key = String(req.data.key || "").trim().toUpperCase();
  if (!key) throw new HttpsError("invalid-argument", "License key required.");
  const ref = db.ref("yah/keys/" + key);
  const snap = await ref.once("value");
  if (!snap.exists()) throw new HttpsError("not-found", "License not found.");
  const updates = {};
  for (const node of ["keys", "licenses", "generatedKeys"]) {
    updates[node + "/" + key + "/deviceUids"] = [];
    updates[node + "/" + key + "/deviceCount"] = 0;
  }
  await db.ref("yah").update(updates);
  return {ok:true};
});

exports.deleteLicense = onCall({region}, async (req) => {
  requireAdmin(req);
  const key = String(req.data.key || "").trim().toUpperCase();
  if (!key) throw new HttpsError("invalid-argument", "License key required.");
  const updates = {};
  for (const node of ["keys", "licenses", "generatedKeys"]) {
    updates[node + "/" + key] = null;
  }
  await db.ref("yah").update(updates);
  return {ok:true};
});
