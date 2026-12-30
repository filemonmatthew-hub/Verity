package id.filemon.cekchat;

import android.content.Context;
import android.content.SharedPreferences;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Pilihan pengguna. Pengirim tepercaya disimpan sebagai sidik acak. */
final class Setelan {
    /** Nama aplikasi dan apakah dipantau sejak awal. */
    static final Map<String, Boolean> PILIHAN = new LinkedHashMap<>();
    static {
        PILIHAN.put("WhatsApp", true);
        PILIHAN.put("Telegram", true);
        PILIHAN.put("SMS", true);
        PILIHAN.put("LINE", false);
        PILIHAN.put("Messenger", false);
        PILIHAN.put("Instagram", false);
        PILIHAN.put("Signal", false);
    }

    private Setelan() { }

    private static SharedPreferences pref(Context c) {
        return c.getSharedPreferences("setelan", Context.MODE_PRIVATE);
    }

    static boolean dipantau(Context c, String aplikasi) {
        Boolean awal = PILIHAN.get(aplikasi);
        return pref(c).getBoolean("app_" + aplikasi, awal != null && awal);
    }

    static void pantau(Context c, String aplikasi, boolean ya) {
        pref(c).edit().putBoolean("app_" + aplikasi, ya).apply();
    }

    static boolean waspada(Context c) {
        return pref(c).getBoolean("waspada", false);
    }

    static void waspada(Context c, boolean ya) {
        pref(c).edit().putBoolean("waspada", ya).apply();
    }

    /** Simpan pengirim dan isi chat yang mencurigakan di riwayat. */
    static boolean simpanChat(Context c) {
        return pref(c).getBoolean("simpan_chat", true);
    }

    static void simpanChat(Context c, boolean ya) {
        pref(c).edit().putBoolean("simpan_chat", ya).apply();
        if (!ya) Riwayat.lupakanIsi(c);
    }

    static synchronized String sidik(Context c, String aplikasi, String pengirim) {
        if (pengirim == null || pengirim.trim().isEmpty()) return "";
        String garam = pref(c).getString("garam", null);
        if (garam == null) {
            byte[] acak = new byte[16];
            new SecureRandom().nextBytes(acak);
            garam = heksa(acak, 16);
            pref(c).edit().putString("garam", garam).apply();
        }
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest((garam + "|" + aplikasi + "|" + pengirim.trim()).getBytes(StandardCharsets.UTF_8));
            return heksa(d, 12);
        } catch (GeneralSecurityException e) {
            return "";
        }
    }

    private static String heksa(byte[] b, int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append(String.format(Locale.ROOT, "%02x", b[i]));
        return s.toString();
    }

    static boolean dipercaya(Context c, String sidik) {
        return !sidik.isEmpty() && percaya(c).contains(sidik);
    }

    static Set<String> percaya(Context c) {
        return pref(c).getStringSet("percaya", Collections.emptySet());
    }

    static void percayai(Context c, String sidik) {
        if (sidik.isEmpty()) return;
        Set<String> s = new HashSet<>(percaya(c));
        s.add(sidik);
        pref(c).edit().putStringSet("percaya", s).apply();
    }

    static void lupakanPercaya(Context c) {
        pref(c).edit().remove("percaya").apply();
    }
}
