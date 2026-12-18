package local.sever.rio;

import java.util.Calendar;

final class SkySchedule {
 static final int AUTO=0, DAY=1, NIGHT=2, CLOCK=3, BRIGHTNESS=4;
 static final int MORNING=7*60, EVENING=20*60;
 static final class Sensor {
  static int night(int day,int night,int current){
   if(day<0||night<0||current<0||day==night)return -1;
   return Math.abs(current-day)>Math.abs(current-night)?1:0;
  }
 }
 private int anchor=-1;
 private boolean dimmed,nightUi,previousUi,seen;
 boolean dimmed(){return dimmed;}

 static int minute(Calendar local){
  return local.get(Calendar.HOUR_OF_DAY)*60+local.get(Calendar.MINUTE);
 }
 static boolean isNight(int now,int morning,int evening){
  if(morning==evening)return isNight(now,MORNING,EVENING);
  return morning<evening ? now<morning||now>=evening : now>=evening&&now<morning;
 }
 void reset(){
  anchor=-1;dimmed=false;nightUi=false;seen=false;
 }
 // A constant brightness or an always-dark Android theme isn't proof of a light switch.
 void observe(int level,boolean systemNight,int cutoff){
  if(seen&&systemNight!=previousUi)nightUi=systemNight;
  seen=true;previousUi=systemNight;
  if(level<0){anchor=-1;dimmed=false;return;}
  if(anchor<0){anchor=level;dimmed=cutoff>=0&&level<=cutoff;return;}
  if(cutoff>=0){
   if(level>cutoff+4)dimmed=false;
   else if(level<=cutoff&&anchor>cutoff)dimmed=true;
   if(level>cutoff||dimmed)anchor=level;
  }else if(Math.abs(level-anchor)>=5){
   dimmed=level<anchor;
   anchor=level;
  }
 }
 boolean dark(int mode,int minute,int day,int night,boolean brightnessDark){
  switch(mode){
   case DAY:return false;
   case NIGHT:return true;
   case BRIGHTNESS:return brightnessDark;
   case CLOCK:return isNight(minute,day,night);
   default:return isNight(minute,day,night)||dimmed||nightUi;
  }
 }
}
