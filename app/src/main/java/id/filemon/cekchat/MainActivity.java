package id.filemon.cekchat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public class MainActivity extends Activity {
    private static final String CONTOH = "Mah ini aku, hp ku rusak. Ini nomor baru aku ya. Bisa transfer 2jt dulu? urgent";
    private static final String[] NAMA = {"Beranda", "Riwayat", "Periksa", "Kenali"};
    private static final int[] IKON = {R.drawable.ic_beranda, R.drawable.ic_riwayat, R.drawable.ic_periksa, R.drawable.ic_kenali};

    private int tab;
    private FrameLayout isi;
    private LinearLayout nav;
    private String keadaan = "";
    private final Handler jam = new Handler(Looper.getMainLooper());
    private final Runnable pantau = new Runnable() {
        @Override
        public void run() {
            if (tab < 2 && !keadaanKini().equals(keadaan)) gambar();
            jam.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        if (s != null) tab = s.getInt("tab");
        DataBelajar.belajar(this, null);
        LinearLayout akar = Ui.kolom(this);
        isi = new FrameLayout(this);
        akar.addView(isi, new LinearLayout.LayoutParams(-1, 0, 1));
        akar.addView(Ui.garis(this));
        nav = new LinearLayout(this);
        nav.setBackgroundColor(Ui.w(this, R.color.muka));
        akar.addView(nav, new LinearLayout.LayoutParams(-1, -2));
        setContentView(akar);
        Ui.bilahTerang(this);
    }

    @Override
    protected void onSaveInstanceState(Bundle s) {
        super.onSaveInstanceState(s);
        s.putInt("tab", tab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Pesan yang sedang diketik di Periksa tidak boleh hilang saat pengguna kembali dari aplikasi chat.
        if (tab != 2 || isi.getChildCount() == 0) gambar();
        if (bolehBaca() && !Diagnosa.tersambung) NotificationListenerService.requestRebind(layanan());
        jam.postDelayed(pantau, 1500);
    }

    @Override
    protected void onPause() {
        super.onPause();
        jam.removeCallbacks(pantau);
    }

    @Override
    public void onBackPressed() {
        if (tab == 0) super.onBackPressed();
        else pindah(0);
    }

    void pindah(int t) {
        tab = t;
        isi.removeAllViews();
        gambar();
    }

    private void gambar() {
        int geser = isi.getChildCount() > 0 && isi.getChildAt(0) instanceof ScrollView ? isi.getChildAt(0).getScrollY() : 0;
        ScrollView baru = tab == 0 ? beranda() : tab == 1 ? riwayat() : tab == 2 ? periksa() : kenali();
        isi.removeAllViews();
        isi.addView(baru, new FrameLayout.LayoutParams(-1, -1));
        if (geser > 0) baru.post(() -> baru.scrollTo(0, geser));
        nav.removeAllViews();
        for (int i = 0; i < NAMA.length; i++) {
            final int n = i;
            boolean pilih = i == tab;
            LinearLayout b = Ui.kolom(this);
            b.setGravity(Gravity.CENTER);
            b.setMinimumHeight(Ui.dp(this, 68));
            FrameLayout w = new FrameLayout(this);
            if (pilih) w.setBackground(Ui.kotak(this, Ui.w(this, R.color.kuning), 0, 16));
            ImageView g = Ui.ikon(this, IKON[i], R.color.redup, 24);
            if (pilih) g.setImageTintList(android.content.res.ColorStateList.valueOf(0xFF12303A));
            w.addView(g, new FrameLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24), Gravity.CENTER));
            b.addView(w, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 32)));
            TextView t = Ui.teks(this, NAMA[i], 14, pilih ? R.color.tinta : R.color.redup, pilih ? 700 : 600);
            t.setGravity(Gravity.CENTER);
            t.setMaxLines(1);
            b.addView(t);
            b.setSelected(pilih);
            b.setContentDescription(NAMA[i] + (pilih ? ", sedang dibuka" : ""));
            b.setBackground(Ui.riak(this, new android.graphics.drawable.ColorDrawable(0), 0));
            b.setOnClickListener(v -> { if (tab != n) pindah(n); });
            nav.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
    }

    private LinearLayout berjudul(String j, String ket) {
        LinearLayout l = Ui.halaman(this);
        Ui.pasang(l, Ui.judul(this, j, 32, R.color.tinta), 0);
        if (ket != null) Ui.pasang(l, Ui.teks(this, ket, 17, R.color.redup, 400), 8);
        return l;
    }

    // Beranda

    private ScrollView beranda() {
        boolean baca = bolehBaca(), kirim = bolehKirim(), putus = baca && kirim && !Diagnosa.tersambung, aktif = baca && kirim && !putus;
        keadaan = keadaanKini();
        LinearLayout semua = Ui.kolom(this);
        LinearLayout atas = Ui.kolom(this);
        atas.setBackgroundColor(Ui.w(this, R.color.petrol));
        Ui.tepi(atas, 20, 10, 8, 28);
        LinearLayout merek = Ui.baris(this);
        ImageView atur = Ui.ikon(this, R.drawable.ic_setelan, R.color.di_petrol, 48);
        Ui.tepi(atur, 12, 12, 12, 12);
        atur.setContentDescription("Setelan");
        atur.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        atur.setBackground(Ui.riak(this, new android.graphics.drawable.ColorDrawable(0), 24));
        atur.setOnClickListener(v -> startActivity(new Intent(this, SetelanActivity.class)));
        View titik = new View(this);
        titik.setBackground(Ui.kotak(this, Ui.w(this, R.color.kuning), 0, 2));
        TextView v0 = Ui.judul(this, "Verity", 20, R.color.di_petrol);
        merek.addView(v0, new LinearLayout.LayoutParams(0, -2, 1));
        merek.addView(atur);
        Ui.pasang(atas, merek, 0);
        Ui.pasang(atas, Ui.judul(this, aktif ? "Penjagaan aktif" : putus ? "Belum tersambung" : "Penjagaan belum aktif", 38, R.color.di_petrol), 28);
        LinearLayout.LayoutParams g = new LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 5));
        g.topMargin = Ui.dp(this, 14);
        if (aktif) atas.addView(titik, g);
        Ui.pasang(atas, Ui.teks(this, aktif ? "Chat baru di " + daftar() + " diperiksa otomatis di HP ini."
                : putus ? "Izinnya sudah ada, tapi Android belum menyalakannya. Tunggu beberapa detik atau tekan tombol di bawah."
                : "Dua langkah singkat, lalu Verity menjaga chat kamu di latar belakang.", 18, R.color.di_petrol, 400), 14);
        if (aktif) {
            int n = Diagnosa.mingguIni(this), m = Riwayat.mingguIni(this);
            Ui.pasang(atas, Ui.teks(this, n == 0 ? Diagnosa.ringkas(this) : n + " chat diperiksa dalam 7 hari, " + (m == 0 ? "tidak ada yang mencurigakan." : m + " mencurigakan."), 16, R.color.di_petrol_redup, 600), 14);
        }
        semua.addView(atas);

        LinearLayout l = Ui.halaman(this);
        if (putus) Ui.pasang(l, Ui.tombol(this, "Sambungkan ulang", true, v -> sambungUlang()), 0);
        else if (!aktif) langkahAwal(l, kirim, baca);
        else {
            Ui.pasang(l, Ui.tombol(this, "Periksa pesan sendiri", true, v -> pindah(2)), 0);
        }
        riwayat(l, aktif);
        semua.addView(l);
        LinearLayout luar = semua;
        ScrollView s = new ScrollView(this);
        s.addView(luar);
        return s;
    }

    private String daftar() {
        StringBuilder b = new StringBuilder();
        java.util.ArrayList<String> n = new java.util.ArrayList<>();
        for (String x : Setelan.PILIHAN.keySet()) if (Setelan.dipantau(this, x)) n.add(x);
        if (n.isEmpty()) return "aplikasi yang kamu pilih";
        for (int i = 0; i < n.size(); i++) b.append(i == 0 ? "" : i == n.size() - 1 ? (n.size() > 2 ? ", dan " : " dan ") : ", ").append(n.get(i));
        return b.toString();
    }

    private void langkahAwal(LinearLayout l, boolean kirim, boolean baca) {
        langkahIzin(l, 1, "Izinkan menampilkan peringatan", "Supaya peringatannya muncul di layar.", kirim, !kirim, "Izinkan", v -> mintaKirim());
        langkahIzin(l, 2, "Izinkan membaca notifikasi", "Verity menilai chat dari notifikasinya. Hanya chat yang mencurigakan yang dicatat, di HP ini saja.", baca, kirim && !baca, "Buka setelan", v -> bukaAksesNotifikasi());
        if (kirim && !baca && Build.VERSION.SDK_INT >= 33) {
            Ui.pasang(l, Ui.teks(this, "Tombol Verity abu-abu atau ditolak? Buka Info aplikasi, tekan titik tiga di kanan atas, pilih \"Izinkan setelan terbatas\", lalu ulangi langkah 2.", 16, R.color.redup, 400), 18);
            Ui.pasang(l, Ui.tombol(this, "Buka Info aplikasi", false, v -> Saran.buka(this, new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)))), 12);
        }
    }

    private void langkahIzin(LinearLayout l, int no, String j, String ket, boolean beres, boolean giliran, String tombol, View.OnClickListener aksi) {
        LinearLayout b = new LinearLayout(this);
        b.setBaselineAligned(false);
        FrameLayout f = new FrameLayout(this);
        f.setBackground(Ui.kotak(this, Ui.w(this, beres ? R.color.aman : giliran ? R.color.kuning : R.color.garis), 0, 18));
        if (beres) {
            ImageView c = Ui.ikon(this, R.drawable.ic_centang, R.color.latar, 22);
            f.addView(c, new FrameLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22), Gravity.CENTER));
        } else {
            TextView n = Ui.teks(this, String.valueOf(no), 17, R.color.tinta, 900);
            if (giliran) n.setTextColor(0xFF12303A);
            f.addView(n, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        }
        b.addView(f, new LinearLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36)));
        LinearLayout k = Ui.kolom(this);
        k.addView(Ui.teks(this, j, 19, R.color.tinta, 700));
        Ui.pasang(k, Ui.teks(this, beres ? "Sudah diizinkan" : ket, 16, R.color.redup, 400), 2);
        if (giliran) Ui.pasang(k, Ui.tombol(this, tombol, true, aksi), 14);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.leftMargin = Ui.dp(this, 14);
        b.addView(k, p);
        Ui.pasang(l, b, no == 1 ? 0 : 26);
    }

    private void riwayat(LinearLayout l, boolean aktif) {
        List<List<Riwayat.Catatan>> semua = Riwayat.perPengirim(this);
        if (semua.isEmpty() && !aktif) return;
        Ui.pasang(l, Ui.judul(this, "Chat mencurigakan terakhir", 22, R.color.tinta), 36);
        if (semua.isEmpty()) {
            Ui.pasang(l, Ui.teks(this, "Belum ada. Kalau ada, pengirim dan alasannya muncul di sini.", 17, R.color.redup, 400), 8);
            Ui.pasang(l, Ui.tautan(this, "Lihat contoh peringatan", v -> {
                Riwayat.Asal x = new Riwayat.Asal();
                x.aplikasi = "Contoh";
                x.pengirim = "+62 812-0000-0000";
                x.pesan = CONTOH;
                Peringatan.tampilkan(this, x, Detektor.nilaiAturan(CONTOH));
                gambar();
            }), 4);
            return;
        }
        Ui.pasang(l, daftarChat(semua, 3), 14);
        if (semua.size() > 3) Ui.pasang(l, Ui.tautan(this, "Lihat semua riwayat", v -> pindah(1)), 6);
    }

    private View daftarChat(List<List<Riwayat.Catatan>> semua, int maks) {
        LinearLayout d = Ui.kartu(this);
        for (int i = 0; i < Math.min(maks, semua.size()); i++) {
            long id = semua.get(i).get(0).id;
            if (i > 0) d.addView(Ui.garis(this));
            d.addView(Ui.barisRiwayat(this, semua.get(i), v -> startActivity(new Intent(this, DetailActivity.class).putExtra(DetailActivity.ID, id))));
        }
        return d;
    }

    // Riwayat

    private ScrollView riwayat() {
        keadaan = keadaanKini();
        List<List<Riwayat.Catatan>> semua = Riwayat.perPengirim(this);
        LinearLayout l = berjudul("Riwayat", semua.isEmpty() ? "Belum ada chat yang mencurigakan. Kalau ada, kamu bisa melihat siapa pengirimnya, isi chatnya, dan alasannya di sini."
                : "Siapa saja yang mengirim chat mencurigakan. Tersimpan 30 hari di HP ini.");
        if (semua.isEmpty()) return Ui.gulir(this, l);
        Ui.pasang(l, daftarChat(semua, 200), 22);
        Ui.pasang(l, Ui.tautan(this, "Hapus semua riwayat", v -> new AlertDialog.Builder(this).setTitle("Hapus semua riwayat?")
                .setMessage("Catatan chat mencurigakan akan dihapus dan tidak bisa dikembalikan. Chat aslinya dan data belajar tidak ikut terhapus.")
                .setPositiveButton("Hapus riwayat", (x, y) -> { Riwayat.hapus(this); gambar(); })
                .setNegativeButton("Batal", null).show()), 10);
        return Ui.gulir(this, l);
    }

    // Periksa

    private ScrollView periksa() {
        LinearLayout l = berjudul("Periksa pesan", "Tekan lama pesannya di aplikasi chat, pilih Salin, lalu tekan Tempel di sini.");
        LinearLayout p = Ui.kolom(this);
        Ui.pasang(l, p, 22);
        new PanelPeriksa(this, p);
        Ui.pasang(l, Ui.judul(this, "Ajari Verity", 22, R.color.tinta), 40);
        Ui.pasang(l, Ui.teks(this, "Punya contoh chat penipuan yang belum dikenali? Masukkan dan beri label, supaya Verity makin pintar di HP ini.", 17, R.color.redup, 400), 6);
        Ui.pasang(l, Ui.tombol(this, "Tambah data belajar", false, v -> startActivity(new Intent(this, AjariActivity.class))), 14);
        return Ui.gulir(this, l);
    }

    // Kenali

    private ScrollView kenali() {
        LinearLayout l = berjudul("Kenali modusnya", "Tekan salah satu untuk melihat contoh dan cara menghadapinya.");
        LinearLayout d = Ui.kartu(this);
        for (int i = 0; i < Modus.SEMUA.length; i++) {
            Modus m = Modus.SEMUA[i];
            if (i > 0) d.addView(Ui.garis(this));
            LinearLayout b = Ui.baris(this), t = Ui.kolom(this), buka = Ui.kolom(this);
            Ui.tepi(b, 16, 16, 12, 16);
            t.addView(Ui.teks(this, m.judul, 18, R.color.tinta, 700));
            ImageView g = Ui.ikon(this, R.drawable.ic_buka, R.color.redup, 24);
            b.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            b.addView(g);
            b.setBackground(Ui.riak(this, new android.graphics.drawable.ColorDrawable(0), 0));
            Ui.tepi(buka, 16, 0, 16, 20);
            TextView c = Ui.teks(this, m.contoh, 17, R.color.tinta, 600);
            Ui.tepi(c, 16, 13, 16, 14);
            android.graphics.drawable.GradientDrawable w = Ui.kotak(this, Ui.w(this, R.color.latar), 0, 18);
            float r = Ui.dp(this, 18), k = Ui.dp(this, 4);
            w.setCornerRadii(new float[]{r, r, r, r, r, r, k, k});
            c.setBackground(w);
            Ui.pasang(buka, c, 0);
            Ui.pasang(buka, Ui.teks(this, "Cirinya", 16, R.color.redup, 700), 14);
            Ui.pasang(buka, Ui.teks(this, m.ciri, 17, R.color.tinta, 400), 1);
            Ui.pasang(buka, Ui.teks(this, "Yang dilakukan", 16, R.color.redup, 700), 12);
            Ui.pasang(buka, Ui.teks(this, m.lakukan, 17, R.color.tinta, 400), 1);
            buka.setVisibility(View.GONE);
            b.setContentDescription(m.judul + ", tertutup");
            b.setOnClickListener(v -> {
                boolean mau = buka.getVisibility() != View.VISIBLE;
                buka.setVisibility(mau ? View.VISIBLE : View.GONE);
                g.setRotation(mau ? 180 : 0);
                b.setContentDescription(m.judul + (mau ? ", terbuka" : ", tertutup"));
            });
            d.addView(b);
            d.addView(buka);
        }
        Ui.pasang(l, d, 22);
        Saran.telanjur(this, l);
        return Ui.gulir(this, l);
    }

    // Izin dan layanan

    private String keadaanKini() {
        return bolehBaca() + "|" + bolehKirim() + "|" + Diagnosa.tersambung + "|" + Diagnosa.ringkas(this) + "|" + Diagnosa.mingguIni(this) + "|" + Riwayat.mingguIni(this);
    }

    private ComponentName layanan() {
        return new ComponentName(this, PembacaNotifikasi.class);
    }

    private boolean bolehKirim() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        return nm.areNotificationsEnabled() && !Peringatan.dibisukan(this);
    }

    private boolean bolehBaca() {
        if (Build.VERSION.SDK_INT >= 27) return getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(layanan());
        String aktif = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return aktif != null && aktif.contains(layanan().flattenToString());
    }

    private void sambungUlang() {
        PackageManager pm = getPackageManager();
        pm.setComponentEnabledSetting(layanan(), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
        pm.setComponentEnabledSetting(layanan(), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        NotificationListenerService.requestRebind(layanan());
        Toast.makeText(this, "Menyambungkan. Tunggu beberapa detik.", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int kode, String[] izin, int[] jawaban) {
        super.onRequestPermissionsResult(kode, izin, jawaban);
        if (jawaban.length > 0 && jawaban[0] != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= 33
                && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) bukaSetelanNotifikasi();
        gambar();
    }

    private void mintaKirim() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {
            bukaSetelanNotifikasi();
        }
    }

    private void bukaSetelanNotifikasi() {
        Saran.buka(this, new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }

    private void bukaAksesNotifikasi() {
        new AlertDialog.Builder(this)
                .setTitle("Kenapa perlu izin ini?")
                .setMessage("Android akan memberi Verity akses ke semua notifikasi di HP ini. Verity hanya menilai aplikasi chat yang kamu pilih. "
                        + "Chat yang mencurigakan dicatat di HP ini supaya bisa kamu lihat lagi, dan Verity tidak punya akses internet.")
                .setPositiveButton("Buka setelan", (d, w) -> Saran.buka(this, new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)))
                .setNegativeButton("Nanti saja", null)
                .show();
    }

    static String waktu(long ms) {
        long menit = (System.currentTimeMillis() - ms) / 60000;
        if (menit < 1) return "baru saja";
        if (menit < 60) return menit + " menit lalu";
        if (menit < 24 * 60) return menit / 60 + " jam lalu";
        return new java.text.SimpleDateFormat("d MMM, HH.mm", new java.util.Locale("id", "ID")).format(new java.util.Date(ms));
    }
}
