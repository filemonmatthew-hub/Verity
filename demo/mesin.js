const semua = r => new RegExp(r.source, "gu");
const SP = /[ \t\n\x0B\f\r]+/g;
const rapi = s => s.replace(SP, " ").replace(/^[\x00-\x20]+|[\x00-\x20]+$/g, "");
const serupa = c => { const i = c.charCodeAt(0) < 0x250 ? -1 : SERUPA.indexOf(c); return i >= 0 && i % 2 === 0 ? SERUPA[i + 1] : c; };
const bersih = s => rapi(s.normalize("NFKC").replace(/[\u200B-\u200F\u2060\uFEFF\u00AD\u0300-\u036F]/g, "").toLowerCase()).split("").map(serupa).join("");
const lipat = s => s.split("").map(c => { const k = "01345789@$!|l".indexOf(c); return k < 0 ? c : "oieastbgasiii"[k]; }).join("");
const LIPAT = new Map(); for (const k of KATA.split(" ")) LIPAT.set(lipat(k), k);
function pecah(s) {
  const b = Array(s.length + 1).fill(null); b[0] = "";
  for (let i = 1; i <= s.length; i++) for (let j = 0; j < i; j++) {
    const k = b[j] === null ? undefined : LIPAT.get(s.slice(j, i));
    if (k !== undefined) { b[i] = b[j] === "" ? k : b[j] + " " + k; break; }
  }
  return s.length < 3 ? null : b[s.length];
}
function samaran(s) {
  const h = [];
  for (const m of s.matchAll(semua(RENGGANG))) { const k = pecah(lipat(m[0].replace(/[ ._*-]/g, ""))); if (k !== null) h.push([m.index, m.index + m[0].length, k]); }
  for (const m of s.matchAll(semua(CAMPUR))) {
    const t = m[0], a = m.index, b = a + t.length;
    if (t.length < 3 || t.length > 24 || h.some(x => a < x[1] && b > x[0])) continue;
    const r = t.replace(/[._*-]/g, ""), huruf = r.replace(/[^a-z]/g, "").length;
    if (huruf < 1 || huruf * 2 < r.length - 1) continue;
    if (huruf === t.length && t.length < 5) continue;
    const k = LIPAT.get(lipat(r));
    if (k !== undefined && k !== t) h.push([a, b, k]);
  }
  return h.sort((a, b) => a[0] - b[0]);
}
function terapkan(s, g) { let o = "", p = 0; for (const [a, b, k] of g) { o += s.slice(p, a) + k; p = b; } return o + s.slice(p); }
function adaSerupa(s) {
  const az = c => c !== undefined && /[a-zA-Z]/.test(c);
  for (let i = 0; i < s.length; i++) if (serupa(s[i]) !== s[i] && (az(s[i - 1]) || az(s[i + 1]))) return true;
  return false;
}
const normal = s => rapi(s.replace(/([a-z])\1{2,}/g, "$1").replace(/[*_~"'`]+/g, "").replace(/[a-z]+/g, k => SINGKATAN.get(k) ?? k));
function nilaiTautan(teks) {
  let t = 0;
  for (const m of teks.matchAll(semua(URL_))) {
    const host = m[0].replace(/^https?:\/\//, "").replace(/[/?#].*$/, "").replace(/^.*@/, "").replace(/:.*$/, "").replace(/^www\./, "").replace(/\.+$/, "");
    t = Math.max(t, ISI_BEBAS.test(host) ? (MEREK_UTUH.test(m[0]) ? 35 : 10) : RESMI.test(host) ? 0 : GRATISAN.test(host) ? (MEREK.test(host) ? 45 : 25) : PENDEK.test(host) ? 15 : MEREK.test(host) && (host.includes("-") || TIRUAN.test(host)) ? 35 : 10);
  }
  return t;
}
const bukaSamaran = s => terapkan(s, samaran(s));
const untukModel = p => normal(bukaSamaran(bersih(p.slice(0, 4000)).replace(semua(URL_), u => {
  const n = nilaiTautan(u);
  return n === 0 ? " tautanresmi " : n >= 25 ? " tautangratisan " : n === 15 ? " tautanpendek " : " tautanlain ";
})));
function muatModel(b64) {
  const a = Uint8Array.from(atob(b64), c => c.charCodeAt(0)), d = new DataView(a.buffer);
  if (d.getUint32(0) !== 0x56524D32) throw new Error("model");
  const bit = d.getInt32(4);
  return { geser: 20 - bit, skala: d.getFloat32(8), bias: d.getFloat32(12), bobot: new Int8Array(a.buffer, 16, 1 << bit) };
}
function sidik(s) {
  let x = 0x811C9DC5 | 0;
  for (let i = 0; i < s.length; i++) x = Math.imul(x ^ s.charCodeAt(i), 0x01000193);
  x ^= x >>> 15;
  return Math.imul(x, 0x2C1B3C6D) >>> 12;
}
function peluang(m, teks) {
  const kata = teks.replace(/\d+/g, "0").replace(/[^a-z0]+/g, " ").trim().split(" "), f = new Set(), sd = x => sidik(x) >>> m.geser;
  kata.forEach((w, k) => {
    if (!w) return;
    const b = "<" + w + ">";
    f.add(sd("w" + w));
    if (k > 0) f.add(sd("d" + kata[k - 1] + " " + w));
    for (let p = 3; p <= 5; p++) for (let i = 0; i + p <= b.length; i++) f.add(sd("c" + b.slice(i, i + p)));
  });
  if (!f.size) return 0;
  let z = 0;
  for (const i of f) z += m.bobot[i];
  return 1 / (1 + Math.exp(-(z * m.skala / Math.sqrt(f.size) + m.bias)));
}
const URUT = ["DATA", "TRANSFER", "MENDESAK", "MENYAMAR", "TAUTAN", "IMING", "SAMAR", "MIRIP"];
function nilaiAturan(pesan) {
  const T = new Set(), mentah = pesan.slice(0, 4000), kecil = bersih(mentah);
  let skor = 0;
  const st = nilaiTautan(kecil), apk = NAMA_APK.test(kecil) || APK.test(kecil), polos = kecil.replace(semua(URL_), " "), sm = samaran(polos);
  const samar = sm.length > 0 || adaSerupa(mentah), t = normal(terapkan(polos, sm)), ada = r => r.test(t);
  const larangan = ada(LARANGAN), mintaData = MINTA_DATA.test(t.replace(semua(LARANGAN), " ")) || ada(KODE_NYASAR);
  const transfer = ada(TRANSFER), rekening = ada(REKENING), nyasar = ada(UANG_NYASAR), pulsa = ada(PULSA), pinjam = ada(PINJAM);
  const desak = ada(MENDESAK), ancam = ada(MENGANCAM), nomorBaru = ada(NOMOR_BARU), petugas = ada(PETUGAS), perusahaan = ada(PERUSAHAAN);
  const menang = ada(MENANG), kerja = ada(KERJA) || ada(KERJA_SOPAN), cuan = ada(CUAN), pinjol = ada(PINJOL), kontak = ada(NOMOR_HP);
  let judi = ada(JUDI);
  if (mintaData) { skor += 45; T.add("DATA"); }
  if (ada(BAGI_LAYAR)) { skor += 35; T.add("DATA"); }
  if (ada(VOTE) && (st >= 10 || ada(MASUK_AKUN))) { skor += 45; T.add("DATA"); }
  if (ada(LUAR_LAPAK)) { skor += 45; T.add("TRANSFER"); }
  if (transfer || rekening || pulsa || pinjam || nyasar) {
    skor += rekening && transfer ? 30 : 20;
    if (rekening && !transfer) skor += 5;
    if (pulsa) skor += 22;
    if (nyasar && rekening) skor += 20;
    T.add("TRANSFER");
  }
  if (desak || ancam) { skor += ancam ? 25 : 12; T.add("MENDESAK"); }
  if (ada(TAGIH)) { skor += 45; T.add("MENDESAK"); }
  if (ada(MUSIBAH) && (transfer || rekening || pinjam)) { skor += 25; T.add("MENDESAK"); }
  if (nomorBaru) { skor += 35; T.add("MENYAMAR"); }
  else if (petugas) { skor += 20; T.add("MENYAMAR"); }
  else if (perusahaan && (menang || mintaData)) { skor += 15; T.add("MENYAMAR"); }
  if (ada(PENGEMBALIAN) && (kontak || st >= 10)) { skor += 35; T.add("MENYAMAR"); }
  if (ada(TARIF)) { skor += 42; T.add("MENYAMAR"); }
  if (ada(ALAMAT_PAKET)) { skor += st >= 10 || kontak || transfer ? 38 : 15; T.add("MENYAMAR"); }
  if (samar) { skor += 20; T.add("SAMAR"); }
  if (apk) { skor += 60; T.add("TAUTAN"); }
  else if (st > 0) { skor += st; if (st >= 15) T.add("TAUTAN"); }
  if (menang) skor += 38;
  if (kerja) skor += 40;
  if (cuan) skor += 42;
  judi = judi && (st >= 10 || kontak || ada(AJAK_JUDI) || t.length < 90);
  if (judi) skor += 45;
  if (pinjol) skor += 38;
  const bansos = ada(BANSOS);
  if (bansos) skor += st >= 10 || desak ? 38 : 30;
  if (menang || bansos || kerja || cuan || judi || pinjol) { T.add("IMING"); if (kontak) skor += 12; }
  if (ancam && st >= 10 && ada(AJAKAN)) skor += 15;
  if (larangan && !mintaData && !apk && st < 15) skor -= 40;
  if (!mintaData && !menang && !nomorBaru && ada(EDUKASI) && st < 10 && !kontak && !rekening) { skor -= 60; if (skor < 40) T.clear(); }
  const khas = [...T].some(x => x !== "TRANSFER" && x !== "MENDESAK" && (x !== "TAUTAN" || apk || st > 15));
  return { skor: Math.max(0, Math.min(100, skor)), T, khas };
}
function nilai(pesan, m) {
  const { skor: aturan, T, khas } = nilaiAturan(pesan), p = peluang(m, untukModel(pesan)), kuat = khas || T.has("TRANSFER");
  let skor = aturan;
  if (p >= 0.8) skor = Math.max(skor, kuat ? 72 : 55);
  else if (p >= (T.size && !khas ? 0.6 + 0.1 : 0.6) || p >= 0.4 && khas) skor = Math.max(skor, 45);
  if (!T.size && skor >= 40) T.add("MIRIP");
  return { skor, aturan, p, tingkat: skor >= 70 ? "BAHAYA" : skor >= 40 ? "HATI_HATI" : "AMAN", tanda: URUT.filter(x => T.has(x)) };
}
