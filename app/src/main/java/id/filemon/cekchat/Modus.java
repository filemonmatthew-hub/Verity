package id.filemon.cekchat;

/** Isi halaman Kenali modus. Contohnya ditulis sendiri, bukan pesan asli orang lain. */
final class Modus {
    final String judul, contoh, ciri, lakukan;

    private Modus(String judul, String contoh, String ciri, String lakukan) {
        this.judul = judul;
        this.contoh = contoh;
        this.ciri = ciri;
        this.lakukan = lakukan;
    }

    static final Modus[] SEMUA = {
            new Modus("Anak atau keluarga ganti nomor", "Mah, ini aku. HP aku rusak, ini nomor baru. Bisa transfer 2 juta dulu? Penting.",
                    "Mengaku keluarga dari nomor baru, terburu-buru, dan rekeningnya atas nama orang lain.",
                    "Telepon nomor lamanya. Kalau tidak diangkat, tanyakan hal yang hanya kalian berdua tahu."),
            new Modus("Bank atau layanan resmi palsu", "Tarif transaksi berubah jadi 150 ribu per bulan. Kalau tidak setuju, isi formulir di tautan ini.",
                    "Ada masalah mendadak, batas waktu, lalu tautan atau nomor CS pribadi. Nama pengirim SMS bisa dipalsukan.",
                    "Abaikan tautannya. Buka aplikasi banknya langsung atau telepon nomor yang tertulis di kartu ATM."),
            new Modus("Minta kode OTP atau PIN", "Maaf kak, kode 6 angkanya nyasar ke nomor kakak. Boleh dikirim ke saya?",
                    "OTP asli dikirim ke kamu dan melarang dibagikan. Penipu justru meminta kamu mengirimkannya.",
                    "Jangan kirim kodenya ke siapa pun, termasuk yang mengaku petugas bank."),
            new Modus("File APK lewat chat", "Undangan Pernikahan.apk, mohon kehadirannya ya.",
                    "Undangan, resi, surat tilang, atau tagihan berupa file berakhiran .apk.",
                    "Jangan dibuka atau dipasang. Undangan dan resi asli tidak perlu memasang aplikasi."),
            new Modus("Minta vote untuk anak atau keponakan", "Boleh minta tolong vote keponakanku lomba nari? Masuknya pakai WhatsApp ya.",
                    "Sering datang dari teman yang akunnya sudah dibajak. Kode yang diminta adalah kode masuk WhatsApp kamu.",
                    "Jangan masukkan nomor atau kode. Telepon temanmu untuk memberi tahu."),
            new Modus("Kerja online bayar di depan", "Kami dari agensi, tugasnya cuma like dan follow. Komisi 300 ribu per hari.",
                    "Awalnya dibayar kecil, lalu diminta deposit untuk tugas yang bayarannya lebih besar.",
                    "Tolak begitu diminta uang. Pelamar kerja tidak pernah membayar."),
            new Modus("Investasi pasti untung", "Modal 1 juta jadi 10 juta seminggu, dijamin. Gabung grup VIP kami.",
                    "Janji untung tinggi tanpa risiko, sinyal trading, atau kripto dari kenalan baru.",
                    "Cek izinnya ke OJK di 157 sebelum menyetor uang."),
            new Modus("Belanja di luar aplikasi", "Bayarnya jangan lewat marketplace, langsung ke saya aja biar lebih murah.",
                    "Harga jauh di bawah pasaran dan kamu diajak pindah ke chat pribadi.",
                    "Tetap bayar di aplikasi supaya uangmu masih ditahan sampai barang sampai."),
            new Modus("Mengaku polisi, pajak, atau bea cukai", "Anda terlibat pencucian uang. Transfer jaminan sekarang atau akan ditahan.",
                    "Menuduh, mengancam, melarang cerita ke orang lain, lalu meminta uang.",
                    "Tutup percakapannya. Hubungi kantornya lewat nomor di situs berakhiran go.id."),
            new Modus("Hadiah dan bantuan sosial", "Selamat, Anda menerima bansos 600 ribu. Klaim di tautan ini sebelum hangus.",
                    "Kamu tidak pernah ikut undiannya, tapi diminta data diri atau biaya penebusan.",
                    "Jangan isi data. Tanyakan ke kelurahan atau aplikasi resminya."),
            new Modus("Pinjaman dan ancaman tagihan", "Bayar malam ini atau data dan fotomu kami sebar ke semua kontak.",
                    "Pinjaman cair kilat dengan biaya di depan, atau penagih yang mengancam menyebar data.",
                    "Simpan bukti ancamannya, jangan bayar lewat rekening pribadi, dan laporkan ke OJK 157."),
            new Modus("Nomor salah yang jadi akrab", "Maaf salah nomor. Tapi kamu kelihatan baik, boleh kenalan?",
                    "Ramah berminggu-minggu, lalu mengajak investasi atau meminjam uang.",
                    "Jangan mengirim uang ke orang yang belum pernah kamu temui."),
    };
}
