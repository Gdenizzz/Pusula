import { servePublicPage, allowedDeletionOrigin } from './public-pages.js';
import { createServer } from 'node:http';
import { ApiError } from './service.js';

async function jsonBody(req) {
  if (!String(req.headers['content-type'] || '').startsWith('application/json')) throw new ApiError(415, 'JSON istek gerekiyor.');
  let size = 0; const chunks = [];
  for await (const chunk of req) {
    size += chunk.length;
    if (size > 16_384) throw new ApiError(413, 'İstek çok büyük.');
    chunks.push(chunk);
  }
  try { return JSON.parse(Buffer.concat(chunks).toString('utf8')); }
  catch { throw new ApiError(400, 'İstek okunamadı.'); }
}
function mapped(error) {
  if (error instanceof ApiError) return error;
  if (error.code === 'auth/user-not-found') return new ApiError(404, 'Kullanıcı artık mevcut değil. Listeyi yenile.');
  if (error.code === 'auth/email-already-exists') return new ApiError(409, 'Bu e-posta başka bir hesaba ait.');
  if (error.code === 'auth/invalid-page-token') return new ApiError(400, 'Sayfa süresi doldu. Listeyi yenile.');
  return new ApiError(503, 'İşlem tamamlanamadı. Sunucu bağlantısını kontrol edip listeyi yenile.');
}
export function createHttpServer(service, camps, updates = null) {
  const server = createServer(async (req, res) => {
    res.setHeader('Content-Type', 'application/json; charset=utf-8');
    res.setHeader('Cache-Control', 'no-store');
    res.setHeader('X-Content-Type-Options', 'nosniff');
    try {
      const url = new URL(req.url, 'http://localhost');
      if (servePublicPage(req, res, url.pathname)) return;
      if (['/v1/app-update', '/download', '/downloads/pusula.apk'].includes(url.pathname)) {
        if (!updates) throw new ApiError(503, 'Güncelleme dosyası henüz hazır değil.');
        updates.handle(req, res, url.pathname); return;
      }
      if (req.headers.origin && !(req.method === 'POST' && url.pathname === '/v1/me/delete' && allowedDeletionOrigin(req.headers.origin))) throw new ApiError(403, 'Tarayıcı isteği kabul edilmiyor.');
      const token = /^Bearer (\S+)$/u.exec(req.headers.authorization || '')?.[1];
      let result;
      if (req.method === 'GET' && url.pathname === '/health') result = { ok: true, service: "pusula-account-service" };
      else if (req.method === 'GET' && url.pathname === '/v1/camps' && camps) result = camps.get(url.searchParams.get('refresh') === '1');
      else if (req.method === 'GET' && url.pathname === '/v1/admin/users') result = await service.listUsers(token, url.searchParams.get('pageToken'));
      else if (req.method === 'GET' && url.pathname === '/v1/admin/audit') result = await service.auditLog(token);
      else if (req.method === 'POST' && url.pathname === '/v1/me/sync') result = await service.syncSelf(token);
      else if (req.method === 'POST' && url.pathname === '/v1/me/delete') result = await service.deleteSelf(token, await jsonBody(req));
      else if (req.method === 'POST' && url.pathname === '/v1/me/deactivate') result = await service.deactivateSelf(token, await jsonBody(req));
      else {
        const match = /^\/v1\/admin\/users\/([^/]+)(\/status)?$/u.exec(url.pathname);
        if (!match) throw new ApiError(404, 'İşlem bulunamadı.');
        let uid;
        try { uid = decodeURIComponent(match[1]); } catch { throw new ApiError(400, 'Geçersiz kimlik.'); }
        if (['PUT', 'PATCH'].includes(req.method) && !match[2]) result = await service.updateUser(token, uid, await jsonBody(req));
        else if (req.method === 'POST' && match[2]) result = await service.setDisabled(token, uid, await jsonBody(req));
        else if (req.method === 'DELETE' && !match[2]) result = await service.deleteUser(token, uid, await jsonBody(req));
        else throw new ApiError(405, 'İstek yöntemi desteklenmiyor.');
      }
      res.end(JSON.stringify(result));
    } catch (error) {
      const safe = mapped(error);
      res.statusCode = safe.status;
      res.end(JSON.stringify({ message: safe.message }));
    }
  });
  server.requestTimeout = 30_000;
  server.headersTimeout = 10_000;
  server.maxHeadersCount = 30;
  return server;
}
