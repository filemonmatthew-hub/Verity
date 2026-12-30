package id.filemon.cekchat;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import java.util.Map;

public class SetelanActivity extends Activity {
    @Override
    protected void onResume() {
        super.onResume();
        gambar();
    }

    private void gambar() {
        LinearLayout l = Ui.layar(this, "Setelan");
        Ui.pasang(l, Ui.judul(this, "Aplikasi yang diperiksa", 22, R.color.tinta), 0);
        for (Map.Entry<String, Boolean> e : Setelan.PILIHAN.entrySet()) {
            Ui.pasang(l, sakelar(e.getKey(), e.getValue() ? null : "Belum diuji di aplikasi aslinya", Setelan.dipantau(this, e.getKey()), x -> Setelan.pantau(this, e.getKey(), x)), 4);
        }
        Ui.pasang(l, Ui.judul(this, "Kepekaan", 22, R.color.tinta), 30);
        Ui.pasang(l, sakelar("Lebih waspada", "Lebih banyak penipuan yang ketahuan, tapi salah tuduhnya juga bertambah. Cocok untuk HP orang tua.", Setelan.waspada(this), x -> Setelan.waspada(this, x)), 4);

        Ui.pasang(l, Ui.judul(this, "Riwayat", 22, R.color.tinta), 30);
        Ui.pasang(l, sakelar("Catat pengirim dan isi chat", "Hanya untuk chat yang mencurigakan, di HP ini saja, dan terhapus sendiri setelah 30 hari. Kalau dimatikan, riwayat yang ada ikut dihapus dan peringatan berikutnya dicatat tanpa pengirim dan isi.", Setelan.simpanChat(this), x -> Setelan.simpanChat(this, x)), 4);

        Ui.pasang(l, Ui.judul(this, "Data belajar", 22, R.color.tinta), 30);
        Ui.pasang(l, Ui.teks(this, DataBelajar.semua(this).size() + " contoh dari kamu dipakai untuk menyesuaikan Verity. Disimpan di HP ini sampai kamu hapus, terpisah dari riwayat.", 17, R.color.redup, 400), 6);
        Ui.pasang(l, Ui.tautan(this, "Kelola data belajar", v -> startActivity(new android.content.Intent(this, AjariActivity.class))), 4);

        int n = Setelan.percaya(this).size();
        Ui.pasang(l, Ui.judul(this, "Pengirim tepercaya", 22, R.color.tinta), 30);
        Ui.pasang(l, Ui.teks(this, n == 0 ? "Belum ada. Kamu bisa menambahkannya dari peringatan yang salah tuduh." : n + " pengirim. Nama dan nomornya tidak disimpan, jadi daftarnya hanya bisa dikosongkan sekaligus.", 17, R.color.redup, 400), 6);
        if (n > 0) Ui.pasang(l, Ui.tautan(this, "Kosongkan daftar", v -> { Setelan.lupakanPercaya(this); gambar(); }), 4);

        Ui.pasang(l, Ui.judul(this, "Privasi", 22, R.color.tinta), 30);
        Ui.pasang(l, Ui.teks(this, "Verity tidak punya izin internet, jadi isi chat tidak bisa keluar dari HP ini lewat Verity. Chat yang tidak mencurigakan tidak dicatat sama sekali.", 17, R.color.redup, 400), 6);
        Ui.pasang(l, Ui.judul(this, "Batasnya", 22, R.color.tinta), 30);
        Ui.pasang(l, Ui.teks(this, "Verity masih prototype dan bisa salah. Chat tanpa peringatan belum tentu aman. Chat yang dibisukan atau sedang kamu buka tidak diperiksa.", 17, R.color.redup, 400), 6);
        String versi = "";
        try {
            versi = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) { }
        Ui.pasang(l, Ui.teks(this, "Versi " + versi, 16, R.color.redup, 600), 26);
    }

    private interface Pilih {
        void jadi(boolean x);
    }

    private View sakelar(String j, String ket, boolean nyala, Pilih p) {
        LinearLayout b = Ui.baris(this), t = Ui.kolom(this);
        b.setMinimumHeight(Ui.dp(this, 56));
        Ui.tepi(b, 0, 8, 0, 8);
        t.addView(Ui.teks(this, j, 18, R.color.tinta, 600));
        if (ket != null) Ui.pasang(t, Ui.teks(this, ket, 16, R.color.redup, 400), 1);
        Switch s = new Switch(this);
        s.setChecked(nyala);
        s.setContentDescription(j);
        s.setOnCheckedChangeListener((v, x) -> p.jadi(x));
        b.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-2, -2);
        q.leftMargin = Ui.dp(this, 16);
        b.addView(s, q);
        b.setOnClickListener(v -> s.toggle());
        return b;
    }
}
