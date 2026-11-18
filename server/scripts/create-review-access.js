import { applicationDefault, initializeApp, deleteApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { getFirestore, FieldValue } from 'firebase-admin/firestore';
import { randomBytes } from 'node:crypto';
import { readFile, writeFile, mkdir, access } from 'node:fs/promises';

// Run from server with GOOGLE_APPLICATION_CREDENTIALS. No passwords or tokens are logged.
const output = new URL('../../secrets/play-review-access.json', import.meta.url);
try { await access(output); console.log('Özel inceleme erişimi zaten var; mevcut kimlik bilgileri korundu.'); process.exit(0); }
catch (error) { if (error.code !== 'ENOENT') throw error; }
const app = initializeApp({ credential: applicationDefault(), projectId: 'pusula-7d675' });
const auth = getAuth(app); const db = getFirestore(app);
let created;
try {
  const config = JSON.parse(await readFile(new URL('../public/firebase-config.json', import.meta.url), 'utf8'));
  const email = `pusula.inceleme.${randomBytes(5).toString('hex')}@example.invalid`;
  const password = randomBytes(24).toString('base64url') + '!9a';
  created = await auth.createUser({ email, password, displayName: 'Pusula İnceleme', emailVerified: true });
  await db.doc(`users/${created.uid}`).set({ uid: created.uid, name: 'Pusula İnceleme', email, emailVerified: true, status: 'active', updatedAt: FieldValue.serverTimestamp() });
  const login = await fetch(`https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${encodeURIComponent(config.apiKey)}`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email, password, returnSecureToken: true }), signal: AbortSignal.timeout(30000) });
  if (!login.ok || !(await login.json()).idToken) throw Error('İnceleme hesabının şifreyle girişi doğrulanamadı.');
  await mkdir(new URL('../../secrets/', import.meta.url), { recursive: true });
  const value = { app: 'Pusula', uid: created.uid, email, password, role: 'user', emailVerified: true, createdAt: new Date().toISOString() };
  await writeFile(output, JSON.stringify(value, null, 2), { mode: 0o600 });
  await writeFile(new URL('../../secrets/play-review-access.txt', import.meta.url), `PUSULA — ÖZEL İNCELEME ERİŞİMİ\nGoogle Play App access alanına yalnızca gerçek gönderim sırasında girilir. Git ve herkese açık ZIP'e ekleme.\n\nE-posta: ${email}\nŞifre: ${password}\nRol: Normal kullanıcı\nE-posta doğrulaması önceden tamamlanmıştır. OTP gerekmez.\n\nUygulamayı aç → bu hesapla giriş → Mağaza/ürün → Sepet → örnek sipariş → Keşfet/kamp/hava → Favoriler/Profil. Gerçek ödeme alınmaz.\nKendi yönetici parolanı paylaşma. Bu hesap sadece inceleme içindir. Hesabı silersen erişim yeniden hazırlanmalıdır.\n`, { mode: 0o600 });
  created = null;
  console.log('Ayrı normal kullanıcı inceleme hesabı oluşturuldu ve girişi doğrulandı. Bilgiler yalnızca secrets/play-review-access dosyalarında.');
} catch (error) {
  if (created) { await auth.deleteUser(created.uid).catch(() => {}); await db.doc(`users/${created.uid}`).delete().catch(() => {}); }
  throw error;
} finally { await deleteApp(app); }
