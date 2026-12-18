package local.sever.rio;
public class SkyPhaseTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  float prev=2;
  for(int i=0;i<=1000;i++){
   float t=i/1000f,u=SkyPhase.cover(t),d=SkyPhase.distance(u),angle=SkyPhase.halfAngle(d);
   check(d<=prev&&d>=.63f&&d<=2);
   check(Math.abs(2*Math.cos(Math.toRadians(angle))-d)<.00001);
   check(SkyPhase.shade(u)>=0&&SkyPhase.shade(u)<=1);
   check(SkyPhase.rays(t)>=0&&SkyPhase.rays(t)<=1);
   prev=d;
  }
  check(SkyPhase.cover(0)==0&&SkyPhase.cover(1)==1);
  check(SkyPhase.tint(0xffff7469,0)==0xffff7469&&SkyPhase.tint(0xffff7469,1)==0xffd5e7ff);
  Motion.Glide g=new Motion.Glide();g.set(0,0,0);g.set(1,10,SkyPhase.DURATION);
  float middle=g.value(900);g.set(0,900,SkyPhase.DURATION);check(g.value(900)==middle);
  check(g.value(900+SkyPhase.DURATION)==0&&!g.active(900+SkyPhase.DURATION));
  System.out.println("Sky geometry, endpoints and reversal passed");
 }
}
