package local.sever.rio;
public class MotionTest {
 static void check(boolean yes){if(!yes)throw new AssertionError();}
 public static void main(String[] args){
  Motion.Glide g=new Motion.Glide();
  g.set(43,0,360);check(g.value(0)==43);
  g.set(65,100,360);check(g.value(280)==54&&g.value(460)==65);
  g.set(0,500,360);check(g.value(680)==32.5f&&g.value(860)==0);
  g.set(48,900,360);g.set(-1,970,360);check(g.value(970)==-1&&!g.active(970));
  g.set(0,1200,0);g.set(1,1200,1350);check(g.value(1875)==.5f);
  g.set(0,1875,1350);check(g.value(1875)==.5f&&g.value(3225)==0);
  check(Motion.dark(70,115,false,false)&&!Motion.dark(200,115,true,false)&&Motion.dark(-1,115,false,true));
  Motion.Pulse p=new Motion.Pulse();p.change(true,100);
  check(p.advance(500)==1);p.change(false,501);
  float last=1;
  for(int n=502;n<=1300;n+=10){float value=p.advance(n);check(value<=last);last=value;}
  check(last==0);float end=p.phase;p.advance(3000);check(p.phase==end);
  System.out.println("Speed, invalid GPS, reversal, light, wave tests passed");
 }
}