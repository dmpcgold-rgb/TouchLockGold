package at.touchlock.gold;
import android.accessibilityservice.AccessibilityService;
import android.os.Build;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
public class ShadeGuardService extends AccessibilityService {
 public static volatile boolean connected=false;
 private long lastAttempt;
 @Override protected void onServiceConnected(){super.onServiceConnected();connected=true;}
 @Override public void onAccessibilityEvent(AccessibilityEvent event){
  if(!LockService.active || Build.VERSION.SDK_INT<31 || !getSharedPreferences("protection",MODE_PRIVATE).getBoolean("shadeGuard",true))return;
  if(event==null || !"com.android.systemui".contentEquals(event.getPackageName()==null?"":event.getPackageName()))return;
  long now=SystemClock.uptimeMillis();
  if(now-lastAttempt<150)return;
  lastAttempt=now;
  performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE);
 }
 @Override public void onInterrupt(){}
 @Override public boolean onUnbind(android.content.Intent intent){connected=false;return super.onUnbind(intent);}
 @Override public void onDestroy(){connected=false;super.onDestroy();}
}
