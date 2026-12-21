package local.sever.rio;

import android.content.res.Configuration;
import android.database.ContentObserver;
import android.os.*;
import android.provider.Settings;
import android.content.SharedPreferences;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

final class Lighting extends ContentObserver {
 final Dashboard host;
 final SharedPreferences prefs;
 final SkySchedule schedule=new SkySchedule();
 boolean registered,ready,lastNight;
 int lastSystem=-1;
 int previous=-1;
 final Handler ui=new Handler(Looper.getMainLooper());
 final ExecutorService io=Executors.newSingleThreadExecutor();
 boolean active;
 int generation;
 File hardware;
 int actual=-1;
 final SkySchedule physical=new SkySchedule();
 static final String[] KEYS={"ill","illumination","car_ill","ill_status","ill_state","headlight","headlights","head_light","lamp_status","light_status",
  "day_night","day_night_mode","daynight_mode","night_mode","nightmode","car_night_mode","backlight","screen_brightness_float"};
 private int readHardware(){
  if(hardware==null)return -1;
  try(BufferedReader in=new BufferedReader(new FileReader(hardware))){
   return Integer.parseInt(in.readLine().trim());
  }catch(Exception e){return -1;}
 }
 private void detectHardware(){
  try{
   File[] lamps=new File("/sys/class/backlight").listFiles();
   if(lamps==null)return;
   for(File lamp:lamps)for(String key:new String[]{"actual_brightness","brightness"}){
    hardware=new File(lamp,key);
    if(readHardware()>=0)return;
   }
   hardware=null;
  }catch(RuntimeException ignored){hardware=null;}
 }
 int calibrated=-1;
 String key(){return prefs.getString("lampKey","");}
 int sample(String k,int screen,int hw){
  if(k.equals("Android"))return screen;
  if(k.equals("Подсветка"))return hw;
  if(k.equals("Режим Android"))return nightUi();
  try{
   if(k.equals("Ночной режим системы"))return Settings.Secure.getInt(host.getContentResolver(),"ui_night_mode",-1);
   for(String name:KEYS)if(k.equals("S/"+name)||k.equals("G/"+name)){
    String v=k.startsWith("S/")?Settings.System.getString(host.getContentResolver(),name):Settings.Global.getString(host.getContentResolver(),name);
    if(v==null)return -1;
    if("true".equalsIgnoreCase(v)||"on".equalsIgnoreCase(v))return 1;
    if("false".equalsIgnoreCase(v)||"off".equalsIgnoreCase(v))return 0;
    return name.endsWith("_float")?Math.round(Float.parseFloat(v)*1000):Integer.parseInt(v);
   }
  }catch(RuntimeException ignored){}
  return -1;
 }
 int nightUi(){
  int mode=host.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK;
  return mode==Configuration.UI_MODE_NIGHT_YES?1:mode==Configuration.UI_MODE_NIGHT_NO?0:-1;
 }
 final Runnable poll=new Runnable(){
  public void run(){
   if(!active)return;
   final int ticket=generation;
   final String k=key();
   io.execute(()->{
    int hw=readHardware(),n=level(),v=sample(k,n,hw);
    ui.post(()->{
     if(!active||ticket!=generation)return;
     int state=SkySchedule.Sensor.night(prefs.getInt("lampOff",-1),prefs.getInt("lampOn",-1),v);
     if(k.equals(key())&&(!ready||hw!=actual||n!=previous||nightUi()!=lastSystem||state!=calibrated)){
      actual=hw;calibrated=state;sync();
     }
     ui.postDelayed(this,700);
    });
   });
  }
 };
 void destroy(){stop();io.shutdownNow();}
 void clear(){
  prefs.edit().remove("lampKey").remove("lampOn").remove("lampOff").remove("cutoff").remove("autoCut").apply();
  calibrated=-1;physical.reset();schedule.reset();sync();
 }
 String info(){
  int uiMode=nightUi();
  return "Android "+(uiMode<0?"—":uiMode==1?"ночь":"день")+"  ·  Яркость "+(level()<0?"—":level())+"  ·  Подсветка "+(actual<0?"—":actual)
    +(key().isEmpty()?"":"\n"+key()+"   ·   "+(calibrated<0?"нет данных":calibrated==1?"фары включены":"фары выключены"));
 }
 void capture(Map<String,Integer> off,Map<String,Integer> on){
  int ticket=generation;
  io.execute(()->{
   Map<String,Integer> values=new LinkedHashMap<>();
   int n=level(),hw=readHardware();
   values.put("Режим Android",nightUi());
   values.put("Ночной режим системы",sample("Ночной режим системы",n,hw));
   for(String name:KEYS)for(String prefix:new String[]{"S/","G/"}){
    String k=prefix+name;int v=sample(k,n,hw);if(v>=0)values.put(k,v);
   }
   values.put("Android",n);values.put("Подсветка",hw);
   ui.post(()->{
    if(!active||generation!=ticket)return;
    if(off==null){host.lampStep(values,null,null);return;}
    if(on==null){host.lampStep(off,values,null);return;}
    for(String k:values.keySet()){
     Integer before=off.get(k),after=on.get(k);
     if(before==null||after==null||!SkySchedule.Sensor.roundTrip(before,after,values.get(k)))continue;
     prefs.edit().putString("lampKey",k).putInt("lampOff",before).putInt("lampOn",after)
       .putInt("sky",SkySchedule.BRIGHTNESS).putInt("light",0).remove("cutoff").remove("autoCut").apply();
     calibrated=0;host.light();sync();host.lampStep(null,null,k+"   "+before+" → "+after+" → "+values.get(k));return;
    }
    host.lampStep(null,null,"");
   });
  });
 }
 Lighting(Dashboard host){
  super(new Handler(Looper.getMainLooper()));this.host=host;prefs=host.prefs;
 }
 void start(){
  if(active)return;
  active=true;io.execute(this::detectHardware);poll.run();
  if(!registered)try{
   host.getContentResolver().registerContentObserver(Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),false,this);
   registered=true;
  }catch(RuntimeException ignored){}
 }
 void stop(){
  generation++;active=false;ui.removeCallbacks(poll);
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
  int n=level(),mode=prefs.getInt("sky",0),system=nightUi();
  int threshold=prefs.getInt("cutoff",-1);
  physical.observe(actual,-1,-1);
  schedule.observe(n,system,threshold);
  boolean low=Motion.dark(n,threshold<0?115:threshold,lastNight,system==1);
  boolean dark=schedule.dark(mode,SkySchedule.minute(Calendar.getInstance()),morning(),evening(),
     low,calibrated,physical.signal());
  host.panel.sky.set(dark?1:0,SystemClock.uptimeMillis(),ready?SkyPhase.DURATION:0);
  host.panel.invalidate();
  previous=n;lastNight=dark;lastSystem=system;ready=true;
 }
}
