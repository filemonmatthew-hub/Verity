package id.filemon.cekchat;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.text.SpannableString;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** Kotak cek pesan dan hasilnya. Dipakai di layar utama dan saat teks dibagikan dari aplikasi lain. */
final class PanelPeriksa {
    private final Activity a;
    private final EditText kotak;
    private final LinearLayout masukan, hasil;
    private int giliran;

    PanelPeriksa(Activity a, LinearLayout induk) {
        this.a = a;
        masukan = Ui.kolom(a);
        hasil = Ui.kolom(a);
        kotak = new EditText(a);
        kotak.setHint("Tempel atau ketik pesannya");
        kotak.setContentDescription("Pesan yang mau diperiksa");
        kotak.setTextSize(18);
        kotak.setTypeface(Ui.huruf(a, 400));
        kotak.setTextColor(Ui.w(a, R.color.tinta));
        kotak.setHintTextColor(Ui.w(a, R.color.redup));
        kotak.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        kotak.setSaveEnabled(false);
        kotak.setMinLines(5);
        kotak.setMaxLines(10);
        kotak.setGravity(Gravity.TOP | Gravity.START);
        Ui.tepi(kotak, 16, 14, 16, 14);
        kotak.setBackground(Ui.kotak(a, Ui.w(a, R.color.muka), Ui.w(a, R.color.tepi_kotak), 12));
        Ui.pasang(masukan, kotak, 0);
        LinearLayout t = Ui.baris(a);
        View tempel = Ui.tombol(a, "Tempel", false, v -> tempel());
        View cek = Ui.tombol(a, "Periksa", true, v -> periksa(kotak.getText().toString()));
        t.addView(tempel, new LinearLayout.LayoutParams(0, -2, 2));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 3);
        p.leftMargin = Ui.dp(a, 10);
        t.addView(cek, p);
        Ui.pasang(masukan, t, 12);
        Ui.pasang(induk, masukan, 0);
        Ui.pasang(induk, hasil, 0);
    }

    private void tempel() {
        ClipData d = a.getSystemService(ClipboardManager.class).getPrimaryClip();
        CharSequence s = d == null || d.getItemCount() == 0 ? null : d.getItemAt(0).coerceToText(a);
        if (s == null || s.toString().trim().isEmpty()) {
            pesan("Belum ada teks yang disalin. Tekan lama pesannya di aplikasi chat, pilih Salin, lalu kembali ke sini.");
            return;
        }
        kotak.setText(s.length() > 4000 ? s.subSequence(0, 4000) : s);
        periksa(kotak.getText().toString());
    }

    private void pesan(String s) {
        hasil.removeAllViews();
        TextView t = Ui.teks(a, s, 17, R.color.bahaya, 600);
        Ui.pasang(hasil, t, 16);
        t.announceForAccessibility(s);
    }

    void periksa(String isi) {
        String s = isi.trim();
        if (s.isEmpty()) {
            pesan("Isi dulu pesannya, atau tekan Tempel.");
            return;
        }
        a.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(kotak.getWindowToken(), 0);
        kotak.clearFocus();
        masukan.setVisibility(View.GONE);
        hasil.removeAllViews();
        Ui.pasang(hasil, Ui.teks(a, "Memeriksa…", 17, R.color.redup, 600), 0);
        int ini = ++giliran;
        android.os.Handler utama = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(() -> {
            Detektor.Hasil h = Penilai.nilai(a.getApplicationContext(), s);
            // Hasil lama tidak boleh menimpa pesan yang sudah diganti pengguna.
            utama.post(() -> { if (ini == giliran && !a.isDestroyed()) tampil(s, h); });
        }, "verity-periksa").start();
    }

    private void tampil(String s, Detektor.Hasil h) {
        hasil.removeAllViews();
        Ui.pasang(hasil, gelembung(a, s, h), 0);
        TextView j = Ui.judul(a, Ui.judul(h.tingkat), 30, Ui.warna(h.tingkat));
        Ui.pasang(hasil, j, 22);
        if (h.tingkat == Detektor.Tingkat.AMAN) {
            Ui.pasang(hasil, Ui.teks(a, "Ini bukan jaminan aman, karena sebagian penipuan masih bisa lolos. Kalau diminta uang, kode, atau data pribadi, "
                    + "pastikan dulu ke orangnya lewat telepon.", 17, R.color.redup, 400), 8);
        } else {
            Ui.alasan(hasil, h.tanda);
            Ui.pasang(hasil, Ui.judul(a, "Yang sebaiknya dilakukan", 22, R.color.tinta), 32);
            Ui.langkah(hasil, Saran.untuk(h.tanda));
            Ui.pasang(hasil, Ui.tombol(a, "Tanya keluarga", false, v -> Saran.tanyaKeluarga(a, h, null)), 20);
        }
        boolean curiga = h.tingkat != Detektor.Tingkat.AMAN;
        Ui.pasang(hasil, Ui.judul(a, "Penilaiannya keliru?", 22, R.color.tinta), 34);
        Ui.pasang(hasil, Ui.teks(a, "Beri tahu yang benar, lalu Verity belajar mengenali chat yang mirip. Datanya tetap di HP ini.", 17, R.color.redup, 400), 6);
        Ui.pasang(hasil, Ui.tombol(a, curiga ? "Ini bukan penipuan" : "Ini penipuan", false, v -> {
            v.setEnabled(false);
            ((android.widget.Button) v).setText("Sedang belajar…");
            DataBelajar.tambah(a, s, !curiga);
            int ini = giliran;
            DataBelajar.belajar(a, () -> {
                if (a.isDestroyed()) return;
                android.widget.Toast.makeText(a, "Verity sudah belajar dari chat ini.", android.widget.Toast.LENGTH_LONG).show();
                if (ini == giliran) periksa(s);
            });
        }), 12);
        Ui.pasang(hasil, Ui.tombol(a, "Periksa pesan lain", true, v -> {
            giliran++;
            kotak.setText("");
            hasil.removeAllViews();
            masukan.setVisibility(View.VISIBLE);
        }), 28);
        j.announceForAccessibility(Ui.judul(h.tingkat));
    }

    /** Pesan ditampilkan sebagai gelembung chat, bagian yang mencurigakan digarisbawahi. */
    static View gelembung(Context c, String s, Detektor.Hasil h) {
        String tampil = s.length() > 1200 ? s.substring(0, 1200) + "…" : s;
        SpannableString x = new SpannableString(tampil);
        List<int[]> r = Penilai.sorotan(c, s, h);
        for (int[] q : r) if (q[1] <= tampil.length()) x.setSpan(new Ui.Garisi(c), q[0], q[1], 0);
        TextView t = Ui.teks(c, x, 19, R.color.tinta, 600);
        t.setLineSpacing(Ui.dp(c, 5), 1.1f);
        t.setTextIsSelectable(false);
        Ui.tepi(t, 20, 18, 20, 20);
        android.graphics.drawable.GradientDrawable g = Ui.kotak(c, Ui.w(c, R.color.muka), 0, 22);
        float b = Ui.dp(c, 22), k = Ui.dp(c, 5);
        g.setCornerRadii(new float[]{b, b, b, b, b, b, k, k});
        t.setBackground(g);
        return t;
    }
}
