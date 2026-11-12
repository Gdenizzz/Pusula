import { before, after, beforeEach, test } from 'node:test';
import { readFile } from 'node:fs/promises';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import { doc, getDoc, getDocs, collection, setDoc, updateDoc, serverTimestamp, writeBatch } from 'firebase/firestore';

let env;
const product = { name: 'Çadır', category: 'Barınma', description: 'Test ürünü', priceKurus: 10000, stock: 5, isOnSale: true };
const order = { ownerUid: 'user', customerName: 'Test Kullanıcısı', status: 'pending', items: [{ productId: 'tent', quantity: 1, priceKurus: 10000 }], totalKurus: 10000 };
const db = (uid, claims = {}) => env.authenticatedContext(uid, { email_verified: true, ...claims }).firestore();

before(async () => {
  env = await initializeTestEnvironment({ projectId: 'demo-pusula', firestore: {
    host: '127.0.0.1', port: 8789,
    rules: await readFile(new URL('../../firebase/firestore.rules', import.meta.url), 'utf8')
  } });
});
after(async () => { await env?.cleanup(); });
beforeEach(async () => {
  await env.clearFirestore();
  await env.withSecurityRulesDisabled(async context => {
    const store = context.firestore();
    await Promise.all([
      setDoc(doc(store, 'admins/admin'), { enabled: true }),
      setDoc(doc(store, 'users/admin'), { status: 'active' }),
      setDoc(doc(store, 'users/user'), { status: 'active' }),
      setDoc(doc(store, 'users/other'), { status: 'active' }),
      setDoc(doc(store, 'products/tent'), product),
      setDoc(doc(store, 'products/hidden'), { ...product, isOnSale: false }),
      setDoc(doc(store, 'orders/own'), { ...order, createdAt: new Date() }),
      setDoc(doc(store, 'orders/other'), { ...order, ownerUid: 'other', createdAt: new Date() })
    ]);
  });
});
test('anonymous and unverified sessions cannot read products', async () => {
  await assertFails(getDoc(doc(env.unauthenticatedContext().firestore(), 'products/tent')));
  await assertFails(getDoc(doc(db('user', { email_verified: false }), 'products/tent')));
});
test('users can read public products, own profile and own orders only', async () => {
  const store = db('user');
  await assertSucceeds(getDoc(doc(store, 'products/tent')));
  await assertSucceeds(getDoc(doc(store, 'users/user')));
  await assertSucceeds(getDoc(doc(store, 'orders/own')));
  await assertFails(getDoc(doc(store, 'users/other')));
  await assertFails(getDoc(doc(store, 'orders/other')));
  await assertFails(getDoc(doc(store, 'products/hidden')));
  await assertFails(getDocs(collection(store, 'users')));
});
test('client cannot promote itself, write account status or approve an order', async () => {
  const store = db('user', { admin: true, role: 'admin' });
  await assertFails(setDoc(doc(store, 'admins/user'), { enabled: true }));
  await assertFails(updateDoc(doc(store, 'users/user'), { status: 'active', role: 'admin' }));
  await assertFails(updateDoc(doc(store, 'products/tent'), { stock: 1 }));
  await assertFails(updateDoc(doc(store, 'orders/own'), { status: 'approved', updatedAt: serverTimestamp() }));
});
test('verified active user can submit own pending order but cannot forge owner', async () => {
  const store = db('user');
  await assertSucceeds(setDoc(doc(store, 'orders/new'), { ...order, createdAt: serverTimestamp() }));
  await assertFails(setDoc(doc(store, 'orders/forged'), { ...order, ownerUid: 'other', createdAt: serverTimestamp() }));
});
test('admin has catalog and order rights, but account mutation still requires the trusted server', async () => {
  const store = db('admin');
  await assertSucceeds(getDoc(doc(store, 'products/hidden')));
  await assertSucceeds(getDocs(collection(store, 'users')));
  await assertFails(updateDoc(doc(store, 'users/user'), { status: 'disabled' }));
  const batch = writeBatch(store);
  batch.update(doc(store, 'products/tent'), { stock: 4 });
  batch.update(doc(store, 'orders/own'), { status: 'approved', updatedAt: serverTimestamp() });
  await assertSucceeds(batch.commit());
});
test('disabling a profile denies old valid ID tokens immediately on the server', async () => {
  const store = db('user');
  await assertSucceeds(getDoc(doc(store, 'products/tent')));
  await env.withSecurityRulesDisabled(context => updateDoc(doc(context.firestore(), 'users/user'), { status: 'disabled' }));
  await assertFails(getDoc(doc(store, 'products/tent')));
  await assertFails(getDoc(doc(store, 'orders/own')));
  await assertFails(setDoc(doc(store, 'orders/blocked'), { ...order, createdAt: serverTimestamp() }));
  await assertSucceeds(getDoc(doc(store, 'users/user')));
  await assertFails(updateDoc(doc(store, 'users/user'), { status: 'active' }));
});
test('deletion tombstone denies access and reactivation restores a disabled profile', async () => {
  const store = db('user');
  await env.withSecurityRulesDisabled(context => setDoc(doc(context.firestore(), 'users/user'), { uid: 'user', status: 'deleted' }));
  await assertFails(getDoc(doc(store, 'products/tent')));
  await env.withSecurityRulesDisabled(context => updateDoc(doc(context.firestore(), 'users/user'), { status: 'active' }));
  await assertSucceeds(getDoc(doc(store, 'products/tent')));
});
test('inactive admin is denied even with an enabled role document', async () => {
  await env.withSecurityRulesDisabled(context => updateDoc(doc(context.firestore(), 'users/admin'), { status: 'disabled' }));
  const store = db('admin');
  await assertFails(getDocs(collection(store, 'users')));
  await assertFails(updateDoc(doc(store, 'products/tent'), { stock: 2 }));
});
test('audit history is server-write-only and administrator-read-only', async () => {
  await env.withSecurityRulesDisabled(context => setDoc(doc(context.firestore(), 'adminAudit/entry'), { action: 'account_disabled' }));
  await assertFails(getDoc(doc(db('user'), 'adminAudit/entry')));
  await assertSucceeds(getDoc(doc(db('admin'), 'adminAudit/entry')));
  await assertFails(setDoc(doc(db('admin'), 'adminAudit/forged'), { action: 'account_deleted' }));
});

test('administrator account cannot place a customer shopping order', async () => {
  const store = db('admin');
  await assertFails(setDoc(doc(store, 'orders/admin-checkout'), { ...order, ownerUid: 'admin', createdAt: serverTimestamp() }));
});
