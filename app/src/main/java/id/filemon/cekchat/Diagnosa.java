package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Iterator;

/** Catatan apakah pembaca notifikasi bekerja. Hanya waktu, nama aplikasi, dan hasil, tanpa isi chat atau pengirim. */
final class Diagnosa {
    /** Diisi layanan, yang berjalan di proses yang sama dengan layar utama. */
    static volatile boolean tersambung;

    private Diagnosa() { }

    private static SharedPreferences pref(Context c) {
        return c.getSharedPreferences("diagnosa", Context.MODE_PRIVATE);
    }

    private static JSONObject harian(Context c) {
        try {
            return new JSONObject(pref(c).getString("harian", "{}"));
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    /** Hanya jumlah per hari, disimpan tujuh hari. */
    static synchronized void hitung(Context c) {
        JSONObject o = harian(c);
        long kini = System.currentTimeMillis() / 86400000L;
        for (Iterator<String> i = o.keys(); i.hasNext(); ) if (Long.parseLong(i.next()) < kini - 6) i.remove();
        try {
            o.put(String.valueOf(kini), o.optInt(String.valueOf(kini)) + 1);
        } catch (JSONException e) {
            return;
        }
        pref(c).edit().putString("harian", o.toString()).apply();
    }

    static int mingguIni(Context c) {
        JSONObject o = harian(c);
        long kini = System.currentTimeMillis() / 86400000L;
        int n = 0;
        for (Iterator<String> i = o.keys(); i.hasNext(); ) {
            String k = i.next();
            if (Long.parseLong(k) >= kini - 6) n += o.optInt(k);
        }
        return n;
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
        if (w == 0) return "Belum ada chat baru yang masuk.";
        return "Terakhir: " + p.getString("app", "") + ", " + MainActivity.waktu(w) + ", " + p.getString("hasil", "") + ".";
    }
}
