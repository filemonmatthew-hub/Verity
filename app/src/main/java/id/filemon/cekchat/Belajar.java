package id.filemon.cekchat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pembelajaran di HP dari contoh yang diberi label pengguna. Model bawaan tidak diubah: yang dipelajari hanya tambahan kecil
 * di atasnya, dihitung ulang dari semua contoh setiap ada perubahan, jadi contoh yang dihapus benar-benar terlupakan.
 */
public final class Belajar {
    /** Contoh yang hampir sama persis langsung mengikuti label pengguna. */
    static final double MIRIP = 0.6;
    static final int MAKS_HURUF = 2000;
    /** Dipilih lewat simulasi di TesBelajar. */
    static double LAJU = 0.3, SUSUT = 0.003, BATAS = 2.5;
    private static final double RAGU = 0.1;
    private static final int KERJA = 12000;

    static final class Contoh {
        final int[] ember;
        final boolean penipuan;
        final Set<String> jejak;

        Contoh(int[] ember, boolean penipuan, Set<String> jejak) {
            this.jejak = jejak;
            this.ember = ember;
            this.penipuan = penipuan;
        }
    }

    private final Map<Integer, double[]> bobot = new HashMap<>();
    private final List<Contoh> contoh = new ArrayList<>();

    /**
     * Contoh terbaru di urutan pertama. Teks jangkar harus sudah lewat Detektor.untukModel. Jangkar adalah chat contoh bawaan: nilainya dijaga tetap seperti semula,
     * supaya kata umum di contoh pengguna tidak membuat chat biasa ikut tertuduh.
     */
    public Belajar(Model model, List<String> teks, List<Boolean> penipuan, List<String> jangkar) {
        List<int[]> semua = new ArrayList<>();
        List<double[]> nilai = new ArrayList<>();
        for (int i = 0; i < teks.size(); i++) {
            int[] f = model.ember(Detektor.untukModel(teks.get(i)));
            if (f.length == 0) continue;
            Arrays.sort(f);
            contoh.add(new Contoh(f, penipuan.get(i), Detektor.jejak(teks.get(i))));
            semua.add(f);
            nilai.add(new double[]{model.mentah(f), penipuan.get(i) ? 1 - RAGU : RAGU});
        }
        if (contoh.isEmpty()) return;
        for (String s : jangkar) {
            int[] f = model.ember(s);
            if (f.length == 0) continue;
            double z = model.mentah(f);
            semua.add(f);
            nilai.add(new double[]{z, 1 / (1 + Math.exp(-z))});
        }
        int putaran = Math.max(4, Math.min(24, KERJA / semua.size()));
        for (int p = 0; p < putaran; p++) {
            for (int k = 0; k < semua.size(); k++) {
                // Urutan loncat tetap, supaya contoh pengguna dan jangkar berselang-seling dan hasilnya selalu sama.
                int i = (int) ((k * 7919L + p * 31L) % semua.size());
                int[] f = semua.get(i);
                double x = 1 / Math.sqrt(f.length), t = 0;
                for (int e : f) {
                    double[] w = bobot.get(e);
                    if (w != null) t += w[0];
                }
                double g = LAJU * (nilai.get(i)[1] - 1 / (1 + Math.exp(-(nilai.get(i)[0] + t * x))));
                for (int e : f) {
                    double[] w = bobot.computeIfAbsent(e, q -> new double[1]);
                    w[0] += g * x - LAJU * SUSUT * w[0];
                }
            }
        }
    }

    public int jumlah() {
        return contoh.size();
    }

    /** Tambahan nilai dibatasi supaya beberapa contoh tidak bisa membalik seluruh penilaian. */
    double tambahan(int[] f) {
        double z = 0;
        for (int e : f) {
            double[] w = bobot.get(e);
            if (w != null) z += w[0];
        }
        return Math.max(-BATAS, Math.min(BATAS, z / Math.sqrt(f.length)));
    }

    /** 1 bila mirip contoh penipuan dari pengguna, -1 bila mirip contoh yang bukan, 0 bila tidak ada yang mirip. */
    int cocok(int[] f, Set<String> jejak) {
        int[] g = f.clone();
        Arrays.sort(g);
        double terbaik = 0;
        int hasil = 0;
        for (Contoh c : contoh) {
            int a = 0, b = 0, sama = 0;
            while (a < g.length && b < c.ember.length) {
                if (g[a] == c.ember[b]) { sama++; a++; b++; }
                else if (g[a] < c.ember[b]) a++;
                else b++;
            }
            double mirip = (double) sama / (g.length + c.ember.length - sama);
            // Yang sama miripnya: contoh terbaru yang menang. Label aman tidak berlaku untuk tautan atau nomor yang berbeda.
            if (mirip >= MIRIP && mirip > terbaik && (c.penipuan || c.jejak.containsAll(jejak))) {
                terbaik = mirip;
                hasil = c.penipuan ? 1 : -1;
            }
        }
        return hasil;
    }
}
