package local.sever.rio;

import java.util.Calendar;

final class SkySchedule {
 static final int AUTO=0, DAY=1, NIGHT=2, CLOCK=3, BRIGHTNESS=4, SYSTEM=5;
 static final int MORNING=7*60, EVENING=20*60;
 static final class Sensor {
  static boolean roundTrip(int off,int on,int back){
   return off>=0&&on>=0&&back>=0&&off!=on&&Math.abs((long)back-off)*4<=Math.abs((long)on-off);
  }
  static int night(int day,int night,int current){
   if(day<0||night<0||current<0||day==night)return -1;
   return Math.abs(current-day)>Math.abs(current-night)?1:0;
  }
 }
 private int anchor=-1,previousUi=-1,uiSignal=-1,brightnessSignal=-1;
 static int minute(Calendar local){
  return local.get(Calendar.HOUR_OF_DAY)*60+local.get(Calendar.MINUTE);
 }
 static boolean isNight(int now,int morning,int evening){
  if(morning==evening)return isNight(now,MORNING,EVENING);
  return morning<evening ? now<morning||now>=evening : now>=evening&&now<morning;
 }
 void reset(){
  anchor=previousUi=uiSignal=brightnessSignal=-1;
 }
 void observe(int level,int systemNight,int cutoff){
  if(systemNight>=0){
   if(previousUi>=0&&systemNight!=previousUi)uiSignal=systemNight;
   previousUi=systemNight;
  }
  if(level<0){anchor=brightnessSignal=-1;return;}
  if(cutoff>=0){
   brightnessSignal=Motion.dark(level,cutoff,brightnessSignal==1,false)?1:0;
   anchor=level;
  }else if(anchor<0)anchor=level;
  else if(Math.abs(level-anchor)>=5){
   brightnessSignal=level<anchor?1:0;
   anchor=level;
  }
 }
 // Both edges are meaningful. A confirmed return to day must override the clock.
 boolean dark(int mode,int minute,int day,int night,boolean brightnessDark,int calibrated,int hardware){
  boolean timed=isNight(minute,day,night);
  switch(mode){
   case DAY:return false;
   case NIGHT:return true;
   case SYSTEM:return previousUi<0?timed:previousUi==1;
   case CLOCK:return timed;
  }
  if(calibrated>=0)return calibrated==1;
  if(uiSignal>=0)return uiSignal==1;
  if(brightnessSignal>=0)return brightnessSignal==1;
  if(hardware>=0)return hardware==1;
  return mode==BRIGHTNESS?brightnessDark:timed;
 }
 int signal(){return brightnessSignal;}
}
