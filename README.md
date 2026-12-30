# Verity

Aplikasi Android yang membaca notifikasi chat masuk, menilai risiko penipuannya di dalam HP, lalu memberi peringatan beserta alasannya. Masih prototype. Perlu Android 8.0 atau lebih baru.

Sebelumnya bernama Cek Chat. Nama paket Android tetap `id.filemon.cekchat`.

**Coba di browser:** [demo Verity](https://www.filemon-portofolio.my.id/demos/verity.html)

## Yang bisa dilakukan

- **Menjaga otomatis:** WhatsApp, Telegram, dan SMS. LINE, Messenger, Instagram, dan Signal bisa dinyalakan di Setelan, tapi belum diuji di aplikasi aslinya.
- **Riwayat:** siapa yang mengirim chat mencurigakan, lewat aplikasi atau grup mana, isi chatnya, dan alasannya.
- **Periksa pesan sendiri:** tempel pesannya, atau bagikan teks dari aplikasi lain ke Verity. Bagian yang mencurigakan digarisbawahi.
- **Ajari Verity:** masukkan chat, beri label penipuan atau bukan, lalu Verity langsung belajar di HP. Bisa juga impor dan ekspor CSV.
- **Kenali modus:** 12 modus penipuan, cirinya, dan cara menghadapinya. Bisa dibaca tanpa internet.

## Membuat APK

**Lewat GitHub:** buka tab **Actions**, pilih **Buat APK**, tunggu selesai, lalu unduh `verity-apk`. Hasilnya berupa ZIP berisi `Verity.apk`. Tanpa kunci rilis, isinya `Verity-uji.apk` yang hanya untuk mencoba.

**Kunci rilis** tidak disimpan di repo ini. Isi dua secret di **Settings > Secrets and variables > Actions**: `VERITY_KEYSTORE_B64` (berkas kunci dalam base64) dan `VERITY_KEYSTORE_PASS` (kata sandinya). Kunci di riwayat repo versi 0.5 ke bawah bersifat publik dan tidak dipakai lagi.

**Lewat Android Studio:** buka folder ini, tunggu sinkronisasi, lalu tekan Run.

## Memasang

1. Kalau Verity 0.5 atau yang lebih lama masih terpasang, ekspor dulu data belajarnya, lalu hapus aplikasinya. Kuncinya berganti, jadi versi baru tidak bisa menimpa versi lama.
1. Pasang `Verity.apk` dan buka Verity.
1. Ikuti dua langkah izin di layar pertama.
1. Di Android 13 ke atas, izin membaca notifikasi bisa ditolak karena APK dipasang dari luar Play Store. Buka Info aplikasi, tekan titik tiga, pilih **Izinkan setelan terbatas**, lalu ulangi.

## Privasi

- Aplikasi tidak meminta izin internet.
- Hanya chat yang mencurigakan yang dicatat: pengirim, isi, waktu, dan tandanya. Semuanya di penyimpanan pribadi aplikasi dan terhapus setelah 30 hari. Pencatatan ini bisa dimatikan di Setelan.
- Data belajar tersimpan di HP sampai dihapus pengguna. Saat diekspor, angka panjang seperti nomor HP dan rekening disamarkan.

## Hasil versi 0.5

| Data ujian | Terdeteksi, versi 0.3 | Terdeteksi, versi 0.5 | Salah tuduh, 0.3 | Salah tuduh, 0.5 |
| --- | --- | --- | --- | --- |
| **360 chat terkunci, dibuka sekali** | 88 dari 140 (63%) | **127 dari 140 (91%)** | 12 dari 220 (5%) | 22 dari 220 (10%) |
| Pesan asli 2022 sampai 2026 | 32 dari 56 (57%) | 44 dari 56 (79%) | 3 dari 48 | 2 dari 48 |
| Contoh dari artikel cek fakta | 37 dari 69 (54%) | 57 dari 69 (83%) | 1 dari 51 | 1 dari 51 |
| Pesan asli dari DetPhis | 42 dari 67 (63%) | 58 dari 67 (87%) | 9 dari 118 | 9 dari 118 |
| Komentar wajar tentang judi | - | - | 85 dari 135 | 40 dari 135 |
| SMS lama 2011 sampai 2016 | 139 dari 168 (83%) | 138 dari 168 (82%) | 7 dari 398 | 12 dari 398 |

Hanya baris pertama yang terkunci. Setelah itu ada perbaikan bug dari pemeriksaan kode, dan pengukuran ulangnya memberi angka yang sama. Chat di dalamnya ditulis AI, bukan chat asli, dan chat wajarnya sengaja mirip penipuan. Baris lainnya pernah dilihat saat pengembangan, jadi angkanya cenderung terlalu bagus. Rincian data dan cara mengujinya ada di [latih/README.md](latih/README.md).

## Batas prototype

- Hanya teks yang tampil di notifikasi. Chat yang sedang dibuka, dibisukan, atau disembunyikan isinya tidak dinilai.
- Nomor telepon hanya tampil bila aplikasi chat menyertakannya. Untuk kontak tersimpan, yang tampil adalah namanya.
- Obrolan yang mengeluhkan judi online masih sering ikut tertuduh.
- Belum ada pengecekan telepon dan gambar, termasuk QRIS.
- Pembuka yang sopan, seperti perekrut palsu atau kenalan baru, masih bisa lolos. Chat tanpa peringatan belum tentu aman.

Huruf yang dipakai, Figtree dan Schibsted Grotesk, berlisensi SIL Open Font License 1.1.
