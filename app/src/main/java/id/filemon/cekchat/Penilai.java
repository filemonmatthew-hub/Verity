package id.filemon.cekchat;

import android.content.Context;
import java.io.IOException;
import java.util.List;

/** Memuat model sekali dari aset. Kalau gagal, aplikasi tetap jalan dengan aturan saja. */
final class Penilai {
    private static Model model;
    private static boolean dicoba;

    private Penilai() { }

    static List<int[]> sorotan(Context c, String pesan, Detektor.Hasil h) {
        return Sorotan.cari(pesan, h, model(c));
    }

    /** Dipanggil dari layar belakang, karena bisa menunggu Verity selesai belajar. */
    static Detektor.Hasil nilai(Context c, CharSequence pesan) {
        Model m = model(c);
        return Detektor.nilai(pesan, m, DataBelajar.tunggu(c, m), Setelan.waspada(c));
    }

    static void siapkan(Context c) {
        DataBelajar.tunggu(c, model(c));
    }

    private static synchronized Model model(Context c) {
        if (!dicoba) {
            dicoba = true;
            try {
                model = new Model(c.getAssets().open("model.bin"));
            } catch (IOException e) {
                android.util.Log.w("Verity", "Model tidak termuat, memakai aturan saja");
            }
        }
        return model;
    }
}
