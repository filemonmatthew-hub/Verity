package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Riwayat chat yang mencurigakan saja, di penyimpanan pribadi aplikasi. Chat lain tidak pernah dicatat.
 * Pengirim dan isi pesan ikut disimpan kecuali dimatikan di Setelan, dan terhapus sendiri setelah 30 hari.
 */
final class Riwayat {
    private static final int MAKS = 200, MAKS_PESAN = Belajar.MAKS_HURUF;
    static final long UMUR_MS = 30 * 86400000L;
    static final int BELUM = 0, BENAR = 1, SALAH = 2;

    /** Asal sebuah chat, dibaca dari notifikasinya. */
    static final class Asal {
        String aplikasi = "", pengirim = "", nomor = "", grup = "", pesan = "", dari = "";
    }

    static final class Catatan {
        long id;
        String aplikasi, dari, pengirim, nomor, grup, pesan;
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

    static synchronized long tambah(Context c, Asal x, Detektor.Hasil h) {
        JSONArray lama = baca(c), baru = new JSONArray();
        long id = System.currentTimeMillis();
        JSONObject teratas = lama.optJSONObject(0);
        if (teratas != null && teratas.optLong("id") >= id) id = teratas.optLong("id") + 1;
        try {
            JSONArray tanda = new JSONArray();
            for (Detektor.Tanda t : h.tanda) tanda.put(t.name());
            JSONObject o = new JSONObject().put("id", id).put("app", x.aplikasi).put("dari", x.dari)
                    .put("tingkat", h.tingkat.name()).put("tanda", tanda).put("tanggapan", BELUM);
            if (Setelan.simpanChat(c)) {
                o.put("pengirim", x.pengirim).put("nomor", x.nomor).put("grup", x.grup)
                        .put("pesan", x.pesan.length() > MAKS_PESAN ? x.pesan.substring(0, MAKS_PESAN) : x.pesan);
            }
            baru.put(o);
            for (int i = 0; i < lama.length() && baru.length() < MAKS; i++) {
                if (lama.getJSONObject(i).optLong("id") > id - UMUR_MS) baru.put(lama.get(i));
            }
        } catch (JSONException e) {
            return id;
        }
        pref(c).edit().putString("data", baru.toString()).apply();
        return id;
    }

    /** Catatan yang lewat 30 hari dihapus dari penyimpanan, bukan hanya disembunyikan. */
    static synchronized void buangLama(Context c) {
        JSONArray a = baca(c), b = new JSONArray();
        long batas = System.currentTimeMillis() - UMUR_MS;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optLong("id") >= batas) b.put(o);
        }
        if (b.length() != a.length()) pref(c).edit().putString("data", b.toString()).apply();
    }

    /** Ringkasan grup kadang datang lebih dulu tanpa nama pengirim yang benar. Datanya dilengkapi saat chat aslinya masuk. */
    static synchronized void lengkapi(Context c, long id, Asal x) {
        JSONArray a = baca(c);
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null || o.optLong("id") != id) continue;
            try {
                o.put("dari", x.dari);
                if (Setelan.simpanChat(c)) o.put("pengirim", x.pengirim).put("nomor", x.nomor).put("grup", x.grup);
            } catch (JSONException e) {
                return;
            }
        }
        pref(c).edit().putString("data", a.toString()).apply();
    }

    static synchronized List<Catatan> semua(Context c) {
        buangLama(c);
        JSONArray a = baca(c);
        List<Catatan> hasil = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            Catatan k = new Catatan();
            k.id = o.optLong("id");
            k.aplikasi = o.optString("app");
            k.dari = o.optString("dari");
            k.pengirim = o.optString("pengirim");
            k.nomor = o.optString("nomor");
            k.grup = o.optString("grup");
            k.pesan = o.optString("pesan");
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

    /** Jawaban pengguna juga menjadi contoh belajar, selama isi chatnya tersimpan. */
    static synchronized void tanggapi(Context c, long id, int tanggapan) {
        Catatan k = cari(c, id);
        if (k != null && !k.pesan.isEmpty() && !k.aplikasi.equals("Contoh")) {
            if (tanggapan == BELUM) DataBelajar.hapus(c, k.pesan);
            else DataBelajar.tambah(c, k.pesan, tanggapan == BENAR);
            DataBelajar.belajar(c, null);
        }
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

    /** Chat dikelompokkan per pengirim, yang terbaru di depan. Tanpa data pengirim, tiap chat berdiri sendiri. */
    static List<List<Catatan>> perPengirim(Context c) {
        java.util.LinkedHashMap<String, List<Catatan>> m = new java.util.LinkedHashMap<>();
        for (Catatan k : semua(c)) {
            String kunci = k.dari.isEmpty() ? "id" + k.id : k.aplikasi + k.dari;
            if (!m.containsKey(kunci)) m.put(kunci, new ArrayList<>());
            m.get(kunci).add(k);
        }
        return new ArrayList<>(m.values());
    }

    static synchronized void hapusPengirim(Context c, Catatan k) {
        if (k.dari.isEmpty()) {
            hapus(c, k.id);
            return;
        }
        for (Catatan x : semua(c)) if (x.dari.equals(k.dari) && x.aplikasi.equals(k.aplikasi)) hapus(c, x.id);
    }

    /** Banyaknya peringatan dalam tujuh hari terakhir yang tidak ditandai salah. */
    static int mingguIni(Context c) {
        long batas = System.currentTimeMillis() - 7 * 86400000L;
        int n = 0;
        for (Catatan k : semua(c)) if (k.id > batas && k.tanggapan != SALAH && !k.aplikasi.equals("Contoh")) n++;
        return n;
    }

    static synchronized void hapus(Context c) {
        pref(c).edit().clear().apply();
    }
}
