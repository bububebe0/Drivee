package local.sever.rio;

final class Transitions {
 // Both lines always belong to the same snapshot. A rapid skip during
 // fade-out replaces only the pending snapshot, without restarting it.
 static final class Captions {
  private static final int OUT=170, IN=250;
  private Track shown,next;
  private long start;
  private float fromAlpha,fromY;
  private boolean moving,initialized;

  void set(Track value,long now){
   if(!initialized){
    initialized=true;
    shown=next=value;moving=false;return;
   }
   if(next==value)return;
   if(next!=null&&value!=null&&next.heading().equals(value.heading())&&next.detail().equals(value.detail()))return;
   if(outgoing(now)){next=value;return;}
   shown=next;
   fromAlpha=opacity(now);
   fromY=offset(now);
   start=now;next=value;moving=true;
  }
  boolean active(long now){return moving&&now-start<OUT+IN;}
  boolean outgoing(long now){return moving&&now-start<OUT;}
  Track visible(long now){return outgoing(now)?shown:next;}
  float opacity(long now){
   if(!active(now))return 1;
   if(outgoing(now))return fromAlpha*(1-Motion.ease((now-start)/(float)OUT));
   return Motion.ease((now-start-OUT)/(float)IN);
  }
  float offset(long now){
   if(!active(now))return 0;
   if(outgoing(now))return fromY-(fromY+12)*Motion.ease((now-start)/(float)OUT);
   return 16*(1-opacity(now));
  }
 }

 // Lock the gesture axis once movement leaves the tap tolerance.
 static int axis(float dx,float dy,int slop){
  if(Math.max(Math.abs(dx),Math.abs(dy))<=slop)return 0;
  return Math.abs(dx)>Math.abs(dy)*1.4f?1:-1;
 }
 static boolean switchPage(boolean apps,float dx,float width,long ms,int slop){
  float distance=apps?dx:-dx;
  if(width<=0||distance<=slop)return false;
  return distance>=width*.21f||
   (distance>=Math.max(slop*2,width*.065f)&&distance>=width*.0006f*Math.max(1,ms));
 }
}
