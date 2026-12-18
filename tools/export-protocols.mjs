// Exports CalmAid's reviewed offline first-aid protocols (src/engine/protocols.ts)
// to a JSON asset for the PICO port, so the content stays identical to the original app.
// Usage: node tools/export-protocols.mjs <path-to-calmaid>/src/engine/protocols.ts
// Needs Node >= 22.18 (built-in TypeScript type stripping).
import { writeFileSync } from 'node:fs';
import { pathToFileURL, fileURLToPath } from 'node:url';
import path from 'node:path';

const src = process.argv[2];
if (!src) {
  console.error('Usage: node tools/export-protocols.mjs <calmaid>/src/engine/protocols.ts');
  process.exit(1);
}
const p = await import(pathToFileURL(path.resolve(src)).href);
const out = {
  source: 'CalmAid src/engine/protocols.ts',
  startNode: p.START_NODE,
  nodes: p.NODES,
  ageOverrides: p.AGE_OVERRIDES,
};
const here = path.dirname(fileURLToPath(import.meta.url));
const dest = path.join(here, '..', 'app', 'src', 'main', 'assets', 'protocols.json');
writeFileSync(dest, JSON.stringify(out, null, 1) + '\n');
console.log(`Wrote ${Object.keys(p.NODES).length} nodes to ${dest}`);
