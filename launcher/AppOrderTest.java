package local.sever.rio;
import java.util.*;
public class AppOrderTest {
 static class Entry implements AppOrder.Item {
  final String key;
  Entry(int index){key="app"+(index/2)+"/Activity"+index;}
  public String orderKey(){return key;}
 }
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  List<Entry> initial=new ArrayList<>();
  for(int i=0;i<45;i++)initial.add(new Entry(i));
  for(int from=0;from<45;from++)for(int to=0;to<45;to++){
   List<Entry> moved=new ArrayList<>(initial);
   check(AppOrder.move(moved,from,to)==(from!=to));
   check(moved.get(to)==initial.get(from));
   List<Entry> fresh=new ArrayList<>(initial);
   AppOrder.restore(fresh,AppOrder.encode(moved));
   check(fresh.equals(moved));
   moved.remove(to);moved.add(from,initial.get(from));check(moved.equals(initial));
  }
  String old=AppOrder.encode(initial);
  Collections.reverse(initial);
  Entry extra=new Entry(50);initial.add(extra);initial.remove(0);
  AppOrder.restore(initial,old+old);
  check(initial.size()==45&&initial.get(44)==extra&&initial.get(0).key.equals("app0/Activity0"));
  check(!AppOrder.move(initial,10,-1)&&!AppOrder.move(initial,0,45));
  check(AppOrder.target(0,45,6,3,206,188,10,12)==0);
  check(AppOrder.target(6,45,6,4,206,188,210,195)==13);
  check(AppOrder.target(36,45,6,2,206,188,1235,265)==44);
  check(AppOrder.target(6,45,6,4,206,188,-3,-5)==6);
  check(AppOrder.target(0,0,6,0,206,188,0,0)==-1);
  check(AppOrder.scroll(0,570,80)==-1&&AppOrder.scroll(570,570,80)==1);
  check(AppOrder.scroll(285,570,80)==0&&AppOrder.scroll(530,570,80)==.5f);
  System.out.println("2025 reorder/restore cases, install/removal, targets and edge scroll passed");
 }
}
