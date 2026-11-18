import test from 'node:test';
import assert from 'node:assert/strict';
import { initializeApp, deleteApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore } from 'firebase-admin/firestore';
import { firebaseDependencies } from '../src/firebase.js';
import { createService } from '../src/service.js';
import { createHttpServer } from '../src/http.js';

test('real emulator Auth sign-in token deletes the same account and associated Firestore data through HTTP', async () => {
  assert.match(process.env.FIREBASE_AUTH_EMULATOR_HOST || '', /^127\.0\.0\.1:\d+$/);
  assert.match(process.env.FIRESTORE_EMULATOR_HOST || '', /^127\.0\.0\.1:\d+$/);
  const app = initializeApp({ projectId: 'demo-pusula' }, 'self-deletion-e2e');
  const auth = getAuth(app); const db = getFirestore(app);
  const server = createHttpServer(createService(firebaseDependencies(app)));
  let uid;
  try {
    const email = `delete-e2e-${Date.now()}@example.invalid`; const password = 'Test-only-Emulator-934!';
    uid = (await auth.createUser({ email, password, emailVerified: false, displayName: 'Emulator Account' })).uid;
    await db.doc(`users/${uid}`).set({ uid, name: 'Emulator Account', email, status: 'active' });
    await db.doc(`orders/delete-e2e-${uid}`).set({ ownerUid: uid, customerName: 'Emulator Account' });
    const login = await fetch(`http://${process.env.FIREBASE_AUTH_EMULATOR_HOST}/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=emulator-only`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email, password, returnSecureToken: true }) });
    assert.equal(login.ok, true); const { idToken } = await login.json(); assert.ok(idToken);
    await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
    const response = await fetch(`http://127.0.0.1:${server.address().port}/v1/me/delete`, { method: 'POST', headers: { Authorization: `Bearer ${idToken}`, 'Content-Type': 'application/json' }, body: JSON.stringify({ confirm: true, confirmationEmail: email }) });
    assert.equal(response.status, 200); assert.equal((await response.json()).deleted, true);
    await assert.rejects(auth.getUser(uid), error => error.code === 'auth/user-not-found');
    assert.equal((await db.collection('orders').where('ownerUid', '==', uid).get()).size, 0);
    const tombstone = (await db.doc(`users/${uid}`).get()).data();
    assert.equal(tombstone.status, 'deleted'); assert.equal(tombstone.email, undefined); assert.equal(tombstone.name, undefined);
  } finally {
    if (server.listening) await new Promise(resolve => server.close(resolve));
    if (uid) { await auth.deleteUser(uid).catch(() => {}); await db.doc(`users/${uid}`).delete(); }
    await deleteApp(app);
  }
});
