package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Menyimpan waktu, aplikasi, tingkat, tanda, dan sidik acak pengirim. Isi pesan dan nama pengirim tidak pernah disimpan. */
final class Riwayat {
    private static final int MAKS = 50;
    static final int BELUM = 0, BENAR = 1, SALAH = 2;

    static final class Catatan {
        long id;
        String aplikasi, dari;
        Detektor.Tingkat tingkat;
        List<Detektor.Tanda> tanda = new ArrayList<>();
        int tanggapan;
    }

    private Riwayat() { }

    private static SharedPreferences pref(Context c) {
        return c.getSharedPreferences("riwayat", Context.MODE_PRIVATE);
    }

    private static JSONArray baca(Context c) {
        try {
            return new JSONArray(pref(c).getString("data", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static synchronized long tambah(Context c, String aplikasi, String dari, Detektor.Hasil h) {
        JSONArray lama = baca(c), baru = new JSONArray();
        long id = System.currentTimeMillis();
        JSONObject teratas = lama.optJSONObject(0);
        if (teratas != null && teratas.optLong("id") >= id) id = teratas.optLong("id") + 1;
        try {
            JSONArray tanda = new JSONArray();
            for (Detektor.Tanda t : h.tanda) tanda.put(t.name());
            baru.put(new JSONObject().put("id", id).put("app", aplikasi).put("dari", dari)
                    .put("tingkat", h.tingkat.name()).put("tanda", tanda).put("tanggapan", BELUM));
            for (int i = 0; i < lama.length() && baru.length() < MAKS; i++) baru.put(lama.get(i));
        } catch (JSONException e) {
            return id;
        }
        pref(c).edit().putString("data", baru.toString()).apply();
        return id;
    }

    static synchronized List<Catatan> semua(Context c) {
        JSONArray a = baca(c);
        List<Catatan> hasil = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            Catatan k = new Catatan();
            k.id = o.optLong("id");
            k.aplikasi = o.optString("app");
            k.dari = o.optString("dari");
            k.tanggapan = o.optInt("tanggapan");
            try {
                k.tingkat = Detektor.Tingkat.valueOf(o.optString("tingkat"));
                JSONArray t = o.optJSONArray("tanda");
                for (int j = 0; t != null && j < t.length(); j++) k.tanda.add(Detektor.Tanda.valueOf(t.optString(j)));
            } catch (IllegalArgumentException e) {
                continue;
            }
            hasil.add(k);
        }
        return hasil;
    }

    static Catatan cari(Context c, long id) {
        for (Catatan k : semua(c)) if (k.id == id) return k;
        return null;
    }

    static synchronized void tanggapi(Context c, long id, int tanggapan) {
        JSONArray a = baca(c);
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null || o.optLong("id") != id) continue;
            try {
                o.put("tanggapan", tanggapan);
            } catch (JSONException ignored) {
                return;
            }
        }
        pref(c).edit().putString("data", a.toString()).apply();
    }

    static synchronized void hapus(Context c, long id) {
        JSONArray a = baca(c), b = new JSONArray();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optLong("id") != id) b.put(o);
        }
        pref(c).edit().putString("data", b.toString()).apply();
    }

    /** Banyaknya peringatan dalam tujuh hari terakhir yang tidak ditandai salah. */
    static int mingguIni(Context c) {
        long batas = System.currentTimeMillis() - 7 * 86400000L;
        int n = 0;
        for (Catatan k : semua(c)) if (k.id > batas && k.tanggapan != SALAH) n++;
        return n;
    }

    static synchronized void hapus(Context c) {
        pref(c).edit().clear().apply();
    }
}
