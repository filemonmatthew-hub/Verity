import id.filemon.cekchat.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
/** Baca teks per baris, keluarkan: skor aturan, tanda, tab, nomor fitur. Fiturnya dihitung kode yang sama dengan di HP. */
public class Ekstrak {
    public static void main(String[] a) throws Exception {
        try (java.io.PrintWriter w = new java.io.PrintWriter(a[1], "UTF-8")) {
            for (String t : Files.readAllLines(Paths.get(a[0]), StandardCharsets.UTF_8)) {
                Detektor.Hasil h = Detektor.nilaiAturan(t);
                StringBuilder b = new StringBuilder().append(h.skor).append('\t').append(h.tanda.isEmpty() ? 0 : h.khas ? 3 : h.tanda.contains(Detektor.Tanda.TRANSFER) ? 2 : 1).append('\t');
                for (int i : Model.fitur(Detektor.untukModel(t))) b.append(i).append(' ');
                w.println(b);
            }
        }
    }
}
