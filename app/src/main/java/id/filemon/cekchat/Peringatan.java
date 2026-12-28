package id.filemon.cekchat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Menampilkan peringatan beserta alasannya. */
final class Peringatan {
    private static final String KANAL = "peringatan";

    private Peringatan() { }

    /** Benar bila pengguna mematikan kanal peringatan di setelan. */
    static boolean dibisukan(Context c) {
        NotificationChannel k = c.getSystemService(NotificationManager.class).getNotificationChannel(KANAL);
        return k != null && k.getImportance() == NotificationManager.IMPORTANCE_NONE;
    }

    static void tampilkan(Context c, String aplikasi, String pengirim, Detektor.Hasil h) {
        if (h.tingkat == Detektor.Tingkat.AMAN) return;
        long id = Riwayat.tambah(c, aplikasi, h);

        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel kanal = new NotificationChannel(KANAL, "Peringatan penipuan", NotificationManager.IMPORTANCE_HIGH);
        kanal.setDescription("Muncul saat ada chat yang mencurigakan");
        nm.createNotificationChannel(kanal);

        StringBuilder alasan = new StringBuilder();
        for (Detektor.Tanda t : h.tanda) {
            if (alasan.length() > 0) alasan.append('\n');
            alasan.append("• ").append(t.judul);
        }
        String dari = pengirim == null || pengirim.isEmpty() ? aplikasi : pengirim + " (" + aplikasi + ")";
        boolean bahaya = h.tingkat == Detektor.Tingkat.BAHAYA;

        Intent buka = new Intent(c, DetailActivity.class).putExtra(DetailActivity.ID, id)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, (int) id, buka,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        nm.notify((int) id, new Notification.Builder(c, KANAL)
                .setSmallIcon(R.drawable.ic_notif)
                .setColor(bahaya ? Ui.MERAH : Ui.KUNING)
                .setContentTitle(bahaya ? "Kemungkinan besar penipuan" : "Hati-hati, chat ini mencurigakan")
                .setContentText("Dari " + dari)
                .setStyle(new Notification.BigTextStyle().bigText("Dari " + dari + "\n" + alasan))
                .setCategory(Notification.CATEGORY_STATUS)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build());
    }
}
