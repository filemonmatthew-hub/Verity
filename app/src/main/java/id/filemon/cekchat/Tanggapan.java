package id.filemon.cekchat;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Tombol "Bukan penipuan" di notifikasi peringatan. */
public class Tanggapan extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        long id = i.getLongExtra(DetailActivity.ID, 0);
        Riwayat.tanggapi(c, id, Riwayat.SALAH);
        c.getSystemService(NotificationManager.class).cancel((int) id);
    }
}
