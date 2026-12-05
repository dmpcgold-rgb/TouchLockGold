package at.touchlock.gold;
import android.app.*; import android.os.*; import android.content.*; import android.net.Uri; import android.provider.Settings; import android.graphics.Color; import android.widget.*; import android.view.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b); if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,64,32,32);l.setBackgroundColor(Color.rgb(17,19,24));setContentView(l);
 TextView t=new TextView(this);t.setText("TouchLock Gold");t.setTextColor(0xffe5bd65);t.setTextSize(30);l.addView(t);
 TextView info=new TextView(this);info.setText("\nVideos und Videoanrufe ohne versehentliche Berührungen.\n\nEntsperren: drei Finger gleichzeitig 3 Sekunden auf dem Bildschirm halten. Alternativ über die Benachrichtigung oder die Ein/Aus-Taste (Bildschirm ausschalten).\n\nFür andere Apps: TouchLock Gold zu den Schnelleinstellungen hinzufügen. Systemgesten können weiterhin verfügbar sein.\n");info.setTextSize(17);info.setTextColor(Color.WHITE);l.addView(info);
 Button p=new Button(this);p.setText("Berechtigung erteilen");p.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));l.addView(p);
 Button s=new Button(this);s.setText("Touch-Sperre starten");s.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)){p.performClick();return;} if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return;} startForegroundService(new Intent(this,LockService.class));moveTaskToBack(true);});l.addView(s);
 Button stop=new Button(this);stop.setText("Sperre beenden");stop.setOnClickListener(v->stopService(new Intent(this,LockService.class)));l.addView(stop);
 }
}
