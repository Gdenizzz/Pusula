import { loadUpdateDistribution } from './updates.js';
import { readFile } from 'node:fs/promises';
import { createCampFeed } from './camps.js';
import { createService } from './service.js';
import { createHttpServer } from './http.js';
import { firebaseDependencies } from './firebase.js';

import { listenConfig } from './config.js';

const { port, host } = listenConfig();
const dependencies = firebaseDependencies();
// Fail before listening when credentials cannot reach the intended Firebase project.
await dependencies.auth.listUsers(1);
const seed = JSON.parse(await readFile(new URL('../data/camps-cache.json', import.meta.url), 'utf8'));
const service = createService(dependencies);
const updates = await loadUpdateDistribution().catch(() => {
  console.warn('Güncelleme dosyası doğrulanamadı; diğer servisler çalışmaya devam ediyor.');
  return null;
});
const server = createHttpServer(service, createCampFeed({ seed }), updates);
const maintenance = setInterval(() => service.maintainDeletions().catch(() => console.warn("Hesap silme bakımı yeniden denenecek.")), 60 * 60 * 1000);
maintenance.unref();
void service.maintainDeletions().catch(() => console.warn("Hesap silme bakımı yeniden denenecek."));
server.listen(port, host, () => console.log(`Pusula hesap servisi: http://${host}:${port}`));
for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => server.close(() => process.exit(0)));
