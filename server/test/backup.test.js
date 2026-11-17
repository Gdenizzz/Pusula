import test from 'node:test';
import assert from 'node:assert/strict';
import { Timestamp, GeoPoint } from 'firebase-admin/firestore';
import { encodeValue, decodeValue, anonymizeBackup, restoreDocuments } from '../scripts/backup-codec.js';
const db = { doc: path => ({ path }) };
test('backup preserves nested values, bytes and timestamp nanoseconds', () => {
  const source = { text: 'Kamp', int: 129990, bool: false, nil: null, nested: [{ type: 'timestamp', value: 'ordinary map' }], time: new Timestamp(1794556800, 123456789), point: new GeoPoint(40.63, 30.13), bytes: Buffer.from([0, 255, 3]) };
  const restored = decodeValue(encodeValue(source), db);
  assert.equal(restored.time.nanoseconds, 123456789); assert.equal(restored.time.seconds, source.time.seconds);
  assert.deepEqual(restored.bytes, source.bytes); assert.deepEqual(restored.nested, source.nested);
  assert.equal(restored.point.latitude, 40.63); assert.equal(restored.int, 129990); assert.equal(restored.bool, false); assert.equal(restored.nil, null);
});
test('non-finite doubles and explicit 64-bit integers do not silently lose precision', () => {
  assert.equal(decodeValue(encodeValue(9223372036854775807n), db), 9223372036854775807n);
  assert.ok(Number.isNaN(decodeValue(encodeValue(NaN), db)));
  assert.throws(() => encodeValue(9007199254740992));
});
test('public backup removes identity but preserves references and product/order data', () => {
  const backup = { documents: [
    { path: 'users/real-uid', data: encodeValue({ name: 'Private Name', email: 'private@example.org', status: 'active' }) },
    { path: 'admins/real-uid', data: encodeValue({ enabled: true }) },
    { path: 'orders/id', data: encodeValue({ ownerUid: 'real-uid', customerName: 'Private Name', items: [{ productId: 'tent', name: 'Çadır', priceKurus: 10000, quantity: 2 }], status: 'pending' }) },
    { path: 'products/tent', data: encodeValue({ name: 'Çadır', stock: 8, priceKurus: 10000 }) }
  ] };
  const demo = anonymizeBackup(backup, [{ uid: 'real-uid', email: 'private@example.org' }]);
  const text = JSON.stringify(demo);
  assert.ok(!text.includes('real-uid') && !text.includes('Private Name') && !text.includes('private@example.org'));
  assert.equal(decodeValue(demo.backup.documents[2].data, db).ownerUid, demo.backup.documents[0].path.split('/')[1]);
  assert.equal(decodeValue(demo.backup.documents[2].data, db).items[0].name, 'Çadır');
  assert.equal(decodeValue(demo.backup.documents[3].data, db).stock, 8);
  assert.equal(demo.accounts[0].disabled, true);
});
test('restore rejects duplicate paths before writing anything', async () => {
  const doc = { path: 'products/a', data: encodeValue({ name: 'Tent' }) };
  await assert.rejects(restoreDocuments({ format: 'pusula-firestore-json', version: 1, documents: [doc, doc] }, {}));
});
