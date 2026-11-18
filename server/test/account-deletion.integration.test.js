import test from 'node:test';
import assert from 'node:assert/strict';
import { initializeApp, deleteApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { accountDataStore } from '../src/account-data.js';

test('account erasure removes multiple batches and preserves every other users data in an isolated emulator', async () => {
  assert.match(process.env.FIRESTORE_EMULATOR_HOST || '', /^127\.0\.0\.1:\d+$/);
  const app = initializeApp({ projectId: 'demo-pusula-delete' }, 'deletion-integration');
  const db = getFirestore(app);
  try {
    for (let offset = 0; offset < 450; offset += 150) {
      const batch = db.batch();
      for (let i = offset; i < offset + 150; i++) batch.set(db.doc(`orders/a-${i}`), { ownerUid: 'alice', customerName: 'Alice' });
      await batch.commit();
    }
    await Promise.all([
      db.doc('orders/b').set({ ownerUid: 'bob', customerName: 'Bob' }),
      db.doc('products/keep').set({ name: 'Çadır' }), db.doc('admins/alice').set({ enabled: true }),
      db.doc('adminAudit/actor').set({ actorUid: 'alice', targetUid: 'bob' }),
      db.doc('adminAudit/target').set({ actorUid: 'bob', targetUid: 'alice' }),
      db.doc('adminAudit/keep').set({ actorUid: 'bob', targetUid: 'charlie' }),
      db.doc('users/pending').set({ status: 'deleting' }),
      db.doc('users/expired').set({ status: 'deleted', purgeAfter: 100 }),
      db.doc('users/future').set({ status: 'deleted', purgeAfter: 10000 }),
      db.doc('users/legacy').set({ status: 'deleted' })
    ]);
    const store = accountDataStore(db);
    await store.erase('alice'); await store.erase('alice');
    assert.equal((await db.collection('orders').where('ownerUid', '==', 'alice').get()).size, 0);
    assert.equal((await db.doc('orders/b').get()).get('customerName'), 'Bob');
    assert.equal((await db.doc('products/keep').get()).exists, true);
    assert.equal((await db.doc('admins/alice').get()).exists, false);
    assert.equal((await db.collection('adminAudit').get()).size, 1);
    assert.deepEqual(await store.pending(), ['pending']);
    await store.purgeExpired(1000);
    assert.equal((await db.doc('users/expired').get()).exists, false);
    assert.equal((await db.doc('users/future').get()).exists, true);
    assert.equal((await db.doc('users/legacy').get()).exists, true);
  } finally { await deleteApp(app); }
});
