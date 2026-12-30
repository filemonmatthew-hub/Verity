package id.filemon.cekchat;

import java.nio.file.*;
import java.util.*;

/** Pembelajaran di HP dan CSV. java -cp out id.filemon.cekchat.TesBelajar [berkas.tsv untuk simulasi] */
public class TesBelajar {
    static Model m;
    static int gagal = 0;
    static List<String> jangkar = new ArrayList<>();

    static Belajar ajar(List<String> t, List<Boolean> y) {
        return new Belajar(m, t, y, jangkar);
    }

    static boolean curiga(String s, Belajar b) {
        return Detektor.nilai(s, m, b, false).tingkat != Detektor.Tingkat.AMAN;
    }

    static void harus(boolean x, String s) {
        if (!x) { gagal++; System.out.println("GAGAL " + s); }
    }

    public static void main(String[] a) throws Exception {
        m = new Model(Files.newInputStream(Paths.get("app/src/main/assets/model.bin")));
        for (String s : Files.readAllLines(Paths.get("app/src/main/assets/jangkar.txt"))) jangkar.add(s);
        String baru = "Kak titipan arisan berlian bulan ini tinggal dua kursi, setor malam ini ya nanti emasnya dikirim";
        String mirip = "kak titipan arisan berlian bulan depan tinggal satu kursi, setor malam ini ya nanti emasnya dikirim";
        String biasa = "besok arisan di rumah bu Tuti jam 4 ya", teman = "Bro patungan futsal 35rb ya transfer ke BCA 1234567890 an Rizky";
        Belajar b = ajar(Arrays.asList(baru), Arrays.asList(true));
        harus(curiga(baru, b) && curiga(mirip, b), "contoh penipuan baru dikenali");
        harus(Detektor.nilai(mirip, m, b, false).tanda.contains(Detektor.Tanda.DIAJARI), "alasan dari pengguna");
        harus(!curiga(biasa, b) && !curiga(teman, b), "chat biasa tidak ikut dituduh");
        String tuduh = "Selamat anda menang hadiah 100 juta";
        harus(curiga(tuduh, null) && !curiga(tuduh, ajar(Arrays.asList(tuduh), Arrays.asList(false))), "label bukan penipuan diikuti");
        String kuat = "Akun DANA kamu akan diblokir. Verifikasi segera di dana-verifikasi.web.app dan masukkan PIN serta OTP";
        harus(curiga(kuat, ajar(Arrays.asList(kuat), Arrays.asList(false))), "tanda sangat kuat tetap diperingatkan");
        harus(curiga("Titipan arisan berlian tinggal kursi nomor dua setor malam ini", ajar(Arrays.asList("Titipan arisan berlian tinggal kursi nomor dua setor malam ini", "Titipan arisan berlian tinggal kursi nomor satu setor malam ini"), Arrays.asList(true, false))), "label terbaru menang");
        String promo = "Akun kamu diblokir, verifikasi di cek-akun-satu.top sekarang";
        harus(curiga(promo.replace("satu", "dua"), ajar(Arrays.asList(promo), Arrays.asList(false))), "label aman tidak berlaku untuk tautan lain");
        harus(curiga("Akun BCA Anda diblokir, verifikasi di https://bca.co.id:login@evil-situs.top/x", null), "domain hiasan sebelum @");
        harus(curiga("Cek hadiah kamu, klik di sini https://sites.google.com/view/cek-dana-hadiah sebelum hangus", null), "halaman buatan di domain umum");
        harus(curiga("Hati-hati penipuan. Kirimkan kode OTP kamu ke saya sekarang", null), "awalan peringatan tidak meloloskan");
        for (String s : new String[]{"1".repeat(4000), "a.a.".repeat(1000), "s l o t ".repeat(500), "a1-".repeat(1300), "k o d e ".repeat(500), "bca 1 ".repeat(660), "paket alamat ".repeat(300)}) {
            long w0 = System.nanoTime(); curiga(s, null); long ms = (System.nanoTime() - w0) / 1000000;
            harus(ms < 900, "lambat " + ms + " ms: " + s.substring(0, 12));
        }
        harus(ajar(new ArrayList<>(), new ArrayList<>()).jumlah() == 0, "tanpa data");

        List<List<String>> c = Csv.baca("label,teks\r\npenipuan,\"halo, \"\"kak\"\"\nbaris dua\"\r\nbukan,biasa\r\n\r\n");
        harus(c.size() == 3 && c.get(1).get(1).equals("halo, \"kak\"\nbaris dua") && Csv.label(c.get(1).get(0)) == 1 && Csv.label(c.get(0).get(0)) == -1, "baca csv " + c);
        harus(Csv.baca("Penipuan;isi satu\nBukan;isi dua").get(1).get(1).equals("isi dua"), "csv titik koma");
        harus(Csv.pasangan(Csv.baca("penipuan,halo kak, transfer ya").get(0))[1].equals("halo kak, transfer ya") && Csv.pasangan(Csv.baca("halo kak, transfer ya,penipuan").get(0))[1].equals("halo kak, transfer ya"), "koma tanpa kutip");
        harus(Csv.pasangan(Csv.baca("bukan," + Csv.tulis("+62 halo")).get(0))[1].equals("+62 halo"), "tanda rumus dibuang lagi");
        for (String s : new String[]{"482913", "12345678", "0812/3456/7890", "(0812) 3456 7890", "0812\u20133456\u20137890"}) harus(!Csv.samarkan(s).matches(".*[1-9].*"), "samarkan " + s + " " + Csv.samarkan(s));
        for (String s : new String[]{"a,b", "x\"y", "dua\nbaris", "biasa"}) harus(Csv.baca("1," + Csv.tulis(s) + "\r\n").get(0).get(1).equals(s), "bolak-balik " + s);
        harus(!Csv.samarkan("hub 0812-3456-7890 atau rek 1234567890, 50rb jam 7").matches(".*[1-9]{4}.*") && Csv.samarkan("50rb jam 7").equals("50rb jam 7"), "samarkan " + Csv.samarkan("hub 0812-3456-7890 atau rek 1234567890, 50rb jam 7"));

        List<String> t = new ArrayList<>(); List<Boolean> y = new ArrayList<>();
        Random r = new Random(4);
        for (int i = 0; i < 1000; i++) { StringBuilder s = new StringBuilder(); for (int k = 0; k < 40; k++) s.append(Integer.toString(r.nextInt(40000), 36)).append(' '); t.add(s.toString()); y.add(r.nextBoolean()); }
        long w = System.nanoTime(); Belajar besar = ajar(t, y); long x = System.nanoTime(); for (int i = 0; i < 20; i++) curiga(baru, besar);
        System.out.printf("1000 contoh: belajar %d ms, menilai %.1f ms%n", (x - w) / 1000000, (System.nanoTime() - x) / 2e7);

        if (a.length > 0 && a[0].equals("setel")) {
            for (double lj : new double[]{0.3, 0.8, 2}) for (double ss : new double[]{0.003, 0.02}) for (double bt : new double[]{1.2, 2.5}) {
                Belajar.LAJU = lj; Belajar.SUSUT = ss; Belajar.BATAS = bt; System.out.println("laju " + lj + " susut " + ss + " batas " + bt);
                for (int i = 1; i < a.length; i++) simulasi(a[i]);
            }
            return;
        }
        for (String f : a) simulasi(f);
        System.out.println(gagal + " gagal");
        if (gagal > 0) System.exit(1);
    }

    /** Pengguna membetulkan separuh kesalahan Verity. Diukur di separuh pesan lain yang tidak pernah diajarkan. */
    static void simulasi(String f) throws Exception {
        List<String> t = new ArrayList<>(); List<Boolean> y = new ArrayList<>();
        for (String l : Files.readAllLines(Paths.get(f))) if (l.indexOf('\t') == 1) { t.add(l.substring(2)); y.add(l.charAt(0) == '1'); }
        int[] n = new int[7]; int U = 20;
        for (int u = 0; u < U; u++) {
            List<Integer> i = new ArrayList<>(); for (int k = 0; k < t.size(); k++) i.add(k);
            Collections.shuffle(i, new Random(u));
            List<String> lt = new ArrayList<>(); List<Boolean> ly = new ArrayList<>();
            for (int k : i.subList(0, i.size() / 2)) if (curiga(t.get(k), null) != y.get(k)) { lt.add(t.get(k)); ly.add(y.get(k)); }
            Belajar b = ajar(lt, ly); n[6] += lt.size();
            for (int k : i.subList(i.size() / 2, i.size())) { int q = y.get(k) ? 0 : 3; n[q]++; if (curiga(t.get(k), null)) n[q + 1]++; if (curiga(t.get(k), b)) n[q + 2]++; }
        }
        System.out.printf("%s: diajari %.1f koreksi, terdeteksi %.1f%% -> %.1f%%, salah tuduh %.1f%% -> %.1f%%%n", Paths.get(f).getFileName(), 1.0 * n[6] / U, 100.0 * n[1] / n[0], 100.0 * n[2] / n[0], 100.0 * n[4] / Math.max(1, n[3]), 100.0 * n[5] / Math.max(1, n[3]));
    }
}
