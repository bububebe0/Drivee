package local.sever.rio;

// The two landscapes and both renderers share a single reference disk.
public final class SkyPhase {
 public static final int X=487,Y=177,R=40,DURATION=2050;
 public static final float TILT=-37f;
 private static float clamp(float x){return Math.max(0,Math.min(1,x));}
 public static float cover(float dim){return clamp((dim-.075f)/.90f);}
 public static float distance(float cover){return 2f-1.36f*clamp(cover);}
 public static float halfAngle(float distance){return (float)Math.toDegrees(Math.acos(clamp(distance*.5f)));}
 public static float shade(float cover){float f=clamp(cover*1.65f);return f*f*(3-2*f);}
 public static float rays(float dim){return clamp(1-dim*1.6f);}
 public static int tint(int from,float dim){
  float t=clamp(dim);
  int c=0xff000000;
  for(int n=0;n<24;n+=8)c|=Math.round(((from>>n)&255)*(1-t)+((0xffd5e7ff>>n)&255)*t)<<n;
  return c;
 }
}
