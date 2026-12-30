package id.filemon.cekchat;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Mencari bagian pesan asli yang memicu peringatan, supaya alasannya bisa ditunjukkan langsung di teksnya. */
final class Sorotan {
    private static final int MAKS = 90;

    /** Teks yang tiap hurufnya masih tahu asalnya di pesan asli. */
    private static final class Peta {
        final StringBuilder s = new StringBuilder();
        int[] awal = new int[256], akhir = new int[256];

        void tambah(char c, int a, int b) {
            if (s.length() == awal.length) {
                awal = Arrays.copyOf(awal, awal.length * 2);
                akhir = Arrays.copyOf(akhir, akhir.length * 2);
            }
            awal[s.length()] = a;
            akhir[s.length()] = b;
            s.append(c);
        }
    }

    private Sorotan() { }

    static List<int[]> cari(String asli, Detektor.Hasil h, Model model) {
        List<int[]> hasil = new ArrayList<>();
        if (asli == null || h.tanda.isEmpty()) return hasil;
        Peta kecil = kecilkan(asli);
        if (h.tanda.contains(Detektor.Tanda.TAUTAN)) {
            for (Pattern p : new Pattern[]{Detektor.NAMA_APK, Detektor.APK}) semua(p, kecil, hasil, 1);
            Matcher m = Detektor.URL.matcher(kecil.s);
            while (m.find()) if (Detektor.nilaiTautan(m.group()) >= 15) hasil.add(rentang(kecil, m.start(), m.end()));
        }
        List<Samaran.Ganti> samaran = Samaran.cari(tanpaTautan(kecil));
        if (h.tanda.contains(Detektor.Tanda.SAMAR)) for (Samaran.Ganti g : samaran) hasil.add(rentang(kecil, g.awal, g.akhir));
        Peta t = normalkan(kecil, samaran);
        for (Detektor.Tanda x : h.tanda) for (Pattern p : Detektor.pola(x)) semua(p, t, hasil, 2);
        if (hasil.isEmpty() && model != null) kataTerkuat(t, model, hasil);
        return gabung(hasil);
    }

    private static void semua(Pattern p, Peta t, List<int[]> hasil, int maks) {
        Matcher m = p.matcher(t.s);
        for (int n = 0; n < maks && m.find(); n++) {
            if (m.end() == m.start()) return;
            hasil.add(rentang(t, m.start(), Math.min(m.end(), m.start() + MAKS)));
        }
    }

    private static int[] rentang(Peta t, int a, int b) {
        while (a < b - 1 && t.s.charAt(a) == ' ') a++;
        while (b > a + 1 && t.s.charAt(b - 1) == ' ') b--;
        return new int[]{t.awal[a], t.akhir[b - 1]};
    }

    /** Untuk peringatan dari model saja: tiga kata yang paling menaikkan nilainya. */
    private static void kataTerkuat(Peta t, Model model, List<int[]> hasil) {
        String s = t.s.toString();
        double penuh = model.peluang(s);
        List<double[]> naik = new ArrayList<>();
        Matcher m = Pattern.compile("[a-z0-9]{3,}").matcher(s);
        for (int n = 0; n < 120 && m.find(); n++) {
            double tanpa = model.peluang(s.substring(0, m.start()) + s.substring(m.end()));
            if (penuh - tanpa > 0.004) naik.add(new double[]{penuh - tanpa, m.start(), m.end()});
        }
        naik.sort((a, b) -> Double.compare(b[0], a[0]));
        for (int i = 0; i < Math.min(3, naik.size()); i++) hasil.add(rentang(t, (int) naik.get(i)[1], (int) naik.get(i)[2]));
    }

    private static List<int[]> gabung(List<int[]> r) {
        r.sort((a, b) -> a[0] - b[0]);
        List<int[]> h = new ArrayList<>();
        for (int[] x : r) {
            int[] akhir = h.isEmpty() ? null : h.get(h.size() - 1);
            if (akhir != null && x[0] <= akhir[1] + 1) akhir[1] = Math.max(akhir[1], x[1]);
            else h.add(x);
        }
        return h;
    }

    private static Peta kecilkan(String asli) {
        Peta p = new Peta();
        int batas = Math.min(asli.length(), 4000);
        for (int i = 0, n; i < batas; i += n) {
            n = Character.charCount(asli.codePointAt(i));
            String c = Normalizer.normalize(asli.substring(i, i + n), Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
            for (int k = 0; k < c.length(); k++) {
                char x = c.charAt(k);
                if (x >= 0x200B && x <= 0x200F || x == 0x2060 || x == 0xFEFF || x == 0xAD || x >= 0x300 && x <= 0x36F) continue;
                x = Samaran.serupa(x);
                boolean spasi = x == ' ' || x >= 9 && x <= 13;
                if (spasi && (p.s.length() == 0 || p.s.charAt(p.s.length() - 1) == ' ')) continue;
                p.tambah(spasi ? ' ' : x, i, i + n);
            }
        }
        return p;
    }

    /** Tautan diganti spasi sepanjang aslinya, supaya posisi hurufnya tidak bergeser. */
    private static String tanpaTautan(Peta k) {
        StringBuilder b = new StringBuilder(k.s);
        Matcher u = Detektor.URL.matcher(k.s);
        while (u.find()) for (int i = u.start(); i < u.end(); i++) b.setCharAt(i, ' ');
        return b.toString();
    }

    /** Sama dengan Detektor.normal, tetapi asal hurufnya tetap tercatat. */
    private static Peta normalkan(Peta asal, List<Samaran.Ganti> samaran) {
        String polos = tanpaTautan(asal);
        Peta k = new Peta();
        int p = 0;
        for (int n = 0; n <= samaran.size(); n++) {
            Samaran.Ganti x = n < samaran.size() ? samaran.get(n) : null;
            for (int i = p; i < (x == null ? polos.length() : x.awal); i++) k.tambah(polos.charAt(i), asal.awal[i], asal.akhir[i]);
            if (x == null) break;
            for (int i = 0; i < x.kata.length(); i++) k.tambah(x.kata.charAt(i), asal.awal[x.awal], asal.akhir[x.akhir - 1]);
            p = x.akhir;
        }
        boolean[] buang = new boolean[k.s.length()];
        Matcher g = Pattern.compile("([a-z])\\1{2,}").matcher(k.s);
        while (g.find()) Arrays.fill(buang, g.start() + 1, g.end(), true);
        Peta a = new Peta();
        for (int i = 0; i < k.s.length(); i++) {
            char c = k.s.charAt(i);
            if (buang[i] || "*_~\"'`".indexOf(c) >= 0) continue;
            a.tambah(c, k.awal[i], k.akhir[i]);
        }
        Peta h = new Peta();
        Matcher m = Pattern.compile("[a-z]+|[^a-z]+").matcher(a.s);
        while (m.find()) {
            String ganti = Detektor.SINGKATAN.get(m.group());
            int x = a.awal[m.start()], y = a.akhir[m.end() - 1];
            for (int i = 0; i < (ganti == null ? m.end() - m.start() : ganti.length()); i++) {
                char c = ganti == null ? a.s.charAt(m.start() + i) : ganti.charAt(i);
                if (c == ' ' && (h.s.length() == 0 || h.s.charAt(h.s.length() - 1) == ' ')) continue;
                if (ganti == null) h.tambah(c, a.awal[m.start() + i], a.akhir[m.start() + i]);
                else h.tambah(c, x, y);
            }
        }
        return h;
    }
}
