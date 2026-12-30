package id.filemon.cekchat;

import android.content.Context;
import java.io.IOException;
import java.util.List;

/** Memuat model sekali dari aset. Kalau gagal, aplikasi tetap jalan dengan aturan saja. */
final class Penilai {
    private static Model model;
    private static boolean dicoba;

    private Penilai() { }

    static synchronized List<int[]> sorotan(Context c, String pesan, Detektor.Hasil h) {
        muat(c);
        return Sorotan.cari(pesan, h, model);
    }

    static synchronized Detektor.Hasil nilai(Context c, CharSequence pesan) {
        muat(c);
        return Detektor.nilai(pesan, model, DataBelajar.model(c, model), Setelan.waspada(c));
    }

    static synchronized void siapkan(Context c) {
        muat(c);
        DataBelajar.model(c, model);
    }

    private static void muat(Context c) {
        if (!dicoba) {
            dicoba = true;
            try {
                model = new Model(c.getAssets().open("model.bin"));
            } catch (IOException e) {
                android.util.Log.w("Verity", "Model tidak termuat, memakai aturan saja");
            }
        }
    }
}
