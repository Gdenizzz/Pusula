import { Timestamp, GeoPoint } from 'firebase-admin/firestore';

export function encodeValue(value) {
  if (value === null) return { type: 'null' };
  if (typeof value === 'string' || typeof value === 'boolean') return { type: typeof value, value };
  if (typeof value === 'bigint') return { type: 'integer', value: value.toString() };
  if (typeof value === 'number') {
    if (Number.isInteger(value)) {
      if (!Number.isSafeInteger(value)) throw new Error('Unsafe integer would lose precision.');
      return { type: 'integer', value: String(value) };
    }
    return { type: 'double', value: Number.isFinite(value) ? value : String(value) };
  }
  if (value instanceof Timestamp) return { type: 'timestamp', seconds: value.seconds, nanoseconds: value.nanoseconds };
  if (value instanceof Date) return encodeValue(Timestamp.fromDate(value));
  if (value instanceof GeoPoint) return { type: 'geopoint', latitude: value.latitude, longitude: value.longitude };
  if (Buffer.isBuffer(value) || value instanceof Uint8Array) return { type: 'bytes', value: Buffer.from(value).toString('base64') };
  if (Array.isArray(value)) return { type: 'array', values: value.map(encodeValue) };
  if (typeof value?.path === 'string' && value.firestore && typeof value.get === 'function') return { type: 'reference', path: value.path };
  if (typeof value === 'object') return { type: 'map', fields: Object.fromEntries(Object.entries(value).map(([key, field]) => [key, encodeValue(field)])) };
  throw new Error('Unsupported Firestore value.');
}

export function decodeValue(node, db) {
  switch (node.type) {
    case 'null': return null;
    case 'string': case 'boolean': return node.value;
    case 'integer': {
      const n = BigInt(node.value);
      return n >= BigInt(Number.MIN_SAFE_INTEGER) && n <= BigInt(Number.MAX_SAFE_INTEGER) ? Number(n) : n;
    }
    case 'double': return Number(node.value);
    case 'timestamp': return new Timestamp(node.seconds, node.nanoseconds);
    case 'geopoint': return new GeoPoint(node.latitude, node.longitude);
    case 'bytes': return Buffer.from(node.value, 'base64');
    case 'reference': return db.doc(node.path);
    case 'array': return node.values.map(value => decodeValue(value, db));
    case 'map': return Object.fromEntries(Object.entries(node.fields).map(([key, value]) => [key, decodeValue(value, db)]));
    default: throw new Error('Unknown backup value type.');
  }
}

export function anonymizeBackup(backup, accounts) {
  const ids = new Set(accounts.map(a => a.uid));
  const uidFields = new Set(['uid', 'ownerUid', 'actorUid', 'targetUid', 'userId']);
  function collect(node, key) {
    if (uidFields.has(key) && node.type === 'string' && node.value) ids.add(node.value);
    if (node.type === 'map') Object.entries(node.fields).forEach(([k, v]) => collect(v, k));
    if (node.type === 'array') node.values.forEach(v => collect(v, key));
  }
  for (const doc of backup.documents) {
    const parts = doc.path.split('/');
    if (['users', 'admins'].includes(parts[0])) ids.add(parts[1]);
    collect(doc.data, '');
  }
  const aliases = new Map([...ids].sort().map((uid, i) => [uid, `demo-user-${String(i + 1).padStart(3, '0')}`]));
  const path = source => source.split('/').map(part => aliases.get(part) || part).join('/');
  function clean(node, key = '', trail = []) {
    if (node.type === 'map') return { type: 'map', fields: Object.fromEntries(Object.entries(node.fields).map(([k, v]) => [k, clean(v, k, [...trail, k])])) };
    if (node.type === 'array') return { type: 'array', values: node.values.map(v => clean(v, key, trail)) };
    if (node.type === 'reference') return { ...node, path: path(node.path) };
    if (node.type !== 'string') return node;
    if (uidFields.has(key)) return { ...node, value: aliases.get(node.value) || 'demo-user-unknown' };
    if (key.toLowerCase().includes('email')) return { ...node, value: 'ornek@example.invalid' };
    if (trail.includes('items') && ['name', 'productId'].includes(key)) return node;
    if (['status', 'action', 'result'].includes(key) && /^[a-zA-Z_-]{1,40}$/.test(node.value)) return node;
    if (['name', 'displayName', 'customerName'].includes(key)) return { ...node, value: 'Örnek Kullanıcı' };
    if (!node.value) return node;
    return { ...node, value: 'Paylaşım yedeğinde anonimleştirildi.' };
  }
  return {
    backup: { ...backup, anonymized: true, documents: backup.documents.map(doc => ({ path: path(doc.path), data: doc.path.startsWith('products/') ? doc.data : clean(doc.data) })) },
    accounts: accounts.map(a => ({ uid: aliases.get(a.uid), email: `${aliases.get(a.uid)}@example.invalid`, displayName: 'Örnek Kullanıcı', emailVerified: false, disabled: true }))
  };
}

export async function restoreDocuments(backup, db) {
  if (backup.format !== 'pusula-firestore-json' || backup.version !== 1 || !Array.isArray(backup.documents)) throw new Error('Unsupported backup format.');
  const seen = new Set();
  for (const doc of backup.documents) {
    if (!doc.path || doc.path.split('/').length % 2 || seen.has(doc.path) || doc.data?.type !== 'map') throw new Error('Invalid or duplicate document path.');
    seen.add(doc.path);
  }
  for (let i = 0; i < backup.documents.length; i += 400) {
    const batch = db.batch();
    for (const doc of backup.documents.slice(i, i + 400)) batch.set(db.doc(doc.path), decodeValue(doc.data, db));
    await batch.commit();
  }
  return seen.size;
}
