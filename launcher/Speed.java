package local.sever.rio;

final class Speed {
 static final long TTL_MS=3000;
 static int kmh(float metersPerSecond,float uncertainty,long ageMs){
  if(ageMs<0||ageMs>=TTL_MS||!(metersPerSecond>=0&&metersPerSecond<Float.POSITIVE_INFINITY)
      ||!(uncertainty>=0&&uncertainty<=3))return -1;
  int value=Math.round(metersPerSecond*3.6f);
  return value>999?-1:value<=2?0:value;
 }
}
