package local.sever.rio;
public final class TransitionsTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static Track track(String name,String artist){return new Track("BT",name,null,artist,null,null);}
 public static void main(String[] args){
  Track a=track("One","First"),b=track("Two","Second"),c=track("Three","Third");
  Transitions.Captions f=new Transitions.Captions();
  f.set(a,0);
  check(f.visible(0)==a&&!f.active(0)&&f.opacity(0)==1);
  f.set(b,100);
  check(f.visible(100)==a&&f.offset(100)==0&&f.opacity(100)==1);
  check(f.opacity(185)==.5f&&f.offset(185)<0);
  f.set(track("Two","Second"),190);
  check(f.opacity(191)<.5f);
  f.set(c,200);
  check(f.visible(205)==a);
  check(f.opacity(270)==0&&f.visible(270)==c);
  check(f.opacity(395)==.5f&&f.offset(395)>0);
  float old=f.offset(395);
  f.set(a,395);
  check(f.visible(395)==c&&f.offset(395)==old&&f.opacity(395)==.5f);
  check(f.visible(815)==a&&!f.active(815)&&f.opacity(815)==1&&f.offset(815)==0);
  f.set(track("One","New"),900);
  check(f.active(910));
  f.set(null,920);
  check(f.visible(920)==a&&f.active(920));
  f.set(null,970);
  check(f.opacity(985)==.5f&&f.visible(1070)==null&&f.opacity(1070)==0);
  check(f.opacity(1195)==.5f&&f.visible(1320)==null&&!f.active(1320));
  f.set(a,1400);
  check(f.visible(1500)==null&&f.active(1500)&&f.visible(1700)==a);
  f.set(null,2000);f.set(b,2100);
  check(f.visible(2150)==a&&f.visible(2171)==b);
  check(Transitions.axis(5,-3,10)==0);
  check(Transitions.axis(-70,4,10)==1);
  check(Transitions.axis(50,62,10)==-1);
  check(!Transitions.switchPage(false,-40,1280,25,10));
  check(Transitions.switchPage(false,-310,1280,800,10));
  check(Transitions.switchPage(false,-128,1280,100,10));
  check(!Transitions.switchPage(false,-128,1280,450,10));
  check(!Transitions.switchPage(true,-310,1280,150,10));
  check(Transitions.switchPage(true,350,1280,400,10));
  check(!Transitions.switchPage(false,350,1280,400,10));
  System.out.println("Caption and swipe checks passed");
 }
}
