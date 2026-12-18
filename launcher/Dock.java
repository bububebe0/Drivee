package local.sever.rio;

// Coordinates use the same 1280 x 660 reference surface as Dashboard.Panel.
final class Dock {
 static final int COUNT=5, TOP=500, HEIGHT=132, WIDTH=228, HOLD=320;
 static int left(int slot){return 30+slot*248;}
 static String key(int slot){return "dock.component."+slot;}
 static String label(int slot){return "dock.title."+slot;}
 static boolean atEdge(float x,float y,int width,int height){
  return x>=0&&x<width*.055f&&y>=0&&y<height;
 }
 static int slotAt(float x,float y,float sx,float sy,float dy){
  if(sx<=0||sy<=0)return -1;
  float px=x/sx,py=(y-dy)/sy;
  if(py<TOP||py>=TOP+HEIGHT)return -1;
  for(int i=0;i<COUNT;i++)
   if(px>=left(i)&&px<left(i)+WIDTH)return i;
  return -1;
 }
 static int drop(boolean commit,boolean showing,int slot){
  return commit&&showing&&slot>=0&&slot<COUNT?slot:-1;
 }
}
