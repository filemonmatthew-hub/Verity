import id.filemon.cekchat.*;
import java.nio.file.*;
/** Jalankan: javac -d out app/src/main/java/id/filemon/cekchat/{Detektor,Model}.java tes/TesDetektor.java && java -cp out TesDetektor */
public class TesDetektor {
  public static void main(String[] a) throws Exception {
    Model m = new Model(Files.newInputStream(Paths.get("app/src/main/assets/model.bin")));
    int gagal = 0, n = 0;
    for (String l : Files.readAllLines(Paths.get("tes/kasus.tsv"))) {
      int i = l.indexOf('\t'); if (i < 0) continue; n++;
      Detektor.Hasil h = Detektor.nilai(l.substring(i + 1), m);
      boolean curiga = h.tingkat != Detektor.Tingkat.AMAN;
      if (curiga != l.startsWith("TIPU")) { gagal++; System.out.println("GAGAL " + h.skor + " " + h.tanda + " " + l); }
      if (curiga && h.tanda.isEmpty()) { gagal++; System.out.println("TANPA ALASAN " + l); }
    }
    for (String s : new String[]{null, "", "   ", "😂😂", "\u200b\u200b", "a".repeat(200000), "transfer ".repeat(30000), "www.".repeat(5000)}) {
      long t = System.nanoTime(); Detektor.Hasil h = Detektor.nilai(s, m); long ms = (System.nanoTime() - t) / 1000000;
      if (ms > 1500 || (s == null || s.trim().length() < 5) && h.skor != 0) { gagal++; System.out.println("GAGAL kasus tepi " + ms + " ms"); }
    }
    System.out.println(n + " kasus, " + gagal + " gagal");
    if (gagal > 0) System.exit(1);
  }
}
