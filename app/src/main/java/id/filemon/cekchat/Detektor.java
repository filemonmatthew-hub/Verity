package id.filemon.cekchat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Penilai risiko pesan: aturan memberi alasan, model hasil latihan menangkap pola yang tidak tertulis di aturan.
 * Tidak memakai API Android, jadi bisa dites di komputer.
 */
public final class Detektor {

    public enum Tingkat { AMAN, HATI_HATI, BAHAYA }

    /** Enam tanda pertama sama dengan label yang diusulkan untuk dataset. */
    public enum Tanda {
        DATA("Meminta data rahasia",
                "Pesan ini meminta kode OTP, PIN, atau data pribadi. Pihak resmi tidak memintanya lewat chat."),
        TRANSFER("Meminta uang",
                "Pesan ini mengarahkan kamu mengirim uang, deposit, atau pulsa."),
        MENDESAK("Mendesak atau mengancam",
                "Kamu dibuat terburu-buru atau takut supaya tidak sempat mengecek."),
        MENYAMAR("Mengaku sebagai pihak lain",
                "Pengirim mengaku keluarga, petugas, atau perusahaan. Pastikan lewat nomor yang sudah kamu kenal."),
        TAUTAN("Tautan atau file berisiko",
                "Ada tautan yang tidak jelas pemiliknya, atau file APK yang bisa mengambil alih HP."),
        IMING("Janji hadiah atau untung",
                "Ada janji hadiah, komisi, pinjaman, atau untung besar yang terlalu mudah."),
        SAMAR("Tulisannya disamarkan",
                "Sebagian kata ditulis aneh, misalnya huruf diganti angka, supaya lolos dari pemeriksaan."),
        /** Bukan label dataset. Dipakai saat pesan mirip contoh yang dilabeli pengguna sendiri. */
        DIAJARI("Mirip data yang kamu ajarkan",
                "Pesan ini mirip chat yang pernah kamu tandai sebagai penipuan."),
        /** Bukan label dataset. Dipakai saat model curiga tetapi aturan tidak menemukan tanda yang jelas. */
        MIRIP("Mirip pesan penipuan",
                "Susunan katanya mirip contoh penipuan yang dipelajari aplikasi, walau tidak ada tanda khusus yang menonjol.");

        public final String judul;
        public final String alasan;

        Tanda(String judul, String alasan) {
            this.judul = judul;
            this.alasan = alasan;
        }
    }

    public static final class Hasil {
        public final int skor;
        public final Tingkat tingkat;
        public final List<Tanda> tanda;
        /** Ada tanda yang jarang muncul di chat wajar, bukan sekadar minta transfer, terburu-buru, atau tautan pendek. */
        public final boolean khas;

        Hasil(int skor, Set<Tanda> tanda) {
            this(skor, tanda, false);
        }

        Hasil(int skor, Set<Tanda> tanda, boolean khas) {
            this.khas = khas;
            this.skor = skor;
            this.tingkat = skor >= BATAS_BAHAYA ? Tingkat.BAHAYA
                    : skor >= BATAS_HATI ? Tingkat.HATI_HATI : Tingkat.AMAN;
            this.tanda = Collections.unmodifiableList(new ArrayList<>(tanda));
        }
    }

    public static final int BATAS_HATI = 40;
    public static final int BATAS_BAHAYA = 70;
    private static final int MAKS_HURUF = 4000;

    static final Map<String, String> SINGKATAN = new HashMap<>();
    static {
        String[] s = {
            "tf=transfer", "trf=transfer", "trnsfer=transfer", "trans=transfer", "rek=rekening", "norek=rekening",
            "hub=hubungi", "menghub=hubungi", "hubungin=hubungi", "sgr=segera", "sgera=segera", "sgra=segera",
            "slmt=selamat", "slamat=selamat", "dpt=dapat", "dptkan=dapatkan", "mndptkan=mendapatkan",
            "mendptkan=mendapatkan", "mendpt=mendapat", "mndpt=mendapat", "mndptkn=mendapatkan", "mdptkan=mendapatkan",
            "mraih=meraih", "hdiah=hadiah", "hadia=hadiah", "plgn=pelanggan", "plg=pelanggan", "nsbh=nasabah",
            "no=nomor", "nmr=nomor", "nomer=nomor", "krm=kirim", "krim=kirim", "krmkan=kirimkan", "kirimin=kirimkan",
            "kasi=kasih", "ksh=kasih", "mnta=minta", "mint=minta", "skrg=sekarang", "skrng=sekarang", "skg=sekarang",
            "mlm=malam", "gk=tidak", "ga=tidak", "gak=tidak", "nggak=tidak", "engga=tidak", "tdk=tidak", "jgn=jangan",
            "jngn=jangan", "kpd=kepada", "utk=untuk", "u=untuk", "yg=yang", "dgn=dengan", "sdh=sudah", "udh=sudah",
            "udah=sudah", "dlm=dalam", "blokir=diblokir", "terblokir=diblokir", "mama=mamah", "mami=mamah", "ibu=mamah",
            "bapak=papah", "papa=papah", "ayah=papah", "hp=ponsel", "wa=whatsapp", "bs=bisa", "pinjem=pinjam",
            "minjem=pinjam", "pinjemin=pinjam", "pinjamin=pinjam", "jt=juta", "jta=juta", "trpilih=terpilih",
            "bayarin=bayar", "tlg=tolong", "tlong=tolong", "tolongin=tolong", "tlng=tolong", "pls=pulsa", "ditransfer=transfer", "pnjam=pinjam", "tnpa=tanpa", "pnjaman=pinjaman", "agunan=jaminan", "angunan=jaminan", "nomr=nomor", "nmor=nomor", "krtu=kartu", "rekning=rekening", "invest=investasi"
        };
        for (String p : s) {
            int i = p.indexOf('=');
            SINGKATAN.put(p.substring(0, i), p.substring(i + 1));
        }
    }

    private static Pattern p(String regex) {
        return Pattern.compile(regex);
    }

    static final Pattern URL = p(
            "(?:https?://|www\\.)[^\\s,]+|\\b[a-z0-9][a-z0-9-]*(?:\\.[a-z0-9-]+){0,8}\\.(?:com|net|org|info|id|co|me|ly|gl|tk|ml|ga|cf|gq|xyz|top|site|online|club|vip|shop|live|link|icu|cc|app|web|store|click|fun|pro|biz|io|cfd|sbs|buzz|lol|cam|rest|quest|bond|cyou|life|world|to|net|dev|it|de|us|run)\\b(?:/[^\\s,]*)?");
    static final Pattern RESMI = p(
            "(?:^|\\.)(?:go\\.id|ac\\.id|sch\\.id|mil\\.id|tsel\\.me|telkomsel\\.com|indosatooredoo\\.com|im3\\.id|xl\\.co\\.id|axis\\.co\\.id|axisworld\\.co\\.id|axisnet\\.id|tri\\.co\\.id|smartfren\\.com|by\\.u\\.id|bca\\.co\\.id|klikbca\\.com|bri\\.co\\.id|bni\\.co\\.id|bankmandiri\\.co\\.id|btn\\.co\\.id|btpn\\.com|jenius\\.com|cimbniaga\\.co\\.id|dana\\.id|ovo\\.id|gopay\\.co\\.id|gojek\\.com|grab\\.com|shopee\\.co\\.id|tokopedia\\.com|tokopedia\\.link|bukalapak\\.com|lazada\\.co\\.id|blibli\\.com|traveloka\\.com|tiket\\.com|jne\\.co\\.id|jnt\\.id|jet\\.co\\.id|sicepat\\.com|anteraja\\.id|posindonesia\\.co\\.id|google\\.com|youtube\\.com|youtu\\.be|goo\\.gle|whatsapp\\.com|instagram\\.com|facebook\\.com|tiktok\\.com|x\\.com|twitter\\.com|zoom\\.us|github\\.com|microsoft\\.com|office\\.com|line\\.me|binus\\.edu|spotify\\.com|pln\\.co\\.id|byu\\.id|myads\\.id|allobank\\.com|prakerja\\.go\\.id|indihome\\.co\\.id|kai\\.id|garuda-indonesia\\.com|maybank\\.co\\.id|danamon\\.co\\.id|permatabank\\.com|ocbc\\.id|bankbsi\\.co\\.id|seabank\\.co\\.id|linkaja\\.id|lazada\\.com|shopee\\.com|gofood\\.co\\.id|halodoc\\.com|netflix\\.com|apple\\.com)$");
    static final Pattern ISI_BEBAS = p("(?:^|\\.)(?:sites\\.google\\.com|docs\\.google\\.com|drive\\.google\\.com|forms\\.gle|github\\.io|notion\\.site|canva\\.site|typeform\\.com|jotform\\.com)$");
    static final Pattern MEREK_UTUH = p("(?:^|[^a-z])(?:bca|bri|bni|mandiri|dana|ovo|gopay|shopee|tokopedia|telkomsel|indosat|pln|bpjs|jnt|jne|bansos|undian|hadiah)(?:[^a-z]|$)");
    static final Pattern NOMOR_PANJANG = p("\\d(?:[ .-]?\\d){7,24}");
    static final Pattern PENDEK = p("(?:^|\\.)(?:bit\\.ly|s\\.id|tinyurl\\.com|goo\\.gl|cutt\\.ly|t\\.ly|is\\.gd|rb\\.gy|linktr\\.ee|wa\\.me|t\\.me|shorturl\\.at|heylink\\.me)$");
    static final Pattern GRATISAN = p("(?:blogspot|webs|jimdo|weebly|wixsite|wordpress|000webhostapp|netlify|vercel|pages|web|firebaseapp|site123|yolasite|webnode|ucoz)\\.(?:com|co\\.id|app|dev|tk|net|org)|\\.(?:tk|ml|ga|cf|gq|xyz|top|icu|club|vip|online|site|click|live|fun|shop|cfd|sbs|buzz|lol|cam|rest|quest|bond|cyou|life|world)$");
    /** Nama merek yang ditempeli kata atau angka lain, misalnya linkdana atau 2bukalapak. */
    static final Pattern TIRUAN = p("(?:link|klaim|cek|info|promo|resmi|layanan|cs|\\d)(?:dana|bca|bri|bni|mandiri|shopee|tokopedia|bukalapak|lazada|gopay|ovo|telkomsel|jnt|jne)|(?:dana|bca|bri|bni|mandiri|shopee|tokopedia|bukalapak|lazada|gopay|telkomsel|jnt|jne)(?:id|\\d|link|klaim|promo|resmi|kaget|info|care|bonus|gift)");
    static final Pattern MEREK = p("bca|bri|bni|mandiri|dana|ovo|gopay|shopee|tokopedia|telkomsel|indosat|tri|xl|pln|bpjs|pajak|jnt|jne|pos|undian|hadiah|promo|bansos|bukalapak|lazada|telegram|whatsapp|paket|kurir");

    static final Pattern APK = p("\\.apk\\b|\\b(?:install|instal|pasang|unduh|download|buka)\\b.{0,30}\\b(?:apk|aplikasi (?:di bawah|berikut|ini))\\b|\\bfile apk\\b");
    static final Pattern NAMA_APK = p("\\b(?:undangan|resi|paket|foto|surat tilang|tilang|tagihan|cek|lihat|tracking)[a-z0-9 _-]{0,40}\\.apk\\b");

    /** Meminta vote sering dipakai untuk mengambil alih akun WhatsApp. */
    static final Pattern VOTE = p("\\b(?:vote|voting|votenya|dukung(?:an)?)\\b.{0,70}\\b(?:anak|ponakan|keponakan|adik|adek|lomba|kontes|kompetisi)\\b");
    static final Pattern MASUK_AKUN = p("\\b(?:login|log in|masuk|kode|verifikasi)\\b");
    static final Pattern BAGI_LAYAR = p("\\b(?:anydesk|teamviewer|rustdesk|(?:berbagi|bagikan|share) (?:layar|screen)|screen ?shar\\w*)\\b");
    static final Pattern LUAR_LAPAK = p("\\b(?:jangan|tidak (?:usah|perlu|bisa)|tanpa|bukan)\\b.{0,25}\\b(?:lewat|via|melalui|pakai|di)\\b.{0,12}\\b(?:shopee|tokopedia|tokped|lazada|tiktok|bukalapak|blibli|olx|marketplace|rekber|cod)\\b.{0,80}\\b(?:langsung|transfer|rekening|pribadi|whatsapp)\\b|\\b(?:di ?luar|diluar) (?:aplikasi|shopee|tokopedia|marketplace)\\b");
    static final Pattern MUSIBAH = p("\\b(?:kecelakaan|igd|ugd|rumah sakit|operasi|kritis|ditangkap|ditilang)\\b.{0,90}\\b(?:transfer|kirim|uang|dp|\\d+ ?juta|biaya|rekening)\\b");
    static final Pattern PENGEMBALIAN = p("\\b(?:refund|pengembalian dana|pembatalan transaksi|membatalkan transaksi|paylater|kartu kredit|tagihan ganda|naik(?:kan)? limit|upgrade (?:akun|layanan)|perubahan tarif|tarif (?:transaksi|baru))\\b.{0,120}\\b(?:hubungi|klik|isi|telepon|chat|konfirmasi|balas|buka)\\b");
    static final Pattern KERJA_SOPAN = p("\\b(?:hrd|recruit\\w*|rekrut\\w*|agensi|perusahaan|tim (?:kami|sdm)|mitra|manajer)\\b.{0,160}\\b(?:paruh waktu|part ?time|(?:kerja|pekerjaan|tugas) (?:online|daring|sederhana|mudah)|waktu luang|penghasilan (?:tambahan|harian)|gaji harian|bekerja dari rumah)\\b|\\b(?:penghasilan|pendapatan|gaji) (?:tambahan|harian)\\b.{0,80}\\b(?:ponsel|rumah|menit|jam|whatsapp|telegram|hubungi)\\b|\\b(?:nonton|tonton|menonton)\\b.{0,40}\\b(?:drama|dracin|iklan|video)\\b.{0,60}\\b(?:dibayar|cuan|komisi|uang|penghasilan)\\b");
    static final Pattern TAGIH = p("\\b(?:sebar\\w*|disebar\\w*|viralkan|permalukan|hubungi semua|kirim ke semua)\\b.{0,50}\\b(?:kontak|data|foto|ktp|keluarga|teman|kantor|rekan)\\b|\\b(?:data|foto|ktp)\\b.{0,40}\\b(?:kami |akan |saya )?(?:sebar|disebar\\w*|viralkan)\\b|\\b(?:debt collector|dc lapangan|penagih(?:an)? lapangan)\\b.{0,80}\\b(?:rumah|kantor|datang|kunjung\\w*)\\b");

    static final Pattern BANSOS = p("\\b(?:bansos|blt|pkh|bpnt|prakerja|bantuan (?:sosial|pemerintah|internet|umkm|tunai|langsung)|dana (?:hibah|bantuan)|kuota gratis|subsidi)\\b.{0,220}\\b(?:daftar\\w*|pendaftaran|klaim|link|tautan|cek (?:nama|disini|di sini)|isi (?:data|formulir)|data diri|nik)\\b|\\b(?:daftar\\w*|pendaftaran|klaim)\\b.{0,60}\\b(?:bansos|blt|pkh|prakerja|bantuan (?:sosial|tunai|umkm))\\b");
    static final Pattern ALAMAT_PAKET = p("\\b(?:paket|kiriman|pengiriman|parsel|barang)\\b.{0,110}\\balamat\\b.{0,60}\\b(?:salah|tidak (?:lengkap|valid|jelas|ditemukan)|hilang|perbarui|memperbarui|memperbaharui|konfirmasi|periksa|lengkapi|ubah)\\b|\\b(?:paket|barang|kiriman)\\b.{0,60}\\b(?:tertahan|ditahan|tertukar|disita)\\b");
    static final Pattern TARIF = p("\\b(?:perubahan|berubah|diganti|di ganti|skema|kenaikan|penyesuaian|menyetujui|setuju)\\b.{0,60}\\btarif\\b.{0,160}\\b(?:setuju|konfirmasi|formulir|tautan|link|balas|\\d{2,3} ?(?:rb|ribu)|\\d{2,3}\\.000)|\\btarif\\b.{0,80}\\b150 ?(?:\\.000|rb|ribu)");
    static final Pattern AJAK_JUDI = p("\\b(?:daftar|link|tautan|bio|klik|gabung|join|kunjungi|hubungi|new ?member|promo|gratis)\\b");

    /** Pesan yang isinya memperingatkan soal penipuan, bukan melakukannya. */
    static final Pattern EDUKASI = p("\\b(?:hati-hati|hati hati|awas|waspada\\w*|mewaspadai)\\b.{0,60}\\b(?:modus|penipuan|penipu|hoaks|hoax)\\b|\\bmodus (?:penipuan|baru)\\b|\\bpatut dicurigai\\b|\\bjangan (?:pernah |sampai )?(?:diinstal|dibuka|diklik|di ?klik|klik|membayar di luar|bertransaksi di luar|percaya)\\b");

    private static final String RAHASIA = "(?:otp|kode (?:verifikasi|rahasia|akses|aktivasi)|(?:kode )?(?:6|enam|4|empat) (?:digit|angka)|pin(?! (?:pemenang|undian|bb)|[ :]*\\d)|password|kata sandi|cvv|cvc|m-?pin|nomor kartu|foto ktp|ktp|user ?id|kode (?:yang|sms|nya|itu))";
    static final Pattern LARANGAN = p(
            "(?:jangan|dilarang|tidak pernah|hindari|waspada|rahasiakan|bukan)[^.!?\\n]{0,70}(?:" + RAHASIA + "|siapa ?pun|penipuan|membagikan|memberikan|share)|" + RAHASIA + "[^.!?\\n]{0,40}(?:jangan|rahasiakan|bersifat rahasia)|(?:do not|don't|never) share");
    static final Pattern MINTA_DATA = p(
            "\\b(?:minta|kirim|kirimkan|kirimi|sebutkan|sebut|bacakan|balas|berikan|beri|kasih|infokan|info|masukkan|masukan|isi|isikan|konfirmasi|share|forward|copy|salin|fotokan|lengkapi|siapkan)\\b[^.!?\\n]{0,45}\\b" + RAHASIA + "\\b");
    static final Pattern KODE_NYASAR = p("\\b(?:kode|otp)\\b[^.!?\\n]{0,45}\\b(?:salah kirim|nyasar|masuk ke (?:nomor|ponsel|whatsapp|sms)|terkirim ke)\\b|\\b(?:salah kirim|nyasar|terkirim ke)\\b[^.!?\\n]{0,45}\\b(?:kode|otp)\\b");

    static final Pattern TRANSFER = p("\\b(?:transfer(?:kan)?|ditransfer|kirim(?:kan)? (?:uang|dana|dp)|uang(?:nya)? (?:di)?kirim|deposit|depo|top ?up|setor|bayar (?:dulu|biaya|admin|pajak|dp)|biaya (?:admin|administrasi|pendaftaran|pencairan|penebusan|pajak)|uang muka|pajak pemenang)\\b");
    static final Pattern REKENING = p("\\brekening(?:nya)?\\b.{0,40}\\d[\\d. -]{6,}\\d|\\b(?:bca|bri|bni|mandiri|bsi|danamon|seabank|dana|ovo|gopay)\\b.{0,30}\\d[\\d. -]{6,}\\d|(?<!\\d)\\d{8,30}(?!\\d).{0,20}\\b(?:a/?n|atas nama)\\b");
    /** "Uangnya transfer aja ke rekening ini": kalimat titipan yang dikirim acak ke banyak nomor. */
    static final Pattern UANG_NYASAR = p("\\buang(?:nya)?\\b.{0,25}\\b(?:transfer|kirim|dikirim)\\b.{0,20}\\b(?:aja|saja|ke ?sini|ke)\\b");
    static final Pattern PULSA = p("\\b(?:beli\\w*|bliin|isikan|isiin|kirim(?:kan)?|minta|pang\\w+keun|tolong)\\b.{0,30}\\bpulsa ?(?:\\d|\\b).{0,60}(?:\\d{9,}|nomor|dulu)");
    static final Pattern PINJAM = p("\\b(?:pinjam|pinjami|butuh|perlu)\\b.{0,20}\\b(?:uang|duit|dana|\\d+ ?(?:juta|rb|ribu|k))\\b");

    static final Pattern MENDESAK = p("\\b(?:segera|secepatnya|buruan|sekarang juga|hari ini juga|terakhir hari ini|hari terakhir|dalam (?:waktu )?(?:1x24|2x24|24|12|\\d) ?(?:jam|menit)|1x24 jam|jatuh tempo|darurat|urgent|penting|sebelum (?:hangus|terlambat)|jangan (?:tlp|telp)|batas waktu|jangan (?:telepon|telpon|nelpon|bilang|kasih tau|kasih tahu)|tong nelpon|lagi (?:rapat|meeting))\\b");
    static final Pattern MENGANCAM = p("\\b(?:(?:akan )?(?:diblokir|dinonaktifkan|ditangguhkan|dibekukan|dihapus|hangus)|surat (?:penangkapan|panggilan|tilang)|dilaporkan ke polisi|proses hukum|pencucian uang|denda|sebar(?:kan)? data|ditahan|bea cukai menahan)\\b");

    static final Pattern NOMOR_BARU = p("\\b(?:ini|ieu) (?:mamah|papah|kakak|adik|adek|om|tante|anak|aku|saya)\\b.{0,60}\\b(?:nomor (?:baru|teman|orang)|ganti nomor|ponsel.{0,12}(?:rusak|hilang|mati|jatuh))|\\b(?:ganti nomor|nomor baru|nomor (?:lama )?(?:hilang|rusak))\\b.{0,60}\\b(?:mamah|papah|mah|pah|kakak|simpan|tolong|pinjam)\\b|\\b(?:mah|pah|mamah|papah)\\b.{0,60}\\b(?:nomor baru|ganti nomor|ponsel.{0,12}(?:rusak|hilang|jatuh))\\b");
    static final Pattern PETUGAS = p("\\b(?:(?:saya|kami|ini|dari).{0,25}(?:pihak|petugas|admin|cs|customer service|operator|oprator|opoerator|kantor|call ?center|kepolisian|polda|polres|polisi|bea cukai|dukcapil|kantor pajak|djp|pln|bpjs|bank|kurir|ekspedisi)|(?:petugas|admin|cs|customer service) (?:bank|bca|bri|bni|mandiri|dana|ovo|shopee|telkomsel|pln|pajak|bpjs)|info(?:rmasi)? resmi|pesan resmi|pemberitahuan resmi)\\b");
    static final Pattern PERUSAHAAN = p("\\bpt ?\\.? ?[a-z]{2,}|\\b(?:tri|3) ?care\\b|\\btelkomsel ?poin");

    static final Pattern MENANG = p("\\b(?:pemenang|memenangkan|menang(?:kan)? (?:undian|hadiah)|terpilih|undian|pin (?:pemenang|undian|hadiah)|cek tunai|(?:mendapat|mendapatkan|dapat|dapatkan|meraih|raih|klaim|ambil|berhak (?:atas|menerima)).{0,30}(?:hadiah|mobil|toyota|honda|avanza|cek\\b|uang tunai|bansos|bantuan|iphone)|hadiah (?:ke|anda|kamu|1 unit|utama)|bonus poin plus|cek rp)\\b");
    static final Pattern KERJA = p("\\b(?:kerja|kerjaan|pekerjaan|lowongan|part ?time|paruh waktu|freelance|sampingan|tugas|misi)\\b.{0,90}\\b(?:komisi|(?:like|follow|subscribe|rating|review)\\b|(?:\\d+ ?(?:rb|ribu|k|juta)).{0,15}(?:per ?hari|/ ?hari|sehari|per tugas)|tanpa (?:modal|pengalaman|interview)|dari (?:rumah|ponsel))");
    static final Pattern CUAN = p("\\b(?:profit|untung|cuan|keuntungan|return|roi)\\b.{0,30}(?:\\d+ ?(?:%|persen|x lipat|juta|kali)|pasti|dijamin|konsisten|per hari|harian)|\\b(?:modal|titip dana|investasi)\\b.{0,40}\\b(?:jadi|kembali|balik|untung|profit)\\b.{0,20}(?:\\d|pasti)|\\bdijamin (?:untung|profit|cuan)\\b");
    /** Ajakan berjudi, bukan sekadar membicarakannya: istilah promosi bertemu ajakan, tautan, atau istilah promosi lain. */
    static final Pattern JUDI = p("\\b(?:gacor|maxwin|sbobet|freebet|scatter|jackpot|\\w*togel|angka jitu|slot|casino|kasino|judi|taruhan|bandar|rtp|mahjong|zeus|olympus)\\b.{0,80}\\b(?:gacor|maxwin|daftar|link|depo(?:sit)?|bonus|situs|terpercaya|bio|new ?member|jp|scatter|rtp|promo|freebet|cashback|garansi|modal|withdraw|wd|bocoran|pola|x\\d{2,})\\b|\\b(?:daftar|link|depo(?:sit)?|bonus|situs|promo|modal|bocoran|pola|main di)\\b.{0,60}\\b(?:gacor|maxwin|sbobet|freebet|jackpot|\\w*togel|slot|casino|kasino|judi online|bandar|rtp)\\b");
    static final Pattern PINJOL = p("\\b(?:kta|dana tunai|pinjaman|kredit|pinjam dana|modal usaha|dana cepat|dana kilat)\\b.{0,90}\\b(?:tanpa (?:jaminan|agunan|survey|survei|bi checking)|bunga|cair|langsung|proses|ktp|syarat|limit|solusi)\\b|\\btanpa (?:jaminan|agunan)\\b");

    static final Pattern NOMOR_HP = p("(?:\\+?62|\\b0)8\\d[\\d -]{7,12}\\d|\\b021[ -]?\\d{3,}");
    static final Pattern AJAKAN = p("\\b(?:klik|kunjungi|buka|akses|cek|hubungi|chat|whatsapp|login|daftar)\\b");

    private Detektor() { }

    /** Pola yang mendasari sebuah tanda, dipakai untuk menunjukkan bagian pesannya. */
    static Pattern[] pola(Tanda t) {
        switch (t) {
            case DATA: return new Pattern[]{MINTA_DATA, KODE_NYASAR, VOTE, BAGI_LAYAR};
            case TRANSFER: return new Pattern[]{LUAR_LAPAK, REKENING, UANG_NYASAR, PULSA, PINJAM, TRANSFER};
            case MENDESAK: return new Pattern[]{TAGIH, MUSIBAH, MENDESAK, MENGANCAM};
            case MENYAMAR: return new Pattern[]{NOMOR_BARU, TARIF, ALAMAT_PAKET, PENGEMBALIAN, PETUGAS};
            case IMING: return new Pattern[]{MENANG, BANSOS, KERJA, KERJA_SOPAN, CUAN, JUDI, PINJOL};
            default: return new Pattern[0];
        }
    }

    public static Hasil nilai(CharSequence pesan, Model model) {
        return nilai(pesan, model, null, false);
    }

    /** Aturan dan model digabung. Ambangnya dipilih dari validasi silang dan data pengembangan, bukan dari data ujian terkunci. */
    public static Hasil nilai(CharSequence pesan, Model model, Belajar belajar, boolean waspada) {
        Hasil aturan = nilaiAturan(pesan);
        if (model == null || pesan == null) return aturan;
        String teks = untukModel(pesan);
        double p = model.peluang(teks, belajar);
        int cocok = 0;
        if (belajar != null) {
            CharSequence awal = pesan.length() > Belajar.MAKS_HURUF ? pesan.subSequence(0, Belajar.MAKS_HURUF) : pesan;
            cocok = belajar.cocok(model.ember(awal == pesan ? teks : untukModel(awal)), jejak(awal));
        }
        int skor = aturan.skor;
        boolean adaTanda = !aturan.tanda.isEmpty();
        // Minta transfer, terburu-buru, atau tautan pendek juga lumrah, jadi belum cukup untuk menurunkan ambang.
        boolean khas = aturan.khas, kuat = khas || aturan.tanda.contains(Tanda.TRANSFER);
        double atas = waspada ? 0.7 : 0.8, tengah = waspada ? 0.5 : 0.6, bawah = waspada ? 0.3 : 0.4;
        if (p >= atas) skor = Math.max(skor, kuat ? 72 : 55);
        else if (p >= (adaTanda && !khas ? tengah + 0.1 : tengah) || p >= bawah && khas) skor = Math.max(skor, 45);
        // Label pengguna diikuti, kecuali tandanya sangat kuat: itu tetap diberi peringatan ringan.
        if (cocok > 0) skor = Math.max(skor, 72);
        if (cocok < 0) skor = aturan.skor >= BATAS_BAHAYA ? BATAS_HATI : Math.min(skor, BATAS_HATI - 1);
        EnumSet<Tanda> tanda = EnumSet.noneOf(Tanda.class);
        tanda.addAll(aturan.tanda);
        if (cocok > 0) tanda.add(Tanda.DIAJARI);
        if (tanda.isEmpty() && skor >= BATAS_HATI) tanda.add(Tanda.MIRIP);
        return new Hasil(skor, tanda);
    }

    public static Hasil nilaiAturan(CharSequence pesan) {
        EnumSet<Tanda> tanda = EnumSet.noneOf(Tanda.class);
        if (pesan == null) return new Hasil(0, tanda);
        String mentah = pesan.length() > MAKS_HURUF ? pesan.subSequence(0, MAKS_HURUF).toString() : pesan.toString();
        String kecil = bersih(mentah);

        int skor = 0;
        int skorTautan = nilaiTautan(kecil);
        boolean apk = NAMA_APK.matcher(kecil).find() || APK.matcher(kecil).find();
        String polos = URL.matcher(kecil).replaceAll(" ");
        List<Samaran.Ganti> samaran = Samaran.cari(polos);
        boolean samar = !samaran.isEmpty() || adaSerupa(mentah);
        String t = normal(Samaran.terapkan(polos, samaran));

        boolean larangan = LARANGAN.matcher(t).find();
        boolean mintaData = MINTA_DATA.matcher(LARANGAN.matcher(t).replaceAll(" ")).find() || KODE_NYASAR.matcher(t).find();
        boolean transfer = TRANSFER.matcher(t).find();
        boolean rekening = REKENING.matcher(t).find();
        boolean nyasar = UANG_NYASAR.matcher(t).find();
        boolean pulsa = PULSA.matcher(t).find();
        boolean pinjam = PINJAM.matcher(t).find();
        boolean desak = MENDESAK.matcher(t).find();
        boolean ancam = MENGANCAM.matcher(t).find();
        boolean nomorBaru = NOMOR_BARU.matcher(t).find();
        boolean petugas = PETUGAS.matcher(t).find();
        boolean perusahaan = PERUSAHAAN.matcher(t).find();
        boolean menang = MENANG.matcher(t).find();
        boolean kerja = KERJA.matcher(t).find();
        boolean cuan = CUAN.matcher(t).find();
        boolean judi = JUDI.matcher(t).find();
        boolean pinjol = PINJOL.matcher(t).find();
        boolean vote = VOTE.matcher(t).find();
        boolean layar = BAGI_LAYAR.matcher(t).find();
        boolean luar = LUAR_LAPAK.matcher(t).find();
        boolean musibah = MUSIBAH.matcher(t).find();
        boolean kembali = PENGEMBALIAN.matcher(t).find();
        boolean tagih = TAGIH.matcher(t).find();
        if (!kerja) kerja = KERJA_SOPAN.matcher(t).find();
        boolean kontak = NOMOR_HP.matcher(t).find();

        if (mintaData) { skor += 45; tanda.add(Tanda.DATA); }
        if (layar) { skor += 35; tanda.add(Tanda.DATA); }
        if (vote && (skorTautan >= 10 || MASUK_AKUN.matcher(t).find())) { skor += 45; tanda.add(Tanda.DATA); }
        if (luar) { skor += 45; tanda.add(Tanda.TRANSFER); }
        if (transfer || rekening || pulsa || pinjam || nyasar) {
            skor += rekening && transfer ? 30 : 20;
            if (rekening && !transfer) skor += 5;
            if (pulsa) skor += 22;
            if (nyasar && rekening) skor += 20;
            tanda.add(Tanda.TRANSFER);
        }
        if (desak || ancam) { skor += ancam ? 25 : 12; tanda.add(Tanda.MENDESAK); }
        if (tagih) { skor += 45; tanda.add(Tanda.MENDESAK); }
        if (musibah && (transfer || rekening || pinjam)) { skor += 25; tanda.add(Tanda.MENDESAK); }
        if (nomorBaru) { skor += 35; tanda.add(Tanda.MENYAMAR); }
        else if (petugas) { skor += 20; tanda.add(Tanda.MENYAMAR); }
        else if (perusahaan && (menang || mintaData)) { skor += 15; tanda.add(Tanda.MENYAMAR); }
        if (kembali && (kontak || skorTautan >= 10)) { skor += 35; tanda.add(Tanda.MENYAMAR); }
        if (TARIF.matcher(t).find()) { skor += 42; tanda.add(Tanda.MENYAMAR); }
        if (ALAMAT_PAKET.matcher(t).find()) { skor += skorTautan >= 10 || kontak || transfer ? 38 : 15; tanda.add(Tanda.MENYAMAR); }
        if (samar) { skor += 20; tanda.add(Tanda.SAMAR); }
        if (apk) { skor += 60; tanda.add(Tanda.TAUTAN); }
        else if (skorTautan > 0) { skor += skorTautan; if (skorTautan >= 15) tanda.add(Tanda.TAUTAN); }
        if (menang) skor += 38;
        if (kerja) skor += 40;
        if (cuan) skor += 42;
        // Orang yang sekadar bercerita atau mengeluh soal judi tidak dituduh.
        judi = judi && (skorTautan >= 10 || kontak || AJAK_JUDI.matcher(t).find() || t.length() < 90);
        if (judi) skor += 45;
        if (pinjol) skor += 38;
        boolean bansos = BANSOS.matcher(t).find();
        if (bansos) skor += skorTautan >= 10 || desak ? 38 : 30;
        if (menang || bansos || kerja || cuan || judi || pinjol) {
            tanda.add(Tanda.IMING);
            if (kontak) skor += 12;
        }
        // Ancaman yang menyuruh membuka tautan tak dikenal adalah pola phishing paling umum.
        if (ancam && skorTautan >= 10 && AJAKAN.matcher(t).find()) skor += 15;

        // Peringatan resmi ("jangan berikan OTP") tidak boleh ikut dituduh.
        if (larangan && !mintaData && !apk && skorTautan < 15) skor -= 40;

        if (!mintaData && !menang && !nomorBaru && EDUKASI.matcher(t).find() && skorTautan < 10 && !kontak && !rekening) {
            skor -= 60;
            if (skor < BATAS_HATI) tanda.clear();
        }

        boolean khas = false;
        for (Tanda x : tanda) khas |= x != Tanda.TRANSFER && x != Tanda.MENDESAK && (x != Tanda.TAUTAN || apk || skorTautan > 15);
        return new Hasil(Math.max(0, Math.min(100, skor)), tanda, khas);
    }

    /** Nama domain yang sebenarnya dibuka. Bagian sebelum @ hanya hiasan: "bca.co.id@situs-lain.top" membuka situs-lain.top. */
    static String host(String tautan) {
        return tautan.replaceFirst("^https?://", "").replaceFirst("[/?#].*$", "").replaceFirst("^.*@", "").replaceFirst(":.*$", "")
                .replaceFirst("^www\\.", "").replaceFirst("\\.+$", "");
    }

    /** Domain tak resmi dan nomor panjang di pesan. Dipakai supaya label "bukan penipuan" tidak berlaku untuk tautan atau rekening lain. */
    static java.util.Set<String> jejak(CharSequence pesan) {
        java.util.Set<String> h = new java.util.HashSet<>();
        String kecil = bersih(pesan.length() > MAKS_HURUF ? pesan.subSequence(0, MAKS_HURUF).toString() : pesan.toString());
        Matcher m = URL.matcher(kecil);
        while (m.find()) if (nilaiTautan(m.group()) > 0) h.add(host(m.group()));
        m = NOMOR_PANJANG.matcher(URL.matcher(kecil).replaceAll(" "));
        while (m.find()) h.add(m.group().replaceAll("[^0-9]", ""));
        return h;
    }

    static int nilaiTautan(String teks) {
        int tertinggi = 0;
        Matcher m = URL.matcher(teks);
        while (m.find()) {
            String host = host(m.group());
            int nilai;
            // Siapa pun bisa membuat halaman di sini, jadi nama domainnya tidak menjamin apa-apa.
            if (ISI_BEBAS.matcher(host).find()) nilai = MEREK_UTUH.matcher(m.group()).find() ? 35 : 10;
            else if (RESMI.matcher(host).find()) nilai = 0;
            else if (GRATISAN.matcher(host).find()) nilai = MEREK.matcher(host).find() ? 45 : 25;
            else if (PENDEK.matcher(host).find()) nilai = 15;
            else nilai = MEREK.matcher(host).find() && (host.indexOf('-') >= 0 || TIRUAN.matcher(host).find()) ? 35 : 10;
            tertinggi = Math.max(tertinggi, nilai);
        }
        return tertinggi;
    }

    /** Teks yang dibaca model: tautan diganti jenisnya, singkatan dibuka. */
    public static String untukModel(CharSequence pesan) {
        String kecil = bersih(pesan.length() > MAKS_HURUF ? pesan.subSequence(0, MAKS_HURUF).toString() : pesan.toString());
        Matcher m = URL.matcher(kecil);
        StringBuffer b = new StringBuffer();
        while (m.find()) {
            int n = nilaiTautan(m.group());
            m.appendReplacement(b, n == 0 ? " tautanresmi " : n >= 25 ? " tautangratisan " : n == 15 ? " tautanpendek " : " tautanlain ");
        }
        m.appendTail(b);
        return normal(Samaran.terapkan(b.toString(), Samaran.cari(b.toString())));
    }

    /** Huruf Kiril atau Yunani yang menempel pada huruf Latin. */
    private static boolean adaSerupa(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Samaran.serupa(s.charAt(i)) == s.charAt(i)) continue;
            char a = i > 0 ? s.charAt(i - 1) : ' ', b = i + 1 < s.length() ? s.charAt(i + 1) : ' ';
            if (a >= 'a' && a <= 'z' || a >= 'A' && a <= 'Z' || b >= 'a' && b <= 'z' || b >= 'A' && b <= 'Z') return true;
        }
        return false;
    }

    /** Huruf kecil, bentuk Unicode disamakan, karakter tak terlihat dibuang. */
    static String bersih(String s) {
        String t = Normalizer.normalize(s, Normalizer.Form.NFKC)
                .replaceAll("[\\u200B-\\u200F\\u2060\\uFEFF\\u00AD\\u0300-\\u036F]", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ").trim();
        StringBuilder b = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) b.append(Samaran.serupa(t.charAt(i)));
        return b.toString();
    }

    /** Singkatan dibuka dan huruf berulang dirapikan: "slmtttt dpt hdiah" menjadi "selamat dapat hadiah". */
    static String normal(String s) {
        String t = s.replaceAll("([a-z])\\1{2,}", "$1").replaceAll("[*_~\"'`]+", "");
        StringBuilder b = new StringBuilder(t.length() + 32);
        Matcher m = p("[a-z]+|[^a-z]+").matcher(t);
        while (m.find()) {
            String k = m.group();
            String g = SINGKATAN.get(k);
            b.append(g == null ? k : g);
        }
        return b.toString().replaceAll("\\s+", " ").trim();
    }
}
