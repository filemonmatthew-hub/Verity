import id.filemon.cekchat.*;
import java.nio.file.*;
import java.util.*;
/** java -cp out Ukur berkas.tsv [aturan|gabung] [rinci]. Kolom pertama 1 = penipuan, kolom terakhir isi pesan. */
public class Ukur {
    public static void main(String[] a) throws Exception {
        Model m = a[1].equals("gabung") ? new Model(Files.newInputStream(Paths.get("app/src/main/assets/model.bin"))) : null;
        int[][] c = new int[2][3]; long ns = 0;
        for (String l : Files.readAllLines(Paths.get(a[0]))) {
            if (l.startsWith("#") || l.indexOf('\t') < 0) continue;
            int y = l.charAt(0) - '0'; String t = l.substring(l.lastIndexOf('\t') + 1);
            long s = System.nanoTime(); Detektor.Hasil h = Detektor.nilai(t, m); ns += System.nanoTime() - s;
            c[y][h.tingkat.ordinal()]++;
            if (a.length > 2 && (h.tingkat != Detektor.Tingkat.AMAN) != (y == 1)) System.out.println(y + " " + h.skor + " " + h.tanda + " " + t.substring(0, Math.min(190, t.length())));
        }
        int p = Arrays.stream(c[1]).sum(), n = Arrays.stream(c[0]).sum();
        System.out.printf("%s %s: penipuan %d/%d (%.0f%%), salah tuduh %d/%d (%.1f%%), %.2f ms%n", Paths.get(a[0]).getFileName(), a[1], p - c[1][0], p, 100.0 * (p - c[1][0]) / p, n - c[0][0], n, 100.0 * (n - c[0][0]) / n, ns / 1e6 / (p + n));
    }
}
