import test from 'node:test';
import assert from 'node:assert/strict';
import { createService } from '../src/service.js';
import { createHttpServer } from '../src/http.js';

function fixture() {
  const now = 1_800_000_000_000;
  const records = new Map([
    ['admin', { uid: 'admin', email: 'admin@example.com', displayName: 'Yönetici Hesabı', emailVerified: true, disabled: false }],
    ['user', { uid: 'user', email: 'user@example.com', displayName: 'Test Kullanıcısı', emailVerified: true, disabled: false, passwordHash: 'never-expose', customClaims: { role: 'admin' } }],
    ['other-admin', { uid: 'other-admin', email: 'other@example.com', emailVerified: true, disabled: false }]
  ]);
  const profiles = new Map(); const events = []; const revoked = [];
  const adminIds = new Set(['admin', 'other-admin']);
  const claims = {
    admin: { uid: 'admin', email_verified: true, auth_time: now / 1000 },
    user: { uid: 'user', email_verified: true, auth_time: now / 1000, admin: true },
    stale: { uid: 'admin', email_verified: true, auth_time: now / 1000 - 3600 },
    unverified: { uid: 'admin', email_verified: false, auth_time: now / 1000 }
  };
  const auth = {
    async verifyIdToken(token, checkRevoked) { assert.equal(checkRevoked, true); if (!claims[token]) throw Error('bad token'); return claims[token]; },
    async listUsers(limit, pageToken) { assert.equal(limit, 40); return { users: [...records.values()], pageToken: pageToken ? undefined : 'next-page' }; },
    async getUser(uid) { if (!records.has(uid)) throw Object.assign(Error('missing'), { code: 'auth/user-not-found' }); return { ...records.get(uid) }; },
    async updateUser(uid, changes) { const value = { ...await this.getUser(uid), ...changes }; records.set(uid, value); return value; },
    async deleteUser(uid) { records.delete(uid); },
    async revokeRefreshTokens(uid) { revoked.push(uid); }
  };
  const deps = {
    now: () => now, auth,
    profiles: { async get(uid) { return profiles.get(uid); }, async merge(uid, value) { profiles.set(uid, { ...profiles.get(uid), ...value }); }, async replace(uid, value) { profiles.set(uid, value); } },
    admins: { async has(uid) { return adminIds.has(uid); }, async flags(uids) { return new Set(uids.filter(uid => adminIds.has(uid))); } },
    audit: { async begin(event) { events.push({ ...event, result: 'requested' }); return events.length - 1; }, async finish(i, result) { events[i].result = result; }, async list() { return events; } }
  };
  return { service: createService(deps), deps, records, profiles, events, revoked };
}
const rejectsStatus = async (promise, status) => assert.rejects(promise, error => error.status === status);

test('anonymous, invalid, unverified and non-admin identities cannot list users', async () => {
  const { service } = fixture();
  await rejectsStatus(service.listUsers(), 401);
  await rejectsStatus(service.listUsers('bad-token'), 401);
  await rejectsStatus(service.listUsers('unverified'), 403);
  // A client claim saying admin is not a grant in admins/{uid}.
  await rejectsStatus(service.listUsers('user'), 403);
});
test('list returns a safe projection and a continuation token', async () => {
  const { service } = fixture(); const result = await service.listUsers('admin');
  assert.equal(result.nextPageToken, 'next-page');
  const user = result.users.find(u => u.uid === 'user');
  assert.equal(user.isAdmin, false);
  assert.equal('passwordHash' in user, false); assert.equal('customClaims' in user, false);
  assert.equal((await service.listUsers('admin', 'next-page')).nextPageToken, null);
});
test('stale admin authentication cannot mutate a user', async () => {
  const { service, records } = fixture();
  await rejectsStatus(service.setDisabled('stale', 'user', { disabled: true }), 401);
  assert.equal(records.get('user').disabled, false);
});
test('own admin and other admin accounts are protected', async () => {
  const { service } = fixture();
  for (const uid of ['admin', 'other-admin']) {
    await rejectsStatus(service.setDisabled('admin', uid, { disabled: true }), 409);
    await rejectsStatus(service.deleteUser('admin', uid, { confirmationEmail: 'admin@example.com' }), 409);
    await rejectsStatus(service.updateUser('admin', uid, { name: 'Yeni İsim', email: 'new@example.com' }), 409);
  }
});
test('email edit resets verification, revokes sessions and mirrors the profile', async () => {
  const { service, records, profiles, revoked, events } = fixture();
  await service.updateUser('admin', 'user', { name: 'Yeni Kullanıcı', email: 'new@example.com' });
  assert.equal(records.get('user').emailVerified, false);
  assert.equal(profiles.get('user').email, 'new@example.com');
  assert.deepEqual(revoked, ['user']); assert.equal(events[0].result, 'completed');
});
test('role escalation or unknown fields cannot be smuggled into updates', async () => {
  const { service } = fixture();
  await rejectsStatus(service.updateUser('admin', 'user', { name: 'Yeni İsim', email: 'user@example.com', admin: true }), 400);
  await rejectsStatus(service.updateUser('admin', 'user', { name: 'TekAd', email: 'bad-email' }), 400);
  await rejectsStatus(service.setDisabled('admin', 'user', { disabled: 'true' }), 400);
  await rejectsStatus(service.setDisabled('admin', '../admin', { disabled: true }), 400);
});
test('freeze immediately blocks Firestore via a profile and revokes tokens', async () => {
  const f = fixture();
  const original = f.deps.auth.updateUser.bind(f.deps.auth);
  f.deps.auth.updateUser = async (uid, patch) => { assert.equal(f.profiles.get(uid).status, 'disabled'); return original(uid, patch); };
  await f.service.setDisabled('admin', 'user', { disabled: true });
  assert.equal(f.records.get('user').disabled, true);
  assert.equal(f.profiles.get('user').status, 'disabled'); assert.deepEqual(f.revoked, ['user']);
  await rejectsStatus(f.service.syncSelf('user'), 403);
});
test('re-enable restores Auth and Firestore access', async () => {
  const f = fixture(); f.records.get('user').disabled = true; f.profiles.set('user', { status: 'disabled' });
  await f.service.setDisabled('admin', 'user', { disabled: false });
  assert.equal(f.records.get('user').disabled, false); assert.equal(f.profiles.get('user').status, 'active');
});
test('failed Auth freeze restores the previous Firestore status', async () => {
  const f = fixture(); f.deps.auth.updateUser = async () => { throw Error('Firebase unavailable'); };
  await assert.rejects(f.service.setDisabled('admin', 'user', { disabled: true }));
  assert.equal(f.profiles.get('user').status, 'active'); assert.equal(f.events[0].result, 'failed');
});
test('deletion requires typed email and leaves an access-blocking tombstone', async () => {
  const f = fixture();
  await rejectsStatus(f.service.deleteUser('admin', 'user', { confirmationEmail: 'wrong@example.com' }), 400);
  assert.equal(f.records.has('user'), true);
  await f.service.deleteUser('admin', 'user', { confirmationEmail: 'user@example.com' });
  assert.equal(f.records.has('user'), false); assert.deepEqual(f.profiles.get('user'), { uid: 'user', status: 'deleted' });
  await rejectsStatus(f.service.syncSelf('user'), 403);
});
test('failed Auth deletion restores the previous profile', async () => {
  const f = fixture(); f.profiles.set('user', { uid: 'user', name: 'Test Kullanıcısı', status: 'active' });
  f.deps.auth.deleteUser = async () => { throw Error('unavailable'); };
  await assert.rejects(f.service.deleteUser('admin', 'user', { confirmationEmail: 'user@example.com' }));
  assert.equal(f.profiles.get('user').status, 'active'); assert.equal(f.records.has('user'), true);
});
test('self-deactivation needs explicit confirmation and does not let admins lock themselves out', async () => {
  const f = fixture();
  await rejectsStatus(f.service.deactivateSelf('user', { confirm: false }), 400);
  await rejectsStatus(f.service.deactivateSelf('admin', { confirm: true }), 409);
  await f.service.deactivateSelf('user', { confirm: true });
  assert.equal(f.records.get('user').disabled, true); assert.equal(f.events[0].action, 'self_deactivated');
});
test('concurrent mutations of the same account fail rather than interleave', async () => {
  const f = fixture(); let release; let entered;
  const started = new Promise(resolve => { entered = resolve; });
  const wait = new Promise(resolve => { release = resolve; });
  const original = f.deps.auth.updateUser.bind(f.deps.auth);
  f.deps.auth.updateUser = async (...args) => { entered(); await wait; return original(...args); };
  const first = f.service.setDisabled('admin', 'user', { disabled: true });
  await started;
  await rejectsStatus(f.service.deleteUser('admin', 'user', { confirmationEmail: 'user@example.com' }), 409);
  release(); await first;
});
test('an unavailable audit store prevents the mutation', async () => {
  const f = fixture(); f.deps.audit.begin = async () => { throw Error('unavailable'); };
  await assert.rejects(f.service.setDisabled('admin', 'user', { disabled: true }));
  assert.equal(f.records.get('user').disabled, false);
});
test('HTTP adapter enforces authentication, JSON schema and no-store without exposing internal exceptions', async t => {
  const f = fixture(); const server = createHttpServer(f.service);
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
  t.after(() => new Promise(resolve => server.close(resolve)));
  const base = `http://127.0.0.1:${server.address().port}`;
  const anonymous = await fetch(`${base}/v1/admin/users`);
  assert.equal(anonymous.status, 401); assert.equal(anonymous.headers.get('cache-control'), 'no-store');
  assert.equal((await fetch(`${base}/v1/admin/users`, { headers: { Authorization: 'Bearer user' } })).status, 403);
  const bad = await fetch(`${base}/v1/admin/users/user`, { method: 'PATCH', headers: { Authorization: 'Bearer admin', 'Content-Type': 'application/json' }, body: '{bad' });
  assert.equal(bad.status, 400);
  assert.equal((await fetch(`${base}/v1/admin/users`, { headers: { Authorization: 'Bearer admin', Origin: 'https://untrusted.example' } })).status, 403);
  const list = await fetch(`${base}/v1/admin/users`, { headers: { Authorization: 'Bearer admin' } }); assert.equal(list.status, 200);
});

test('Firebase UTC metadata is converted into a date format Android can display', async () => {
  const f = fixture();
  f.records.get('user').metadata = { creationTime: 'Thu, 12 Nov 2026 06:00:00 GMT', lastSignInTime: 'invalid' };
  const user = (await f.service.listUsers('admin')).users.find(u => u.uid === 'user');
  assert.equal(user.createdAt, '2026-11-12T06:00:00.000Z'); assert.equal(user.lastSignInAt, '');
});
