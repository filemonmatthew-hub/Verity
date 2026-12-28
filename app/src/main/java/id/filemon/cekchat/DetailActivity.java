package id.filemon.cekchat;

import android.app.Activity;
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
    protected void onNewIntent(android.content.Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        gambar();
    }

    private void gambar() {
        long id = getIntent().getLongExtra(ID, 0);
        Riwayat.Catatan k = Riwayat.cari(this, id);
        LinearLayout l = Ui.layar(this);
        if (k == null) {
            Ui.pasang(l, Ui.teks(this, "Peringatan ini sudah dihapus", 24, Ui.TINTA, true), 0);
            Ui.pasang(l, Ui.tombol(this, "Kembali", true, v -> finish()), 24);
            return;
        }
        Ui.pasang(l, Ui.teks(this, Ui.judul(k.tingkat), 28, Ui.warna(k.tingkat), true), 0);
        Ui.pasang(l, Ui.teks(this, "Chat di " + k.aplikasi + ", " + MainActivity.waktu(k.id), 15, Ui.REDUP, false), 4);
        Ui.alasan(l, k.tanda);

        Ui.pasang(l, Ui.teks(this, "Yang bisa kamu lakukan", 20, Ui.TINTA, true), 32);
        Ui.pasang(l, Ui.teks(this, "1. Jangan klik, kirim kode, atau transfer dulu.\n"
                + "2. Hubungi orang atau perusahaannya lewat nomor yang sudah kamu kenal.\n"
                + "3. Kalau sudah telanjur transfer, segera hubungi bank kamu dan lapor ke iasc.ojk.go.id.", 16, Ui.TINTA, false), 8);

        if (k.tanggapan == Riwayat.BELUM) {
            Ui.pasang(l, Ui.teks(this, "Peringatan ini tepat?", 20, Ui.TINTA, true), 32);
            Ui.pasang(l, Ui.tombol(this, "Ya, memang mencurigakan", true, v -> tanggapi(id, Riwayat.BENAR)), 12);
            Ui.pasang(l, Ui.tombol(this, "Bukan penipuan", false, v -> tanggapi(id, Riwayat.SALAH)), 10);
        } else {
            Ui.pasang(l, Ui.teks(this, k.tanggapan == Riwayat.BENAR ? "Kamu menandai peringatan ini tepat."
                    : "Kamu menandai chat ini bukan penipuan.", 16, Ui.REDUP, false), 32);
        }
    }

    private void tanggapi(long id, int t) {
        Riwayat.tanggapi(this, id, t);
        gambar();
    }
}
