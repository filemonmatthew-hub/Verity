# Data dan pelatihan model

Model: regresi logistik atas potongan kata dan huruf, 262.144 bobot satu byte (256 KB). Dilatih dengan **27.091 pesan**, 4.131 di antaranya penipuan atau promosi judi. Versi 0.3 memakai 6.293 pesan.

## Data latih

| Sumber | Dipakai | Lisensi | Catatan |
| --- | --- | --- | --- |
| [STIF-Indonesia](https://github.com/haryoa/stif-indonesia) | 8.181 | MIT | Keluhan pelanggan di Twitter, semuanya wajar |
| [Komentar emoji Indonesia](https://github.com/Dime07/indonesian-emoji-emotion-comments) | 3.997 | CC BY-NC 4.0 | Bahasa santai terbaru, contoh acak |
| [judol-detector](https://github.com/yusufwdn/judol-detector) | 3.900 | MIT | Komentar YouTube, 1.500 promosi judi |
| Ekaputra (2026), [promosi judi online](https://huggingface.co/datasets/0xRafie/indonesian-gambling-multimodal-dataset) lewat [PhishGuard](https://github.com/lildwagz/phishguard) | 3.277 | CC BY-NC 4.0 di kartu datanya | Caption media sosial |
| Agustinus Theodorus dkk., [SMS spam filtering](https://github.com/agustinustheo/indonesian-sms-spam-filtering) | 2.207 | CC BY-SA 4.0 | SMS sekitar 2018 dan 2019 |
| Chat tulisan untuk proyek ini | 1.697 | Milik proyek ini | Ditulis AI: 700 penipuan, 997 wajar |
| Pesan resmi dan promo tulisan untuk proyek ini | 900 | Milik proyek ini | Ditulis AI, semuanya wajar |
| [PRDECT-ID](https://github.com/rhiosutoyo/PRDECT-ID-Indonesian-Product-Reviews-Dataset) | 799 | MIT | Ulasan belanja |
| [intentku](https://github.com/Orlinkzz/intentku) | 698 | MIT | Chat pembeli ke penjual, buatan |
| Rahmi dan Wibisono (2016), SMS spam | 517 | CC BY-SA 4.0 | Setengahnya disisihkan untuk ujian |
| [GakKelewat](https://github.com/federicovalverde8/gakkelewat) | 379 | MIT | Buatan |
| [scamlens-id](https://github.com/patrickivanuellf/scamlens-id) | 273 | MIT | Buatan |
| [Smishing Dataset IMC 2025](https://github.com/reportsmishing/Smishing-Dataset-IMC25) | 166 | CC BY 4.0 | Laporan asli berbahasa Indonesia, label meragukan dibuang |
| bopbi dan deteksi-phishing-id | 100 | CC0 dan MIT | |

Tiga koleksi besar (halowahyudi, SpamDam, SpamHunter, total sekitar 17.700 pesan) sengaja **tidak dipakai** karena tidak mencantumkan lisensi. Dengan ketiganya, deteksi naik tipis dan salah tuduh ikut naik. Untuk membandingkan, jalankan `siap_data.py` dengan `SEMUA=1`.

Dua sumber berlisensi NC melarang pemakaian komersial, dan dua sumber BY-SA mensyaratkan berbagi serupa. Periksa syaratnya sebelum merilis model ini di luar keperluan akademik.

## Pembersihan

- Pesan yang mirip data ujian dibuang (kemiripan potongan 5 huruf di atas 0,5).
- Salinan yang nyaris sama dikelompokkan, dan paling banyak tiga per kelompok yang dipakai.
- Label "spam" dari laporan pengguna belum tentu penipuan, jadi disaring dengan model yang dilatih dari sumber lain.
- Validasi silang membagi per kelompok, supaya salinan tidak berada di data latih dan data uji sekaligus.

## Data ujian

| Data | Peran | Isi |
| --- | --- | --- |
| `uji_chat_2` | **Terkunci.** Dibuka setelah detektor dibekukan. Setelah perbaikan bug dari pemeriksaan kode, diukur lagi dengan hasil yang sama | 360 chat tulisan AI terpisah yang tidak melihat aturan atau data latih |
| `uji_chat_2026` | Dibuka beberapa kali selama pengembangan, jadi tidak lagi terkunci. Angka pertamanya 119 dari 130, salah tuduh 20 dari 170 | 300 chat tulisan AI terpisah |
| [DetPhis](https://github.com/WindaPuspitaa/DetPhis-Deteksi-Pesan-Phishing) | Awalnya terkunci, lalu menjadi data pengembangan karena salah tuduhnya 21% | 185 pesan asli, tanpa lisensi |
| [scam-detection](https://github.com/ardlcleon145-stack/scam-detection) dan PhishGuard | Data pengembangan | 224 pesan asli dan contoh cek fakta, tanpa lisensi yang jelas |

Rentang kepercayaan 95% di data terkunci: deteksi 85 sampai 94%, salah tuduh 7 sampai 15%. Kenaikan deteksi dan kenaikan salah tuduhnya sama-sama bermakna secara statistik (McNemar, p < 0,001 dan p = 0,006). Data ujian tidak disebarkan di repo ini. Minta izin pembuat DetPhis dan scam-detection sebelum memakainya di skripsi.

**Yang masih kurang:** data ujian berupa chat asli yang diberi label oleh dua orang. Tanpa itu, angka di atas belum bisa disebut akurasi di dunia nyata.

## Belajar di HP

`Belajar.java` menyimpan tambahan kecil di atas model bawaan. Setiap contoh berubah, tambahan itu dihitung ulang dari awal, jadi contoh yang dihapus benar-benar terlupakan. Pesan yang sangat mirip contoh pengguna langsung mengikuti labelnya.

Saat belajar, model juga diingatkan ke 500 chat jangkar supaya kemampuan lamanya tidak bergeser. Tanpa jangkar, salah tuduh di simulasi naik dari 3% ke 11%. Dengan jangkar, 21 koreksi menaikkan deteksi SMS lama dari 82% ke 89% di pesan yang tidak pernah diajarkan, dengan salah tuduh tetap sekitar 3%.

## Mengulang

1. Buat folder kerja berisi `SUMBER/`, `HASIL/`, `UJI/`, dan `PENGGUNA/`. Unduh tiap sumber ke `SUMBER/pemilik__nama-repo`.
2. Jalankan `bagi.py` untuk membagi SMS lama menjadi data latih dan data ujian.
3. Jalankan `bash alat/bangun.sh` untuk mengompilasi mesin ke `out/`.
4. Dari folder kerja, jalankan `siap_data.py`, lalu `latih.py simpan 18 3`. Model dan jangkarnya langsung tertulis ke `app/src/main/assets/`.

CSV hasil ekspor fitur Ajari Verity bisa ditaruh di `PENGGUNA/` supaya ikut dipelajari model bawaan berikutnya. Minta izin pemilik datanya dulu.

Setelah itu, ukur dengan `bash alat/ukur.sh <uji.tsv>` dan samakan mesin demo dengan `bash demo/banding.sh`. Halaman demo dirakit dengan `python3 demo/rakit.py <tujuan.html>` (sekali saja, jalankan `npm ci` di `demo/`).
