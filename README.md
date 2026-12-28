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

## Hasil

Penilaian memakai aturan dan model kecil hasil latihan. Di pesan penipuan asli 2022 sampai 2026, 32 dari 56 terdeteksi (57%), dengan 3 salah tuduh dari 48 pesan lain. Rincian, sumber data, dan lisensinya ada di [latih/README.md](latih/README.md).

## Batas prototype

- Hanya teks yang tampil di notifikasi. Chat yang sedang dibuka, dibisukan, atau disembunyikan isinya tidak dinilai.
- Belum ada pengecekan telepon.
- Hampir separuh penipuan modern di data ujian masih lolos. Chat tanpa peringatan belum tentu aman.
