const path = require('node:path');

(async () => {
  const cubingPath = path.resolve(__dirname, 'node_modules/cubing/dist/lib/cubing');
  const { randomScrambleForEvent } = await import(path.join(cubingPath, 'scramble/index.js'));
  const { setSearchDebug } = await import(path.join(cubingPath, 'search/index.js'));
  setSearchDebug({ scramblePrefetchLevel: 'none' });

  const events = ['222', '333', '333bf', '444', '444bf', '555', '555bf', '666', '777', 'pyram', 'minx', 'skewb', 'sq1', 'fto'];
  for (const event of events) {
    const start = Date.now();
    const moves = (await randomScrambleForEvent(event)).toString().replace(/\s+/g, ' ').trim();
    if (!moves) throw new Error(`${event}: empty scramble`);
    console.log(`${event} ${Date.now() - start}ms ${moves}`);
  }
})().catch((error) => { console.error(error); process.exitCode = 1; });
