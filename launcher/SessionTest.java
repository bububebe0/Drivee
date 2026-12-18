package local.sever.rio;
import java.util.*;
class SystemClock {static long elapsedRealtime(){return 200;}static long uptimeMillis(){return 200;}}
class KeyEvent {
 static final int ACTION_DOWN=0,ACTION_UP=1,KEYCODE_MEDIA_PLAY=126,KEYCODE_MEDIA_PAUSE=127,KEYCODE_MEDIA_NEXT=87,KEYCODE_MEDIA_PREVIOUS=88;
 int type,key; KeyEvent(long a,long b,int action,int code,int rep){type=action;key=code;}
}
class Looper {static Looper getMainLooper(){return null;}}
class Handler {Handler(Looper l){}}
class Context {
 static String MEDIA_SESSION_SERVICE="media";
 MediaSessionManager manager=new MediaSessionManager();
 Object getSystemService(String key){return manager;}
 PackageManager getPackageManager(){return new PackageManager();}
}
class PackageManager {
 String getApplicationInfo(String id,int flags){return id;}
 String getApplicationLabel(String s){return s;}
}
class MusicAccess{}
class ComponentName {ComponentName(Context c,Class<?> k){}}
class MediaSessionManager {
 interface OnActiveSessionsChangedListener{void onActiveSessionsChanged(List<MediaController> c);}
 OnActiveSessionsChangedListener listener;
 List<MediaController> list=new ArrayList<>();
 boolean allowed;
 void addOnActiveSessionsChangedListener(OnActiveSessionsChangedListener l,ComponentName n,Handler h){if(!allowed)throw new SecurityException(); listener=l;}
 void removeOnActiveSessionsChangedListener(OnActiveSessionsChangedListener l){listener=null;}
 List<MediaController> getActiveSessions(ComponentName n){return list;}
}
class PlaybackState {
 static final int STATE_PLAYING=3,STATE_PAUSED=2;
 static final long ACTION_SKIP_TO_NEXT=32,ACTION_SKIP_TO_PREVIOUS=16,ACTION_PAUSE=2,ACTION_PLAY=4;
 long updated=100,actions=54;
 long getLastPositionUpdateTime(){return updated;}
 long getActions(){return actions;}
 int s=3;
 int getState(){return s;}
}
class MediaMetadata {
 static final String METADATA_KEY_TITLE="title",METADATA_KEY_ARTIST="artist",METADATA_KEY_DISPLAY_TITLE="display",METADATA_KEY_DISPLAY_SUBTITLE="subtitle",METADATA_KEY_ALBUM_ARTIST="album";
 final Map<String,String> m=new HashMap<>();
 String getString(String k){return m.get(k);}
 static class Builder{MediaMetadata build(){return new MediaMetadata();}}
}
class MediaController {
 static class Callback{public void onMetadataChanged(MediaMetadata m){} public void onPlaybackStateChanged(PlaybackState s){} public void onSessionDestroyed(){}}
 static class TransportControls{
  int next,prev,play,pause;
  void skipToNext(){next++;}
  void skipToPrevious(){prev++;}
  void pause(){pause++;}
  void play(){play++;}
 }
 int down,up,last; boolean accept=true;
 boolean dispatchMediaButtonEvent(KeyEvent e){last=e.key;if(!accept)return false;if(e.type==0)down++;else up++;return true;}
 TransportControls keys=new TransportControls();
 TransportControls getTransportControls(){return keys;}
 Object getSessionToken(){return this;}
 Callback cb; String id; MediaMetadata m=new MediaMetadata(); PlaybackState state=new PlaybackState();
 MediaController(String name){id=name;}
 void registerCallback(Callback c,Handler h){cb=c;}
 void unregisterCallback(Callback c){cb=null;}
 MediaMetadata getMetadata(){return m;}
 PlaybackState getPlaybackState(){return state;}
 String getPackageName(){return id;}
}
public class SessionTest{
 static Track t; static boolean allowed; static int checks;
 static void check(boolean v){if(!v)throw new AssertionError(checks); checks++;}
 public static void main(String[] args){
  Context c=new Context();MediaSessionManager m=c.manager;
  Sessions sessions=new Sessions(c,(a,v)->{allowed=a;t=v;});
  sessions.start();check(!allowed&&t==null);
  m.allowed=true;sessions.start();check(allowed&&t==null);
  MediaController a=new MediaController("ru.yandex.music"),b=new MediaController("com.spotify.music");
  a.state.s=2;b.m.m.put("title","Song");b.m.m.put("artist","Singer");
  m.list.add(a);m.list.add(b);m.listener.onActiveSessionsChanged(m.list);
  check(t.title.equals("Song")&&t.artist.equals("Singer")&&t.source.equals("Spotify"));
  b.m.m.put("title","Next");b.cb.onMetadataChanged(b.m);check(t.title.equals("Next"));
  b.state.s=2;b.cb.onPlaybackStateChanged(b.state);check(t==null);
  a.m.m.put("display","Песня");a.m.m.put("subtitle","Артист");a.state.s=3;a.cb.onPlaybackStateChanged(a.state);
  check(t.source.equals("Яндекс Музыка")&&t.title.equals("Песня")&&t.artist.equals("Артист"));
  MediaController bt=new MediaController("com.android.bluetooth");bt.m.m.put("title","BT");bt.m.m.put("album","Artist");
  m.list.clear();m.list.add(bt);m.listener.onActiveSessionsChanged(m.list);
  check(t.title.equals("BT")&&t.artist.equals("Artist")&&t.source.equals("Bluetooth")&&a.cb==null);
  check(sessions.wireless()&&sessions.command(87,0)&&bt.last==87&&bt.down==1&&bt.up==1&&bt.keys.next==0);
  check(sessions.command(85,4)&&bt.last==127);
  bt.accept=false;check(sessions.command(87,0)&&bt.keys.next==1);
  bt.accept=true;bt.down=bt.up=0;
  check(sessions.command(88,3)&&bt.keys.prev==1);
  check(sessions.command(85,3)&&bt.keys.pause==1);
  bt.state.s=2;bt.cb.onPlaybackStateChanged(bt.state);
  check(!sessions.playing()&&sessions.hasTarget()&&t==null);
  check(sessions.command(85,3)&&bt.keys.play==1);
  check(sessions.command(85,4)&&bt.last==126);bt.down=bt.up=0;
  bt.state.s=3;bt.cb.onPlaybackStateChanged(bt.state);
  check(sessions.command(87,1)&&bt.down==1&&bt.up==1&&bt.keys.next==1);
  check(!sessions.command(87,2)&&bt.down==1);
  sessions.stream(false);check(t==null&&!sessions.playing()&&sessions.hasTarget());
  sessions.stream(true);check(t!=null&&sessions.playing());
  sessions.bluetooth(false);check(t==null&&!sessions.hasTarget());
  bt.m.m.put("title","first track");bt.cb.onMetadataChanged(bt.m);
  check(t==null&&!sessions.command(87,0));
  sessions.bluetooth(true);check(t==null);
  bt.state.updated=300;bt.m.m.put("title","current");bt.cb.onPlaybackStateChanged(bt.state);
  check(t.title.equals("current"));
  bt.m=null;bt.cb.onMetadataChanged(null);check(t.title.isEmpty()&&t.artist.isEmpty());
  MediaController r=new MediaController("FM");r.m.m.put("title","Radio 1");m.list.clear();m.list.add(r);bt.cb.onSessionDestroyed();
  check(t.title.equals("Radio 1")&&t.artist.isEmpty());
  sessions.stop();check(t==null&&m.listener==null&&r.cb==null);
  System.out.println(checks+" session tests passed");
 }
}
