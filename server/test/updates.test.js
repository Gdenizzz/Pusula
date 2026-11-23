import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, writeFile, rm, realpath } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join, dirname, basename } from 'node:path';
import { pathToFileURL } from 'node:url';
import { createHash } from 'node:crypto';
import { loadUpdateDistribution, validateUpdateManifest } from '../src/updates.js';
import { createHttpServer } from '../src/http.js';

async function fixture(t, patch = {}) {
  const folder = await mkdtemp(join(tmpdir(), 'pusula-update-test-'));
  const root = await realpath(tmpdir());
  t.after(async () => { const target = await realpath(folder); assert.equal(dirname(target), root); assert.ok(basename(target).startsWith('pusula-update-test-')); await rm(target, { recursive: true }); });
  const bytes = Buffer.from('PK-signed-APK-fixture-0123456789');
  const manifest = { schemaVersion: 1, packageName: 'com.pusula.app', versionCode: 6, versionName: '1.0.4', minSdk: 26,
    downloadUrl: 'https://pusula-hesap-servisi.onrender.com/downloads/pusula.apk', sha256: createHash('sha256').update(bytes).digest('hex'), signingCertificateSha256: 'a'.repeat(64), sizeBytes: bytes.length,
    releaseNotes: ['İyileştirmeler'], ...patch };
  await writeFile(join(folder, 'latest.json'), JSON.stringify(manifest)); await writeFile(join(folder, 'pusula.apk'), bytes);
  return { directory: pathToFileURL(folder + '/'), bytes, manifest };
}
async function serve(t, distribution) {
  const server = createHttpServer({}, null, distribution);
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
  t.after(() => new Promise(resolve => server.close(resolve)));
  return `http://127.0.0.1:${server.address().port}`;
}
test('public metadata and complete APK have matching hashes and correct attachment headers', async t => {
  const f = await fixture(t); const base = await serve(t, await loadUpdateDistribution(f.directory));
  const metadata = await (await fetch(base + '/v1/app-update')).json(); assert.equal(metadata.versionCode, 6);
  const apk = await fetch(base + '/downloads/pusula.apk'); assert.equal(apk.status, 200);
  assert.match(apk.headers.get('content-type'), /android.package-archive/); assert.match(apk.headers.get('content-disposition'), /Pusula-1.0.4.apk/);
  assert.equal(createHash('sha256').update(Buffer.from(await apk.arrayBuffer())).digest('hex'), metadata.sha256);
  const head = await fetch(base + '/downloads/pusula.apk', { method: 'HEAD' });
  assert.equal(Number(head.headers.get('content-length')), f.bytes.length); assert.equal((await head.arrayBuffer()).byteLength, 0);
});
test('browser partial downloads resume with exact byte ranges', async t => {
  const f = await fixture(t); const base = await serve(t, await loadUpdateDistribution(f.directory));
  const partial = await fetch(base + '/downloads/pusula.apk', { headers: { Range: 'bytes=3-9' } });
  assert.equal(partial.status, 206); assert.equal(partial.headers.get('content-range'), `bytes 3-9/${f.bytes.length}`);
  assert.deepEqual(Buffer.from(await partial.arrayBuffer()), f.bytes.subarray(3, 10));
  const suffix = await fetch(base + '/downloads/pusula.apk', { headers: { Range: 'bytes=-4' } });
  assert.deepEqual(Buffer.from(await suffix.arrayBuffer()), f.bytes.subarray(-4));
});
test('invalid or multipart ranges are rejected without leaking other files', async t => {
  const f = await fixture(t); const base = await serve(t, await loadUpdateDistribution(f.directory));
  for (const range of ['bytes=999-', 'bytes=9-3', 'bytes=0-1,4-5', 'bytes=-0']) {
    const response = await fetch(base + '/downloads/pusula.apk', { headers: { Range: range } }); assert.equal(response.status, 416);
    assert.equal(response.headers.get('content-range'), `bytes */${f.bytes.length}`);
  }
});
test('conditional download recognizes the verified file hash', async t => {
  const f = await fixture(t); const base = await serve(t, await loadUpdateDistribution(f.directory));
  const response = await fetch(base + '/downloads/pusula.apk', { headers: { 'If-None-Match': `"${f.manifest.sha256}"` } });
  assert.equal(response.status, 304); assert.equal((await response.arrayBuffer()).byteLength, 0);
});
test('invalid manifests and corrupt APK bytes fail before serving a release', async t => {
  const f = await fixture(t, { sha256: 'b'.repeat(64) }); await assert.rejects(loadUpdateDistribution(f.directory), /integrity/);
  for (const patch of [{ packageName: 'other' }, { versionCode: -1 }, { downloadUrl: 'https://evil.example/app.apk' }, { signingCertificateSha256: '' }]) assert.throws(() => validateUpdateManifest({ ...f.manifest, ...patch }));
});
test('a missing update does not stop the main service', async t => {
  const base = await serve(t, null);
  assert.equal((await fetch(base + '/health')).status, 200);
  assert.equal((await fetch(base + '/v1/app-update')).status, 503);
});
test('download page escapes release notes and does not accept mutations', async t => {
  const f = await fixture(t, { releaseNotes: ['<script>alert(1)</script>'] }); const base = await serve(t, await loadUpdateDistribution(f.directory));
  const page = await fetch(base + '/download'); const text = await page.text();
  assert.equal(page.status, 200); assert.ok(text.includes('&lt;script&gt;')); assert.equal(text.includes('<script>'), false);
  assert.equal((await fetch(base + '/downloads/pusula.apk', { method: 'POST' })).status, 405);
});

test('a partial download from an older release restarts instead of mixing APK versions', async t => {
  const f = await fixture(t); const base = await serve(t, await loadUpdateDistribution(f.directory));
  const old = await fetch(base + '/downloads/pusula.apk', { headers: { Range: 'bytes=4-', 'If-Range': '"old-release-hash"' } });
  assert.equal(old.status, 200); assert.deepEqual(Buffer.from(await old.arrayBuffer()), f.bytes);
  const same = await fetch(base + '/downloads/pusula.apk', { headers: { Range: 'bytes=4-', 'If-Range': `"${f.manifest.sha256}"` } });
  assert.equal(same.status, 206); assert.deepEqual(Buffer.from(await same.arrayBuffer()), f.bytes.subarray(4));
});
