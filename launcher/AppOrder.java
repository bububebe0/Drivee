package local.sever.rio;

import java.util.*;

final class AppOrder {
 interface Item {String orderKey();}

 // Component names stay distinct even for equal labels or multiple activities of one app.
 static String encode(List<? extends Item> entries){
  StringBuilder out=new StringBuilder();
  for(Item entry:entries)out.append(entry.orderKey()).append('\n');
  return out.toString();
 }
 static <T extends Item> void restore(List<T> entries,String saved){
  if(saved==null||saved.isEmpty())return;
  Map<String,T> pending=new LinkedHashMap<>();
  for(T entry:entries)pending.put(entry.orderKey(),entry);
  entries.clear();
  for(String key:saved.split("\n")){
   T item=pending.remove(key);
   if(item!=null)entries.add(item);
  }
  entries.addAll(pending.values());
 }
 static <T> boolean move(List<T> list,int from,int to){
  if(from<0||to<0||from>=list.size()||to>=list.size()||from==to)return false;
  list.add(to,list.remove(from));return true;
 }
 // Resolve gaps between cards and trailing empty cells on a partial row.
 static int target(int first,int count,int columns,int rows,int cellW,int cellH,float x,float y){
  if(first<0||first>=count||columns<=0||rows<=0||cellW<=0||cellH<=0)return -1;
  int row=Math.max(0,Math.min(rows-1,(int)(y/cellH)));
  int col=Math.max(0,Math.min(columns-1,(int)(x/cellW)));
  return Math.min(count-1,first+row*columns+col);
 }
 static float scroll(float y,int height,int edge){
  if(edge<=0||height<2*edge)return 0;
  if(y<edge)return -Math.min(1,(edge-y)/edge);
  if(y>height-edge)return Math.min(1,(y-height+edge)/edge);
  return 0;
 }
}
