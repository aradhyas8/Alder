import { cp, mkdir, rm } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const site = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(site, '..');
const dist = path.join(site, 'dist');

await rm(dist, { recursive: true, force: true });
await mkdir(dist, { recursive: true });

for (const name of ['index.html', 'styles.css', 'tokens.css', 'home.js', 'assets']) {
  await cp(path.join(site, name), path.join(dist, name), { recursive: true });
}
const shared = [
  ['branding/house-lights/alder_mark.svg', 'alder-mark.svg'],
  ['app/src/main/assets/fonts/INTER_LICENSE.txt', 'INTER_LICENSE.txt'],
  ['app/src/main/assets/fonts/INSTRUMENT_SERIF_LICENSE.txt', 'INSTRUMENT_SERIF_LICENSE.txt'],
];
for (const [source, target] of shared) {
  await cp(path.join(root, source), path.join(dist, 'assets', target));
}

console.log(`Built ${dist}`);
