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
 private android.widget.TextView dismissTarget;
 private boolean targetAttached;
 private void showTarget(){
  if(targetAttached)return;
  dismissTarget=new android.widget.TextView(this);dismissTarget.setText(R.string.bubble_dismiss);dismissTarget.setTextColor(Color.WHITE);dismissTarget.setTextSize(32);dismissTarget.setGravity(Gravity.CENTER);
  GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(0xff9b3030);dismissTarget.setBackground(bg);
  int dp=Math.round(72*getResources().getDisplayMetrics().density);
  WindowManager.LayoutParams t=new WindowManager.LayoutParams(dp,dp,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);t.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;t.y=dp/2;
  try{wm.addView(dismissTarget,t);targetAttached=true;}catch(RuntimeException ignored){dismissTarget=null;}
 }
 private boolean overTarget(float x,float y){if(!targetAttached||dismissTarget==null)return false;int[] xy=new int[2];dismissTarget.getLocationOnScreen(xy);float r=dismissTarget.getWidth()/2f;return Math.hypot(x-xy[0]-r,y-xy[1]-r)<=r*1.35f;}
 private void hideTarget(){if(targetAttached&&dismissTarget!=null){try{wm.removeViewImmediate(dismissTarget);}catch(RuntimeException ignored){}}targetAttached=false;dismissTarget=null;}
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable monitor=new Runnable(){public void run(){
  if(!Settings.canDrawOverlays(BubbleService.this)){stopSelf();return;}
  if(bubble!=null)bubble.setVisibility(LockService.active?View.GONE:View.VISIBLE);
  if(LockService.active)hideTarget();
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
  bubble.setContentDescription(getString(getSharedPreferences("protection",MODE_PRIVATE).getBoolean("samsungBubble",false)?R.string.bubble_samsung_desc:R.string.start_lock));
  GradientDrawable bg=new GradientDrawable();bg.setShape(GradientDrawable.OVAL);bg.setColor(0xffe5bd65);bubble.setBackground(bg);
  int size=Math.round(48*getResources().getDisplayMetrics().density);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.TOP|Gravity.START;p.x=0;p.y=size*3;
  bubble.setOnClickListener(v->{
   if(getSharedPreferences("protection",MODE_PRIVATE).getBoolean("samsungBubble",false)){
    android.widget.Toast.makeText(this,R.string.bubble_samsung_hint,android.widget.Toast.LENGTH_LONG).show();
    stopSelf();
    return;
   }
   if(!LockService.active){try{startForegroundService(new Intent(this,LockService.class));}catch(RuntimeException ignored){}}
  });
  bubble.setOnTouchListener(new View.OnTouchListener(){
   float sx,sy;int ox,oy;boolean moved;
   @Override public boolean onTouch(View v,android.view.MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;
     case MotionEvent.ACTION_MOVE:
      float dx=e.getRawX()-sx,dy=e.getRawY()-sy;
      if(Math.hypot(dx,dy)>ViewConfiguration.get(BubbleService.this).getScaledTouchSlop())moved=true;
      if(moved){showTarget();android.util.DisplayMetrics dm=getResources().getDisplayMetrics();p.x=Math.max(0,Math.min(dm.widthPixels-size,ox+Math.round(dx)));p.y=Math.max(0,Math.min(dm.heightPixels-size*2,oy+Math.round(dy)));try{wm.updateViewLayout(bubble,p);}catch(RuntimeException ignored){}}
      return true;
     case MotionEvent.ACTION_UP:boolean dismiss=moved&&overTarget(e.getRawX(),e.getRawY());hideTarget();if(dismiss){stopSelf();return true;}if(!moved)v.performClick();return true;
     case MotionEvent.ACTION_CANCEL:hideTarget();return true;
     default:return true;
    }
   }
  });
  try{wm.addView(bubble,p);if(Build.VERSION.SDK_INT>=33)registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF),Context.RECEIVER_NOT_EXPORTED);else registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF));registered=true;handler.post(monitor);}catch(RuntimeException e){stopSelf();}
  return START_NOT_STICKY;
 }
 @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);hideTarget();if(bubble!=null&&wm!=null){try{wm.removeViewImmediate(bubble);}catch(RuntimeException ignored){}}if(registered)unregisterReceiver(screenOff);stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
