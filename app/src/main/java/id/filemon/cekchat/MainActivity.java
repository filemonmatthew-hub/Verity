package id.filemon.cekchat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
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
import android.text.InputType;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.List;

public class MainActivity extends Activity {
    private static final String CONTOH = "Mah ini aku, hp ku rusak. Ini nomor baru aku ya. Bisa transfer 2jt dulu? urgent";

    private LinearLayout status, hasil, riwayat;
    private String keadaan = "";
    private final Handler jam = new Handler(Looper.getMainLooper());
    private final Runnable pantau = new Runnable() {
        @Override
        public void run() {
            String kini = keadaanKini();
            if (!kini.equals(keadaan)) {
                gambarStatus();
                gambarRiwayat();
            }
            jam.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout l = Ui.layar(this);
        Ui.pasang(l, Ui.teks(this, "Cek Chat", 30, Ui.TINTA, true), 0);

        status = Ui.kolom(this);
        Ui.pasang(l, status, 16);

        Ui.pasang(l, Ui.teks(this, "Cek pesan sendiri", 20, Ui.TINTA, true), 36);
        EditText kotak = new EditText(this);
        kotak.setHint("Tempel pesan yang mencurigakan");
        kotak.setTextSize(16);
        kotak.setTextColor(Ui.TINTA);
        kotak.setHintTextColor(Ui.REDUP);
        kotak.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        kotak.setSaveEnabled(false);
        kotak.setMinLines(3);
        kotak.setMaxLines(8);
        kotak.setGravity(Gravity.TOP | Gravity.START);
        int p = Ui.dp(this, 14);
        kotak.setPadding(p, p, p, p);
        kotak.setBackground(Ui.kotak(this, Ui.PUTIH, Ui.GARIS));
        Ui.pasang(l, kotak, 10);
        hasil = Ui.kolom(this);
        Ui.pasang(l, Ui.tombol(this, "Cek pesan", true, v -> cek(kotak.getText().toString())), 10);
        Ui.pasang(l, hasil, 0);

        riwayat = Ui.kolom(this);
        Ui.pasang(l, riwayat, 36);

        Ui.pasang(l, Ui.teks(this, "Isi chat dinilai di HP ini, tidak disimpan, dan tidak dikirim ke mana pun. "
                + "Aplikasi ini bisa salah, jadi chat tanpa peringatan belum tentu aman.", 14, Ui.REDUP, false), 36);
    }

    @Override
    protected void onResume() {
        super.onResume();
        gambarStatus();
        gambarRiwayat();
        if (bolehBaca() && !Diagnosa.tersambung) NotificationListenerService.requestRebind(layanan());
        jam.postDelayed(pantau, 1500);
    }

    @Override
    protected void onPause() {
        super.onPause();
        jam.removeCallbacks(pantau);
    }

    private String keadaanKini() {
        return bolehBaca() + "|" + bolehKirim() + "|" + Diagnosa.tersambung + "|" + Diagnosa.ringkas(this);
    }

    private ComponentName layanan() {
        return new ComponentName(this, PembacaNotifikasi.class);
    }

    private boolean bolehKirim() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        return nm.areNotificationsEnabled() && !Peringatan.dibisukan(this);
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
        if (jawaban.length > 0 && jawaban[0] != PackageManager.PERMISSION_GRANTED
                && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) bukaSetelanNotifikasi();
        gambarStatus();
    }

    private boolean bolehBaca() {
        if (Build.VERSION.SDK_INT >= 27) return getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(layanan());
        String aktif = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return aktif != null && aktif.contains(layanan().flattenToString());
    }

    private void gambarStatus() {
        status.removeAllViews();
        boolean baca = bolehBaca();
        boolean kirim = bolehKirim();
        boolean putus = baca && kirim && !Diagnosa.tersambung;
        boolean aktif = baca && kirim && !putus;
        keadaan = keadaanKini();

        LinearLayout k = Ui.kolom(this);
        int p = Ui.dp(this, 18);
        k.setPadding(p, p, p, p);
        k.setBackground(Ui.kotak(this, aktif ? Ui.HIJAU : putus ? Ui.KUNING : Ui.BIRU, 0));
        Ui.pasang(k, Ui.teks(this, aktif ? "Penjagaan aktif" : putus ? "Izin ada, tapi belum tersambung" : "Penjagaan belum aktif", 24, Ui.PUTIH, true), 0);
        Ui.pasang(k, Ui.teks(this, aktif
                ? "Chat baru di WhatsApp, Telegram, dan SMS dicek otomatis dari notifikasinya."
                : putus ? "Android belum menyalakan pembaca notifikasinya. Tunggu beberapa detik, atau tekan Sambungkan ulang."
                : "Selesaikan langkah di bawah supaya chat baru dicek otomatis.", 16, Ui.PUTIH, false), 4);
        if (baca) Ui.pasang(k, Ui.teks(this, Diagnosa.ringkas(this), 15, Ui.PUTIH, true), 12);
        Ui.pasang(status, k, 0);
        if (putus) Ui.pasang(status, Ui.tombol(this, "Sambungkan ulang", true, v -> sambungUlang()), 12);

        if (!kirim) Ui.pasang(status, Ui.tombol(this, "Izinkan menampilkan peringatan", true, v -> mintaKirim()), 12);
        if (!baca) {
            Ui.pasang(status, Ui.tombol(this, "Izinkan membaca notifikasi", true, v -> bukaAksesNotifikasi()), 12);
            if (Build.VERSION.SDK_INT >= 33) {
                Ui.pasang(status, Ui.teks(this, "Kalau tombol Cek Chat abu-abu atau ditolak: buka Info aplikasi, tekan titik tiga di kanan atas, "
                        + "pilih \"Izinkan setelan terbatas\", lalu coba lagi.", 15, Ui.REDUP, false), 12);
                Ui.pasang(status, Ui.tombol(this, "Buka Info aplikasi", false, v -> buka(new Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)))), 10);
            }
        }
        if (kirim) Ui.pasang(status, Ui.tombol(this, "Lihat contoh peringatan", false, v -> {
            Peringatan.tampilkan(this, "Contoh", "", Penilai.nilai(this, CONTOH));
            gambarRiwayat();
        }), 12);
    }

    private void mintaKirim() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {
            bukaSetelanNotifikasi();
        }
    }

    private void bukaSetelanNotifikasi() {
        buka(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }

    private void bukaAksesNotifikasi() {
        new AlertDialog.Builder(this)
                .setTitle("Kenapa perlu izin ini?")
                .setMessage("Android akan memberi Cek Chat akses ke semua notifikasi di HP ini. Cek Chat hanya menilai notifikasi WhatsApp, "
                        + "Telegram, dan SMS. Isinya tidak disimpan, dan aplikasi ini tidak punya akses internet.")
                .setPositiveButton("Buka setelan", (d, w) -> buka(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)))
                .setNegativeButton("Nanti saja", null)
                .show();
    }

    private void buka(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void cek(String pesan) {
        hasil.removeAllViews();
        if (pesan.trim().isEmpty()) {
            Ui.pasang(hasil, Ui.teks(this, "Tempel dulu pesannya di kotak di atas.", 16, Ui.MERAH, false), 14);
            return;
        }
        Detektor.Hasil h = Penilai.nilai(this, pesan);
        Ui.pasang(hasil, Ui.teks(this, Ui.judul(h.tingkat), 22, Ui.warna(h.tingkat), true), 20);
        if (h.tingkat == Detektor.Tingkat.AMAN) {
            Ui.pasang(hasil, Ui.teks(this, "Ini bukan jaminan aman. Kalau ada permintaan uang atau kode, tetap pastikan ke orangnya langsung.", 15, Ui.REDUP, false), 4);
        } else {
            Ui.alasan(hasil, h.tanda);
        }
    }

    private void gambarRiwayat() {
        riwayat.removeAllViews();
        Ui.pasang(riwayat, Ui.teks(this, "Peringatan terakhir", 20, Ui.TINTA, true), 0);
        List<Riwayat.Catatan> semua = Riwayat.semua(this);
        if (semua.isEmpty()) {
            Ui.pasang(riwayat, Ui.teks(this, "Belum ada. Peringatan akan muncul di sini tanpa isi chatnya.", 16, Ui.REDUP, false), 8);
            return;
        }
        for (int i = 0; i < Math.min(10, semua.size()); i++) {
            Riwayat.Catatan k = semua.get(i);
            LinearLayout b = Ui.kolom(this);
            int p = Ui.dp(this, 14);
            b.setPadding(p, p, p, p);
            b.setBackground(Ui.kotak(this, Ui.PUTIH, Ui.GARIS));
            Ui.pasang(b, Ui.teks(this, Ui.judul(k.tingkat), 16, Ui.warna(k.tingkat), true), 0);
            Ui.pasang(b, Ui.teks(this, k.aplikasi + ", " + waktu(k.id)
                    + (k.tanggapan == Riwayat.SALAH ? "\nDitandai bukan penipuan" : ""), 14, Ui.REDUP, false), 2);
            b.setOnClickListener(v -> startActivity(new Intent(this, DetailActivity.class).putExtra(DetailActivity.ID, k.id)));
            Ui.pasang(riwayat, b, 10);
        }
        Ui.pasang(riwayat, Ui.tombol(this, "Hapus riwayat", false, v -> {
            Riwayat.hapus(this);
            gambarRiwayat();
        }), 12);
    }

    static String waktu(long ms) {
        return DateUtils.getRelativeTimeSpanString(ms, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString();
    }
}
