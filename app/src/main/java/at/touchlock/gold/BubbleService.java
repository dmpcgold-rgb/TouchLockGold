package at.touchlock.gold;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.ImageButton;

public class BubbleService extends Service {
 private WindowManager wm;
 private ImageButton bubble;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable monitor=new Runnable(){public void run(){
  if(!Settings.canDrawOverlays(BubbleService.this)){stopSelf();return;}
  if(bubble!=null)bubble.setVisibility(LockService.active?View.GONE:View.VISIBLE);
  handler.postDelayed(this,300);
 }};
 private final BroadcastReceiver screenOff=new BroadcastReceiver(){public void onReceive(Context c,Intent i){stopSelf();}};
 private boolean registered;
 @Override public IBinder onBind(Intent intent){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int id){
  if(intent!=null&&"STOP".equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
  if(bubble!=null)return START_NOT_STICKY;
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("bubble","TouchLock Blase",NotificationManager.IMPORTANCE_LOW));
  PendingIntent stop=PendingIntent.getService(this,22,new Intent(this,BubbleService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  startForeground(2,new Notification.Builder(this,"bubble").setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle(getString(R.string.bubble_title)).setContentText(getString(R.string.bubble_notification)).setContentIntent(stop).setOngoing(true).build());
  if(!Settings.canDrawOverlays(this)||!nm.areNotificationsEnabled()){stopSelf();return START_NOT_STICKY;}
  wm=getSystemService(WindowManager.class);
  bubble=new ImageButton(this);
  bubble.setImageResource(android.R.drawable.ic_lock_lock);
  bubble.setColorFilter(Color.BLACK);
  bubble.setContentDescription(getString(R.string.start_lock));
  GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(0xffe5bd65);bubble.setBackground(bg);
  int size=Math.round(48*getResources().getDisplayMetrics().density);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.TOP|Gravity.START;p.x=0;p.y=size*3;
  bubble.setOnClickListener(v->{if(!LockService.active){try{startForegroundService(new Intent(this,LockService.class));}catch(RuntimeException ignored){}}});
  bubble.setOnTouchListener(new View.OnTouchListener(){
   float sx,sy;int ox,oy;boolean moved;
   @Override public boolean onTouch(View v,android.view.MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;
     case MotionEvent.ACTION_MOVE:
      float dx=e.getRawX()-sx,dy=e.getRawY()-sy;
      if(Math.hypot(dx,dy)>ViewConfiguration.get(BubbleService.this).getScaledTouchSlop())moved=true;
      if(moved){android.util.DisplayMetrics dm=getResources().getDisplayMetrics();p.x=Math.max(0,Math.min(dm.widthPixels-size,ox+Math.round(dx)));p.y=Math.max(0,Math.min(dm.heightPixels-size*2,oy+Math.round(dy)));try{wm.updateViewLayout(bubble,p);}catch(RuntimeException ignored){}}
      return true;
     case MotionEvent.ACTION_UP:if(!moved)v.performClick();return true;
     case MotionEvent.ACTION_CANCEL:return true;
     default:return true;
    }
   }
  });
  try{wm.addView(bubble,p);if(Build.VERSION.SDK_INT>=33)registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF),Context.RECEIVER_NOT_EXPORTED);else registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF));registered=true;handler.post(monitor);}catch(RuntimeException e){stopSelf();}
  return START_NOT_STICKY;
 }
 @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);if(bubble!=null&&wm!=null){try{wm.removeViewImmediate(bubble);}catch(RuntimeException ignored){}}if(registered)unregisterReceiver(screenOff);stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
