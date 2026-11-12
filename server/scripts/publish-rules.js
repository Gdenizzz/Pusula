import { readFile, writeFile, mkdir } from 'node:fs/promises';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getSecurityRules } from 'firebase-admin/security-rules';

const app = initializeApp({ credential: applicationDefault(), projectId: process.env.GCLOUD_PROJECT || 'pusula-7d675' });
const rules = getSecurityRules(app);
const source = await readFile(new URL('../../firebase/firestore.rules', import.meta.url), 'utf8');
// Preserve the previous deployed rules locally before replacing the active release.
const previous = await rules.getFirestoreRuleset();
await mkdir(new URL('../.local/', import.meta.url), { recursive: true });
await writeFile(new URL(`../.local/rules-before-${Date.now()}.json`, import.meta.url), JSON.stringify(previous.source, null, 2));
await rules.releaseFirestoreRulesetFromSource(source);
console.log('Firestore kuralları yayımlandı; önceki sürüm server/.local altında saklandı.');
