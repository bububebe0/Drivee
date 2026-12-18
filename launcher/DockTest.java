package local.sever.rio;
public class DockTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  java.util.Set<String> keys=new java.util.HashSet<>();
  for(int i=0;i<5;i++){
   check(keys.add(Dock.key(i))&&keys.add(Dock.label(i)));
   for(float w:new float[]{800,1024,1280,1920})for(float h:new float[]{420,600,660,720,1080}){
    float sx=w/1280f,sy=Math.min(h/660f,sx),dy=(h-660*sy)/2;
    float x=(144+i*248)*sx,y=566*sy+dy;
    check(Dock.slotAt(x,y,sx,sy,dy)==i);
    check(Dock.slotAt(x+124*sx,y,sx,sy,dy)==-1);
    check(Dock.slotAt(x,dy+490*sy,sx,sy,dy)==-1);
    check(Dock.slotAt(x,dy+645*sy,sx,sy,dy)==-1);
   }
   check(Dock.drop(true,true,i)==i);
   check(Dock.drop(false,true,i)==-1&&Dock.drop(true,false,i)==-1);
  }
  check(Dock.drop(true,true,5)==-1&&Dock.drop(true,true,-1)==-1);
  check(Dock.atEdge(40,400,1280,660)&&!Dock.atEdge(124,220,1280,660));
  check(!Dock.atEdge(-1,40,1280,660)&&!Dock.atEdge(50,670,1280,660));
  check(Dock.slotAt(100,560,0,0,0)==-1);
  System.out.println("Dock: all five targets, scaling, gaps, cancellation and left edge passed");
 }
}
