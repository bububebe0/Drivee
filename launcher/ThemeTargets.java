package local.sever.rio;

import java.util.LinkedHashMap;

// Firmware can expose its HOME activity and a differently named launcher alias.
// Combine labels by package, since notification settings belong to the package.
final class ThemeTargets {
 private static final int HOME=4, SYSTEM=2, THEME=1;
 private final String self;
 final LinkedHashMap<String,String> labels=new LinkedHashMap<>();
 private final LinkedHashMap<String,Integer> scores=new LinkedHashMap<>();

 ThemeTargets(String self){this.self=self;}
 private static boolean named(String label){
  if(label==null)return false;
  String s=label.trim();
  return "Тема".equalsIgnoreCase(s)||"Темы".equalsIgnoreCase(s)
      ||"Theme".equalsIgnoreCase(s)||"Themes".equalsIgnoreCase(s);
 }
 void add(String pkg,String title,String app,boolean home,boolean system){
  if(pkg==null||pkg.equals(self)||pkg.equals("android"))return;
  boolean match=named(title)||named(app);
  if(!home&&!match)return;
  int flags=(home?HOME:0)|(system?SYSTEM:0)|(match?THEME:0);
  Integer previous=scores.get(pkg);
  scores.put(pkg,flags|(previous==null?0:previous));
  if(match||previous==null)labels.put(pkg,named(app)&&!named(title)?app:title);
 }
 String direct(){
  // Prefer a system HOME named Theme. Never guess based on a package substring.
  String found=null;
  int best=0;
  for(String pkg:scores.keySet()){
   int score=scores.get(pkg);
   if((score&(SYSTEM|THEME))!=(SYSTEM|THEME))continue;
   if(score>best){found=pkg;best=score;}
   else if(score==best)found=null;
  }
  return found;
 }
}
