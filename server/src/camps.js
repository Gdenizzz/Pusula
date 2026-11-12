// Public camp data has one upstream: OpenStreetMap through Overpass.
// The bootstrap is a previously successful response from that same upstream.
export const CAMP_SOURCE = 'https://maps.mail.ru/osm/tools/overpass/api/interpreter';
export const CAMP_QUERY = '[out:json][timeout:15];area["ISO3166-1"="TR"]["admin_level"="2"]->.tr;(nwr(area.tr)["tourism"~"^(camp_site|caravan_site)$"]["name"];nwr(area.tr)["tourism"~"^(camp_site|caravan_site)$"]["name:tr"];);out center tags;';
const MAX_BYTES = 4 * 1024 * 1024;
const TTL = 6 * 60 * 60 * 1000;
const COOLDOWN = 10 * 60 * 1000;

export function validCampResponse(value) {
  if (!value || value.remark || !Array.isArray(value.elements) || !value.elements.length || value.elements.length > 20_000) return false;
  return value.elements.every(row => {
    const center = row.type === 'node' ? row : row.center;
    return ['node', 'way', 'relation'].includes(row.type) && Number.isSafeInteger(row.id) && row.id > 0 &&
      center && Number.isFinite(center.lat) && Number.isFinite(center.lon) && Math.abs(center.lat) <= 90 && Math.abs(center.lon) <= 180 &&
      ['camp_site', 'caravan_site'].includes(row.tags?.tourism) && Boolean((row.tags?.['name:tr'] || row.tags?.name || '').trim());
  });
}

export async function fetchCamps() {
  const response = await fetch(`${CAMP_SOURCE}?${new URLSearchParams({ data: CAMP_QUERY })}`, {
    headers: { 'User-Agent': 'Pusula/0.1 (+https://github.com/Gdenizzz/Pusula)', Accept: 'application/json' },
    signal: AbortSignal.timeout(20_000), redirect: 'error'
  });
  if (!response.ok) throw Error(`Overpass HTTP ${response.status}`);
  const chunks = []; let size = 0;
  for await (const chunk of response.body) {
    size += chunk.length;
    if (size > MAX_BYTES) throw Error('Overpass response too large');
    chunks.push(chunk);
  }
  const data = JSON.parse(Buffer.concat(chunks).toString('utf8'));
  if (!validCampResponse(data)) throw Error('Incomplete Overpass response');
  return data;
}

export function createCampFeed({ seed, fetchUpstream = fetchCamps, now = Date.now }) {
  if (seed.source !== CAMP_SOURCE || !validCampResponse(seed.response) || !Number.isFinite(seed.fetchedAt) || seed.fetchedAt <= 0 || seed.fetchedAt > now() + 60_000) throw Error('Invalid camp bootstrap');
  let current = seed; let pending = null; let lastAttempt = -Infinity; let attempted = false; let failed = false;
  function refresh() {
    if (pending || (attempted && now() - lastAttempt < COOLDOWN)) return;
    lastAttempt = now(); attempted = true;
    pending = Promise.resolve().then(fetchUpstream).then(response => {
      if (!validCampResponse(response)) throw Error('Incomplete Overpass response');
      current = { response, source: CAMP_SOURCE, fetchedAt: now() }; failed = false;
    }).catch(() => { failed = true; }).finally(() => { pending = null; });
  }
  return {
    get(force = false) {
      if (!attempted || force || now() - current.fetchedAt >= TTL) refresh();
      return { ...current.response, pusula: { source: 'OpenStreetMap / Overpass', fetchedAt: current.fetchedAt,
        stale: failed || now() - current.fetchedAt >= TTL, refreshing: pending !== null } };
    },
    async settled() { await pending; }
  };
}
