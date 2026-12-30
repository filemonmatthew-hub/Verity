package id.filemon.cekchat;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

/** Dibuka dari menu Bagikan atau menu pilih teks di aplikasi lain. */
public class PeriksaActivity extends Activity {
    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout l = Ui.layar(this, "Periksa pesan");
        PanelPeriksa p = new PanelPeriksa(this, l);
        Intent i = getIntent();
        CharSequence t = i.getCharSequenceExtra(Intent.ACTION_PROCESS_TEXT.equals(i.getAction()) ? Intent.EXTRA_PROCESS_TEXT : Intent.EXTRA_TEXT);
        if (t != null && t.toString().trim().length() > 0) p.periksa(t.length() > 4000 ? t.subSequence(0, 4000).toString() : t.toString());
    }
}
