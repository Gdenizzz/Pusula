import { accountDataStore } from './account-data.js';
import { applicationDefault, initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { FieldValue, getFirestore } from 'firebase-admin/firestore';

export function firebaseDependencies(app = initializeApp({ credential: applicationDefault(), projectId: process.env.GCLOUD_PROJECT || 'pusula-7d675' })) {
  const db = getFirestore(app);
  return {
    auth: getAuth(app),
    accountData: accountDataStore(db),
    profiles: {
      async get(uid) { return (await db.doc(`users/${uid}`).get()).data(); },
      async merge(uid, value) { await db.doc(`users/${uid}`).set({ ...value, updatedAt: FieldValue.serverTimestamp() }, { merge: true }); },
      async replace(uid, value) { await db.doc(`users/${uid}`).set({ ...value, updatedAt: FieldValue.serverTimestamp() }); }
    },
    admins: {
      async has(uid) { return (await db.doc(`admins/${uid}`).get()).get('enabled') === true; },
      async flags(uids) {
        if (!uids.length) return new Set();
        const docs = await db.getAll(...uids.map(uid => db.doc(`admins/${uid}`)));
        return new Set(docs.filter(d => d.get('enabled') === true).map(d => d.id));
      }
    },
    audit: {
      async begin(entry) { return (await db.collection('adminAudit').add({ ...entry, result: 'requested', createdAt: FieldValue.serverTimestamp() })).id; },
      async finish(id, result) { await db.doc(`adminAudit/${id}`).update({ result, finishedAt: FieldValue.serverTimestamp() }); },
      async list(limit) {
        const result = await db.collection('adminAudit').orderBy('createdAt', 'desc').limit(limit).get();
        return result.docs.map(doc => ({ id: doc.id, ...doc.data(), createdAt: doc.get('createdAt')?.toMillis() || 0, finishedAt: doc.get('finishedAt')?.toMillis() || 0 }));
      }
    }
  };
}
