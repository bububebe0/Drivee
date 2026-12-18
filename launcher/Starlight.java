package local.sever.rio;
import java.util.Random;

/** Coordinates in the 720 x 388 landscape. No allocations in frame(). */
public final class Starlight {
 public interface Sink {
  void star(float x,float y,float radius,float strength);
  void glint(float x,float y,float length,float width,int color,float strength);
 }
 public static final int PERIOD=14400;
 private static final float TAU=(float)(2*Math.PI);
 private static final int[][] bright={{372,64,5},{536,87,4},{618,53,6},{577,150,3},{310,113,3},{453,31,3},{689,93,3}};
 private static final int STARS=54,REFLECTIONS=98;
 private final float[] sx=new float[STARS],sy=new float[STARS],size=new float[STARS],phase=new float[STARS];
 private final float[] drift=new float[REFLECTIONS],offset=new float[REFLECTIONS],span=new float[REFLECTIONS];
 public Starlight(){
  Random r=new Random(725);
  for(int i=0;i<STARS;i++){
   if(i<bright.length){sx[i]=bright[i][0];sy[i]=bright[i][1];size[i]=bright[i][2];}
   else{
    sx[i]=260+r.nextInt(442);sy[i]=12+r.nextInt(114);
    size[i]=.6f+r.nextFloat()*.85f;
   }
   phase[i]=r.nextFloat()*TAU;
  }
  for(int i=0;i<REFLECTIONS;i++){
   drift[i]=r.nextFloat()*TAU;
   offset[i]=(r.nextFloat()+r.nextFloat()-1);
   span[i]=r.nextFloat();
  }
 }
 private static float wave(float angle){return (float)Math.sin(angle);}
 private static float sat(float x){return Math.max(0,Math.min(x,1));}
 public void frame(long ms,float dim,Sink sink){
  float t=TAU*(ms%PERIOD)/PERIOD;
  float night=sat((dim-.18f)/.82f);
  if(night>0)for(int i=0;i<STARS;i++){
   float rhythm=.5f+.36f*wave(t*(2+i%4)+phase[i])+.14f*wave(t*(5+i%3)-phase[i]);
   float light=night*(.13f+.87f*rhythm*rhythm*(3-2*rhythm));
   sink.star(sx[i],sy[i],size[i],light);
  }
  int color=0xff000000|(Math.round(255-62*dim)<<16)|(Math.round(233-6*dim)<<8)|Math.round(157+98*dim);
  for(int i=0;i<REFLECTIONS;i++){
   float depth=(i+.5f)/REFLECTIONS;
   float a=drift[i],swell=wave(t*5-depth*26);
   float lift=wave(t*(6+i%4)+a);
   float y=273+depth*83+(swell*.95f+lift*.65f)*(.55f+depth);
   float x=SkyPhase.X+offset[i]*(24+35*depth)+swell*4+wave(t*(3+i%3)+a)*(5+5*depth);
   float gleam=.5f+.28f*wave(t*(7+i%4)+a)+.22f*wave(t*4-depth*32);
   float intensity=(.09f+.88f*gleam*gleam)*(1-.66f*Math.abs(offset[i]))*sat((358-y)/9);
   float width=(5+span[i]*23+9*depth)*(.4f+.89f*gleam);
   // Keep the reflection inside the tapering shoreline even at the crest of a wave.
   float left=Math.max(x-width*.5f,Math.max(426,415+2.18f*(y-317)));
   float right=Math.min(x+width*.5f,Math.min(553,558-1.78f*(y-340)));
   if(right-left>1)sink.glint(left,y,right-left,.76f+.59f*depth+.54f*gleam,color,intensity);
  }
 }
}
