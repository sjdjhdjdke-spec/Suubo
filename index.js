const {onCall, HttpsError} = require("firebase-functions/v2/https");
const {initializeApp} = require("firebase-admin/app");
const {getFirestore, Timestamp, FieldValue} = require("firebase-admin/firestore");
const {getAuth} = require("firebase-admin/auth");
const crypto = require("crypto");
initializeApp();
const db = getFirestore();
const region = "asia-south1";
function requireAdmin(req) { if (!req.auth || req.auth.token.admin !== true) throw new HttpsError("permission-denied","Admin access required."); }
exports.verifyLicense = onCall({region}, async (req) => {
  const key = String(req.data.key || "").trim().toUpperCase();
  if (!key) throw new HttpsError("invalid-argument","License key required.");
  if (!req.auth) throw new HttpsError("unauthenticated","Sign-in required.");
  const ref = db.collection("licenses").doc(key), snap = await ref.get();
  if (!snap.exists) return {valid:false,reason:"not-found"};
  const d=snap.data(), now=Timestamp.now();
  if (d.status !== "ACTIVE" || (d.expiresAt && d.expiresAt.toMillis() < now.toMillis())) return {valid:false,reason:"inactive-or-expired"};
  const uid=req.auth.uid, devices=Array.isArray(d.deviceUids)?d.deviceUids:[];
  if (!devices.includes(uid) && devices.length >= (d.deviceLimit || 1)) return {valid:false,reason:"device-limit"};
  if (!devices.includes(uid)) await ref.update({deviceUids:FieldValue.arrayUnion(uid),deviceCount:devices.length+1});
  return {valid:true,expiresAt:d.expiresAt ? d.expiresAt.toMillis() : null};
});
exports.createLicense = onCall({region}, async (req) => {
  requireAdmin(req);
  const days=Number(req.data.days), allowed=[1,7,10,30,90,365,0];
  if (!allowed.includes(days)) throw new HttpsError("invalid-argument","Unsupported duration.");
  const key="CA-"+(days===0?"LIFE":days+"D")+"-"+crypto.randomBytes(4).toString("hex").toUpperCase();
  const expiresAt=days===0?null:Timestamp.fromMillis(Date.now()+days*86400000);
  await db.collection("licenses").doc(key).set({key,status:"ACTIVE",days,createdAt:FieldValue.serverTimestamp(),expiresAt,deviceLimit:1,deviceUids:[],deviceCount:0});
  return {key};
});
exports.listLicenses = onCall({region}, async (req) => {
  requireAdmin(req);
  const snap=await db.collection("licenses").orderBy("createdAt","desc").limit(100).get();
  return {licenses:snap.docs.map(x=>{const d=x.data();return {key:x.id,status:d.status,days:d.days,deviceCount:d.deviceCount||0,expiresAt:d.expiresAt?d.expiresAt.toMillis():null};})};
});
exports.setLicenseStatus = onCall({region}, async (req) => {
  requireAdmin(req);
  const key=String(req.data.key||"").toUpperCase(), status=String(req.data.status||"");
  if (!["ACTIVE","DISABLED"].includes(status)) throw new HttpsError("invalid-argument","Invalid status.");
  await db.collection("licenses").doc(key).update({status});
  return {ok:true};
});
