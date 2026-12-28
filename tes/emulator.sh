#!/usr/bin/env bash
# Pasang APK di emulator, beri izin, kirim SMS, lalu lihat peringatannya.
P=id.filemon.cekchat
foto() { adb exec-out screencap -p > /tmp/$1.png; python3 -c "import PIL" 2>/dev/null || pip install -q pillow --break-system-packages >/dev/null 2>&1; python3 - "$1" <<'PY'
import sys,base64,io
from PIL import Image
i=Image.open(f'/tmp/{sys.argv[1]}.png').convert('RGB'); i=i.resize((432,int(i.height*432/i.width))); b=io.BytesIO(); i.save(b,'JPEG',quality=60)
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
adb shell cmd statusbar expand-notifications; sleep 3; foto peringatan
adb shell cmd statusbar collapse; sleep 1
adb shell am start -W -n $P/.MainActivity; sleep 3; adb shell input swipe 500 1700 500 300; sleep 2; foto riwayat
echo "GALAT:"; adb logcat -d -s AndroidRuntime:E CekChat:W | tail -30
exit 0
