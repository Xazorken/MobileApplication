// Pipeline optimasi .glb: bake transform → orientasi (+Z depan) → pivot → join/simplify → tekstur.
import fs from 'node:fs';
import path from 'node:path';
import { NodeIO } from '@gltf-transform/core';
import { ALL_EXTENSIONS } from '@gltf-transform/extensions';
import { dedup, prune, weld, simplify, flatten, join, getBounds, normals } from '@gltf-transform/functions';
import { MeshoptSimplifier } from 'meshoptimizer';
import sharp from 'sharp';

// Pemakaian: node optimize.mjs <folder berisi items.json & raw/> <folder keluaran> [id]
const [base, outDir] = process.argv.slice(2);
const only = process.argv[4];
const items = JSON.parse(fs.readFileSync(path.join(base, 'items.json'), 'utf8'));
const io = new NodeIO().registerExtensions(ALL_EXTENSIONS);
const VERTEX_BUDGET = 60000;
const report = [];

function rotY(deg) {
  const r = deg * Math.PI / 180, c = Math.cos(r), s = Math.sin(r);
  return [c, 0, -s, 0, 0, 1, 0, 0, s, 0, c, 0, 0, 0, 0, 1];
}
const translate = (x, y, z) => [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, x, y, z, 1];

// Terapkan matriks 4×4 column-major ke POSITION (penuh) dan NORMAL/TANGENT (normal matrix), balik winding bila det < 0.
function bakePrimitive(p, m) {
  const a = [m[0], m[1], m[2], m[4], m[5], m[6], m[8], m[9], m[10]];
  const det = a[0] * (a[4] * a[8] - a[7] * a[5]) - a[3] * (a[1] * a[8] - a[7] * a[2]) + a[6] * (a[1] * a[5] - a[4] * a[2]);
  // inverse-transpose 3×3 (kolom-mayor) untuk normal
  const inv = [
    (a[4] * a[8] - a[5] * a[7]) / det, (a[5] * a[6] - a[3] * a[8]) / det, (a[3] * a[7] - a[4] * a[6]) / det,
    (a[2] * a[7] - a[1] * a[8]) / det, (a[0] * a[8] - a[2] * a[6]) / det, (a[1] * a[6] - a[0] * a[7]) / det,
    (a[1] * a[5] - a[2] * a[4]) / det, (a[2] * a[3] - a[0] * a[5]) / det, (a[0] * a[4] - a[1] * a[3]) / det,
  ];
  const mul3 = (c, v) => [c[0] * v[0] + c[3] * v[1] + c[6] * v[2], c[1] * v[0] + c[4] * v[1] + c[7] * v[2], c[2] * v[0] + c[5] * v[1] + c[8] * v[2]];
  const norm = (v) => { const l = Math.hypot(v[0], v[1], v[2]) || 1; return [v[0] / l, v[1] / l, v[2] / l]; };
  const pos = p.getAttribute('POSITION'); const e = [];
  for (let i = 0; i < pos.getCount(); i++) { pos.getElement(i, e); const r = mul3(a, e); pos.setElement(i, [r[0] + m[12], r[1] + m[13], r[2] + m[14]]); }
  const nor = p.getAttribute('NORMAL');
  // inv di atas = transpose dari inverse (baris/kolom ditukar), jadi dipakai sebagai matriks kolom-mayor langsung.
  if (nor) for (let i = 0; i < nor.getCount(); i++) { nor.getElement(i, e); nor.setElement(i, norm(mul3(inv, e))); }
  const tan = p.getAttribute('TANGENT');
  if (tan) for (let i = 0; i < tan.getCount(); i++) { tan.getElement(i, e); const r = norm(mul3(a, e)); tan.setElement(i, [r[0], r[1], r[2], e[3] * (det < 0 ? -1 : 1)]); }
  if (det < 0) {
    const idx = p.getIndices();
    if (idx) for (let i = 0; i + 2 < idx.getCount(); i += 3) { const x = idx.getScalar(i + 1); idx.setScalar(i + 1, idx.getScalar(i + 2)); idx.setScalar(i + 2, x); }
  }
}

const vertexCount = (root) => root.listMeshes().flatMap(m => m.listPrimitives()).reduce((n, p) => n + (p.getAttribute('POSITION')?.getCount() ?? 0), 0);

for (const it of items) {
  if (only && it.id !== only) continue;
  const doc = await io.read(path.join(base, it.src));
  const root = doc.getRoot();
  const scene = root.listScenes()[0];
  const before = vertexCount(root);
  // Dataset IKEA menyertakan semua perangkat keras perakitan (sekrup, pasak, rel laci) yang
  // tersembunyi di dalam panel saat produk terpasang. Hapus bagian bernomor artikel ≤ 14 cm & rel laci.
  const removed = [];
  if (it.dropHardware) {
    for (const n of root.listNodes()) {
      if (!n.getMesh()) continue;
      const bb = getBounds(n); const maxDim = Math.max(...[0, 1, 2].map(i => bb.max[i] - bb.min[i]));
      if ((/^\d{5,6}_\d+$/.test(n.getName()) && maxDim <= 0.14) || /^Drawer_slide/i.test(n.getName())) { removed.push(n.getName()); n.setMesh(null); }
    }
  }
  await doc.transform(prune(), flatten());
  // Bake transform dunia ke geometri; tiap node mendapat salinan accessor sendiri (aman untuk mesh bersama).
  for (const node of root.listNodes()) {
    const mesh = node.getMesh(); if (!mesh) continue;
    const M = node.getWorldMatrix();
    const nm = doc.createMesh(mesh.getName());
    for (const p of mesh.listPrimitives()) {
      const np = p.clone();
      for (const sem of np.listSemantics()) np.setAttribute(sem, np.getAttribute(sem).clone());
      for (const t of np.listTargets()) np.removeTarget(t);
      if (np.getIndices()) np.setIndices(np.getIndices().clone());
      bakePrimitive(np, M);
      nm.addPrimitive(np);
    }
    node.setMesh(nm).setMatrix([1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]);
  }
  for (const n of root.listNodes()) if (!n.getMesh()) { for (const c of n.listChildren()) n.removeChild(c); }
  await doc.transform(prune());
  const prims = () => root.listMeshes().flatMap(m => m.listPrimitives());
  if (it.rotY) for (const p of prims()) bakePrimitive(p, rotY(it.rotY));
  let b = getBounds(scene);
  // Lantai: tengah-bawah di origin. Dinding: tengah X/Y, sisi belakang di Z = 0.
  const t = it.wall
    ? [-(b.min[0] + b.max[0]) / 2, -(b.min[1] + b.max[1]) / 2, -b.min[2]]
    : [-(b.min[0] + b.max[0]) / 2, -b.min[1], -(b.min[2] + b.max[2]) / 2];
  for (const p of prims()) bakePrimitive(p, translate(...t));
  await doc.transform(weld(), join({ keepNamed: false }));
  if (vertexCount(root) > VERTEX_BUDGET) {
    await MeshoptSimplifier.ready;
    for (const err of [0.0005, 0.001, 0.002, 0.004]) {
      await doc.transform(simplify({ simplifier: MeshoptSimplifier, ratio: 0, error: err }));
      if (vertexCount(root) <= VERTEX_BUDGET) break;
    }
    // Normal per-sudut (hard edge CAD) mengunci simplifikasi: buang normal primitif besar,
    // gabungkan verteks, sederhanakan, lalu buat ulang normalnya.
    if (vertexCount(root) > VERTEX_BUDGET) {
      for (const p of prims()) if (p.getAttribute('POSITION').getCount() > 20000) p.setAttribute('NORMAL', null);
      await doc.transform(weld(), simplify({ simplifier: MeshoptSimplifier, ratio: 0, error: 0.002 }), normals({ overwrite: false }));
      it.regeneratedNormals = true;
    }
  }
  // Tekstur: perkecil ke maxTex, JPEG kecuali baseColor dari material ber-alpha.
  const alphaTex = new Set(root.listMaterials().filter(m => m.getAlphaMode() !== 'OPAQUE').map(m => m.getBaseColorTexture()).filter(Boolean));
  const normalTex = new Set(root.listMaterials().map(m => m.getNormalTexture()).filter(Boolean));
  for (const tex of root.listTextures()) {
    const img = tex.getImage();
    if (!img) continue;
    let pipe = sharp(Buffer.from(img)).resize(it.maxTex, it.maxTex, { fit: 'inside', withoutEnlargement: true });
    const keepPng = alphaTex.has(tex);
    const out = keepPng ? await pipe.png({ compressionLevel: 9 }).toBuffer()
                        : await pipe.jpeg({ quality: normalTex.has(tex) ? 92 : 85, mozjpeg: true }).toBuffer();
    tex.setImage(new Uint8Array(out)).setMimeType(keepPng ? 'image/png' : 'image/jpeg').setURI('');
  }
  await doc.transform(prune(), dedup());
  b = getBounds(scene);
  const dims = [b.max[0] - b.min[0], b.max[2] - b.min[2], b.max[1] - b.min[1]].map(v => +(v * 100).toFixed(1));
  // Warna representatif: rata-rata tekstur baseColor × faktor, ditimbang luas permukaan.
  let acc = [0, 0, 0], wsum = 0;
  for (const mesh of root.listMeshes()) for (const p of mesh.listPrimitives()) {
    const pos = p.getAttribute('POSITION'), idx = p.getIndices(), mat = p.getMaterial();
    if (!pos || !mat) continue;
    let area = 0; const a = [], c = [], d = [];
    const n = idx ? idx.getCount() : pos.getCount();
    for (let i = 0; i + 2 < n; i += 3) {
      pos.getElement(idx ? idx.getScalar(i) : i, a); pos.getElement(idx ? idx.getScalar(i + 1) : i + 1, c); pos.getElement(idx ? idx.getScalar(i + 2) : i + 2, d);
      const u = [c[0]-a[0], c[1]-a[1], c[2]-a[2]], v = [d[0]-a[0], d[1]-a[1], d[2]-a[2]];
      area += 0.5 * Math.hypot(u[1]*v[2]-u[2]*v[1], u[2]*v[0]-u[0]*v[2], u[0]*v[1]-u[1]*v[0]);
    }
    let col = mat.getBaseColorFactor().slice(0, 3);
    const tex = mat.getBaseColorTexture();
    if (tex?.getImage()) {
      const { data } = await sharp(Buffer.from(tex.getImage())).removeAlpha().resize(64, 64, { fit: 'fill' }).raw().toBuffer({ resolveWithObject: true });
      let s = [0, 0, 0], k = 0;
      for (let i = 0; i < data.length; i += 3) { if (data[i] + data[i+1] + data[i+2] < 24) continue; s[0] += data[i]; s[1] += data[i+1]; s[2] += data[i+2]; k++; }
      if (k) col = col.map((f, j) => f * s[j] / k / 255);
    }
    for (let j = 0; j < 3; j++) acc[j] += col[j] * area; wsum += area;
  }
  const hex = '#' + acc.map(v => Math.round(Math.min(1, v / (wsum || 1)) * 255).toString(16).padStart(2, '0')).join('').toUpperCase();
  const buf = await io.writeBinary(doc);
  fs.writeFileSync(path.join(outDir, it.out), buf);
  const diffs = it.official.map((o, i) => o == null ? null : +(Math.abs(dims[i] - o) / o * 100).toFixed(1));
  const r = { id: it.id, out: it.out, removedParts: removed.length, regeneratedNormals: !!it.regeneratedNormals, bytes: buf.length, verticesBefore: before, vertices: vertexCount(root),
              textures: root.listTextures().map(t => `${t.getMimeType().split('/')[1]}:${t.getSize()?.join('x')}`),
              modelCm: dims, officialCm: it.official, diffPct: diffs, colorHex: hex,
              pivot: [b.min[0] + b.max[0], b.min[1], b.min[2] + b.max[2]].map(v => +v.toFixed(4)) };
  report.push(r);
  console.log(`${it.out.padEnd(34)} ${(buf.length / 1e6).toFixed(2)} MB  v ${before}→${r.vertices} buang ${removed.length}  model ${dims.join('×')} resmi ${it.official.join('×')} selisih% ${diffs.join('/')}  ${hex}  ${r.textures.join(' ')}`);
}
fs.writeFileSync(path.join(base, only ? `report_${only}.json` : 'report.json'), JSON.stringify(report, null, 1));
