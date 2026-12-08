import fs from 'node:fs'; import path from 'node:path';
import validator from 'gltf-validator';
const dir = process.argv[2];
for (const f of fs.readdirSync(dir).filter(f => f.endsWith('.glb'))) {
  const r = await validator.validateBytes(new Uint8Array(fs.readFileSync(path.join(dir, f))), { maxIssues: 20 });
  const i = r.issues;
  console.log(f.padEnd(34), 'err', i.numErrors, 'warn', i.numWarnings, 'ext', (r.info.extensionsUsed || []).join(',') || '-', i.messages.filter(m => m.severity <= 1).slice(0, 3).map(m => m.code).join(' '));
}
