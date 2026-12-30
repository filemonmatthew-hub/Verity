import id.filemon.cekchat.*;
import java.nio.file.*;
import java.util.*;
/** Menormalkan chat jangkar untuk pembelajaran di HP: java -cp out Jangkar masuk.txt keluar.txt */
public class Jangkar {
    public static void main(String[] a) throws Exception {
        List<String> h = new ArrayList<>();
        for (String s : Files.readAllLines(Paths.get(a[0]))) if (!s.isEmpty()) h.add(Detektor.untukModel(s));
        Files.write(Paths.get(a[1]), h);
    }
}
