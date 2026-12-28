package id.filemon.cekchat;

import android.content.Context;
import java.io.IOException;

/** Memuat model sekali dari aset. Kalau gagal, aplikasi tetap jalan dengan aturan saja. */
final class Penilai {
    private static Model model;
    private static boolean dicoba;

    private Penilai() { }

    static synchronized Detektor.Hasil nilai(Context c, CharSequence pesan) {
        if (!dicoba) {
            dicoba = true;
            try {
                model = new Model(c.getAssets().open("model.bin"));
            } catch (IOException e) {
                android.util.Log.w("CekChat", "Model tidak termuat, memakai aturan saja");
            }
        }
        return Detektor.nilai(pesan, model);
    }
}
