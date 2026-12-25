'use strict';
const fs = require('fs');
const path = require('path');
const { P } = require('./paths');

function tail(file, max = 200 * 1024) {
  try {
    const st = fs.statSync(file);
    const fd = fs.openSync(file, 'r');
    const len = Math.min(st.size, max);
    const buf = Buffer.alloc(len);
    fs.readSync(fd, buf, 0, len, st.size - len);
    fs.closeSync(fd);
    return buf.toString('utf8');
  } catch { return ''; }
}

function newest(dir, re, sinceMs) {
  try {
    const f = fs.readdirSync(dir).filter(n => re.test(n))
      .map(n => ({ n, t: fs.statSync(path.join(dir, n)).mtimeMs }))
      .filter(x => x.t >= sinceMs).sort((a, b) => b.t - a.t)[0];
    return f ? path.join(dir, f.n) : null;
  } catch { return null; }
}

/** Metinden çökme türünü çıkarır: heap | native | unknown */
function classify(text) {
  if (/insufficient memory for the Java Runtime|Native memory allocation \(\w+\) failed|Could not reserve enough space|unable to create native thread|Out of Memory Error \(|os::commit_memory|The paging file is too small/i.test(text)) return 'native';
  if (/OutOfMemoryError: (Java heap space|GC overhead|Requested array size)/i.test(text)) return 'heap';
  return 'unknown';
}

/** sinceMs: oyunun başladığı zaman (eski raporları yok say). */
function analyze(sinceMs = 0) {
  const parts = [];
  parts.push(tail(path.join(P.game, 'logs', 'latest.log')));
  const cr = newest(path.join(P.game, 'crash-reports'), /\.txt$/i, sinceMs);
  if (cr) parts.push(tail(cr));
  const hs = newest(P.game, /^hs_err_pid.*\.log$/i, sinceMs);
  if (hs) parts.push(tail(hs, 20 * 1024));
  const kind = classify(parts.join('\n'));
  return { kind, report: cr || hs || null };
}

const MSG = {
  heap: 'Java belleği (heap) yetmedi. Sonraki açılışta oyun belleği 1 GB artırıldı.',
  native: 'Windows belleği bitti (oyunun Java belleği değil, sistem RAM/sanal bellek). Sonraki açılışta oyun belleği 1 GB azaltıldı. Arka plan uygulamalarını kapat ve Windows sanal belleğini (pagefile) "Sistem tarafından yönetilen" yap.',
  unknown: 'Çökme nedeni RAM olarak anlaşılamadı. Rapor klasörünü açıp bana gönderebilirsin.',
};

function adjustFor(kind, cur = 0) {
  const d = kind === 'heap' ? 1024 : kind === 'native' ? -1024 : 0;
  return Math.max(-2048, Math.min(4096, (Number(cur) || 0) + d));
}

module.exports = { analyze, classify, adjustFor, MSG };
