package id.filemon.cekchat;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * Regresi logistik atas potongan kata dan huruf, hasil latihan di folder latih/.
 * Bobotnya satu byte per ember, jadi seluruh model hanya sekitar 64 KB dan jalan tanpa internet.
 */
public final class Model {
    public static final int EMBER = 1 << 16;

    private final byte[] bobot = new byte[EMBER];
    private final float skala, bias;

    public Model(InputStream masuk) throws IOException {
        try (DataInputStream d = new DataInputStream(masuk)) {
            if (d.readInt() != 0x43434D31) throw new IOException("Bukan berkas model Cek Chat");
            skala = d.readFloat();
            bias = d.readFloat();
            d.readFully(bobot);
        }
    }

    /** Peluang penipuan antara 0 dan 1. */
    public double peluang(String teksNormal) {
        int[] f = fitur(teksNormal);
        if (f.length == 0) return 0;
        double z = 0;
        for (int i : f) z += bobot[i];
        return 1 / (1 + Math.exp(-(z * skala / Math.sqrt(f.length) + bias)));
    }

    /** Nomor ember unik: satu kata, dua kata berurutan, dan potongan 3 sampai 5 huruf di dalam kata. */
    public static int[] fitur(String teks) {
        String[] kata = teks.replaceAll("\\d+", "0").replaceAll("[^a-z0]+", " ").trim().split(" ");
        int[] h = new int[64];
        int n = 0;
        for (int k = 0; k < kata.length; k++) {
            String w = kata[k];
            if (w.isEmpty()) continue;
            String b = "<" + w + ">";
            int perlu = n + 2 + 3 * b.length();
            if (perlu > h.length) h = Arrays.copyOf(h, Math.max(perlu, h.length * 2));
            h[n++] = sidik("w" + w);
            if (k > 0) h[n++] = sidik("d" + kata[k - 1] + " " + w);
            for (int p = 3; p <= 5; p++) for (int i = 0; i + p <= b.length(); i++) h[n++] = sidik("c" + b.substring(i, i + p));
        }
        return Arrays.stream(h, 0, n).sorted().distinct().toArray();
    }

    private static int sidik(String s) {
        int x = 0x811C9DC5;
        for (int i = 0; i < s.length(); i++) x = (x ^ s.charAt(i)) * 0x01000193;
        x ^= x >>> 15;
        return (x * 0x2C1B3C6D >>> 16) & (EMBER - 1);
    }
}
