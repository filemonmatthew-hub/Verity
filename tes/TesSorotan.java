package id.filemon.cekchat;

import java.nio.file.*;
import java.util.*;

/** Pembuka samaran dan penanda bagian pesan. java -cp out id.filemon.cekchat.TesSorotan */
public class TesSorotan {
    public static void main(String[] a) throws Exception {
        Model m = new Model(Files.newInputStream(Paths.get("app/src/main/assets/model.bin")));
        int gagal = 0;
        String[][] buka = {{"sl0t g4c0r", "slot gacor"}, {"k o d e  o t p", "kode otp"}, {"t.r.a.n.s.f.e.r dulu", "transfer dulu"}, {"seiamat anda", "selamat anda"},
                {"h4diah!", "hadiah!"}, {"s l o t g a c o r", "slot gacor"},
                // Yang tidak boleh berubah
                {"resi jp1234567890", "resi jp1234567890"}, {"patungan 35rb ya", "patungan 35rb ya"}, {"token pln 100rb", "token pln 100rb"}, {"jam 7 di b3 ya", "jam 7 di b3 ya"},
                {"rp1.500.000", "rp1.500.000"}, {"a. b. c. d", "a. b. c. d"}, {"e-mail ke saya", "e-mail ke saya"}, {"kode a1b2c3", "kode a1b2c3"}, {"3 link 4", "3 link 4"}, {"mpl id s13", "mpl id s13"}};
        for (String[] b : buka) {
            String h = Samaran.terapkan(b[0], Samaran.cari(b[0]));
            if (!h.equals(b[1])) { gagal++; System.out.println("SAMARAN " + b[0] + " -> " + h); }
        }
        List<String> uji = new ArrayList<>(Arrays.asList("Balas dengan k0d3 0tp kamu \uD83D\uDE4F segera", "sℓοt gаcοr maxwin", "\u200bSelamat\u200b anda menang hadiah 100jt", "ＴＲＡＮＳＦＥＲ dulu mah, ini nomor baru aku"));
        for (String f : new String[]{"tes/kasus.tsv", "tes/uji_modus_baru.tsv"}) for (String l : Files.readAllLines(Paths.get(f))) if (l.indexOf('\t') > 0) uji.add(l.substring(l.indexOf('\t') + 1));
        Random r = new Random(5);
        for (int i = 0; i < 3000; i++) {
            StringBuilder b = new StringBuilder(uji.get(r.nextInt(45)));
            for (int k = 0; k < 4; k++) b.insert(r.nextInt(b.length() + 1), new String[]{" ", "\n", "\uD83D\uDE02", "*", "...", "ا", "\u0301", "aaaa", "ﬁ", "0"}[r.nextInt(10)]);
            uji.add(b.toString());
        }
        int tanpa = 0, curiga = 0;
        for (String s : uji) {
            Detektor.Hasil h = Detektor.nilai(s, m);
            List<int[]> x = Sorotan.cari(s, h, m);
            int p = 0;
            for (int[] q : x) {
                if (q[0] < p || q[1] <= q[0] || q[1] > s.length()) { gagal++; System.out.println("RENTANG " + q[0] + "-" + q[1] + " " + s); break; }
                p = q[1];
            }
            if (h.tingkat != Detektor.Tingkat.AMAN) { curiga++; if (x.isEmpty()) { tanpa++; if (tanpa < 5) System.out.println("tanpa sorotan " + h.tanda + " " + s); } }
        }
        for (int i = 0; i < 8; i++) {
            String s = uji.get(i); StringBuilder b = new StringBuilder(s); List<int[]> x = Sorotan.cari(s, Detektor.nilai(s, m), m);
            for (int k = x.size() - 1; k >= 0; k--) b.insert(x.get(k)[1], ']').insert(x.get(k)[0], '[');
            System.out.println(b);
        }
        System.out.println(uji.size() + " pesan, " + curiga + " curiga, " + tanpa + " tanpa sorotan, " + gagal + " gagal");
        if (gagal > 0 || tanpa * 50 > curiga) System.exit(1);
    }
}
