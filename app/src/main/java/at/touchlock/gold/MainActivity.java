package at.touchlock.gold;
import android.app.*; import android.os.*; import android.content.*; import android.net.Uri; import android.provider.Settings; import android.graphics.Color; import android.widget.*; import android.view.*;
public class MainActivity extends Activity {
 private TextView status;
 @Override protected void onResume(){super.onResume();if(status!=null)status.setText(Settings.canDrawOverlays(this)&&(Build.VERSION.SDK_INT<33||checkSelfPermission("android.permission.POST_NOTIFICATIONS")==android.content.pm.PackageManager.PERMISSION_GRANTED)?R.string.permissions_ready:R.string.permissions_missing);}
 private void childSetup(){new AlertDialog.Builder(this).setTitle(R.string.child_mode).setMessage(R.string.child_help).setNegativeButton(R.string.close,null).setPositiveButton(R.string.child_prepare,(d,w)->{stopService(new Intent(this,LockService.class));stopService(new Intent(this,BubbleService.class));startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}).show();}
 @Override public void onCreate(Bundle b){super.onCreate(b); if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
 LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(32,64,32,32);l.setBackgroundColor(Color.rgb(17,19,24));ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(l);setContentView(scroll);
 TextView t=new TextView(this);t.setText(R.string.app_name);t.setTextColor(0xffe5bd65);t.setTextSize(30);l.addView(t);
 status=new TextView(this);status.setTextColor(0xffe5bd65);l.addView(status);
 Button child=new Button(this);child.setText(R.string.child_mode);child.setOnClickListener(v->childSetup());l.addView(child);
 TextView info=new TextView(this);info.setText(R.string.instructions);info.setTextSize(17);info.setTextColor(Color.WHITE);l.addView(info);
 Button p=new Button(this);p.setText(R.string.permission);p.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));l.addView(p);
 Button s=new Button(this);s.setText(R.string.start_lock);s.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)){p.performClick();return;} if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return;} startForegroundService(new Intent(this,LockService.class));moveTaskToBack(true);});l.addView(s);
 Button stop=new Button(this);stop.setText(R.string.stop_lock);stop.setOnClickListener(v->stopService(new Intent(this,LockService.class)));l.addView(stop);
 TextView help=new TextView(this);help.setText(R.string.bubble_help);l.addView(help);
 Button bubble=new Button(this);bubble.setText(R.string.bubble_start);bubble.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)){p.performClick();return;} if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return;}startForegroundService(new Intent(this,BubbleService.class));moveTaskToBack(true);});l.addView(bubble);
 Button endBubble=new Button(this);endBubble.setText(R.string.bubble_stop);endBubble.setOnClickListener(v->stopService(new Intent(this,BubbleService.class)));l.addView(endBubble);
 android.content.SharedPreferences prefs=getSharedPreferences("protection",MODE_PRIVATE);
 Switch vibration=new Switch(this);vibration.setText(R.string.vibration_enabled);vibration.setChecked(prefs.getBoolean("vibration",true));vibration.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("vibration",checked).apply());l.addView(vibration);
 Switch awake=new Switch(this);awake.setText(R.string.keep_awake);awake.setChecked(prefs.getBoolean("awake",true));awake.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("awake",checked).apply());l.addView(awake);
 Switch samsung=new Switch(this);samsung.setText(R.string.bubble_samsung_mode);samsung.setChecked(prefs.getBoolean("samsungBubble",false));samsung.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("samsungBubble",checked).apply();if(checked)new AlertDialog.Builder(this).setTitle(R.string.child_mode).setMessage(R.string.bubble_samsung_explain).setPositiveButton(android.R.string.ok,null).show();});l.addView(samsung);

 }
}
