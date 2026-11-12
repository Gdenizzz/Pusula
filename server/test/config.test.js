import test from 'node:test';
import assert from 'node:assert/strict';
import { listenConfig } from '../src/config.js';

test('local startup stays on loopback; Render listens on its assigned port', () => {
  assert.deepEqual(listenConfig({}), { host: '127.0.0.1', port: 8787 });
  assert.deepEqual(listenConfig({ RENDER: 'true', PORT: '10000' }), { host: '0.0.0.0', port: 10000 });
  assert.deepEqual(listenConfig({ HOST: '0.0.0.0', PORT: '12345' }), { host: '0.0.0.0', port: 12345 });
  assert.deepEqual(listenConfig({ RENDER: 'true', HOST: '127.0.0.1' }), { host: '127.0.0.1', port: 8787 });
});
test('invalid ports and unintended bind addresses fail before startup', () => {
  for (const PORT of ['abc', '-1', '80', '65536', '10000.5']) assert.throws(() => listenConfig({ PORT }));
  assert.throws(() => listenConfig({ HOST: 'unexpected.example' }));
});
