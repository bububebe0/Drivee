package local.sever.rio;

public class ThemeTargetsTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  ThemeTargets t=new ThemeTargets("self");
  t.add("self","Тема",null,true,true);
  t.add("android","Тема",null,true,true);
  t.add("music.theme","Моя тема",null,false,true);
  check(t.labels.isEmpty()&&t.direct()==null);
  t.add("other","Theme",null,true,false);
  t.add("stock","Рабочий стол",null,true,true);
  check(t.labels.size()==2&&t.direct()==null);
  t.add("stock","Тема","Launcher",false,true);
  check(t.labels.size()==2&&"stock".equals(t.direct()));
  check("Тема".equals(t.labels.get("stock")));
  t.add("store","Themes",null,false,true);
  check("stock".equals(t.direct()));
  t.add("second","Главная"," ТЕМЫ ",true,true);
  check(t.direct()==null);
  ThemeTargets a=new ThemeTargets("self");
  a.add("vendor","Music","Theme",false,true);
  check("vendor".equals(a.direct()));
  a.add("vendor","Theme","Theme",false,true);
  check("vendor".equals(a.direct())&&a.labels.size()==1);
  a.add("duplicate","Тема",null,false,true);
  check(a.direct()==null);
  System.out.println("OK: stock theme, aliases, duplicate labels, hidden and third-party apps");
 }
}
