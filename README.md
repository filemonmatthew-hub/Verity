# Cek Chat

Prototype Android yang membaca notifikasi WhatsApp, Telegram, dan SMS, menilai risiko penipuan di dalam HP, lalu menampilkan peringatan beserta alasannya. Perlu Android 8.0 atau lebih baru.

## Membuat APK

**Lewat GitHub:** unggah seluruh isi folder ini ke sebuah repo, termasuk folder `.github`. Buka tab **Actions**, pilih **Buat APK**, tunggu selesai, lalu unduh `cek-chat-apk`. Hasilnya berupa ZIP berisi `app-debug.apk`.

**Lewat Android Studio:** buka folder ini, tunggu sinkronisasi, lalu tekan Run.

## Memasang

1. Pasang `app-debug.apk` dan buka Cek Chat.
2. Tekan **Izinkan menampilkan peringatan**.
3. Tekan **Izinkan membaca notifikasi**, lalu aktifkan Cek Chat.
4. Di Android 13 ke atas, izin kedua bisa ditolak karena APK dipasang dari luar Play Store. Buka Info aplikasi, tekan titik tiga, pilih **Izinkan setelan terbatas**, lalu ulangi langkah 3.

## Privasi

- Aplikasi tidak meminta izin internet.
- Isi pesan dan nama pengirim tidak disimpan. Riwayat hanya berisi waktu, aplikasi, tingkat risiko, dan tanda. Status pembaca notifikasi hanya mencatat waktu, aplikasi, dan hasil penilaian terakhir.

## Hasil awal mesin aturan

Peringatan muncul mulai skor 40 dari 100.

| Data uji | Penipuan terdeteksi | Salah tuduh |
| --- | --- | --- |
| Setengah dataset SMS publik, tidak dipakai menyetel aturan | 102 dari 168 (61%) | 2 dari 398 (0,5%) |
| Pesan modus baru buatan sendiri (`tes/uji_modus_baru.tsv`) | 5 dari 12 | 0 dari 12 |

Dataset: [ksnugroho/klasifikasi-spam-sms](https://github.com/ksnugroho/klasifikasi-spam-sms), 1.132 pesan setelah duplikat dibuang. Contoh SMS di dalamnya banyak berasal dari sekitar 2011 sampai 2016, dan label penipuannya juga memuat iklan toko. Angka ini hanya titik awal, bukan bukti kinerja di chat WhatsApp masa kini.

## Batas prototype

- Hanya teks yang tampil di notifikasi. Chat yang sedang dibuka, dibisukan, atau disembunyikan isinya tidak dinilai.
- Belum ada pengecekan telepon.
- Mesinnya masih aturan, di `Detektor.java`. Model IndoBERT ringan nanti menggantikan isi fungsi `nilai()`.
