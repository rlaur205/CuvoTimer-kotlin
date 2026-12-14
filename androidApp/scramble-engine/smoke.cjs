const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const crypto = require('node:crypto');
const assets = path.resolve(__dirname, '../src/main/assets/scramble-engine');
global.window = global;
let resolveResult;
global.CuvoEngine = {
  listo() {},
  enteroAleatorio() { return crypto.randomBytes(4).readUInt32LE(); },
  resultado(id, moves, error) { resolveResult({ id, moves, error }); },
};
global.__enteroAleatorio = () => CuvoEngine.enteroAleatorio();
global.__relojMonotono = () => performance.now();
vm.runInThisContext(fs.readFileSync(path.join(assets, 'fto.js'), 'utf8'));
vm.runInThisContext(fs.readFileSync(path.join(assets, 'engine.js'), 'utf8'));
(async () => {
  const events = ['222', '333', '333bf', '444', '444bf', '555', '555bf', '666', '777', 'pyram', 'minx', 'skewb', 'sq1', 'fto'];
  for (const [id, event] of events.entries()) {
    const start = Date.now();
    const result = new Promise((resolve) => { resolveResult = resolve; });
    await generarScramble(id, event);
    const { moves, error } = await result;
    if (error || !moves.trim()) throw new Error(`${event}: ${error || 'empty scramble'}`);
    console.log(`${event} ${Date.now() - start}ms ${moves}`);
  }
})().catch((error) => { console.error(error); process.exitCode = 1; });
