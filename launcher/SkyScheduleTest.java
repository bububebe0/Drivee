package local.sever.rio;
import java.util.*;
public class SkyScheduleTest {
 static int checks;
 static void check(boolean ok){checks++;if(!ok)throw new AssertionError(checks);}
 static boolean auto(SkySchedule sky,int minute){return sky.dark(0,minute,420,1200,false);}
 public static void main(String[] args){
  for(int n:new int[]{-1,0,45,115,200,255})for(boolean sys:new boolean[]{false,true}){
   SkySchedule s=new SkySchedule();
   for(int m=0;m<2880;m++){
    s.observe(n,sys,-1);
    check(auto(s,m%1440)==(m%1440<420||m%1440>=1200));
   }
  }
  SkySchedule s=new SkySchedule();
  s.observe(230,false,-1);s.observe(100,false,-1);
  check(auto(s,800));check(!s.dark(3,800,420,1200,true));
  check(!s.dark(1,10,420,1200,true));check(s.dark(2,800,420,1200,false));
  s.observe(230,false,-1);check(!auto(s,800));check(auto(s,1200));
  s.observe(230,true,-1);check(auto(s,800));s.observe(230,false,-1);check(!auto(s,800));
  check(s.dark(4,800,420,1200,true));check(!s.dark(4,100,420,1200,false));
  s.reset();s.observe(40,false,45);check(auto(s,420));
  s.observe(200,false,45);s.observe(40,false,45);check(auto(s,420));
  s.reset();s.observe(200,false,-1);
  check(auto(s,1199)==false&&auto(s,1320)&&!auto(s,434));
  check(SkySchedule.isNight(369,370,1305));
  check(!SkySchedule.isNight(370,370,1305));
  check(!SkySchedule.isNight(1304,370,1305));
  check(SkySchedule.isNight(1305,370,1305));
  check(SkySchedule.isNight(600,1200,400));
  check(!SkySchedule.isNight(0,1200,400));
  check(SkySchedule.isNight(0,0,0));
  Calendar time=Calendar.getInstance(TimeZone.getTimeZone("GMT+05:00"));
  time.set(2026,Calendar.DECEMBER,17,7,0,0);
  check(!auto(s,SkySchedule.minute(time)));
  time.setTimeZone(TimeZone.getTimeZone("GMT+04:00"));
  check(auto(s,SkySchedule.minute(time)));
  check(SkySchedule.Sensor.night(150,90,100)==1);
  check(SkySchedule.Sensor.night(150,90,140)==0);
  check(SkySchedule.Sensor.night(0,1,1)==1);
  check(SkySchedule.Sensor.night(1,1,1)==-1);
  check(SkySchedule.Sensor.night(1,0,-1)==-1);
  System.out.println("Schedule tests passed: "+checks+" checks");
 }
}
