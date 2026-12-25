'use strict';
// Denezo kaynak paketi: bundled-pack/ klasöründen DenezoPack.zip üretir, resourcepacks'e koyar, options.txt'te açar.
const fs = require('fs');
const path = require('path');
const AdmZip = require('adm-zip');
const { P } = require('./paths');

const NAME = 'DenezoPack.zip';
const ENTRY = 'file/' + NAME;

function walk(dir, base = dir, out = []) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const f = path.join(dir, e.name);
    if (e.isDirectory()) walk(f, base, out); else out.push([f, path.relative(base, f).split(path.sep).join('/')]);
  }
  return out;
}

function build(srcDir, dest) {
  const z = new AdmZip();
  for (const [f, rel] of walk(srcDir)) z.addFile(rel, fs.readFileSync(f));
  fs.mkdirSync(path.dirname(dest), { recursive: true });
  fs.writeFileSync(dest, z.toBuffer());
}

function readPacks(lines) {
  const i = lines.findIndex(l => l.startsWith('resourcePacks:'));
  let arr = ['vanilla'];
  if (i >= 0) { try { arr = JSON.parse(lines[i].slice('resourcePacks:'.length)); } catch { /* bozuk satır: sıfırdan */ } }
  return { i, arr };
}

function setPacks(on) {
  const f = path.join(P.game, 'options.txt');
  let lines = [];
  try { lines = fs.readFileSync(f, 'utf8').split(/\r?\n/).filter(l => l.length); } catch { /* yok */ }
  const { i, arr } = readPacks(lines);
  const has = arr.includes(ENTRY);
  if (on === has) return false;
  const next = on ? [...arr, ENTRY] : arr.filter(x => x !== ENTRY);
  const line = 'resourcePacks:' + JSON.stringify(next);
  if (i >= 0) lines[i] = line; else lines.push(line);
  fs.mkdirSync(P.game, { recursive: true });
  fs.writeFileSync(f, lines.join('\n') + '\n');
  return true;
}

/** settings.autoPack !== false: kur. İlk kurulumda açar; sonra oyuncu kapatırsa tekrar açmaz. false: kaldırır. */
function apply(settings, srcDir, markOnce) {
  const dest = path.join(P.resourcepacks, NAME);
  if (settings.autoPack === false) {
    try { fs.rmSync(dest, { force: true }); } catch { /* */ }
    setPacks(false);
    return 'removed';
  }
  if (!fs.existsSync(srcDir)) return 'nosrc';
  build(srcDir, dest);
  if (!settings.packEnabledOnce) { setPacks(true); markOnce(); return 'enabled'; }
  return 'updated';
}

module.exports = { apply, build, setPacks, NAME, ENTRY };
