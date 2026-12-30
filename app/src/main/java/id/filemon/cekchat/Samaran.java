package id.filemon.cekchat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Membuka tulisan yang sengaja disamarkan: "sl0t g4c0r", "k o d e  o t p", "t.r.a.n.s.f.e.r", "seIamat".
 * Hanya mengganti bila hasilnya kata yang sering dipakai penipu, supaya nomor resi dan kode biasa tidak ikut berubah.
 */
final class Samaran {
    static final class Ganti {
        final int awal, akhir;
        final String kata;

        Ganti(int awal, int akhir, String kata) {
            this.awal = awal;
            this.akhir = akhir;
            this.kata = kata;
        }
    }

    static final String KATA = "slot gacor maxwin jackpot scatter casino kasino togel taruhan judi deposit withdraw bonus bandar mahjong zeus olympus rtp freebet sbobet parlay spin menang "
            + "hadiah undian pemenang selamat terpilih klaim gratis transfer rekening verifikasi password pinjaman pinjam pinjol jaminan cair pencairan investasi profit untung trading saldo "
            + "kode otp pin nomor link klik daftar hubungi whatsapp telegram blokir diblokir akun segera kirim uang juta bayar biaya admin bank mandiri dana gopay shopee tokopedia telkomsel "
            + "lowongan kerja komisi tugas penghasilan tambahan bansos bantuan paket resi undangan tilang tagihan pajak polisi denda situs terpercaya resmi promo cashback modal bunga limit "
            + "langsung cepat hari dijamin pasti wajib member vip info";
    private static final Map<String, String> LIPAT = new HashMap<>();
    static {
        for (String k : KATA.split(" ")) LIPAT.put(lipat(k), k);
    }

    /** Huruf Kiril dan Yunani yang bentuknya sama dengan huruf Latin. */
    static final String SERUPA = "аaеeоoрpсcуyхxіiјjѕsһhԁdɡgαaοoρpνvιiκkτtυuⅼlօo";

    static final Pattern RENGGANG = Pattern.compile("(?<![a-z0-9])(?:[a-z0-9@$!|][ ._*-]{1,2}){2,60}[a-z0-9@$!|](?![a-z0-9])");
    static final Pattern CAMPUR = Pattern.compile("[a-z0-9@$][a-z0-9@$!|._*-]*[a-z0-9@$]");

    private Samaran() { }

    static char serupa(char c) {
        int i = c < 0x250 ? -1 : SERUPA.indexOf(c);
        return i >= 0 && i % 2 == 0 ? SERUPA.charAt(i + 1) : c;
    }

    /** Bentuk dasar untuk membandingkan: angka dan simbol dibaca sebagai huruf, l dan i dianggap sama. */
    static String lipat(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            int k = "01345789@$!|l".indexOf(s.charAt(i));
            b.append(k < 0 ? s.charAt(i) : "oieastbgasiii".charAt(k));
        }
        return b.toString();
    }

    static List<Ganti> cari(String s) {
        List<Ganti> hasil = new ArrayList<>();
        Matcher m = RENGGANG.matcher(s);
        while (m.find()) {
            String k = pecah(lipat(m.group().replaceAll("[ ._*-]", "")));
            if (k != null) hasil.add(new Ganti(m.start(), m.end(), k));
        }
        m = CAMPUR.matcher(s);
        while (m.find()) {
            String t = m.group();
            if (t.length() < 3 || t.length() > 24 || kena(hasil, m.start(), m.end())) continue;
            String rapat = t.replaceAll("[._*-]", "");
            int huruf = rapat.replaceAll("[^a-z]", "").length();
            if (huruf < 1 || huruf * 2 < rapat.length() - 1) continue;
            boolean polos = huruf == t.length();
            if (polos && t.length() < 5) continue;
            String k = LIPAT.get(lipat(rapat));
            if (k != null && !k.equals(t)) hasil.add(new Ganti(m.start(), m.end(), k));
        }
        hasil.sort((a, b) -> a.awal - b.awal);
        return hasil;
    }

    private static boolean kena(List<Ganti> g, int a, int b) {
        for (Ganti x : g) if (a < x.akhir && b > x.awal) return true;
        return false;
    }

    /** "slotgacor" menjadi "slot gacor". Kosong bila tidak seluruhnya kata yang dikenal. */
    private static String pecah(String s) {
        String[] baik = new String[s.length() + 1];
        baik[0] = "";
        for (int i = 1; i <= s.length(); i++) {
            for (int j = 0; j < i; j++) {
                String k = baik[j] == null ? null : LIPAT.get(s.substring(j, i));
                if (k != null) {
                    baik[i] = baik[j].isEmpty() ? k : baik[j] + " " + k;
                    break;
                }
            }
        }
        return s.length() < 3 ? null : baik[s.length()];
    }

    static String terapkan(String s, List<Ganti> g) {
        if (g.isEmpty()) return s;
        StringBuilder b = new StringBuilder();
        int p = 0;
        for (Ganti x : g) {
            b.append(s, p, x.awal).append(x.kata);
            p = x.akhir;
        }
        return b.append(s, p, s.length()).toString();
    }
}
