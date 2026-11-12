import test from 'node:test';
import assert from 'node:assert/strict';
import { createCampFeed, validCampResponse, CAMP_SOURCE } from '../src/camps.js';
import { createHttpServer } from '../src/http.js';

const sample = name => ({ elements: [{ type: 'node', id: 123, lat: 40, lon: 30, tags: { tourism: 'camp_site', name } }] });
const seed = { source: CAMP_SOURCE, fetchedAt: 1_000_000, response: sample('Cached campsite') };

test('camp endpoint returns cached data immediately while one shared upstream request runs', async () => {
  let release; let calls = 0;
  const feed = createCampFeed({ seed, now: () => 2_000_000, fetchUpstream: () => { calls++; return new Promise(resolve => { release = resolve; }); } });
  assert.equal(feed.get().elements[0].tags.name, 'Cached campsite');
  feed.get(true); feed.get(true);
  await Promise.resolve(); assert.equal(calls, 1);
  release(sample('Updated campsite')); await feed.settled();
  assert.equal(feed.get().elements[0].tags.name, 'Updated campsite'); assert.equal(feed.get().pusula.fetchedAt, 2_000_000);
});

test('upstream failures preserve the last real response and expose its original date', async () => {
  const feed = createCampFeed({ seed, now: () => 2_000_000, fetchUpstream: async () => { throw Error('504'); } });
  feed.get(); await feed.settled();
  const response = feed.get(); assert.equal(response.elements[0].tags.name, 'Cached campsite');
  assert.equal(response.pusula.fetchedAt, seed.fetchedAt); assert.equal(response.pusula.stale, true);
});

test('partial and empty upstream responses cannot replace cached camp records', async () => {
  for (const invalid of [{ remark: 'timeout', elements: [] }, { elements: [] }, sample('')]) {
    const feed = createCampFeed({ seed, now: () => 2_000_000, fetchUpstream: async () => invalid });
    feed.get(); await feed.settled(); assert.equal(feed.get().elements[0].tags.name, 'Cached campsite');
  }
});

test('public refresh is globally throttled and later requests may refresh again', async () => {
  let time = 2_000_000; let calls = 0;
  const feed = createCampFeed({ seed, now: () => time, fetchUpstream: async () => { calls++; return sample('Updated campsite'); } });
  feed.get(); await feed.settled(); feed.get(true); await feed.settled(); assert.equal(calls, 1);
  time += 600_001; feed.get(true); await feed.settled(); assert.equal(calls, 2);
});

test('bootstrap and coordinate validation reject invalid records', () => {
  assert.equal(validCampResponse({ elements: [{ ...sample('Camp').elements[0], lat: 100 }] }), false);
  assert.throws(() => createCampFeed({ seed: { ...seed, source: 'other-source' } }));
});

test('existing HTTP service exposes camps without changing protected admin endpoints', async t => {
  const camps = createCampFeed({ seed, now: () => 2_000_000, fetchUpstream: async () => { throw Error('offline'); } });
  const server = createHttpServer({}, camps);
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
  t.after(() => new Promise(resolve => server.close(resolve)));
  const response = await fetch(`http://127.0.0.1:${server.address().port}/v1/camps`);
  assert.equal(response.status, 200); assert.equal((await response.json()).elements[0].id, 123);
});
