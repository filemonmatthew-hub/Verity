package id.filemon.cekchat;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** Langkah yang disarankan, disesuaikan dengan tanda yang ditemukan. */
final class Saran {
    private Saran() { }

    static List<String> untuk(List<Detektor.Tanda> tanda) {
        List<String> s = new ArrayList<>();
        if (tanda.contains(Detektor.Tanda.TAUTAN)) s.add("Jangan buka tautan atau memasang file dari chat ini.");
        if (tanda.contains(Detektor.Tanda.DATA)) s.add("Jangan kirim kode OTP, PIN, atau foto KTP, siapa pun yang meminta.");
        if (tanda.contains(Detektor.Tanda.TRANSFER)) s.add("Jangan transfer dulu, walau diminta cepat.");
        if (tanda.contains(Detektor.Tanda.MENYAMAR)) s.add("Telepon orang atau perusahaannya lewat nomor lama yang sudah kamu simpan.");
        if (tanda.contains(Detektor.Tanda.IMING)) s.add("Jangan bayar biaya apa pun untuk mendapat hadiah, kerja, atau pinjaman.");
        if (s.isEmpty()) s.add("Jangan membalas, membuka tautan, atau mengirim uang dulu.");
        s.add("Kalau ragu, tanya keluarga atau teman sebelum membalas.");
        return s;
    }

    static void telanjur(Activity a, LinearLayout l) {
        Ui.pasang(l, Ui.judul(a, "Sudah telanjur?", 22, R.color.tinta), 36);
        List<String> s = new ArrayList<>();
        s.add("Sudah transfer: telepon bank kamu sekarang, lalu lapor ke IASC. Simpan bukti transfer dan chatnya. Makin cepat, makin besar peluang uangnya diblokir.");
        s.add("Sudah kirim OTP atau PIN: ganti PIN dan kata sandi, lalu minta bank membekukan akses.");
        s.add("Sudah memasang APK: matikan internet HP, hapus aplikasinya, lalu hubungi bank dari HP lain.");
        Ui.langkah(l, s);
        Ui.pasang(l, Ui.tombol(a, "Lapor di situs IASC", false, v -> buka(a, new Intent(Intent.ACTION_VIEW, Uri.parse("https://iasc.ojk.go.id")))), 18);
        Ui.pasang(l, Ui.tombol(a, "Laporkan nomor penipu", false, v -> buka(a, new Intent(Intent.ACTION_VIEW, Uri.parse("https://aduannomor.id")))), 10);
        Ui.pasang(l, Ui.tombol(a, "Telepon OJK 157", false, v -> buka(a, new Intent(Intent.ACTION_DIAL, Uri.parse("tel:157")))), 10);
    }

    /** Isi chat tidak ikut dikirim. */
    static void tanyaKeluarga(Activity a, Detektor.Hasil h, String aplikasi) {
        StringBuilder b = new StringBuilder("Aku dapat chat yang ditandai Verity: ").append(Ui.judul(h.tingkat).toLowerCase(java.util.Locale.ROOT)).append('.');
        if (aplikasi != null) b.append(" Masuknya lewat ").append(aplikasi).append('.');
        for (Detektor.Tanda t : h.tanda) b.append("\n- ").append(t.judul);
        b.append("\nMenurut kamu gimana? Aku belum membalas.");
        buka(a, Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, b.toString()), "Tanya siapa?"));
    }

    static void buka(Activity a, Intent i) {
        try {
            a.startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(a, "Tidak ada aplikasi yang bisa membukanya.", Toast.LENGTH_LONG).show();
        }
    }
}
