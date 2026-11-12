export function listenConfig(env = process.env) {
  const port = Number(env.PORT || 8787);
  if (!Number.isInteger(port) || port < 1024 || port > 65535) throw new Error('Invalid PORT.');
  const host = env.HOST || (env.RENDER === 'true' ? '0.0.0.0' : '127.0.0.1');
  if (!['127.0.0.1', '0.0.0.0'].includes(host)) throw new Error('Invalid HOST.');
  return { port, host };
}
