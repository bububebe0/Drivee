package local.sever.rio;

import android.content.*;
import android.content.pm.PackageManager;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;
import android.view.KeyEvent;
import java.util.*;
import static android.media.MediaMetadata.*;

/** Listen only while the dashboard is visible. Android orders controllers by priority. */
final class Sessions {
 interface Sink {void update(boolean permitted,Track track);}
 private final Context context;
 private final Sink sink;
 private final MediaSessionManager manager;
 private final ComponentName access;
 private final Handler main=new Handler(Looper.getMainLooper());
 private boolean visible,subscribed;
 private final List<MediaController> observed=new ArrayList<>();
 private MediaController selected;
 private PlaybackState selectedState;
 private boolean btDisconnected,blocked,streamPaused,selectedBt;
 private long disconnectTime=-1;

 private final Set<Object> obsolete=new HashSet<>();
 private final MediaSessionManager.OnActiveSessionsChangedListener changed=controllers->{
  if(visible&&subscribed)watch(controllers);
 };
 private final MediaController.Callback callback=new MediaController.Callback(){
  @Override public void onMetadataChanged(MediaMetadata data){refresh();}
  @Override public void onPlaybackStateChanged(PlaybackState state){refresh();}
  @Override public void onSessionDestroyed(){if(visible)reload();}
 };
 Sessions(Context context,Sink sink){
  this.context=context;this.sink=sink;
  manager=(MediaSessionManager)context.getSystemService(Context.MEDIA_SESSION_SERVICE);
  access=new ComponentName(context,MusicAccess.class);
 }
 void start(){
  stop();visible=true;
  if(manager==null){sink.update(false,null);return;}
  try{
   manager.addOnActiveSessionsChangedListener(changed,access,main);
   subscribed=true;
   reload();
  }catch(RuntimeException denied){unavailable();}
 }
 void stop(){
  visible=false;selected=null;selectedState=null;detach();
  if(subscribed)try{manager.removeOnActiveSessionsChangedListener(changed);}catch(RuntimeException ignored){}
  subscribed=false;
  sink.update(false,null);
 }
 private void unavailable(){stop();}
 private void reload(){
  try{watch(manager.getActiveSessions(access));}
  catch(RuntimeException denied){unavailable();}
 }
 private void detach(){
  for(MediaController c:observed)try{c.unregisterCallback(callback);}catch(RuntimeException ignored){}
  observed.clear();
 }
 private void watch(List<MediaController> controllers){
  detach();
  if(controllers!=null)for(MediaController c:controllers){
   try{c.registerCallback(callback,main);observed.add(c);}catch(RuntimeException ignored){}
  }
  refresh();
 }
 private String source(String id){
  if("com.spotify.music".equals(id))return "Spotify";
  if("ru.yandex.music".equals(id))return "Яндекс Музыка";
  if("com.android.bluetooth".equals(id))return "Bluetooth";
  PackageManager pm=context.getPackageManager();
  try{return pm.getApplicationLabel(pm.getApplicationInfo(id,0)).toString();}
  catch(Exception unavailable){return "Медиаплеер";}
 }

 private boolean bt(String id,String label){
  String key=(id+" "+label).toLowerCase(Locale.ROOT);
  return key.contains("bluetooth")||key.contains("блют")||key.contains("btmusic")||key.contains("btphone")||key.contains(".bt.")||key.endsWith(" bt");
 }
 boolean hasTarget(){return selected!=null;}
 boolean playing(){return selectedState!=null&&selectedState.getState()==PlaybackState.STATE_PLAYING&&!(selectedBt&&streamPaused);}
 boolean wireless(){return selected!=null&&selectedBt;}
 void rescan(){if(visible&&subscribed)reload();}
 String commandInfo(){
  if(selected==null)return subscribed?"Нет доступного медиасеанса":"Нет доступа к медиасеансам";
  return packageId()+" · "+(playing()?"играет":"пауза")+" · 0x"+Long.toHexString(selectedState.getActions());
 }
 boolean disconnected(){return blocked;}
 String packageId(){return selected==null?"":selected.getPackageName();}
 void stream(boolean active){
  if(active&&btDisconnected)return;
  streamPaused=!active;
  refresh();
 }
 void bluetooth(boolean connected){
  if(btDisconnected && connected)streamPaused=false;
  btDisconnected=!connected;
  if(!connected){
   disconnectTime=SystemClock.elapsedRealtime();
   blocked=true;
   obsolete.clear();
   for(MediaController c:observed)try{
    if(bt(c.getPackageName(),source(c.getPackageName())))obsolete.add(c.getSessionToken());
   }catch(RuntimeException ignored){}
  }else blocked=false;
  refresh();
 }
 private Track read(MediaController c,String app){
  MediaMetadata m=c.getMetadata();
  if(m==null)m=new MediaMetadata.Builder().build();
  return new Track(app,m.getString(METADATA_KEY_TITLE),m.getString(METADATA_KEY_DISPLAY_TITLE),
     m.getString(METADATA_KEY_ARTIST),m.getString(METADATA_KEY_DISPLAY_SUBTITLE),m.getString(METADATA_KEY_ALBUM_ARTIST));
 }
 private void refresh(){
  if(!visible||!subscribed)return;
  selected=null;selectedState=null;
  long best=-1;
  Track result=null;
  for(MediaController c:observed){
   try{
    PlaybackState state=c.getPlaybackState();
    if(state==null)continue;
    int status=state.getState();
    if(status!=PlaybackState.STATE_PLAYING&&status!=PlaybackState.STATE_PAUSED)continue;
    String id=c.getPackageName(),app=source(id);
    boolean wireless=bt(id,app);
    long updated=state.getLastPositionUpdateTime();
    if(wireless){
     if(btDisconnected)continue;
     if(obsolete.contains(c.getSessionToken())){
      if(updated<=disconnectTime||status!=PlaybackState.STATE_PLAYING)continue;
      obsolete.remove(c.getSessionToken());
     }
     if(disconnectTime>=0&&updated>0&&updated<=disconnectTime)continue;
    }
    boolean running=status==PlaybackState.STATE_PLAYING&&!(wireless&&streamPaused);
    long rank=(running?1L<<52:0)+Math.max(0,updated);
    if(rank<=best)continue;
    Track value=running?read(c,app):null;selectedBt=wireless;
    selected=c;selectedState=state;best=rank;result=value;
   }catch(RuntimeException ignored){}
  }
  sink.update(true,result);
 }
 // Send a single command, even when the head unit reports a delayed state change.
 boolean command(int code,int mode){
  MediaController c=selected;
  if(c==null||mode==2)return false;
  try{
   PlaybackState state=c.getPlaybackState();
   if(state==null)return false;
   boolean next=code==KeyEvent.KEYCODE_MEDIA_NEXT,prev=code==KeyEvent.KEYCODE_MEDIA_PREVIOUS;
   boolean pause=state.getState()==PlaybackState.STATE_PLAYING&&!(selectedBt&&streamPaused);
   long action=next?PlaybackState.ACTION_SKIP_TO_NEXT:prev?PlaybackState.ACTION_SKIP_TO_PREVIOUS:pause?PlaybackState.ACTION_PAUSE:PlaybackState.ACTION_PLAY;
   long supported=state.getActions();
   if(mode==1||mode==4||(mode==0&&(selectedBt||(supported!=0&&(supported&action)==0)))){
    if(mode==4&&!next&&!prev)code=pause?KeyEvent.KEYCODE_MEDIA_PAUSE:KeyEvent.KEYCODE_MEDIA_PLAY;
    long now=SystemClock.uptimeMillis();
    boolean sent=c.dispatchMediaButtonEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,code,0));
    if(sent){
     try{c.dispatchMediaButtonEvent(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,code,0));}
     catch(RuntimeException ignored){}
     return true;
    }
   }
   MediaController.TransportControls controls=c.getTransportControls();
   if(next)controls.skipToNext();
   else if(prev)controls.skipToPrevious();
   else if(pause)controls.pause();
   else controls.play();
   return true;
  }catch(RuntimeException failure){return false;}
 }
}
