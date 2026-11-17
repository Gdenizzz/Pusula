import { mkdir, writeFile } from 'node:fs/promises';
import { resolve } from 'node:path';
import { initializeApp, applicationDefault, deleteApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getAuth } from 'firebase-admin/auth';
import { encodeValue, anonymizeBackup } from './backup-codec.js';

const projectId = process.env.GCLOUD_PROJECT || 'pusula-7d675';
if (process.env.FIRESTORE_EMULATOR_HOST) throw new Error('Live export expects an explicitly configured real project.');
const app = initializeApp({ credential: applicationDefault(), projectId });
const db = getFirestore(app);
const documents = [];
async function scan(collection) {
  for (const ref of await collection.listDocuments()) {
    const snapshot = await ref.get();
    if (snapshot.exists) documents.push({ path: ref.path, data: encodeValue(snapshot.data()) });
    if (documents.length > 10000) throw new Error('Export limit exceeded; no partial backup will be delivered.');
    for (const child of await ref.listCollections()) await scan(child);
  }
}
try {
  for (const collection of await db.listCollections()) await scan(collection);
  documents.sort((a, b) => a.path.localeCompare(b.path));
  const accounts = []; let pageToken;
  do {
    const page = await getAuth(app).listUsers(1000, pageToken);
    accounts.push(...page.users.map(u => ({ uid: u.uid, email: u.email, displayName: u.displayName, emailVerified: u.emailVerified, disabled: u.disabled, metadata: u.metadata.toJSON() })));
    pageToken = page.pageToken;
  } while (pageToken);
  const capturedAt = new Date().toISOString();
  const backup = { format: 'pusula-firestore-json', version: 1, sourceProject: projectId, capturedAt, anonymized: false, documents };
  const folder = capturedAt.slice(0, 10);
  const privateDir = resolve(import.meta.dirname, `../.local/backups/${folder}`);
  const publicDir = resolve(import.meta.dirname, '../../firebase/export');
  await mkdir(privateDir, { recursive: true }); await mkdir(publicDir, { recursive: true });
  await writeFile(resolve(privateDir, 'firestore.private.json'), JSON.stringify(backup, null, 2));
  await writeFile(resolve(privateDir, 'authentication-metadata.private.json'), JSON.stringify({ capturedAt, accounts }, null, 2));
  const demo = anonymizeBackup(backup, accounts);
  await writeFile(resolve(publicDir, 'firestore.json'), JSON.stringify(demo.backup, null, 2));
  await writeFile(resolve(publicDir, 'authentication-demo.json'), JSON.stringify({ capturedAt, accounts: demo.accounts }, null, 2));
  const collections = {};
  for (const doc of documents) collections[doc.path.split('/')[0]] = (collections[doc.path.split('/')[0]] || 0) + 1;
  console.log(JSON.stringify({ capturedAt, documents: documents.length, collections, authenticationAccounts: accounts.length, privateDir, publicDir }));
} finally { await deleteApp(app); }
