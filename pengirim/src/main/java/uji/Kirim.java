package uji;
import android.app.*; import android.os.Bundle;
public class Kirim extends Activity { @Override protected void onCreate(Bundle b){ super.onCreate(b);
  String m=getIntent().getStringExtra("mode"), t=getIntent().getStringExtra("teks"); NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("c","Chat",4)); long w=System.currentTimeMillis(); int id=(int)w;
  if(!m.equals("ringkasan")){ Person p=m.equals("sendiri")?null:m.equals("tanpanama")?new Person.Builder().setKey("k").build():new Person.Builder().setName("Budi").build();
    Notification.MessagingStyle s=new Notification.MessagingStyle(new Person.Builder().setName("Saya").build()).addMessage(t,w,p);
    nm.notify(id,new Notification.Builder(this,"c").setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle("Budi").setContentText(t).setStyle(s).setGroup("g").build()); }
  if(!m.equals("sendiri")) nm.notify(1,new Notification.Builder(this,"c").setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle("Budi").setContentText(t).setGroup("g").setGroupSummary(true).build());
  finish(); } }
