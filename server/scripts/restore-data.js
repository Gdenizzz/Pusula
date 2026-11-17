import { readFile } from 'node:fs/promises';
import { initializeApp, applicationDefault, deleteApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { restoreDocuments } from './backup-codec.js';

const file = process.argv[2];
const projectId = process.env.GCLOUD_PROJECT;
if (!file || !projectId) throw new Error('Provide the backup filename and GCLOUD_PROJECT.');
const emulator = /^127\.0\.0\.1:\d+$/.test(process.env.FIRESTORE_EMULATOR_HOST || '');
if (!emulator || !projectId.startsWith('demo-')) {
  if (!process.argv.includes(`--confirm-project=${projectId}`) || !process.argv.includes('--allow-production')) {
    throw new Error('Restore defaults to a local demo-* emulator project. A real restore requires both explicit project confirmation and --allow-production.');
  }
}
const app = initializeApp({ projectId, ...(emulator ? {} : { credential: applicationDefault() }) });
try {
  const backup = JSON.parse(await readFile(file, 'utf8'));
  const count = await restoreDocuments(backup, getFirestore(app));
  console.log(JSON.stringify({ target: projectId, emulator, restoredDocuments: count }));
} finally { await deleteApp(app); }
