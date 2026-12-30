package id.filemon.cekchat;

import android.app.Notification;
import android.content.ComponentName;
import android.os.Bundle;
import android.os.Parcelable;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Menerima notifikasi chat dari Android dan menilainya di memori. Hanya yang mencurigakan yang masuk riwayat. */
public class PembacaNotifikasi extends NotificationListenerService {

    static final Map<String, String> APLIKASI = new HashMap<>();
    static {
        APLIKASI.put("com.whatsapp", "WhatsApp");
        APLIKASI.put("com.whatsapp.w4b", "WhatsApp");
        APLIKASI.put("org.telegram.messenger", "Telegram");
        APLIKASI.put("org.thunderdog.challegram", "Telegram");
        APLIKASI.put("jp.naver.line.android", "LINE");
        APLIKASI.put("com.facebook.orca", "Messenger");
        APLIKASI.put("com.instagram.android", "Instagram");
        APLIKASI.put("org.thoughtcrime.securesms", "Signal");
        APLIKASI.put("com.google.android.apps.messaging", "SMS");
        APLIKASI.put("com.samsung.android.messaging", "SMS");
        APLIKASI.put("com.android.mms", "SMS");
    }

    private static final long JENDELA_MS = 10 * 60 * 1000;
    private static final int MAKS_GABUNG = 5;

    /** WhatsApp mengirim ulang notifikasi yang sama. Hanya sidik angkanya yang diingat, bukan teksnya. */
    private final Set<Long> sudahDinilai = Collections.newSetFromMap(new LinkedHashMap<Long, Boolean>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Boolean> e) {
            return size() > 300;
        }
    });

    /** Teks yang baru dinilai, supaya ringkasan dan isi chat yang sama tidak memicu dua peringatan. */
    private final Map<Integer, Long> teksRingkasan = new HashMap<>(), teksChat = new HashMap<>();
    private static final long SAMA_MS = 60 * 1000;
    /** Peringatan yang dibuat dari ringkasan grup, supaya nama pengirimnya bisa dilengkapi. */
    private final Map<Integer, Long> dariRingkasan = new HashMap<>();
    /** Penilaian berjalan satu per satu di luar layar utama. */
    private final java.util.concurrent.ExecutorService kerja = java.util.concurrent.Executors.newSingleThreadExecutor();

    @Override
    public void onListenerConnected() {
        Diagnosa.tersambung = true;
        Riwayat.buangLama(this);
        StatusBarNotification[] aktif;
        try {
            aktif = getActiveNotifications();
        } catch (RuntimeException e) {
            return;
        }
        if (aktif == null) return;
        // Chat yang masuk saat layanan terputus tetap dinilai, asal masih baru.
        long batas = Math.max(Diagnosa.terakhirKirim(this), System.currentTimeMillis() - JENDELA_MS);
        for (StatusBarNotification sbn : aktif) if (sbn.getPostTime() > batas) onNotificationPosted(sbn);
    }

    @Override
    public void onListenerDisconnected() {
        Diagnosa.tersambung = false;
        requestRebind(new ComponentName(this, PembacaNotifikasi.class));
    }

    @Override
    public void onDestroy() {
        Diagnosa.tersambung = false;
        kerja.shutdown();
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String aplikasi = sbn == null ? null : APLIKASI.get(sbn.getPackageName());
        if (aplikasi == null || !Setelan.dipantau(this, aplikasi)) return;
        Notification n = sbn.getNotification();
        if (n == null || n.extras == null) return;
        if ((n.flags & Notification.FLAG_ONGOING_EVENT) != 0) return;
        if (!kerja.isShutdown()) kerja.execute(() -> aman(sbn, aplikasi, n));
    }

    private void aman(StatusBarNotification sbn, String aplikasi, Notification n) {
        try {
            periksa(sbn, aplikasi, n.extras, (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0);
        } catch (RuntimeException | StackOverflowError e) {
            // Isi notifikasi dibuat aplikasi lain. Bentuk yang tak terduga dilewati, tanpa mencatat isinya.
            Diagnosa.catat(this, aplikasi, "gagal dibaca (" + e.getClass().getSimpleName() + ")", 0);
            android.util.Log.w("Verity", "Notifikasi dilewati: " + e.getClass().getSimpleName());
        }
    }

    private void periksa(StatusBarNotification sbn, String aplikasi, Bundle isi, boolean ringkasan) {
        String pengirim = teks(isi.getCharSequence(Notification.EXTRA_TITLE));
        String terakhir = null, gabungan = null, dinilai, nomor = "";
        String grup = isi.getBoolean("android.isGroupConversation") ? teks(isi.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)) : "";
        long waktu = 0;

        // Judul bisa berisi nama pemilik HP bila aplikasinya tidak menyertakan nama pengirim.
        if (!pengirim.isEmpty() && pengirim.equals(teks(isi.getCharSequence("android.selfDisplayName")))) pengirim = "";
        Parcelable[] pesan = isi.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (pesan != null && pesan.length > 0 && pesan[pesan.length - 1] instanceof Bundle) {
            Bundle akhir = (Bundle) pesan[pesan.length - 1];
            String oleh = teks(akhir.getCharSequence("sender"));
            // Tanpa data pengirim sama sekali berarti balasan kita sendiri. Nama kosong saja tidak cukup:
            // sebagian chat pribadi hanya menaruh namanya di judul.
            if (oleh.isEmpty() && !akhir.containsKey("sender_person")) return;
            if (!oleh.isEmpty()) pengirim = oleh;
            nomor = nomor(akhir.getParcelable("sender_person"));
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

        long sidik = 31L * (31L * sbn.getKey().hashCode() + terakhir.hashCode()) + waktu;
        if (!sudahDinilai.add(sidik)) return;

        Riwayat.Asal x = new Riwayat.Asal();
        x.aplikasi = aplikasi;
        x.pengirim = pengirim;
        x.nomor = nomor;
        x.grup = grup.equals(pengirim) ? "" : grup;
        x.dari = Setelan.sidik(this, aplikasi, pengirim);
        if (sudahLewat(terakhir, ringkasan)) {
            Long id = ringkasan ? null : dariRingkasan.remove(terakhir.hashCode());
            if (id != null) Riwayat.lengkapi(this, id, x);
            return;
        }

        Detektor.Hasil h = Penilai.nilai(this, terakhir);
        dinilai = terakhir;
        if (h.tingkat == Detektor.Tingkat.AMAN && !gabungan.equals(terakhir)) {
            // Penipu sering memecah pesannya: "Mah ini aku", "nomor baru", "transfer dulu ya".
            h = Penilai.nilai(this, gabungan);
            dinilai = gabungan;
        }
        Diagnosa.hitung(this);
        x.pesan = dinilai;
        // Pengirim yang dipercaya hanya diperingatkan bila tandanya kuat, karena akunnya bisa saja dibajak.
        boolean diam = h.tingkat == Detektor.Tingkat.HATI_HATI && Setelan.dipercaya(this, x.dari);
        Diagnosa.catat(this, aplikasi, diam ? "pengirim tepercaya" : h.tingkat == Detektor.Tingkat.AMAN ? "tidak ada tanda penipuan" : "mencurigakan, peringatan dikirim", sbn.getPostTime());
        if (diam) return;
        long id = Peringatan.tampilkan(this, x, h);
        if (ringkasan && id > 0) {
            if (dariRingkasan.size() > 50) dariRingkasan.clear();
            dariRingkasan.put(terakhir.hashCode(), id);
            dariRingkasan.put(terakhir.replaceFirst("^[^:\\n]{1,40}: ", "").hashCode(), id);
        }
    }

    private boolean sudahLewat(String teks, boolean ringkasan) {
        long kini = System.currentTimeMillis();
        teksRingkasan.values().removeIf(w -> kini - w > SAMA_MS);
        teksChat.values().removeIf(w -> kini - w > SAMA_MS);
        // Ringkasan grup menulis "Nama: pesan".
        int utuh = teks.hashCode(), tanpaNama = teks.replaceFirst("^[^:\\n]{1,40}: ", "").hashCode();
        if (ringkasan) {
            if (teksChat.containsKey(utuh) || teksChat.containsKey(tanpaNama)) return true;
            teksRingkasan.put(utuh, kini);
            teksRingkasan.put(tanpaNama, kini);
            return false;
        }
        if (teksRingkasan.containsKey(utuh)) return true;
        teksChat.put(utuh, kini);
        return false;
    }

    /** Nomor telepon, bila aplikasi chat menyertakannya di data pengirim. */
    private static String nomor(Object orang) {
        if (android.os.Build.VERSION.SDK_INT < 28 || !(orang instanceof android.app.Person)) return "";
        String u = ((android.app.Person) orang).getUri();
        return u != null && u.startsWith("tel:") ? android.net.Uri.decode(u.substring(4)) : "";
    }

    private static String teks(CharSequence s) {
        return s == null ? "" : s.toString().trim();
    }
}
