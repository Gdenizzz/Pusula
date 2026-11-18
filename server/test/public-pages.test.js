import test from 'node:test';
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { runInNewContext } from 'node:vm';

const script = await readFile(new URL('../public/delete-account.js', import.meta.url), 'utf8');
async function submit({ badLogin = false, mismatch = false } = {}) {
  let handler; const calls = []; const result = { textContent: '' }; const button = { disabled: false };
  const form = { elements: { email: { value: 'user@example.invalid' }, password: { value: 'private-test-password' }, confirmationEmail: { value: mismatch ? 'other@example.invalid' : 'user@example.invalid' } }, reportValidity: () => true, querySelector: () => button, addEventListener: (_, fn) => { handler = fn; }, reset() { this.elements.email.value = ''; } };
  runInNewContext(script, { document: { querySelector: id => id === '#delete-form' ? form : result }, window: { confirm: () => true }, AbortSignal, fetch: async (url, options) => {
    calls.push({ url, options });
    if (url === '/firebase-config.json') return { ok: true, json: async () => ({ apiKey: 'public-key' }) };
    if (url.startsWith('https://identitytoolkit.googleapis.com/')) return { ok: !badLogin, json: async () => badLogin ? {} : { idToken: 'short-lived-token' } };
    return { ok: true, json: async () => ({ deleted: true, message: 'Silindi' }) };
  } });
  await handler({ preventDefault() {} });
  return { calls, form, result, button };
}
test('web deletion sends the password only to Firebase and clears it after success', async () => {
  const f = await submit(); assert.equal(f.calls.length, 3);
  assert.ok(f.calls[1].options.body.includes('private-test-password'));
  assert.equal(f.calls[2].options.body.includes('private-test-password'), false);
  assert.equal(f.calls[2].options.headers.Authorization, 'Bearer short-lived-token');
  assert.equal(f.form.elements.password.value, ''); assert.equal(f.button.disabled, false); assert.equal(f.result.textContent, 'Silindi');
});
test('failed web authentication clears the password and never calls the deletion endpoint', async () => {
  const f = await submit({ badLogin: true }); assert.equal(f.calls.length, 2);
  assert.equal(f.form.elements.password.value, ''); assert.equal(f.button.disabled, false);
});
test('mismatched confirmation never starts web authentication', async () => {
  const f = await submit({ mismatch: true }); assert.equal(f.calls.length, 0);
});
