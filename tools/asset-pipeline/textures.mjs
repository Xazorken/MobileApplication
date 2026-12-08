// Tekstur keramik dari foto SAMPEL MILIK SENDIRI (atau foto resmi dengan izin tertulis merek/toko).
// Bukan untuk foto unduhan situs produsen tanpa izin, dan bukan untuk tekstur generik/AI.
//
//   node textures.mjs <foto.jpg> <SKU> --crop x,y,w,h [--grey x,y,w,h]
//
// --crop : kotak keping keramik di foto (piksel), tepi keping tanpa nat. Foto diambil tegak lurus.
// --grey : (opsional) kotak kartu abu-abu netral 18% di foto yang sama → koreksi white balance.
// Hasil  : app/src/main/assets/textures/<SKU>.jpg (sisi terpanjang ≤ 1024 px, sRGB). Aplikasi
//          menggambar satu foto per keping sesuai ukuran resmi + nat (TileTextureFactory).
import sharp from 'sharp';
import { mkdirSync } from 'node:fs';
import { join } from 'node:path';

const [input, sku, ...rest] = process.argv.slice(2);
const opt = (name) => {
  const i = rest.indexOf(name);
  return i >= 0 ? rest[i + 1].split(',').map(Number) : null;
};
const crop = opt('--crop');
const grey = opt('--grey');
if (!input || !sku || !crop || crop.length !== 4) {
  console.error('Pakai: node textures.mjs <foto.jpg> <SKU> --crop x,y,w,h [--grey x,y,w,h]');
  process.exit(1);
}

const base = sharp(input).rotate(); // hormati orientasi EXIF
let gains = [1, 1, 1];
if (grey) {
  const [x, y, w, h] = grey;
  const { channels } = await base.clone().extract({ left: x, top: y, width: w, height: h }).stats();
  const means = channels.slice(0, 3).map((c) => c.mean);
  const avg = (means[0] + means[1] + means[2]) / 3;
  gains = means.map((m) => avg / m);
  console.log('White balance gain R,G,B =', gains.map((g) => g.toFixed(3)).join(', '));
}

const [x, y, w, h] = crop;
const outDir = join('..', '..', 'app', 'src', 'main', 'assets', 'textures');
mkdirSync(outDir, { recursive: true });
const out = join(outDir, `${sku}.jpg`);
await base
  .extract({ left: x, top: y, width: w, height: h })
  .recomb([[gains[0], 0, 0], [0, gains[1], 0], [0, 0, gains[2]]])
  .resize({ width: 1024, height: 1024, fit: 'inside', withoutEnlargement: true })
  .toColourspace('srgb')
  .jpeg({ quality: 88, mozjpeg: true })
  .toFile(out);

console.log(`Tersimpan: ${out}`);
console.log(`SurfaceSeedData: textureAsset = "textures/${sku}.jpg", assetSource = sumber foto Anda (catat izin/foto sendiri).`);
