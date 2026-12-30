"""Menggabungkan semua sumber menjadi data latih. Jalankan dari folder kerja yang berisi SUMBER/ (unduhan), HASIL/, UJI/ (data ujian terkunci), dan PENGGUNA/ (CSV hasil ekspor aplikasi, boleh kosong).
Data ujian dikunci lebih dulu: apa pun yang mirip dengannya dibuang dari data latih."""
import csv, glob, json, os, random, re, collections, sys, hashlib, zipfile
import xml.etree.ElementTree as ET
csv.field_size_limit(10**8)
REPO = os.environ.get('REPO') or os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
R = 'SUMBER/'; B = lambda t: ' '.join(str(t).split())
K = lambda t: re.sub(r'\W|\d|_', '', t.lower())
def sh(t):
    k = K(t); return {k[i:i+5] for i in range(max(1, len(k)-4))}
def rd(p): return list(csv.DictReader(open(p, encoding='utf-8-sig', errors='replace')))
def tsv(p): return [(l.split('\t', 1)[1].rstrip('\n'), int(l[0] == '1')) for l in open(p, encoding='utf8') if '\t' in l and l[0] in '012']
rnd = random.Random(20261230)
def contoh(L, n): L = list(L); rnd.shuffle(L); return L[:n]

# ---------- data ujian
uji = {'sms_lama': tsv('HASIL/test.tsv')}
uji['asli_2022_2026'] = [(B(r['teks']), int(r['label'] == '1')) for r in rd(R+'ardlcleon145-stack__scam-detection/data/dataset_baru.csv')]
c = []
for f in sorted(glob.glob(R+'lildwagz__phishguard/data/raw/indo/curated_2022plus/*.jsonl')):
    for l in open(f): o = json.loads(l); c.append((B(o['text']), int(o['label'] == 'phishing')))
uji['berita_2022plus'] = c
uji['detphis_baru'] = [(B(r['teks']), int(r['label'])) for r in rd(R+'WindaPuspitaa__DetPhis-Deteksi-Pesan-Phishing/turunan_uji_baru.csv') if r.get('mirip_data_lama') != 'True']
for n in ('uji_chat_2026', 'uji_chat_2'):
    if os.path.exists(f'UJI/{n}.tsv'):
        uji[n] = [(p[2].strip(), int(p[0])) for p in (l.rstrip('\n').split('\t') for l in open(f'UJI/{n}.tsv', encoding='utf8')) if len(p) == 3]
uji['kritik_judi'] = [(B(r['text']), 0) for r in rd(R+'yusufwdn__judol-detector/data/hard_test_set.csv')]

# ---------- data latih: (teks, label, sumber)
L = []
def tambah(teks, y, s):
    t = B(teks)
    if 2 <= len(t) <= 3000: L.append((t, y, s))
for t, y in tsv('HASIL/dev.tsv'): tambah(t, y, 'rahmi_wibisono_2016')
for l in open(R+'agustinustheo__indonesian-sms-spam-filtering/training_script/corpus/sms_corpus/data.txt', errors='replace'):
    if '<%>' in l: a, t = l.split('<%>', 1); tambah(t, int(a.strip() == '2'), 'theodorus_dkk')
for f in sorted(glob.glob(R+'bopbi__indonesia-sms-spam-dataset/*/*.txt')): tambah(open(f, errors='replace').read(), int('promo' not in f and 'premium' not in f), 'bopbi')
JD = re.compile(r'slot|gacor|cor\b|casino|kasino|togel|t0g|toto|maxwin|wd\b|depo|jackpot|jp\b|scatter|zeus|olympus|pragmatic|mahjong|rtp|bet\b|\d{2}bet|poker|bonus|spin|sbobet|judi|taruhan|hoki|bandar|parlay|domino', re.I)
for r in rd(R+'lildwagz__phishguard/data/processed/phishguard_sms.csv'):
    if r['source'] == 'judol_0xrafie':
        t = r[[k for k in r if k in ('text', 'teks', 'message')][0]]; y = int(r['label'] == 'phishing')
        if y == 0 or JD.search(t): tambah(t, y, 'ekaputra_judol')
for r in rd(R+'federicovalverde8__gakkelewat/data/dataset_penipuan.csv'): tambah(r['teks'], int(r['label'] == 'penipuan'), 'gakkelewat_buatan')
for r in rd(R+'federicovalverde8__gakkelewat/data/dataset_pesan_grup.csv'): tambah(max(r.values(), key=lambda v: len(v or '')), 0, 'gakkelewat_buatan')
for r in rd(R+'btc-droid__deteksi-phishing-id/data/sample_data.csv'): tambah(r['text'], int(r['label']), 'btcdroid_buatan')
# sumber baru. Tiga koleksi tanpa lisensi (halowahyudi, SpamDam, SpamHunter) hanya dipakai bila SEMUA=1, untuk pembanding.
SEMUA = os.environ.get('SEMUA') == '1'
tel = lambda t: re.sub(r'\b[xX]{2,}\b', '0', re.sub(r'<[A-Z_]+>', ' ', t))
for r in (rd(R+'halowahyudi__pendeteksi-sms-penipuan/turunan_tanpa_pengirim.csv') if SEMUA else []):
    if r['type'] == 'Penipuan': tambah(r['teks'], 1, 'halowahyudi')
for r in (rd(R+'ChaseSecurity__SpamDam/turunan_indonesia.csv') if SEMUA else []):
    if float(r.get('mirip_uji') or 0) < .6 and r.get('melayu') not in ('True', '1'): tambah(tel(r['teks']), 1, 'spamdam')
for r in (rd(R+'opmusic__SpamHunter_dataset/turunan_indonesia.csv') if SEMUA else []):
    if float(r.get('mirip_uji') or 0) < .6: tambah(tel(r['teks']), 1, 'spamhunter')
for r in rd(R+'reportsmishing__Smishing-Dataset-IMC25/dataset/final_dataset_output.csv'):
    if r['language'].lower().startswith('ind') or r['language'] == 'id': tambah(tel(r['text']), 1, 'imc25')
for y, n in ((1, 1500), (0, 2500)):
    for r in contoh([r for r in rd(R+'yusufwdn__judol-detector/data/comments.csv') if (r['label'] == 'spam') == bool(y)], n): tambah(r['text'], y, 'yusufwdn_judol')
for f in sorted(glob.glob(R+'haryoa__stif-indonesia/data/*labelled/*.inf')):
    for l in open(f, errors='replace'): tambah(re.sub('xxxnumberxxx', '0', re.sub('xxxuserxxx', '', l, flags=re.I), flags=re.I), 0, 'stif')
for r in contoh(rd(R+'Orlinkzz__intentku/data/dataset.csv'), 800): tambah(r['text'], 0, 'intentku_buatan')
for r in contoh(rd(R+'rhiosutoyo__PRDECT-ID-Indonesian-Product-Reviews-Dataset/Dataset/PRDECT-ID Dataset.csv'), 800): tambah(r['Customer Review'], 0, 'prdect')
for f in glob.glob(R+'patrickivanuellf__scamlens-id/data/eval/*.csv'):
    for r in rd(f): tambah(r['text'], int(r['label'] == 'scam'), 'scamlens_buatan')
def xlsx(p):
    z = zipfile.ZipFile(p); n = '{http://schemas.openxmlformats.org/spreadsheetml/2006/main}'
    ss = [''.join(t.text or '' for t in i.iter(n+'t')) for i in ET.parse(z.open('xl/sharedStrings.xml')).getroot()] if 'xl/sharedStrings.xml' in z.namelist() else []
    for row in ET.parse(z.open('xl/worksheets/sheet1.xml')).getroot().iter(n+'row'):
        o = {}
        for c in row:
            v = c.find(n+'v'); x = ''.join(t.text or '' for t in c.iter(n+'t')) if c.get('t') == 'inlineStr' else (v.text if v is not None else '')
            o[re.sub(r'\d', '', c.get('r'))] = ss[int(x)] if c.get('t') == 's' and x else x
        yield o
g = list(xlsx(glob.glob(R+'Dime07__*/data/dataset_v6_master.xlsx')[0])); kol = [k for k, v in g[0].items() if v.lower() == 'comment'][0]
for r in contoh(g[1:], 4000): tambah(r.get(kol, ''), 0, 'komentar_emoji')
for f, y in (('penipuan', 1), ('normal', 0), ('resmi', 0)):
    p = f'{REPO}/latih/tulisan/{f}.tsv'
    if os.path.exists(p):
        for l in open(p, encoding='utf8'):
            if '\t' in l: tambah(l.rstrip('\n').split('\t', 1)[1], y, 'resmi_tulisan' if f == 'resmi' else 'chat_tulisan')
for f in sorted(glob.glob('PENGGUNA/*.csv')):
    for r in rd(f):
        y = {'penipuan': 1, '1': 1, 'bukan': 0, '0': 0}.get(str(r.get('label', '')).strip().lower())
        if y is not None: tambah(r.get('teks') or '', y, 'pengguna')
awal = collections.Counter(s for _, _, s in L)

# ---------- buang yang mirip data ujian, lalu batasi salinan yang nyaris sama
T = [sh(t) for v in uji.values() for t, _ in v]; inv = collections.defaultdict(list)
for i, s in enumerate(T):
    for x in s: inv[x].append(i)
buang = collections.Counter(); sisa = []
for t, y, s in L:
    q = sh(t)
    if len(K(t)) < 3: buang['kosong'] += 1; continue
    n = collections.Counter(i for x in q for i in inv.get(x, ()))
    if any(c/(len(q)+len(T[i])-c) > .5 for i, c in n.most_common(4)): buang['mirip data ujian'] += 1; continue
    sisa.append((t, y, s, q))
MASK = (1 << 61) - 1; P = [(rnd.randrange(1, MASK), rnd.randrange(MASK)) for _ in range(24)]
hx = lambda x: int.from_bytes(hashlib.blake2b(x.encode(), digest_size=7).digest(), 'big')
induk = list(range(len(sisa)))
def cari(i):
    while induk[i] != i: induk[i] = induk[induk[i]]; i = induk[i]
    return i
ember = {}; H = {}
for i, (_, _, _, q) in enumerate(sisa):
    h = [H.setdefault(x, hx(x)) for x in q]; sig = [min((a*x+b) & MASK for x in h) for a, b in P]
    for b in range(6):
        k = (b, *sig[b*4:b*4+4]); j = ember.setdefault(k, i)
        if j != i and len(q & sisa[j][3]) / len(q | sisa[j][3]) > .55: induk[cari(i)] = cari(j)
isi = collections.Counter(); out = []
for i in sorted(range(len(sisa)), key=lambda i: (sisa[i][2] == 'chat_tulisan') * -1):
    t, y, s, _ = sisa[i]; g = cari(i)
    if isi[(g, y)] >= 3: buang['salinan nyaris sama'] += 1; continue
    isi[(g, y)] += 1; out.append((g, y, s, t))
beda = {g for g in {o[0] for o in out} if isi[(g, 0)] and isi[(g, 1)]}
prioritas = {'pengguna', 'chat_tulisan', 'resmi_tulisan', 'rahmi_wibisono_2016'}
out2 = [o for o in out if o[0] not in beda or o[2] in prioritas]; buang['label bertentangan'] = len(out)-len(out2)
print('mentah', sum(awal.values()), dict(awal)); print('dibuang', dict(buang)); print('tersisa', len(out2), sorted(collections.Counter((s, y) for _, y, s, _ in out2).items()))
for n, v in uji.items(): print('uji', n, len(v), sum(y for _, y in v)); open(f'HASIL/uji_{n}.tsv', 'w').write(''.join(f'{y}\t{t}\n' for t, y in v))
open('HASIL/latih.tsv', 'w').write(''.join(f'{g}\t{y}\t{s}\t{t}\n' for g, y, s, t in out2))
