"""Pesan buatan untuk melatih modus dan obrolan yang jarang ada di dataset terbuka. Tidak pernah dipakai menguji."""
import itertools, random

def semua():
    r = random.Random(11); hasil = []
    def isi(y, pola, n, **k):
        kunci = [x for x in k if '{'+x+'}' in pola]
        kombinasi = list(itertools.product(*[k[x] for x in kunci])); r.shuffle(kombinasi)
        for v in kombinasi[:n]: hasil.append((pola.format(**dict(zip(kunci, v))), y))
    ortu = ['mah', 'pah', 'ma', 'pa', 'bu', 'kak', 'tante', 'om']; uang = ['500rb', '1jt', '1,5 juta', '2jt', '3 juta', '750 ribu']
    mendesak = ['urgent', 'penting banget', 'sekarang ya', 'tolong cepet', 'nanti aku ganti', '']
    for p in ['{o} ini aku, hp aku rusak jadi pake nomor ini dulu. bisa tf {u}? {m}', '{o} ini nomor baru aku, yang lama hilang. tolong transfer {u} dulu {m}',
              '{o} aku lagi di rumah sakit butuh {u} {m}, kirim ke rekening teman aku ya', 'halo {o}, aku ganti nomor. lagi butuh {u} buat bayar kuliah {m}',
              '{o} pinjem {u} dong {m}, hp ku mati ini pake hp temen']: isi(1, p, 14, o=ortu, u=uang, m=mendesak)
    for p in ['Selamat! nomor anda menang hadiah {h} dari {b}', 'selamat anda menang {h}, hubungi admin {b} untuk klaim', 'Anda terpilih mendapatkan {h}. Klik link berikut untuk pencairan',
              '{b} bagi-bagi {h} gratis, klaim sebelum hangus']: isi(1, p, 9, h=['100 juta', 'motor', 'uang tunai 50jt', 'saldo 1 juta', 'mobil', 'emas 10 gram'], b=['BRI', 'Shopee', 'DANA', 'Tokopedia', 'Telkomsel', 'Bank Mandiri'])
    for p in ['{s} kak, {f}.apk mohon dibuka ya', 'permisi pak ini {f}.apk silakan diinstal untuk melihat', 'cek {f}.apk segera']: isi(1, p, 10, s=['selamat siang', 'assalamualaikum', 'permisi'], f=['Foto Paket', 'Undangan Resepsi', 'Tagihan Listrik', 'Surat Panggilan', 'Bukti Transfer', 'Data Pelanggaran Tilang', 'Cek Resi'])
    for p in ['akun {b} anda {k}, segera verifikasi di link ini dan masukkan {d}', 'kami dari {b}, mohon sebutkan {d} untuk membatalkan transaksi', 'kak bisa kirim {d} yang barusan masuk? tadi salah kirim', 'Nasabah {b} yth, akun {k}. Balas dengan {d} anda']:
        isi(1, p, 14, b=['BCA', 'BRI', 'DANA', 'GoPay', 'OVO', 'Mandiri', 'Shopee'], k=['diblokir', 'dibatasi', 'akan dinonaktifkan', 'terdeteksi login asing'], d=['kode OTP', 'PIN', 'kode 6 digit', 'kode verifikasi', 'password'])
    for p in ['kerja online dari rumah, tugasnya cuma {t}, gaji {u} per hari. minat?', 'kami buka lowongan {t} dapat komisi {u}, daftar lewat telegram', 'kak mau sampingan? {t} dibayar {u} langsung cair']:
        isi(1, p, 14, t=['like video youtube', 'follow akun', 'kasih rating toko', 'review hotel', 'beli barang lalu dikembalikan'], u=['100rb', '300 ribu', '500rb', '1 juta'])
    for p in ['{l} anda belum dibayar, bayar {u} hari ini atau {a}', 'kami dari {p}, anda terlibat kasus. transfer {u} sebagai jaminan atau {a}', 'data anda ada di kami, bayar {u} sekarang atau {a}']:
        isi(1, p, 12, l=['pajak', 'denda tilang', 'pinjaman', 'tagihan'], p=['kepolisian', 'kejaksaan', 'bea cukai', 'kantor pajak'], u=uang, a=['akan ditangkap', 'data disebar ke kontak', 'diproses hukum', 'rekening dibekukan'])
    for p in ['modal {u} jadi {h} dalam sehari, dijamin untung', 'gabung grup trading vip, member untung {h} tiap minggu', 'titip dana {u} balik {h}, sudah terbukti']: isi(1, p, 9, u=uang, h=['5 juta', '10jt', '3x lipat', '50%'])

    teman = ['bro', 'eh', 'kak', 'guys', 'sis', 'mah', 'bang', 'woi']; tempat = ['kampus', 'kantin', 'stasiun', 'rumah', 'kosan', 'mall', 'lab', 'perpus']
    for p in ['{t} udah di {l} belum', '{t} aku otw {l} ya', '{t} nanti ketemu di {l} jam {j}', '{t} hp ku lowbat, nanti aku kabarin', '{t} hp aku rusak jadi baru bales', 'mau nitip ga {t}, aku lagi di {l}',
              '{t} besok jadi ke {l} jam {j}?', '{t} tugasnya dikumpul jam {j} ya jangan lupa', '{t} jangan lupa bawa laptop ke {l}', 'aku telat dikit {t}, macet dari {l}']: isi(0, p, 12, t=teman, l=tempat, j=['7', '8 malam', '10', 'setengah 9'])
    for p in ['{t} makasih ya tadi udah dibayarin {u}, aku tf nanti malam', '{t} patungan {a} {u} ya', '{t} uang {a} udah aku transfer {u}, cek ya', '{t} total {a} kita {u}, transfer ke rekening biasa aja', 'bayar {a} {u} paling lambat jumat ya {t}', '{t} bisa minta uang buat {a} ga? {u}']:
        isi(0, p, 12, t=teman, u=['25rb', '50rb', '100 ribu', '35rb', '1,2jt'], a=['futsal', 'makan', 'kas kelas', 'kosan', 'kado', 'listrik', 'buku'])
    for p in ['Pembayaran {b} sebesar {u} berhasil. Terima kasih', 'Pesanan {b} kamu sedang dikirim kurir', 'Kode OTP {b} kamu 482{x}. Jangan berikan kode ini ke siapa pun', '{b}: kami tidak pernah meminta PIN atau OTP. Waspada penipuan', 'Tagihan {b} bulan ini {u}, jatuh tempo tanggal 20. Abaikan jika sudah bayar',
              'Promo {b} diskon 50% khusus hari ini, cek aplikasi']: isi(0, p, 10, b=['Tokopedia', 'Shopee', 'PLN', 'IndiHome', 'BCA', 'Gojek', 'Grab', 'DANA'], u=['Rp50.000', 'Rp125.000', 'Rp310.000'], x=['913', '004', '771'])
    for p in ['pak paketnya sudah saya titip di {l} ya', 'permisi kak saya kurir sudah di depan {l}', 'kak pesanannya mau dikirim ke {l} jam berapa?', 'selamat ya {t} akhirnya lulus!', 'selamat {t} menang lomba, keren banget', 'link zoom kelas jam {j} nanti aku share {t}',
              '{t} tolong kirim file laporannya, mau aku revisi', '{t} lowongan magang di kantor aku buka, kirim cv ke email ya', '{t} undangan nikahan kak rina di {l} hari sabtu, datang ya', '{t} nomor lama aku masih aktif kok, ini cuma nomor kantor']:
        isi(0, p, 9, l=tempat, t=teman, j=['7', '10', '1 siang'])
    return hasil

if __name__ == '__main__':
    d = semua(); print(len(d), sum(y for _, y in d)); [print(y, t) for t, y in random.Random(2).sample(d, 12)]
