package id.filemon.cekchat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Pengguna memasukkan chat dan labelnya, lalu model menyesuaikan diri di HP. */
public class AjariActivity extends Activity {
    private static final int IMPOR = 1, EKSPOR = 2, MAKS_BERKAS = 4_000_000, TAMPIL = 100;
    private EditText kotak;
    private LinearLayout daftar;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout l = Ui.layar(this, "Ajari Verity");
        Ui.pasang(l, Ui.judul(this, "Masukkan chat, lalu pilih labelnya", 28, R.color.tinta), 0);
        Ui.pasang(l, Ui.teks(this, "Verity langsung belajar di HP ini. Makin banyak contohnya, makin baik mengenali chat yang mirip.", 17, R.color.redup, 400), 8);
        kotak = new EditText(this);
        kotak.setHint("Tempel atau ketik chatnya");
        kotak.setContentDescription("Chat yang mau diajarkan");
        kotak.setTextSize(18);
        kotak.setTypeface(Ui.huruf(this, 400));
        kotak.setTextColor(Ui.w(this, R.color.tinta));
        kotak.setHintTextColor(Ui.w(this, R.color.redup));
        kotak.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        kotak.setSaveEnabled(false);
        kotak.setMinLines(4);
        kotak.setMaxLines(9);
        kotak.setGravity(Gravity.TOP | Gravity.START);
        Ui.tepi(kotak, 16, 14, 16, 14);
        kotak.setBackground(Ui.kotak(this, Ui.w(this, R.color.muka), Ui.w(this, R.color.tepi_kotak), 12));
        Ui.pasang(l, kotak, 20);
        Ui.pasang(l, Ui.tautan(this, "Tempel dari salinan", v -> tempel()), 2);
        LinearLayout b = new LinearLayout(this);
        b.setBaselineAligned(false);
        b.addView(Ui.tombol(this, "Penipuan", true, v -> simpan(true)), new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.leftMargin = Ui.dp(this, 10);
        b.addView(Ui.tombol(this, "Bukan penipuan", false, v -> simpan(false)), p);
        Ui.pasang(l, b, 8);
        daftar = Ui.kolom(this);
        Ui.pasang(l, daftar, 0);
        Ui.pasang(l, Ui.judul(this, "Banyak data sekaligus", 22, R.color.tinta), 36);
        Ui.pasang(l, Ui.teks(this, "Impor file CSV dengan dua kolom, label dan teks. Labelnya: penipuan atau bukan. Saat diekspor, angka panjang seperti nomor HP dan rekening disamarkan.", 17, R.color.redup, 400), 6);
        Ui.pasang(l, Ui.tombol(this, "Impor CSV", false, v -> buka(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"text/*", "application/csv", "application/vnd.ms-excel"}), IMPOR)), 14);
        Ui.pasang(l, Ui.tombol(this, "Ekspor CSV", false, v -> {
            if (DataBelajar.semua(this).isEmpty()) kabar("Belum ada data untuk diekspor.");
            else buka(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/csv").putExtra(Intent.EXTRA_TITLE, "data-belajar-verity.csv"), EKSPOR);
        }), 10);
        gambar();
    }

    private void buka(Intent i, int kode) {
        try {
            startActivityForResult(i, kode);
        } catch (android.content.ActivityNotFoundException e) {
            kabar("Tidak ada aplikasi pengelola file di HP ini.");
        }
    }

    private void kabar(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    private void tempel() {
        ClipData d = getSystemService(ClipboardManager.class).getPrimaryClip();
        CharSequence s = d == null || d.getItemCount() == 0 ? null : d.getItemAt(0).coerceToText(this);
        if (s == null || s.toString().trim().isEmpty()) kabar("Belum ada teks yang disalin.");
        else kotak.setText(s.length() > DataBelajar.MAKS_HURUF ? s.subSequence(0, DataBelajar.MAKS_HURUF) : s);
    }

    private void simpan(boolean penipuan) {
        String s = kotak.getText().toString().trim();
        if (s.length() < 3) {
            kabar("Isi dulu chatnya.");
            return;
        }
        DataBelajar.tambah(this, s, penipuan);
        DataBelajar.belajar(this, null);
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(kotak.getWindowToken(), 0);
        kotak.setText("");
        kabar(penipuan ? "Tersimpan. Chat yang mirip akan diperingatkan." : "Tersimpan. Chat yang mirip tidak akan dituduh.");
        gambar();
    }

    private void gambar() {
        daftar.removeAllViews();
        List<DataBelajar.Contoh> semua = DataBelajar.semua(this);
        Ui.pasang(daftar, Ui.judul(this, "Data kamu", 22, R.color.tinta), 36);
        if (semua.isEmpty()) {
            Ui.pasang(daftar, Ui.teks(this, "Belum ada. Contoh yang kamu masukkan muncul di sini.", 17, R.color.redup, 400), 6);
            return;
        }
        int t = 0;
        for (DataBelajar.Contoh x : semua) if (x.penipuan) t++;
        Ui.pasang(daftar, Ui.teks(this, semua.size() + " contoh: " + t + " penipuan, " + (semua.size() - t) + " bukan. Tekan untuk menghapus.", 17, R.color.redup, 400), 6);
        LinearLayout d = Ui.kartu(this);
        for (int i = 0; i < Math.min(TAMPIL, semua.size()); i++) {
            DataBelajar.Contoh x = semua.get(i);
            if (i > 0) d.addView(Ui.garis(this));
            LinearLayout b = Ui.kolom(this);
            Ui.tepi(b, 16, 13, 16, 13);
            TextView isi = Ui.teks(this, x.teks.replace('\n', ' '), 17, R.color.tinta, 400);
            isi.setMaxLines(3);
            isi.setEllipsize(android.text.TextUtils.TruncateAt.END);
            b.addView(isi);
            Ui.pasang(b, Ui.teks(this, x.penipuan ? "Penipuan" : "Bukan penipuan", 16, x.penipuan ? R.color.bahaya : R.color.aman, 700), 3);
            b.setBackground(Ui.riak(this, new android.graphics.drawable.ColorDrawable(0), 0));
            b.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Hapus contoh ini?").setMessage("Verity akan melupakan pelajaran dari chat ini.")
                    .setPositiveButton("Hapus", (p, q) -> { DataBelajar.hapus(this, x.teks); DataBelajar.belajar(this, null); gambar(); }).setNegativeButton("Batal", null).show());
            d.addView(b);
        }
        Ui.pasang(daftar, d, 14);
        if (semua.size() > TAMPIL) Ui.pasang(daftar, Ui.teks(this, "Menampilkan " + TAMPIL + " contoh terbaru.", 16, R.color.redup, 400), 8);
        Ui.pasang(daftar, Ui.tautan(this, "Hapus semua data belajar", v -> new AlertDialog.Builder(this).setTitle("Hapus semua data belajar?")
                .setMessage("Verity kembali ke kemampuan bawaannya. Ini tidak bisa dibatalkan.")
                .setPositiveButton("Hapus semua", (p, q) -> { DataBelajar.kosongkan(this); gambar(); }).setNegativeButton("Batal", null).show()), 8);
    }

    @Override
    protected void onActivityResult(int kode, int hasil, Intent i) {
        super.onActivityResult(kode, hasil, i);
        Uri u = hasil == RESULT_OK && i != null ? i.getData() : null;
        if (u == null) return;
        try {
            if (kode == IMPOR) impor(u);
            else ekspor(u);
        } catch (IOException | SecurityException e) {
            kabar("Filenya tidak bisa dibuka. Coba pilih file lain.");
        }
        gambar();
    }

    private void impor(Uri u) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (InputStream m = getContentResolver().openInputStream(u)) {
            if (m == null) throw new IOException();
            byte[] b = new byte[16384];
            for (int n; (n = m.read(b)) > 0; ) {
                o.write(b, 0, n);
                if (o.size() > MAKS_BERKAS) {
                    kabar("File terlalu besar. Maksimal 4 MB.");
                    return;
                }
            }
        }
        List<DataBelajar.Contoh> baru = new ArrayList<>();
        int lewat = 0;
        for (List<String> k : Csv.baca(new String(o.toByteArray(), StandardCharsets.UTF_8))) {
            // Urutan kolomnya bebas: kolom yang isinya label dikenali sendiri.
            int y = k.size() < 2 ? -1 : Csv.label(k.get(0)), kol = 1;
            if (y < 0 && k.size() >= 2) { y = Csv.label(k.get(1)); kol = 0; }
            if (y < 0) { lewat++; continue; }
            DataBelajar.Contoh x = new DataBelajar.Contoh();
            x.teks = k.get(kol);
            x.penipuan = y == 1;
            baru.add(x);
        }
        if (baru.isEmpty()) {
            kabar("Tidak ada data yang cocok. Butuh kolom label (penipuan atau bukan) dan teks.");
            return;
        }
        int n = DataBelajar.tambah(this, baru);
        DataBelajar.belajar(this, null);
        kabar(n + " contoh ditambahkan" + (lewat > 1 ? ", " + lewat + " baris dilewati." : "."));
    }

    private void ekspor(Uri u) throws IOException {
        StringBuilder b = new StringBuilder("label,teks\r\n");
        for (DataBelajar.Contoh x : DataBelajar.semua(this)) b.append(x.penipuan ? "penipuan" : "bukan").append(',').append(Csv.tulis(Csv.samarkan(x.teks))).append("\r\n");
        try (OutputStream o = getContentResolver().openOutputStream(u, "wt")) {
            if (o == null) throw new IOException();
            o.write(b.toString().getBytes(StandardCharsets.UTF_8));
        }
        kabar("Data belajar tersimpan.");
    }
}
