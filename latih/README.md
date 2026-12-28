# Data dan pelatihan model

Model: regresi logistik atas potongan kata dan huruf, 65.536 bobot satu byte (64 KB). Dilatih dengan 6.293 pesan, 1.820 di antaranya penipuan.

## Data latih

| Sumber | Dipakai | Lisensi | Catatan |
| --- | --- | --- | --- |
| Rahmi dan Wibisono (2016), [SMS spam Indonesia](https://yudiwbs.wordpress.com/2018/08/05/dataset-klasifikasi-bahasa-indonesia-sms-spam-klasifikasi-teks-dengan-scikit-learn/) | 531 | CC BY-SA 4.0 | Setengahnya disisihkan untuk ujian |
| Agustinus Theodorus dkk., [SMS spam filtering](https://github.com/agustinustheo/indonesian-sms-spam-filtering) | 1.382 | CC BY-SA 4.0 | Banyak SMS sekitar 2018 dan 2019 |
| bopbi, [Indonesia SMS spam](https://github.com/bopbi/indonesia-sms-spam-dataset) | 49 | CC0 1.0 | |
| Ekaputra (2026), [promosi judi online](https://huggingface.co/datasets/0xRafie/indonesian-gambling-multimodal-dataset), diambil dari versi tersaring [PhishGuard](https://github.com/lildwagz/phishguard) | 3.309 | CC BY 4.0 | Caption media sosial, bukan chat. 177 label yang hanya terlihat dari gambar dibuang |
| [GakKelewat](https://github.com/federicovalverde8/gakkelewat) | 378 | MIT | Pesan buatan |
| [deteksi-phishing-id](https://github.com/btc-droid/deteksi-phishing-id) | 50 | MIT | Pesan buatan |
| `buatan.py` | 594 | Milik proyek ini | Pesan buatan untuk modus baru dan obrolan harian |

Teks sudah dibersihkan dari duplikat dan dari pesan yang mirip data ujian. Isi datanya tidak disertakan di repo ini. Model diturunkan dari data CC BY-SA, jadi cantumkan sumber di atas dan periksa syarat berbagi serupa sebelum merilisnya.

## Data ujian

Tidak dipakai melatih dan tidak disebarkan, karena dua sumber modern di bawah tidak mencantumkan lisensi. Minta izin pembuatnya sebelum memakainya di skripsi.

| Data ujian | Aturan saja | Aturan dan model | Salah tuduh, aturan dan model |
| --- | --- | --- | --- |
| Pesan asli 2022 sampai 2026, dari [scam-detection](https://github.com/ardlcleon145-stack/scam-detection) | 17 dari 56 (30%) | 32 dari 56 (57%) | 3 dari 48 (6%) |
| Contoh dari artikel cek fakta 2022 ke atas, dari PhishGuard | 28 dari 69 (41%) | 37 dari 69 (54%) | 1 dari 51 (2%) |
| Setengah SMS lama Rahmi dan Wibisono | 102 dari 168 (61%) | 139 dari 168 (83%) | 7 dari 398 (2%) |
| 24 pesan buatan sendiri | 5 dari 12 | 7 dari 12 | 1 dari 12 |

Yang masih sering lolos: ejaan yang sengaja diacak, lowongan kerja palsu yang sopan, dan ancaman penagihan panjang. Salah tuduh terbanyak datang dari SMS promo operator.

## Mengulang

Taruh hasil unduhan di `SUMBER/`, jalankan `siap_data.py`, kompilasi `Detektor.java`, `Model.java`, dan `Ekstrak.java` ke `out/`, lalu jalankan `latih.py` dari folder utama. Skrip ini catatan kerja, jadi nama foldernya mungkin perlu disesuaikan.
