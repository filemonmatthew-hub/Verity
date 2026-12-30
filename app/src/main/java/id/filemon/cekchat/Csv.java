package id.filemon.cekchat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Baca dan tulis CSV dua kolom, label dan teks. Tidak memakai API Android supaya bisa dites di komputer. */
final class Csv {
    private Csv() { }

    static String tulis(String s) {
        // Diawali tanda ini, sebuah sel bisa dianggap rumus oleh aplikasi spreadsheet.
        String t = !s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0)) >= 0 ? "'" + s : s;
        return '"' + t.replace("\"", "\"\"") + '"';
    }

    /** Angka diganti 0 supaya nomor telepon dan rekening tidak ikut keluar. */
    static String samarkan(String s) {
        return s.replaceAll("\\d(?=[\\d .-]{4,}\\d)|(?<=\\d[\\d .-]{4,14})\\d", "0");
    }

    static List<List<String>> baca(String s) {
        List<List<String>> h = new ArrayList<>();
        List<String> b = new ArrayList<>();
        StringBuilder k = new StringBuilder();
        boolean kutip = false;
        char pisah = pemisah(s);
        for (int i = s.startsWith("\uFEFF") ? 1 : 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (kutip) {
                if (c != '"') k.append(c);
                else if (i + 1 < s.length() && s.charAt(i + 1) == '"') { k.append('"'); i++; }
                else kutip = false;
            } else if (c == '"' && k.length() == 0) kutip = true;
            else if (c == pisah) { b.add(k.toString()); k.setLength(0); }
            else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < s.length() && s.charAt(i + 1) == '\n') i++;
                b.add(k.toString());
                k.setLength(0);
                if (b.size() > 1 || !b.get(0).trim().isEmpty()) h.add(b);
                b = new ArrayList<>();
            } else k.append(c);
        }
        b.add(k.toString());
        if (b.size() > 1 || !b.get(0).trim().isEmpty()) h.add(b);
        return h;
    }

    private static char pemisah(String s) {
        int n = s.indexOf('\n');
        String a = n < 0 ? s : s.substring(0, n);
        return a.indexOf('\t') >= 0 ? '\t' : a.indexOf(';') >= 0 && a.indexOf(',') < 0 ? ';' : ',';
    }

    /** 1 penipuan, 0 bukan, -1 tidak dikenal. */
    static int label(String s) {
        switch (s.trim().toLowerCase(Locale.ROOT)) {
            case "1": case "penipuan": case "tipu": case "scam": case "phishing": case "spam": return 1;
            case "0": case "bukan": case "bukan penipuan": case "normal": case "aman": case "ham": return 0;
            default: return -1;
        }
    }
}
