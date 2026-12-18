package local.sever.rio;

import android.content.res.Configuration;
import android.database.ContentObserver;
import android.os.*;
import android.provider.Settings;
import android.content.SharedPreferences;

final class Lighting extends ContentObserver {
 final Dashboard host;
 final SharedPreferences prefs;
 final SkySchedule schedule=new SkySchedule();
 boolean registered,ready,lastNight,lastSystem;
 int previous=-1;
 Lighting(Dashboard host){
  super(new Handler(Looper.getMainLooper()));this.host=host;prefs=host.prefs;
 }
 void start(){
  if(!registered)try{
   host.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),false,this);
   registered=true;
  }catch(RuntimeException ignored){}
 }
 void stop(){
  if(registered)try{host.getContentResolver().unregisterContentObserver(this);}catch(RuntimeException ignored){}
  registered=false;
 }
 @Override public void onChange(boolean self){if(registered)sync();}
 int level(){
  try{return Settings.System.getInt(host.getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,-1);}
  catch(RuntimeException ignored){return -1;}
 }
 int morning(){return prefs.getInt("morning",SkySchedule.MORNING);}
 int evening(){return prefs.getInt("evening",SkySchedule.EVENING);}
 void sync(){
  int n=level(),mode=prefs.getInt("sky",0),light=prefs.getInt("light",0);
  boolean system=(host.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  boolean calibrated=prefs.contains("cutoff");
  int threshold=prefs.getInt("cutoff",115);
  boolean dark=Motion.dark(n,threshold,lastNight,system);
  schedule.observe(n,system,calibrated?threshold:-1);
  if(!calibrated&&mode==SkySchedule.BRIGHTNESS){
   if(ready&&previous>=0&&n>=0&&Math.abs(n-previous)>=10){
    dark=n<previous;
    prefs.edit().putInt("autoCut",(n+previous)/2).apply();
   }else if(prefs.contains("autoCut"))dark=Motion.dark(n,prefs.getInt("autoCut",115),lastNight,system);
   else if(system)dark=true;
   if(ready&&lastSystem!=system)dark=system;
   if(ready&&n==previous&&lastSystem==system&&lastMode==mode&&lastLight==light)dark=lastNight;
  }
  if(light!=0)dark=light==3;
  dark=schedule.dark(mode,SkySchedule.minute(java.util.Calendar.getInstance()),morning(),evening(),dark);
  host.panel.sky.set(dark?1:0,SystemClock.uptimeMillis(),ready?SkyPhase.DURATION:0);
  host.panel.invalidate();
  lastMode=mode;lastLight=light;previous=n;lastNight=dark;lastSystem=system;ready=true;
 }
 int lastMode,lastLight;
}
