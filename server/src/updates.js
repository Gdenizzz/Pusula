import { readFile, stat } from 'node:fs/promises';
import { createHash } from 'node:crypto';
import { ApiError } from './service.js';

const origin = 'https://pusula-hesap-servisi.onrender.com';
export function validateUpdateManifest(value) {
  if (!value || value.schemaVersion !== 1 || value.packageName !== 'com.pusula.app' ||
      !Number.isSafeInteger(value.versionCode) || value.versionCode <= 0 ||
      typeof value.versionName !== 'string' || !/^[A-Za-z0-9.-]{1,32}$/u.test(value.versionName) ||
      !Number.isInteger(value.minSdk) || value.minSdk < 26 || value.minSdk > 100 ||
      value.downloadUrl !== `${origin}/downloads/pusula.apk` ||
      !/^[a-f0-9]{64}$/u.test(value.sha256 || '') || !/^[a-f0-9]{64}$/u.test(value.signingCertificateSha256 || '') ||
      !Number.isSafeInteger(value.sizeBytes) || value.sizeBytes <= 0 || value.sizeBytes > 134217728 ||
      !Array.isArray(value.releaseNotes) || value.releaseNotes.length > 6 || value.releaseNotes.some(n => typeof n !== 'string' || n.length > 240)) {
    throw Error('Invalid update manifest.');
  }
  return value;
}
const escape = value => String(value).replace(/[&<>"']/gu, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);

export async function loadUpdateDistribution(directory = new URL('../releases/', import.meta.url)) {
  const manifest = validateUpdateManifest(JSON.parse(await readFile(new URL('latest.json', directory), 'utf8')));
  const path = new URL('pusula.apk', directory);
  if ((await stat(path)).size !== manifest.sizeBytes) throw Error('APK length mismatch.');
  // Keep exactly these verified bytes throughout this process, including range downloads.
  const bytes = await readFile(path);
  if (createHash('sha256').update(bytes).digest('hex') !== manifest.sha256) throw Error('APK integrity mismatch.');
  const tag = `"${manifest.sha256}"`;
  return {
    manifest,
    handle(req, res, pathname) {
      if (!['GET', 'HEAD'].includes(req.method)) throw new ApiError(405, 'Yalnızca indirme destekleniyor.');
      res.setHeader('X-Content-Type-Options', 'nosniff');
      res.setHeader('Cache-Control', 'no-store');
      if (pathname === '/v1/app-update') {
        res.setHeader('Content-Type', 'application/json; charset=utf-8');
        res.end(req.method === 'HEAD' ? undefined : JSON.stringify(manifest)); return;
      }
      if (pathname === '/download') {
        res.setHeader('Content-Type', 'text/html; charset=utf-8');
        res.setHeader('Content-Security-Policy', "default-src 'none'; style-src 'self'; frame-ancestors 'none'; base-uri 'none'");
        res.setHeader('Referrer-Policy', 'no-referrer');
        const html = `<!doctype html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Pusula indir</title><link rel="stylesheet" href="/assets/site.css"></head><body><header><a href="/">Pusula</a></header><main><h1>Pusula ${escape(manifest.versionName)}</h1><p>Android uygulaması · Android ${manifest.minSdk === 26 ? '8.0' : 'API '+manifest.minSdk} ve üzeri.</p><a class="button" href="/downloads/pusula.apk">APK dosyasını indir</a><h2>Bu sürümde</h2><ul>${manifest.releaseNotes.map(n => `<li>${escape(n)}</li>`).join('')}</ul><p>Dosyayı açınca Android kurulum onayı ister. Aynı imzalı eski Pusula sürümünün üzerine güncelleme yapılır; uygulamayı silmen gerekmez. İmza uyuşmazlığı hatası alırsan mevcut uygulamayı silmeden destekle iletişime geç.</p><p>Play Store için hazırlanan paket ayrı olarak mağazanın güncelleme yöntemini kullanır. Bu bağlantı APK ile kurulan sürüm içindir.</p><p>Dosya: ${(manifest.sizeBytes/1048576).toFixed(1)} MB. SHA-256:</p><p class="filehash">${manifest.sha256}</p><p><a href="/privacy">Gizlilik</a> · <a href="/delete-account">Hesap silme</a></p></main></body></html>`;
        res.end(req.method === 'HEAD' ? undefined : html); return;
      }
      if (pathname !== '/downloads/pusula.apk') throw new ApiError(404, 'İndirme bulunamadı.');
      res.setHeader('Content-Type', 'application/vnd.android.package-archive');
      res.setHeader('Content-Disposition', `attachment; filename="Pusula-${manifest.versionName}.apk"`);
      res.setHeader('Accept-Ranges', 'bytes'); res.setHeader('ETag', tag);
      if (req.headers['if-none-match'] === tag && !req.headers.range) { res.statusCode = 304; res.end(); return; }
      let start = 0; let end = bytes.length - 1;
      if (req.headers.range && (!req.headers['if-range'] || req.headers['if-range'] === tag)) {
        const range = /^bytes=(\d*)-(\d*)$/u.exec(req.headers.range);
        if (range && (range[1] || range[2])) {
          start = range[1] ? Number(range[1]) : Math.max(0, bytes.length - Number(range[2]));
          end = range[1] && range[2] ? Math.min(Number(range[2]), bytes.length - 1) : bytes.length - 1;
        } else start = bytes.length;
        if (!Number.isSafeInteger(start) || !Number.isSafeInteger(end) || start < 0 || start >= bytes.length || end < start) {
          res.statusCode = 416; res.setHeader('Content-Range', `bytes */${bytes.length}`); res.end(); return;
        }
        res.statusCode = 206; res.setHeader('Content-Range', `bytes ${start}-${end}/${bytes.length}`);
      }
      res.setHeader('Content-Length', end - start + 1);
      res.end(req.method === 'HEAD' ? undefined : bytes.subarray(start, end + 1));
    }
  };
}
