package at.touchlock.gold;
import android.app.*;import android.content.*;import android.os.*;import android.provider.Settings;import android.graphics.PixelFormat;import android.view.*;
public class LockService extends Service {
 public static volatile boolean active=false; private WindowManager wm; private View overlay; private boolean registered=false; private final Handler h=new Handler(Looper.getMainLooper()); private final Runnable unlock=()->stopSelf(); private boolean holding=false; private final float[] xs=new float[3],ys=new float[3]; private final int[] ids=new int[3];
 private void vibrate(){if(!getSharedPreferences("protection",MODE_PRIVATE).getBoolean("vibration",true))return;Vibrator v=getSystemService(Vibrator.class);if(v!=null&&v.hasVibrator())v.vibrate(VibrationEffect.createOneShot(65,VibrationEffect.DEFAULT_AMPLITUDE));}
 private void cancelHold(){holding=false;h.removeCallbacks(unlock);}
 private void refreshTile(){android.service.quicksettings.TileService.requestListeningState(this,new ComponentName(this,LockTile.class));}
 private final BroadcastReceiver screen=new BroadcastReceiver(){public void onReceive(Context c,Intent i){stopSelf();}};
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int id){
 if(i!=null && "STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 if(overlay!=null)return START_NOT_STICKY;
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("lock","Touch-Sperre",NotificationManager.IMPORTANCE_LOW));
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,LockService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 Notification n=new Notification.Builder(this,"lock").setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("TouchLock Gold aktiv").setContentText("Zum Entsperren hier tippen").setContentIntent(stop).addAction(new Notification.Action.Builder(null,"Entsperren",stop).build()).setOngoing(true).build();
 startForeground(1,n);
 if(!Settings.canDrawOverlays(this)||(Build.VERSION.SDK_INT>=33 && !nm.areNotificationsEnabled())){stopSelf();return START_NOT_STICKY;}
 wm=getSystemService(WindowManager.class);overlay=new View(this);overlay.setBackgroundColor(0x00000000);
 // Gesture-only overlay; clicks are intentionally consumed rather than forwarded.
 overlay.setOnTouchListener((v,e)->{int a=e.getActionMasked();
 if(a==MotionEvent.ACTION_POINTER_DOWN && e.getPointerCount()==3&&!holding){
 holding=true; for(int j=0;j<3;j++){ids[j]=e.getPointerId(j);xs[j]=e.getX(j);ys[j]=e.getY(j);} h.postDelayed(unlock,3000);
 }else if(a==MotionEvent.ACTION_POINTER_UP||a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL||e.getPointerCount()>3){cancelHold();}
 else if(a==MotionEvent.ACTION_MOVE&&holding){float limit=18*getResources().getDisplayMetrics().density; for(int j=0;j<3;j++){int k=e.findPointerIndex(ids[j]);if(k<0||Math.hypot(e.getX(k)-xs[j],e.getY(k)-ys[j])>limit){cancelHold();break;}}} if(a==MotionEvent.ACTION_UP)v.performClick(); return true;});
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|(getSharedPreferences("protection",MODE_PRIVATE).getBoolean("awake",true)?WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON:0)|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.START;
 try{wm.addView(overlay,p);active=true; vibrate(); refreshTile(); if(Build.VERSION.SDK_INT>=33)registerReceiver(screen,new IntentFilter(Intent.ACTION_SCREEN_OFF),Context.RECEIVER_NOT_EXPORTED);else registerReceiver(screen,new IntentFilter(Intent.ACTION_SCREEN_OFF));registered=true;}catch(RuntimeException ex){stopSelf();}
 return START_NOT_STICKY;}
 @Override public void onDestroy(){h.removeCallbacksAndMessages(null);if(overlay!=null&&wm!=null){try{wm.removeViewImmediate(overlay);}catch(RuntimeException ignored){}} if(registered)unregisterReceiver(screen);if(active)vibrate();active=false;refreshTile();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
