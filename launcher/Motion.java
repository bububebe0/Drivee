package local.sever.rio;

final class Motion {
 static float ease(float x){x=Math.max(0,Math.min(x,1));return x*x*(3-2*x);}
 static boolean dark(int value,int cutoff,boolean previous,boolean nightMode){
  if(value<0)return nightMode;
  return value<=cutoff+(previous?4:0);
 }
 static final class Glide {
  private long at;
  private float from=-1,to=-1;
  private int duration;
  float value(long now){return duration==0?to:from+(to-from)*ease((now-at)/(float)duration);}
  boolean active(long now){return duration>0&&now-at<duration;}
  void set(float next,long now,int ms){
   if(next==to&&ms>0)return;
   from=value(now);to=next;at=now;
   duration=(from<0||next<0||from==to)?0:ms;
  }
 }
 static final class Pulse {
  final Glide energy=new Glide();
  float phase;long previous;
  Pulse(){energy.set(0,0,0);}
  void change(boolean play,long now){
   advance(now);energy.set(play?1:0,now,play?380:720);
  }
  float advance(long now){
   float speed=energy.value(now);
   if(previous>0)phase=(phase+Math.min(70,Math.max(0,now-previous))*speed)%Wave.PERIOD;
   previous=now;return speed;
  }
 }
}
