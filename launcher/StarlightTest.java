package local.sever.rio;
public class StarlightTest implements Starlight.Sink {
 int stars,ripples,color;
 float brightness,water;
 static void check(boolean b){if(!b)throw new AssertionError();}
 public void star(float x,float y,float radius,float strength){
  check(strength>=0&&strength<=1.0001f&&x>245&&x<715&&y<160&&y>=10);
  stars++;brightness+=strength;
 }
 public void glint(float x,float y,float len,float width,int c,float strength){
  check(y>=271&&y<358&&strength>=0&&strength<=1&&len>0);
  check(x>=426&&x+len<=553.01f&&x>=415+2.18f*(y-317)-.01f&&x+len<=558-1.78f*(y-340)+.01f);
  color=c;water+=strength*len;ripples++;
 }
 public static void main(String[] args){
  Starlight model=new Starlight();
  StarlightTest day=new StarlightTest(),night=new StarlightTest(),end=new StarlightTest();
  model.frame(0,0,day);model.frame(0,1,night);model.frame(Starlight.PERIOD,1,end);
  check(day.stars==0&&night.stars==54&&night.color!=day.color);
  check(night.water==end.water&&night.brightness==end.brightness);
  boolean starsChanged=false,waterChanged=false;
  for(int ms=0;ms<Starlight.PERIOD;ms+=20){
   StarlightTest f=new StarlightTest();model.frame(ms,1,f);
   check(f.ripples>75&&f.stars==54);
   starsChanged|=Math.abs(f.brightness-night.brightness)>1;
   waterChanged|=Math.abs(f.water-day.water)>5;
  }
  check(starsChanged&&waterChanged);
  System.out.println("720 frames: stars, shore limits, light, animation loop passed");
 }
}
