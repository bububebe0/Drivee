package local.sever.rio;

/** Geometry shared by the Android view and the desktop preview. No audio samples. */
public final class Wave {
 public static final int COUNT=37, PERIOD=3600;
 private final float[] center=new float[7],spread=new float[7];
 public void frame(long ms){
  double phase=2*Math.PI*(ms%PERIOD)/PERIOD;
  for(int j=0;j<7;j++){
   double t=phase-1.16*j;
   center[j]=(float)(62+32*Math.sin(t)+5*Math.sin(2*t+.45*j));
   spread[j]=(float)(27*Math.cos(t)+9*Math.sin(phase*2-2.1*j));
  }
  center[3]=(center[2]+center[4])*.5f;
  spread[3]=(spread[2]+spread[4])*.5f;
 }
 public float y(int point,int line){
  return center[point]+spread[point]*(line*2f/(COUNT-1)-1f);
 }
 public int color(int i,boolean red){
  float f=i/(COUNT-1f);
  int r=red?255:(int)(103+45*f);
  int g=red?(int)(161-93*f):(int)(225-90*f);
  int b=red?(int)(89+67*f):(int)(209+40*f);
  return 0xab000000|(r<<16)|(g<<8)|b;
 }
}
