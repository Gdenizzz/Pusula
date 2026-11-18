import { initializeApp, applicationDefault, deleteApp } from 'firebase-admin/app';
import { createService, validUid } from '../src/service.js';
import { firebaseDependencies } from '../src/firebase.js';

// Private operator tool for an owner-request verified through the published support flow.
const uid = validUid(process.argv[2]);
if (!process.argv.includes(`--confirm-uid=${uid}`) || !process.argv.includes('--verified-owner-request')) throw Error('Verify account ownership, then pass both explicit confirmation flags.');
if (process.env.FIREBASE_AUTH_EMULATOR_HOST || process.env.FIRESTORE_EMULATOR_HOST) throw Error('This operator command expects explicitly configured production credentials.');
const app = initializeApp({ credential: applicationDefault(), projectId: 'pusula-7d675' });
try {
  const deps = firebaseDependencies(app);
  // The durable worker also handles accounts previously removed from Auth by an administrator.
  await deps.profiles.replace(uid, { uid, status: 'deleting', deletionRequestedAt: Date.now() });
  await createService(deps).maintainDeletions();
  const state = await deps.profiles.get(uid);
  console.log(JSON.stringify({ requestStored: true, completed: state?.status === 'deleted', retryPending: state?.status === 'deleting' }));
} finally { await deleteApp(app); }
