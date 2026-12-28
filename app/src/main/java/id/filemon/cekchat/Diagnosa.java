package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;

/** Catatan apakah pembaca notifikasi bekerja. Hanya waktu, nama aplikasi, dan hasil, tanpa isi chat atau pengirim. */
final class Diagnosa {
    /** Diisi layanan, yang berjalan di proses yang sama dengan layar utama. */
    static volatile boolean tersambung;

    private Diagnosa() { }

    private static SharedPreferences pref(Context c) {
        return c.getSharedPreferences("diagnosa", Context.MODE_PRIVATE);
    }

    static void catat(Context c, String aplikasi, String hasil, long waktuKirim) {
        pref(c).edit().putString("app", aplikasi).putString("hasil", hasil).putLong("dibaca", System.currentTimeMillis())
                .putLong("kirim", Math.max(waktuKirim, terakhirKirim(c))).apply();
    }

    static long terakhirKirim(Context c) {
        return pref(c).getLong("kirim", 0);
    }

    static String ringkas(Context c) {
        SharedPreferences p = pref(c);
        long w = p.getLong("dibaca", 0);
        if (w == 0) return "Belum ada chat yang terbaca.";
        return "Chat terakhir terbaca: " + p.getString("app", "") + ", " + MainActivity.waktu(w) + ". Hasil: " + p.getString("hasil", "") + ".";
    }
}
