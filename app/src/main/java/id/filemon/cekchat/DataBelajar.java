package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Contoh yang dimasukkan atau dilabeli pengguna. Tersimpan di HP ini saja. */
final class DataBelajar {
    static final int MAKS = 1000, MAKS_HURUF = 2000;

    static final class Contoh {
        String teks;
        boolean penipuan;
        long waktu;
    }

    private static Belajar siap;
    private static boolean segar;

    private DataBelajar() { }

    private static SharedPreferences pref(Context c) {
        return c.getSharedPreferences("belajar", Context.MODE_PRIVATE);
    }

    static synchronized List<Contoh> semua(Context c) {
        List<Contoh> h = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(pref(c).getString("data", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Contoh x = new Contoh();
                x.teks = o.getString("teks");
                x.penipuan = o.getBoolean("penipuan");
                x.waktu = o.optLong("waktu");
                h.add(x);
            }
        } catch (JSONException e) {
            return h;
        }
        return h;
    }

    private static void simpan(Context c, List<Contoh> isi) {
        JSONArray a = new JSONArray();
        try {
            for (Contoh x : isi) a.put(new JSONObject().put("teks", x.teks).put("penipuan", x.penipuan).put("waktu", x.waktu));
        } catch (JSONException e) {
            return;
        }
        pref(c).edit().putString("data", a.toString()).apply();
        segar = false;
    }

    private static String rapi(String s) {
        String t = s.trim();
        return t.length() > MAKS_HURUF ? t.substring(0, MAKS_HURUF) : t;
    }

    /** Teks yang sama dengan label baru menggantikan label lama. */
    static synchronized boolean tambah(Context c, String teks, boolean penipuan) {
        List<Contoh> satu = new ArrayList<>();
        Contoh x = new Contoh();
        x.teks = teks;
        x.penipuan = penipuan;
        satu.add(x);
        return tambah(c, satu) > 0;
    }

    static synchronized int tambah(Context c, List<Contoh> baru) {
        java.util.LinkedHashMap<String, Contoh> m = new java.util.LinkedHashMap<>();
        long kini = System.currentTimeMillis();
        int n = 0;
        for (Contoh x : baru) {
            x.teks = rapi(x.teks);
            if (x.teks.length() < 3) continue;
            if (x.waktu == 0) x.waktu = kini;
            if (m.size() < MAKS && m.put(x.teks, x) == null) n++;
        }
        for (Contoh x : semua(c)) if (m.size() < MAKS && !m.containsKey(x.teks)) m.put(x.teks, x);
        simpan(c, new ArrayList<>(m.values()));
        return n;
    }

    static synchronized void hapus(Context c, String teks) {
        List<Contoh> l = semua(c);
        l.removeIf(x -> x.teks.equals(rapi(teks)));
        simpan(c, l);
    }

    static synchronized void kosongkan(Context c) {
        simpan(c, new ArrayList<>());
    }

    /** Isinya sudah dinormalkan saat pelatihan, jadi tidak perlu diolah lagi di HP. */
    private static List<String> jangkar(Context c) {
        List<String> h = new ArrayList<>();
        try (java.io.BufferedReader b = new java.io.BufferedReader(new java.io.InputStreamReader(c.getAssets().open("jangkar.txt"), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String s; (s = b.readLine()) != null; ) if (!s.isEmpty()) h.add(s);
        } catch (java.io.IOException e) {
            android.util.Log.w("Verity", "Jangkar tidak termuat");
        }
        return h;
    }

    /** Belajar di belakang layar, lalu menjalankan sesudahnya di layar utama. */
    static void belajar(Context c, Runnable sesudah) {
        Context app = c.getApplicationContext();
        new Thread(() -> {
            Penilai.siapkan(app);
            if (sesudah != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(sesudah);
        }, "verity-belajar").start();
    }

    static synchronized Belajar model(Context c, Model dasar) {
        if (dasar == null) return null;
        if (!segar) {
            List<String> t = new ArrayList<>();
            List<Boolean> y = new ArrayList<>();
            for (Contoh x : semua(c)) {
                t.add(Detektor.untukModel(x.teks));
                y.add(x.penipuan);
            }
            siap = t.isEmpty() ? null : new Belajar(dasar, t, y, jangkar(c));
            segar = true;
        }
        return siap;
    }
}
