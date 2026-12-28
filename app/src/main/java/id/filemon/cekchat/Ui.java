package id.filemon.cekchat;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class Ui {
    static final int TINTA = 0xFF16282E, REDUP = 0xFF56656A, BIRU = 0xFF173B45, KERTAS = 0xFFF4F1E8, PUTIH = 0xFFFFFFFF,
            GARIS = 0xFFD6D1C2, MERAH = 0xFFB4301A, KUNING = 0xFF8F5B00, HIJAU = 0xFF2C6A4B;

    private Ui() { }

    static int dp(Context c, int n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }

    static TextView teks(Context c, String isi, int sp, int warna, boolean tebal) {
        TextView t = new TextView(c);
        t.setText(isi);
        t.setTextSize(sp);
        t.setTextColor(warna);
        t.setLineSpacing(0, 1.15f);
        if (tebal) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    static LinearLayout kolom(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout layar(android.app.Activity a) {
        LinearLayout k = kolom(a);
        k.setPadding(dp(a, 20), dp(a, 24), dp(a, 20), dp(a, 40));
        ScrollView s = new ScrollView(a);
        s.setBackgroundColor(KERTAS);
        s.setFillViewport(true);
        s.addView(k);
        a.setContentView(s);
        return k;
    }

    static void pasang(LinearLayout induk, View v, int atasDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(induk.getContext(), atasDp);
        induk.addView(v, p);
    }

    static GradientDrawable kotak(Context c, int isi, int garis) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(isi);
        g.setCornerRadius(dp(c, 10));
        if (garis != 0) g.setStroke(dp(c, 1), garis);
        return g;
    }

    static Button tombol(Context c, String isi, boolean utama, View.OnClickListener aksi) {
        Button b = new Button(c);
        b.setText(isi);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(utama ? PUTIH : BIRU);
        b.setMinHeight(dp(c, 52));
        b.setStateListAnimator(null);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(utama ? 0x33FFFFFF : 0x22173B45),
                kotak(c, utama ? BIRU : 0x00FFFFFF, utama ? 0 : BIRU), kotak(c, PUTIH, 0)));
        b.setOnClickListener(aksi);
        return b;
    }

    static int warna(Detektor.Tingkat t) {
        return t == Detektor.Tingkat.BAHAYA ? MERAH : t == Detektor.Tingkat.HATI_HATI ? KUNING : HIJAU;
    }

    static String judul(Detektor.Tingkat t) {
        return t == Detektor.Tingkat.BAHAYA ? "Kemungkinan besar penipuan"
                : t == Detektor.Tingkat.HATI_HATI ? "Mencurigakan, cek dulu" : "Tidak ada tanda yang dikenali";
    }

    static void alasan(LinearLayout induk, java.util.List<Detektor.Tanda> tanda) {
        for (Detektor.Tanda t : tanda) {
            pasang(induk, teks(induk.getContext(), t.judul, 17, TINTA, true), 16);
            pasang(induk, teks(induk.getContext(), t.alasan, 15, REDUP, false), 2);
        }
    }
}
