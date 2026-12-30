package id.filemon.cekchat;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.UpdateAppearance;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

/** Potongan tampilan bersama. Warna diambil dari values dan values-night. */
final class Ui {
    private Ui() { }

    static int dp(Context c, float n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }

    static int w(Context c, int id) {
        return c.getColor(id);
    }

    static TextView teks(Context c, CharSequence isi, int sp, int warna, int tebal) {
        TextView t = new TextView(c);
        t.setText(isi);
        t.setTextSize(sp);
        t.setTextColor(w(c, warna));
        t.setLineSpacing(0, 1.18f);
        t.setTypeface(huruf(c, tebal));
        return t;
    }

    static Typeface huruf(Context c, int tebal) {
        return c.getResources().getFont(tebal >= 900 ? R.font.schibsted_900 : tebal >= 700 ? R.font.figtree_700 : tebal >= 600 ? R.font.figtree_600 : R.font.figtree_400);
    }

    static TextView judul(Context c, CharSequence isi, int sp, int warna) {
        TextView t = teks(c, isi, sp, warna, 900);
        t.setLetterSpacing(-0.02f);
        t.setLineSpacing(0, 1.02f);
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        return t;
    }

    static LinearLayout kolom(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout baris(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    static void tepi(View v, float kiri, float atas, float kanan, float bawah) {
        Context c = v.getContext();
        v.setPadding(dp(c, kiri), dp(c, atas), dp(c, kanan), dp(c, bawah));
    }

    static void pasang(LinearLayout induk, View v, float atas) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(induk.getContext(), atas);
        induk.addView(v, p);
    }

    static GradientDrawable kotak(Context c, int isi, int garis, float sudut) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(isi);
        g.setCornerRadius(dp(c, sudut));
        if (garis != 0) g.setStroke(dp(c, 1.5f), garis);
        return g;
    }

    static Drawable riak(Context c, Drawable isi, float sudut) {
        return new RippleDrawable(ColorStateList.valueOf(0x33808F94), isi, kotak(c, 0xFFFFFFFF, 0, sudut));
    }

    static Button tombol(Context c, String isi, boolean utama, View.OnClickListener aksi) {
        Button b = new Button(c);
        b.setText(isi);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setTypeface(huruf(c, 700));
        b.setTextColor(w(c, utama ? R.color.di_aksi : R.color.aksi));
        b.setMinHeight(dp(c, 56));
        b.setStateListAnimator(null);
        tepi(b, 18, 12, 18, 12);
        b.setBackground(riak(c, kotak(c, utama ? w(c, R.color.aksi) : 0, utama ? 0 : w(c, R.color.aksi), 12), 12));
        b.setOnClickListener(aksi);
        return b;
    }

    static TextView tautan(Context c, String isi, View.OnClickListener aksi) {
        TextView t = teks(c, isi, 17, R.color.aksi, 700);
        t.setMinHeight(dp(c, 48));
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setBackground(riak(c, new ColorDrawable(0), 8));
        t.setOnClickListener(aksi);
        return t;
    }

    static ImageView ikon(Context c, int id, int warna, float ukuran) {
        ImageView i = new ImageView(c);
        i.setImageResource(id);
        i.setImageTintList(ColorStateList.valueOf(w(c, warna)));
        i.setLayoutParams(new LinearLayout.LayoutParams(dp(c, ukuran), dp(c, ukuran)));
        i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return i;
    }

    static View garis(Context c) {
        View v = new View(c);
        v.setBackgroundColor(w(c, R.color.garis));
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(1, dp(c, 1))));
        return v;
    }

    /** Isi bergulir dengan lebar baca yang dibatasi di layar lebar. */
    static ScrollView gulir(Context c, LinearLayout isi) {
        ScrollView s = new ScrollView(c);
        s.setFillViewport(true);
        s.setClipToPadding(false);
        int lebar = c.getResources().getDisplayMetrics().widthPixels, maks = dp(c, 640);
        FrameLayout f = new FrameLayout(c);
        f.addView(isi, new FrameLayout.LayoutParams(Math.min(lebar, maks), -2, Gravity.CENTER_HORIZONTAL));
        s.addView(f);
        return s;
    }

    static LinearLayout halaman(Context c) {
        LinearLayout l = kolom(c);
        tepi(l, 20, 24, 20, 40);
        return l;
    }

    /** Layar tersendiri dengan bilah petrol dan tombol kembali. */
    static LinearLayout layar(Activity a, String nama) {
        LinearLayout akar = kolom(a), bilah = baris(a);
        bilah.setBackgroundColor(w(a, R.color.petrol));
        ImageView k = ikon(a, R.drawable.ic_kembali, R.color.di_petrol, 56);
        tepi(k, 16, 16, 16, 16);
        k.setContentDescription("Kembali");
        k.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        k.setBackground(riak(a, new ColorDrawable(0), 28));
        k.setOnClickListener(v -> a.finish());
        bilah.addView(k);
        bilah.addView(teks(a, nama, 19, R.color.di_petrol, 700));
        akar.addView(bilah, new LinearLayout.LayoutParams(-1, dp(a, 60)));
        LinearLayout isi = halaman(a);
        akar.addView(gulir(a, isi), new LinearLayout.LayoutParams(-1, 0, 1));
        a.setContentView(akar);
        bilahTerang(a);
        return isi;
    }

    static void bilahTerang(Activity a) {
        boolean terang = a.getResources().getBoolean(R.bool.terang);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController w = a.getWindow().getInsetsController();
            int b = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS, s = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
            if (w != null) w.setSystemBarsAppearance(terang ? b : 0, b | s);
        } else if (terang) {
            a.getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
    }

    static int warna(Detektor.Tingkat t) {
        return t == Detektor.Tingkat.BAHAYA ? R.color.bahaya : t == Detektor.Tingkat.HATI_HATI ? R.color.hati : R.color.aman;
    }

    static String judul(Detektor.Tingkat t) {
        return t == Detektor.Tingkat.BAHAYA ? "Kemungkinan besar penipuan"
                : t == Detektor.Tingkat.HATI_HATI ? "Mencurigakan, cek dulu" : "Belum ditemukan tanda penipuan";
    }

    static void alasan(LinearLayout induk, List<Detektor.Tanda> tanda) {
        for (Detektor.Tanda t : tanda) {
            pasang(induk, teks(induk.getContext(), t.judul, 18, R.color.tinta, 700), 18);
            pasang(induk, teks(induk.getContext(), t.alasan, 16, R.color.redup, 400), 2);
        }
    }

    static void langkah(LinearLayout induk, List<String> isi) {
        int n = 1;
        for (String s : isi) {
            Context c = induk.getContext();
            LinearLayout b = new LinearLayout(c);
            b.setBaselineAligned(false);
            TextView no = teks(c, String.valueOf(n++), 17, R.color.aksi, 700);
            b.addView(no, new LinearLayout.LayoutParams(dp(c, 28), -2));
            b.addView(teks(c, s, 17, R.color.tinta, 400), new LinearLayout.LayoutParams(0, -2, 1));
            pasang(induk, b, 12);
        }
    }

    /** Satu pengirim di riwayat: siapa, isi chatnya, lalu penilaiannya. */
    static View barisRiwayat(Context c, List<Riwayat.Catatan> chat, View.OnClickListener aksi) {
        Riwayat.Catatan k = chat.get(0);
        boolean salah = k.tanggapan == Riwayat.SALAH;
        LinearLayout b = new LinearLayout(c), t = kolom(c);
        tepi(b, 16, 15, 10, 15);
        b.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout atas = baris(c);
        TextView nama = teks(c, nama(k), 18, salah ? R.color.redup : R.color.tinta, 700);
        nama.setMaxLines(2);
        atas.addView(nama, new LinearLayout.LayoutParams(0, -2, 1));
        t.addView(atas);
        if (!k.pesan.isEmpty()) {
            TextView p = teks(c, k.pesan.replace('\n', ' '), 16, R.color.redup, 400);
            p.setMaxLines(2);
            p.setEllipsize(android.text.TextUtils.TruncateAt.END);
            pasang(t, p, 2);
        }
        pasang(t, teks(c, salah ? "Ditandai bukan penipuan" : judul(k.tingkat), 16, salah ? R.color.redup : warna(k.tingkat), 700), 4);
        String ket = k.aplikasi + (k.grup.isEmpty() ? "" : ", grup " + k.grup) + ", " + MainActivity.waktu(k.id);
        if (chat.size() > 1) ket += ". " + chat.size() + " chat mencurigakan";
        pasang(t, teks(c, ket, 15, R.color.redup, 400), 1);
        b.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        b.addView(ikon(c, R.drawable.ic_lanjut, R.color.redup, 24));
        b.setBackground(riak(c, new ColorDrawable(0), 0));
        b.setOnClickListener(aksi);
        return b;
    }

    static String nama(Riwayat.Catatan k) {
        return !k.pengirim.isEmpty() ? k.pengirim : !k.nomor.isEmpty() ? k.nomor : "Nama pengirim tidak tersedia";
    }

    static LinearLayout kartu(Context c) {
        LinearLayout d = kolom(c);
        d.setBackground(kotak(c, w(c, R.color.muka), 0, 14));
        d.setClipToOutline(true);
        return d;
    }

    /** Garis bawah kuning tebal pada bagian pesan yang membuat Verity curiga. */
    static final class Garisi extends CharacterStyle implements UpdateAppearance {
        private final int warna;
        private final float tebal;

        Garisi(Context c) {
            warna = w(c, R.color.kuning);
            tebal = dp(c, 3);
        }

        @Override
        public void updateDrawState(TextPaint p) {
            if (Build.VERSION.SDK_INT >= 29) {
                p.underlineColor = warna;
                p.underlineThickness = tebal;
            } else {
                p.bgColor = warna & 0x66FFFFFF;
            }
        }
    }
}
