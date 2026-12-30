"""Pilih resep lalu latih model. python3 latih.py [coba|simpan BIT C]. Jalankan dari folder kerja; REPO menunjuk repo ini."""
import subprocess, sys, os, struct, collections, numpy as np
from scipy.sparse import csr_matrix
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import StratifiedGroupKFold
REPO = os.environ.get('REPO') or os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BERISIK = {'spamdam', 'spamhunter', 'imc25'}   # berlabel "spam", belum tentu penipuan
BUATAN = {'gakkelewat_buatan', 'btcdroid_buatan', 'intentku_buatan', 'scamlens_buatan', 'chat_tulisan', 'resmi_tulisan'}
BOBOT = collections.defaultdict(lambda: 1.0, {'ekaputra_judol': .3, 'yusufwdn_judol': .4, 'halowahyudi': .35, 'spamdam': .7, 'spamhunter': .7, 'stif': .5, 'komentar_emoji': .5,
         'prdect': .3, 'intentku_buatan': .4, 'chat_tulisan': 4.0, 'resmi_tulisan': 1.0, 'pengguna': 3.0})
def ekstrak(T):
    b = lambda x: x.replace('\n', ' ').replace('\r', ' ').replace('\x85', ' ').replace('\u2028', ' ').replace('\u2029', ' ').replace('\x0b', ' ').replace('\x0c', ' ')
    open('/tmp/in.txt', 'w').write('\n'.join(map(b, T))+'\n')
    subprocess.run(['java', '-cp', REPO+'/out', 'Ekstrak', '/tmp/in.txt', '/tmp/fx.txt'], check=True, stderr=subprocess.DEVNULL)
    A, S, F = [], [], []
    for l in open('/tmp/fx.txt'):
        a, s, f = l.rstrip('\n').split('\t'); A.append(int(a)); S.append(int(s)); F.append(np.array(f.split(), dtype=np.int64))
    assert len(A) == len(T), (len(A), len(T)); return np.array(A), np.array(S), F
def matriks(F, bit):
    I = [np.unique(f >> (20-bit)) for f in F]; p = np.cumsum([0]+[len(i) for i in I])
    return csr_matrix((np.concatenate([np.full(len(i), 1/np.sqrt(max(1, len(i)))) for i in I]), np.concatenate(I), p), shape=(len(F), 1 << bit))
def gabung(A, S, p, atas=.8, tengah=.6, bawah=.4):
    """Sama dengan Detektor.nilai: 2 = bahaya, 1 = hati-hati, 0 = tidak ada tanda."""
    s = A.astype(float).copy(); s = np.where(p >= atas, np.maximum(s, np.where(S > 1, 72, 55)), np.where((p >= np.where((S == 1) | (S == 2), tengah+.1, tengah)) | ((p >= bawah) & (S == 3)), np.maximum(s, 45), s))
    return (s >= 40).astype(int)+(s >= 70)
def baca(n): R = [l.rstrip('\n').split('\t', 1) for l in open(f'HASIL/uji_{n}.tsv')]; return [t for _, t in R], np.array([int(y) for y, _ in R])
def latih(X, y, w, C): return LogisticRegression(C=C, max_iter=400, class_weight='balanced', solver='liblinear').fit(X, y, w)
if __name__ == '__main__':
    R = [l.rstrip('\n').split('\t', 3) for l in open('HASIL/latih.tsv')]
    g = np.array([int(r[0]) for r in R]); y = np.array([int(r[1]) for r in R]); s = np.array([r[2] for r in R]); T = [r[3] for r in R]
    A, S, F = ekstrak(T); w0 = np.array([BOBOT[x] for x in s])
    X18 = matriks(F, 18); bersih = ~np.isin(s, list(BERISIK))
    m = latih(X18[bersih], y[bersih], w0[bersih], 3); q = m.predict_proba(X18)[:, 1]; simpan = bersih | (q >= .5)
    print('label berisik dibuang', {k: f'{int((~simpan & (s==k)).sum())}/{int((s==k).sum())}' for k in BERISIK})
    pakai = np.where(simpan)[0]; print('latih akhir', len(pakai), 'penipuan', int(y[pakai].sum()))
    if sys.argv[1] == 'coba':
        U = {n: baca(n) for n in ('asli_2022_2026', 'berita_2022plus', 'kritik_judi')}; E = {n: ekstrak(t) for n, (t, _) in U.items()}
        for nama, bit, C, ambil in [('16 bit', 16, 3, pakai), ('18 bit', 18, 3, pakai), ('18 bit C1', 18, 1, pakai), ('18 bit C10', 18, 10, pakai), ('19 bit', 19, 3, pakai), ('tanpa sumber berisik', 18, 3, np.where(bersih)[0]),
                ('tanpa buatan', 18, 3, pakai[~np.isin(s[pakai], list(BUATAN))]), ('hanya berlisensi', 18, 3, pakai[~np.isin(s[pakai], ['halowahyudi', 'spamdam', 'spamhunter'])]), ('tanpa halowahyudi', 18, 3, pakai[s[pakai] != 'halowahyudi'])]:
            X = matriks(F, bit); m = latih(X[ambil], y[ambil], w0[ambil], C); o = []
            for n, (t, yy) in U.items():
                a, ss, f = E[n]; p = m.predict_proba(matriks(f, bit))[:, 1]; h = gabung(a, ss, p) > 0
                o.append(f'{n[:6]} {int(h[yy==1].sum())}/{int((yy==1).sum())} salah {int(h[yy==0].sum())}/{int((yy==0).sum())}')
            print(f'{nama:22}', ' | '.join(o), flush=True)
    else:
        bit, C = int(sys.argv[2]), float(sys.argv[3]); X = matriks(F, bit)[pakai]; Y, G, sp, W0 = y[pakai], g[pakai], s[pakai], w0[pakai]
        p = np.zeros(len(Y))
        for a, b in StratifiedGroupKFold(5, shuffle=True, random_state=1).split(X, Y, G): p[b] = latih(X[a], Y[a], W0[a], C).predict_proba(X[b])[:, 1]
        h = gabung(A[pakai], S[pakai], p); print('validasi silang per kelompok')
        for k in sorted(set(sp)):
            i = sp == k; print(f'  {k:22} penipuan {(h[i&(Y==1)]>0).mean() if (i&(Y==1)).any() else float("nan"):.3f} salah tuduh {(h[i&(Y==0)]>0).mean() if (i&(Y==0)).any() else float("nan"):.4f} n={i.sum()}')
        m = latih(X, Y, W0, C); W = m.coef_[0]; k = np.abs(W).max()/127; qz = np.round(W/k).astype(np.int8)
        open(REPO+'/app/src/main/assets/model.bin', 'wb').write(struct.pack('>iiff', 0x56524D32, bit, k, m.intercept_[0])+qz.tobytes())
        p1 = m.predict_proba(X)[:, 1]; p2 = 1/(1+np.exp(-(X@(qz*k)+m.intercept_[0]))); print('beda setelah dimampatkan maks %.3f' % abs(p1-p2).max(), 'latih', len(Y), 'penipuan', int(Y.sum()), dict(collections.Counter(sp)))
        # Jangkar untuk pembelajaran di HP: hanya chat yang ditulis untuk proyek ini, bukan data orang lain.
        rnd = np.random.RandomState(8); ambil = lambda k, yy, n: list(rnd.permutation(np.where((s == k) & (y == yy))[0])[:n])
        i = ambil('chat_tulisan', 0, 320) + ambil('resmi_tulisan', 0, 100) + ambil('chat_tulisan', 1, 80)
        open('/tmp/jangkar.txt', 'w').write('\n'.join(T[j] for j in i)+'\n')
        subprocess.run(['java', '-cp', REPO+'/out', 'Jangkar', '/tmp/jangkar.txt', REPO+'/app/src/main/assets/jangkar.txt'], check=True, stderr=subprocess.DEVNULL)
