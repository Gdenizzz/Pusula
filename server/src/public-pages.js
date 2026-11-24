import { readFile } from 'node:fs/promises';
const files = new Map();
for (const [path, file, type] of [
  ['/assets/pusula-logo.png', 'pusula-logo.png', 'image/png'],
  ['/', 'index.html', 'text/html'], ['/privacy', 'privacy.html', 'text/html'],
  ['/delete-account', 'delete-account.html', 'text/html'], ['/assets/site.css', 'site.css', 'text/css'],
  ['/assets/delete-account.js', 'delete-account.js', 'text/javascript'], ['/firebase-config.json', 'firebase-config.json', 'application/json']
]) files.set(path, { bytes: await readFile(new URL(`../public/${file}`, import.meta.url)), type });

export function servePublicPage(req, res, path) {
  const page = files.get(path);
  if (!page || !['GET', 'HEAD'].includes(req.method)) return false;
  res.setHeader('Content-Type', page.type.startsWith('image/') ? page.type : `${page.type}; charset=utf-8`);
  res.setHeader('Content-Security-Policy', "default-src 'none'; script-src 'self'; style-src 'self'; connect-src 'self' https://identitytoolkit.googleapis.com; img-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'");
  res.setHeader('Referrer-Policy', 'no-referrer');
  res.setHeader('Permissions-Policy', 'camera=(), microphone=(), geolocation=()');
  res.end(req.method === 'HEAD' ? undefined : page.bytes);
  return true;
}
export function allowedDeletionOrigin(origin) {
  return !origin || origin === 'https://pusula-hesap-servisi.onrender.com';
}
