package id.filemon.cekchat;

import android.app.Notification;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Menerima notifikasi chat dari Android, menilainya di memori, lalu melupakannya. */
public class PembacaNotifikasi extends NotificationListenerService {

    static final Map<String, String> APLIKASI = new HashMap<>();
    static {
        APLIKASI.put("com.whatsapp", "WhatsApp");
        APLIKASI.put("com.whatsapp.w4b", "WhatsApp Business");
        APLIKASI.put("org.telegram.messenger", "Telegram");
        APLIKASI.put("com.google.android.apps.messaging", "SMS");
        APLIKASI.put("com.samsung.android.messaging", "SMS");
        APLIKASI.put("com.android.mms", "SMS");
    }

    private static final long JENDELA_MS = 10 * 60 * 1000;
    private static final int MAKS_GABUNG = 3;

    /** WhatsApp mengirim ulang notifikasi yang sama. Hanya sidik angkanya yang diingat, bukan teksnya. */
    private final Set<Long> sudahDinilai = Collections.newSetFromMap(new LinkedHashMap<Long, Boolean>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Boolean> e) {
            return size() > 300;
        }
    });

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String aplikasi = sbn == null ? null : APLIKASI.get(sbn.getPackageName());
        if (aplikasi == null) return;
        Notification n = sbn.getNotification();
        if (n == null || n.extras == null) return;
        if ((n.flags & (Notification.FLAG_GROUP_SUMMARY | Notification.FLAG_ONGOING_EVENT)) != 0) return;
        try {
            periksa(sbn.getKey(), aplikasi, n.extras);
        } catch (RuntimeException e) {
            // Isi notifikasi dibuat aplikasi lain. Bentuk yang tak terduga dilewati, tanpa mencatat isinya.
            android.util.Log.w("CekChat", "Notifikasi dilewati: " + e.getClass().getSimpleName());
        }
    }

    private void periksa(String kunci, String aplikasi, Bundle isi) {
        String pengirim = teks(isi.getCharSequence(Notification.EXTRA_TITLE));
        String terakhir = null, gabungan = null;
        long waktu = 0;

        Parcelable[] pesan = isi.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (pesan != null && pesan.length > 0 && pesan[pesan.length - 1] instanceof Bundle) {
            Bundle akhir = (Bundle) pesan[pesan.length - 1];
            String oleh = teks(akhir.getCharSequence("sender"));
            if (oleh.isEmpty()) return; // Tanpa pengirim berarti balasan kita sendiri.
            pengirim = oleh;
            waktu = akhir.getLong("time");
            terakhir = teks(akhir.getCharSequence("text"));
            StringBuilder b = new StringBuilder(terakhir);
            int jumlah = 1;
            for (int i = pesan.length - 2; i >= 0 && jumlah < MAKS_GABUNG; i--) {
                if (!(pesan[i] instanceof Bundle)) continue;
                Bundle p = (Bundle) pesan[i];
                if (waktu - p.getLong("time") > JENDELA_MS) break;
                if (!oleh.equals(teks(p.getCharSequence("sender")))) continue;
                b.insert(0, teks(p.getCharSequence("text")) + "\n");
                jumlah++;
            }
            gabungan = b.toString();
        } else {
            CharSequence besar = isi.getCharSequence(Notification.EXTRA_BIG_TEXT);
            terakhir = teks(besar != null ? besar : isi.getCharSequence(Notification.EXTRA_TEXT));
            gabungan = terakhir;
        }
        if (terakhir.isEmpty()) return;

        long sidik = 31L * (31L * kunci.hashCode() + terakhir.hashCode()) + waktu;
        if (!sudahDinilai.add(sidik)) return;

        Detektor.Hasil h = Detektor.nilai(terakhir);
        if (h.tingkat == Detektor.Tingkat.AMAN && !gabungan.equals(terakhir)) {
            // Penipu sering memecah pesannya: "Mah ini aku", "nomor baru", "transfer dulu ya".
            h = Detektor.nilai(gabungan);
        }
        Peringatan.tampilkan(this, aplikasi, pengirim, h);
    }

    private static String teks(CharSequence s) {
        return s == null ? "" : s.toString().trim();
    }
}
