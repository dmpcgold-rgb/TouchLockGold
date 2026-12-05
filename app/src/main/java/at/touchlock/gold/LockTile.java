package at.touchlock.gold;
import android.service.quicksettings.*;import android.content.*;import android.provider.Settings;import android.app.*;import android.os.*;
public class LockTile extends TileService {
 @Override public void onStartListening(){super.onStartListening();refresh();}
 private void refresh(){Tile t=getQsTile();if(t!=null){t.setState(LockService.active?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.updateTile();}}
 @Override public void onClick(){super.onClick();if(LockService.active){stopService(new Intent(this,LockService.class));}else if(Settings.canDrawOverlays(this)){try{startForegroundService(new Intent(this,LockService.class));}catch(RuntimeException e){openApp();}}else openApp();new Handler(Looper.getMainLooper()).postDelayed(this::refresh,500);}
 private void openApp(){Intent i=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE));else openLegacy(i);}
 @android.annotation.TargetApi(26)
 @android.annotation.SuppressLint("StartActivityAndCollapseDeprecated")
 @SuppressWarnings("deprecation")
 private void openLegacy(Intent i){if(Build.VERSION.SDK_INT<34)startActivityAndCollapse(i);}
}
