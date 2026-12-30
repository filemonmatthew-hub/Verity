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

    static void tampilkan(Context c, String aplikasi, String pengirim, String dari, Detektor.Hasil h) {
        if (h.tingkat == Detektor.Tingkat.AMAN) return;
        long id = Riwayat.tambah(c, aplikasi, dari, h);

        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel kanal = new NotificationChannel(KANAL, "Peringatan penipuan", NotificationManager.IMPORTANCE_HIGH);
        kanal.setDescription("Muncul saat ada chat yang mencurigakan");
        nm.createNotificationChannel(kanal);

        StringBuilder alasan = new StringBuilder();
        for (Detektor.Tanda t : h.tanda) {
            if (alasan.length() > 0) alasan.append('\n');
            alasan.append("• ").append(t.judul);
        }
        String nama = pengirim == null || pengirim.isEmpty() ? aplikasi : pengirim + " (" + aplikasi + ")";
        boolean bahaya = h.tingkat == Detektor.Tingkat.BAHAYA;

        Intent buka = new Intent(c, DetailActivity.class).putExtra(DetailActivity.ID, id)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, (int) id, buka,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent bukan = PendingIntent.getBroadcast(c, (int) id, new Intent(c, Tanggapan.class).putExtra(DetailActivity.ID, id),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String judul = bahaya ? "Jangan dibalas dulu, ini mirip penipuan" : "Cek dulu sebelum membalas chat ini";
        // Di layar kunci, nama pengirim dan alasannya tidak ikut tampil.
        Notification umum = new Notification.Builder(c, KANAL).setSmallIcon(R.drawable.ic_notif).setColor(c.getColor(R.color.petrol))
                .setContentTitle(judul).setContentText("Buka untuk melihat alasannya").build();

        nm.notify((int) id, new Notification.Builder(c, KANAL)
                .setSmallIcon(R.drawable.ic_notif)
                .setColor(c.getColor(bahaya ? R.color.bahaya : R.color.hati))
                .setContentTitle(judul)
                .setContentText("Dari " + nama)
                .setStyle(new Notification.BigTextStyle().bigText("Dari " + nama + "\n" + alasan))
                .setCategory(Notification.CATEGORY_STATUS)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setPublicVersion(umum)
                .addAction(new Notification.Action.Builder(null, "Lihat alasannya", pi).build())
                .addAction(new Notification.Action.Builder(null, "Bukan penipuan", bukan).build())
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build());
    }
}
