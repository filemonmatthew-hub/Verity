package id.filemon.cekchat;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

public class DetailActivity extends Activity {
    static final String ID = "id";

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        gambar();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        gambar();
    }

    private void gambar() {
        long id = getIntent().getLongExtra(ID, 0);
        getSystemService(NotificationManager.class).cancel((int) id);
        Riwayat.Catatan k = Riwayat.cari(this, id);
        LinearLayout l = Ui.layar(this, "Peringatan");
        if (k == null) {
            Ui.pasang(l, Ui.judul(this, "Peringatan ini sudah dihapus", 28, R.color.tinta), 0);
            Ui.pasang(l, Ui.tombol(this, "Kembali", true, v -> finish()), 24);
            return;
        }
        Ui.pasang(l, Ui.judul(this, Ui.judul(k.tingkat), 34, Ui.warna(k.tingkat)), 0);
        LinearLayout siapa = Ui.kolom(this);
        siapa.addView(Ui.teks(this, "Pengirim", 16, R.color.redup, 600));
        android.widget.TextView nama = Ui.teks(this, Ui.nama(k), 22, R.color.tinta, 700);
        nama.setTextIsSelectable(true);
        siapa.addView(nama);
        if (!k.nomor.isEmpty() && !k.nomor.equals(k.pengirim)) siapa.addView(Ui.teks(this, k.nomor, 18, R.color.tinta, 600));
        siapa.addView(Ui.teks(this, k.aplikasi + (k.grup.isEmpty() ? "" : ", grup " + k.grup) + ", " + tanggal(k.id), 16, R.color.redup, 400));
        Ui.pasang(l, siapa, 20);
        if (!k.pesan.isEmpty()) Ui.pasang(l, PanelPeriksa.gelembung(this, k.pesan, hasil(k)), 14);

        Ui.pasang(l, Ui.judul(this, "Lakukan ini dulu", 22, R.color.tinta), 28);
        Ui.langkah(l, Saran.untuk(k.tanda));
        Ui.pasang(l, Ui.tombol(this, "Tanya keluarga", true, v -> Saran.tanyaKeluarga(this, hasil(k), k.aplikasi)), 20);

        Ui.pasang(l, Ui.judul(this, "Kenapa dicurigai", 22, R.color.tinta), 36);
        Ui.alasan(l, k.tanda);
        if (k.pesan.isEmpty()) Ui.pasang(l, Ui.teks(this, "Isi chatnya tidak disimpan. Untuk melihat bagian yang mencurigakan, salin pesannya lalu periksa di Verity.", 16, R.color.redup, 400), 18);
        lainnya(l, k);

        Saran.telanjur(this, l);

        Ui.pasang(l, Ui.tautan(this, "Hapus pengirim ini dari riwayat", v -> new android.app.AlertDialog.Builder(this)
                .setTitle("Hapus dari riwayat?").setMessage("Semua chat mencurigakan dari pengirim ini akan dihapus dari riwayat. Chat aslinya dan data belajar tidak ikut terhapus.")
                .setPositiveButton("Hapus", (x, y) -> { Riwayat.hapusPengirim(this, k); finish(); }).setNegativeButton("Batal", null).show()), 20);

        Ui.pasang(l, Ui.judul(this, "Peringatan ini tepat?", 22, R.color.tinta), 30);
        if (k.tanggapan == Riwayat.BELUM) {
            if (!k.pesan.isEmpty()) Ui.pasang(l, Ui.teks(this, "Verity belajar dari jawabanmu. Chat ini disimpan sebagai data belajar di HP ini sampai kamu hapus.", 17, R.color.redup, 400), 6);
            Ui.pasang(l, Ui.tombol(this, "Ya, memang mencurigakan", false, v -> tanggapi(id, Riwayat.BENAR)), 14);
            Ui.pasang(l, Ui.tombol(this, "Bukan penipuan", false, v -> tanggapi(id, Riwayat.SALAH)), 10);
            return;
        }
        Ui.pasang(l, Ui.teks(this, k.tanggapan == Riwayat.BENAR ? "Kamu menandai peringatan ini tepat." : "Kamu menandai chat ini bukan penipuan.", 17, R.color.redup, 400), 8);
        if (k.tanggapan == Riwayat.SALAH && !k.dari.isEmpty()) {
            if (Setelan.dipercaya(this, k.dari)) {
                Ui.pasang(l, Ui.teks(this, "Pengirimnya sudah kamu percayai. Verity hanya akan memperingatkan kalau tandanya kuat.", 17, R.color.redup, 400), 8);
            } else {
                Ui.pasang(l, Ui.teks(this, "Kalau kamu kenal pengirimnya, kurangi peringatan dari dia. Tanda yang kuat tetap diperingatkan, karena akun teman bisa dibajak.", 17, R.color.redup, 400), 8);
                Ui.pasang(l, Ui.tombol(this, "Percayai pengirim ini", false, v -> {
                    Setelan.percayai(this, k.dari);
                    gambar();
                }), 14);
            }
        }
        Ui.pasang(l, Ui.tautan(this, "Ubah jawaban", v -> tanggapi(id, Riwayat.BELUM)), 8);
    }

    private static Detektor.Hasil hasil(Riwayat.Catatan k) {
        return new Detektor.Hasil(k.tingkat == Detektor.Tingkat.BAHAYA ? 100 : 50, new java.util.LinkedHashSet<>(k.tanda));
    }

    private String tanggal(long ms) {
        return new java.text.SimpleDateFormat("d MMM yyyy, HH.mm", new java.util.Locale("id", "ID")).format(new java.util.Date(ms));
    }

    /** Chat mencurigakan lain dari orang yang sama. */
    private void lainnya(LinearLayout l, Riwayat.Catatan k) {
        if (k.dari.isEmpty()) return;
        LinearLayout d = Ui.kartu(this);
        int n = 0;
        for (Riwayat.Catatan x : Riwayat.semua(this)) {
            if (x.id == k.id || !x.dari.equals(k.dari) || !x.aplikasi.equals(k.aplikasi)) continue;
            if (n++ > 0) d.addView(Ui.garis(this));
            LinearLayout b = Ui.kolom(this);
            Ui.tepi(b, 16, 13, 16, 13);
            b.addView(Ui.teks(this, x.pesan.isEmpty() ? Ui.judul(x.tingkat) : x.pesan, 17, R.color.tinta, 400));
            Ui.pasang(b, Ui.teks(this, tanggal(x.id), 15, R.color.redup, 400), 2);
            b.setBackground(Ui.riak(this, new android.graphics.drawable.ColorDrawable(0), 0));
            b.setOnClickListener(v -> startActivity(new Intent(this, DetailActivity.class).putExtra(ID, x.id)));
            d.addView(b);
        }
        if (n == 0) return;
        Ui.pasang(l, Ui.judul(this, "Chat lain dari pengirim ini", 22, R.color.tinta), 36);
        Ui.pasang(l, d, 14);
    }

    private void tanggapi(long id, int t) {
        Riwayat.tanggapi(this, id, t);
        gambar();
    }
}
