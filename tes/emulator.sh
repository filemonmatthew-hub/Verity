#!/usr/bin/env bash
# Pasang APK di emulator, beri izin, kirim SMS, lalu lihat peringatannya.
P=id.filemon.cekchat
foto() { adb exec-out screencap -p > /tmp/$1.png; python3 -c "import PIL" 2>/dev/null || pip install -q pillow --break-system-packages >/dev/null 2>&1; python3 - "$1" <<'PY'
import sys,base64,io
from PIL import Image
i=Image.open(f'/tmp/{sys.argv[1]}.png').convert('RGB'); i=i.resize((400,int(i.height*400/i.width))); b=io.BytesIO(); i.save(b,'JPEG',quality=62)
s=base64.b64encode(b.getvalue()).decode()
for k in range(0,len(s),2000): print(f'FOTO:{sys.argv[1]}:'+s[k:k+2000])
PY
}
echo "PASANG: $(adb install app/build/outputs/apk/debug/app-debug.apk 2>&1 | tail -1)"
adb logcat -c
adb shell am start -W -n $P/.MainActivity; sleep 4; foto awal
adb shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null
adb shell cmd notification allow_listener $P/$P.PembacaNotifikasi; sleep 3
adb shell am start -W -n $P/.MainActivity; sleep 3; foto aktif
adb shell input keyevent HOME; sleep 2
adb emu sms send +6281200001111 "besok kuliah jam 7 ya"; sleep 8
echo "SETELAH CHAT BIASA: $(adb shell dumpsys notification --noredact | grep -c "NotificationRecord.*pkg=$P")"
adb emu sms send +6281200002222 "Mah ini aku, hp ku rusak. Ini nomor baru aku ya. Bisa transfer 2jt dulu? urgent"; sleep 10
echo "SETELAH PENIPUAN: $(adb shell dumpsys notification --noredact | grep -c "NotificationRecord.*pkg=$P")"
adb shell dumpsys notification --noredact | grep "NotificationRecord" | cut -c1-140

adb install -g pengirim/build/outputs/apk/debug/pengirim-debug.apk | tail -1
jumlah() { adb shell run-as $P cat shared_prefs/riwayat.xml 2>/dev/null | grep -o '&quot;tingkat&quot;' | wc -l; }
uji() { a=$(jumlah); adb shell "am start -W -n com.whatsapp/uji.Kirim --es mode $2 --es teks '$4'" >/dev/null; sleep 5; d=$(( $(jumlah) - a )); [ $d = $3 ] && echo "UJI ok: $1 ($d)" || echo "UJI GAGAL: $1 dapat $d harusnya $3"; }
uji "chat biasa" normal 0 "besok kuliah jam 7 ya"
uji "penipuan, nama ada" normal 1 "Mah ini aku, hp ku rusak. Ini nomor baru aku ya. Bisa transfer 2jt dulu? urgent"
uji "penipuan, nama kosong" tanpanama 1 "Paket anda tertahan, cek LIHAT-RESI.apk"
uji "hanya ringkasan" ringkasan 1 "Undangan nikah digital.apk tolong dibuka"
uji "hadiah pendek" normal 1 "selamat anda menang hadiah 100 juta"
uji "obrolan patungan" normal 0 "bro patungan futsal 35rb ya, transfer nanti aja"
uji "samaran" normal 1 "balas dengan k0d3 0tp kamu sekarang"
uji "vote" normal 1 "kak boleh minta tolong vote ponakan aku lomba nari? login pake whatsapp ya"
uji "bayar luar aplikasi" normal 1 "bayarnya jangan lewat shopee ya, langsung transfer ke saya aja"
uji "balasan sendiri" sendiri 0 "Surat Tilang.apk"
adb shell cmd notification disallow_listener $P/$P.PembacaNotifikasi; sleep 2
adb shell "am start -W -n com.whatsapp/uji.Kirim --es mode normal --es teks 'Slot gacor maxwin depo 10rb'" >/dev/null; sleep 2; a=$(jumlah)
adb shell cmd notification allow_listener $P/$P.PembacaNotifikasi; sleep 6; echo "UJI susulan setelah tersambung lagi: $(( $(jumlah) - a )) (harusnya 1)"
adb shell cmd statusbar expand-notifications; sleep 3; foto peringatan
adb shell cmd statusbar collapse; sleep 1
UK=$(adb shell wm size | grep -o '[0-9]*x[0-9]*' | tail -1); L=${UK%x*}; T=${UK#*x}
tab() { adb shell input tap $(( L * ($1 * 2 + 1) / 8 )) $(( T - $2 )); sleep 2; }
buka() { adb shell am force-stop $P; adb shell cmd notification allow_listener $P/$P.PembacaNotifikasi; adb shell am start -W -n $P/.MainActivity >/dev/null; sleep 4; }
bagi() { adb shell "am start -W -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT '$1' -n $P/.PeriksaActivity" >/dev/null; sleep 3; }
semua() { buka; foto $1_beranda; tab 1 190; foto $1_riwayat; tab 2 190; foto $1_periksa; tab 3 190; adb shell input tap $((L/2)) $((T*34/100)); sleep 1; foto $1_kenali
  tab 0 190; adb shell input tap $((L - 90)) 190; sleep 2; foto $1_setelan; adb shell input keyevent BACK; sleep 1
  bagi 'Mah ini aku, hp ku rusak. Ini nomor baru aku ya. Bisa transfer 2jt dulu? urgent'; foto $1_hasil; adb shell input swipe 500 1700 500 500 300; sleep 1; foto $1_hasil2; adb shell input keyevent BACK; sleep 1; }
semua terang
bagi 'besok kuliah jam 7 ya'; foto terang_wajar; adb shell input keyevent BACK
buka; tab 1 190; adb shell input tap $((L/2)) $((T*30/100)); sleep 2; foto terang_detail; adb shell input swipe 500 1700 500 500 300; sleep 1; foto terang_detail2; adb shell input swipe 500 1700 500 200 200; sleep 1; foto terang_detail3
# Ajari Verity: chat baru yang belum dikenali, diajarkan, lalu dikirim versi miripnya
uji "sebelum diajari" normal 0 "kak titipan arisan berlian bulan depan tinggal satu kursi, setor malam ini ya nanti emasnya dikirim"
bagi 'Kak titipan arisan berlian bulan ini tinggal dua kursi, setor malam ini ya nanti emasnya dikirim'; foto terang_belajar1
adb shell input swipe 500 1700 500 300 200; sleep 1; adb shell uiautomator dump /sdcard/u.xml >/dev/null; K=$(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep 'text="Ini penipuan"' | grep -o 'bounds="[^"]*"' | grep -o '[0-9]*' | tr '\n' ' '); set -- $K; [ -n "$4" ] && adb shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); sleep 3; foto terang_belajar2; adb shell input keyevent BACK; sleep 1
uji "setelah diajari" normal 1 "kak titipan arisan berlian bulan depan tinggal satu kursi, setor malam ini ya emasnya dikirim"
uji "chat lain tetap wajar" normal 0 "besok arisan di rumah bu Tuti jam 4 ya, jangan lupa bawa kue"
buka; tab 2 190; adb shell input swipe 500 1500 500 900 200; sleep 1; adb shell uiautomator dump /sdcard/u.xml >/dev/null; K=$(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep 'text="Tambah data belajar"' | grep -o 'bounds="[^"]*"' | grep -o '[0-9]*' | tr '\n' ' '); set -- $K; [ -n "$4" ] && adb shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); sleep 2; foto terang_ajari; adb shell input swipe 500 1500 500 500 200; sleep 1; foto terang_ajari2
adb shell cmd uimode night yes; sleep 2; semua gelap
adb shell cmd uimode night no; adb shell settings put system font_scale 1.5; sleep 2; semua besar
adb shell settings put system font_scale 1.0
adb shell cmd notification disallow_listener $P/$P.PembacaNotifikasi; adb shell am force-stop $P; adb shell am start -W -n $P/.MainActivity >/dev/null; sleep 3; foto terang_langkah2
echo "GALAT:"; adb logcat -d -s AndroidRuntime:E Verity:W | tail -30
exit 0
