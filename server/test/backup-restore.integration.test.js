import test from 'node:test';
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { initializeApp, deleteApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { restoreDocuments, encodeValue } from '../scripts/backup-codec.js';

test('the delivered JSON export restores every document and field type into an isolated emulator', async () => {
  const host = process.env.FIRESTORE_EMULATOR_HOST;
  assert.match(host || '', /^127\.0\.0\.1:\d+$/);
  const projectId = 'demo-pusula-restore';
  const app = initializeApp({ projectId }, 'backup-restore-test');
  const db = getFirestore(app);
  try {
    const response = await fetch(`http://${host}/emulator/v1/projects/${projectId}/databases/(default)/documents`, { method: 'DELETE' });
    assert.equal(response.ok, true);
    const backup = JSON.parse(await readFile(new URL('../../firebase/export/firestore.json', import.meta.url), 'utf8'));
    const count = await restoreDocuments(backup, db);
    assert.equal(count, backup.documents.length);
    const restored = await db.getAll(...backup.documents.map(doc => db.doc(doc.path)));
    restored.forEach((snapshot, i) => {
      assert.equal(snapshot.exists, true);
      assert.deepEqual(encodeValue(snapshot.data()), backup.documents[i].data);
    });
    assert.ok((await db.collection('products').count().get()).data().count >= 10);
  } finally { await deleteApp(app); }
});
