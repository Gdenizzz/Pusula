import { createService } from './service.js';
import { createHttpServer } from './http.js';
import { firebaseDependencies } from './firebase.js';

import { listenConfig } from './config.js';

const { port, host } = listenConfig();
const dependencies = firebaseDependencies();
// Fail before listening when credentials cannot reach the intended Firebase project.
await dependencies.auth.listUsers(1);
const server = createHttpServer(createService(dependencies));
server.listen(port, host, () => console.log(`Pusula hesap servisi: http://${host}:${port}`));
for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => server.close(() => process.exit(0)));
