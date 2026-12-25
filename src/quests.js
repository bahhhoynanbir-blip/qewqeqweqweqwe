'use strict';
// Oyundaki günlük görevlerin (denezoclient-quests.properties) launcher'da gösterilmesi. Sadece okur.
const fs = require('fs');
const path = require('path');
const { P } = require('./paths');

const Q = [
  { name: 'Gezgin', desc: '1000 blok yürü', goal: 1000, reward: 150, unit: 'blok' },
  { name: 'Zıpzıp', desc: '100 kez zıpla', goal: 100, reward: 100, unit: '' },
  { name: 'Oyuncu', desc: '30 dakika oyna', goal: 1800, reward: 200, unit: 'sn' },
  { name: 'Tıkla', desc: '500 kez tıkla', goal: 500, reward: 100, unit: '' },
];

function parse(text) {
  const o = {};
  for (const l of text.split(/\r?\n/)) {
    if (!l || l.startsWith('#')) continue;
    const i = l.indexOf('='); if (i > 0) o[l.slice(0, i).trim()] = l.slice(i + 1).trim();
  }
  return o;
}

function today(d = new Date()) {
  const p = n => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

function get(now = new Date()) {
  let o = {};
  try { o = parse(fs.readFileSync(path.join(P.config, 'denezoclient-quests.properties'), 'utf8')); } catch { /* henüz oynanmadı */ }
  const fresh = o.date === today(now);
  return Q.map((q, i) => {
    const raw = fresh ? parseFloat(o['p' + i]) || 0 : 0;
    return { ...q, value: Math.min(q.goal, Math.floor(raw)), claimed: fresh && o['c' + i] === 'true' };
  });
}

module.exports = { get, today };
