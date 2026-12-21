package local.sever.rio;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.AudioManager;
import android.location.*;
import android.os.*;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

public final class Dashboard extends Activity {
 static final String[] names={"Навигация","Музыка","Bluetooth","Радио","Кнопки руля","Автомобиль"};
 static final String[] hints={"навиг|maps|2gis|карты|navi","музык|music|player|плеер","bluetooth|блют|телефон|btphone|btmusic|blue tooth|^bt ","радио|radio","руля|на рул|мультирул|обучен|рулев|steer|wheel|swc|keylearn|key.study|keylearn|s.w.c|кнопк|keylearning","carsetting|car.setting|авто|настройки машины"};
 static final Locale RU=new Locale("ru","RU");
 SharedPreferences prefs;
 Panel panel;
 Pager pager;
 Sessions sessions;
 Lighting lighting;
 BtEvents bluetooth;
 boolean resumed;
 @Override public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);if(lighting!=null)lighting.sync();
 }
 AlertDialog current;
 final Updater updater=new Updater(this);
 final Runnable tick=new Runnable(){public void run(){
  lighting.sync();
  panel.update();
  panel.postDelayed(this,60020-System.currentTimeMillis()%60000);
 }};
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  prefs=getSharedPreferences("shortcuts",MODE_PRIVATE);
  panel=new Panel();
  sessions=new Sessions(this,panel::setTrack);
  lighting=new Lighting(this);
  bluetooth=new BtEvents(this);
  pager=new Pager(this,panel);
  setContentView(pager);
 }
 @Override protected void onResume(){super.onResume();resumed=true;lighting.start();bluetooth.start();panel.removeCallbacks(tick);tick.run();startGps();sessions.start();panel.ribbon.start();
  panel.lake.invalidate();panel.refreshDock();pager.resume();
  if(!bluetooth.permitted()&&!prefs.getBoolean("btAsked",false)){
   prefs.edit().putBoolean("btAsked",true).apply();btOptions();
  }
 }
 @Override protected void onPause(){pager.pause();resumed=false;panel.removeCallbacks(checkCommand);lighting.stop();panel.ribbon.stop();sessions.stop();stopGps();panel.removeCallbacks(tick);super.onPause();}
 LocationManager manager;
 LocationListener listener;
 static final String FINE=android.Manifest.permission.ACCESS_FINE_LOCATION;
 boolean precise(){return checkSelfPermission(FINE)==PackageManager.PERMISSION_GRANTED;}
 long lastFix=-1;
 final Runnable expire=()->{lastFix=-1;panel.reading(-1,"Нет сигнала");};
 void stopGps(){
  lastFix=-1;
  panel.removeCallbacks(expire);
  if(listener!=null){
   LocationListener old=listener;listener=null;
   try{manager.removeUpdates(old);}catch(RuntimeException ignored){}
  }
  panel.reading(-1,"Поиск GPS");
 }
 void startGps(){
  stopGps();
  if(!precise()){panel.reading(-1,"Включить GPS");return;}
  try{
   manager=(LocationManager)getSystemService(LOCATION_SERVICE);
   if(manager==null||!manager.getAllProviders().contains(LocationManager.GPS_PROVIDER)){
    panel.reading(-1,"GPS недоступен");return;
   }
   if(!manager.isProviderEnabled(LocationManager.GPS_PROVIDER))panel.reading(-1,"GPS выключен");
   listener=new LocationListener(){
    public void onLocationChanged(Location location){
     if(listener!=this)return;
     long age=(SystemClock.elapsedRealtimeNanos()-location.getElapsedRealtimeNanos())/1000000L;
     float uncertainty=Build.VERSION.SDK_INT>=26&&location.hasSpeedAccuracy()?location.getSpeedAccuracyMetersPerSecond():0;
     int v=Speed.kmh(location.hasSpeed()?location.getSpeed():-1f,uncertainty,age);
     long stamp=location.getElapsedRealtimeNanos()/1000000L;
     if(v<0){
      if(lastFix<0)panel.reading(-1,location.hasSpeed()?"Слабый GPS":"Нет скорости");
      else {panel.signal="Слабый GPS";panel.invalidate();}
      return;
     }
     if(stamp<=lastFix)return;
     panel.removeCallbacks(expire);
     panel.interval=lastFix<0?600:(int)Math.min(750,Math.max(180,(stamp-lastFix)*3/4));
     lastFix=stamp;
     panel.reading(v,"GPS");
     panel.postDelayed(expire,Speed.TTL_MS-age);
    }
    public void onProviderDisabled(String provider){
     if(listener==this){lastFix=-1;panel.removeCallbacks(expire);panel.reading(-1,"GPS выключен");}
    }
    public void onProviderEnabled(String provider){if(listener==this&&lastFix<0)panel.reading(-1,"Поиск GPS");}
    public void onStatusChanged(String provider,int status,Bundle extras){}
   };
   manager.requestLocationUpdates(LocationManager.GPS_PROVIDER,400L,0f,listener,Looper.getMainLooper());
  }catch(RuntimeException e){stopGps();panel.reading(-1,"GPS недоступен");}
 }
 void speedOptions(){
  if(!precise()){
   show(new AlertDialog.Builder(this).setTitle("Скорость по GPS")
    .setMessage("Для скорости в км/ч разрешите точное местоположение при использовании приложения. Координаты не записываются. Если запрос уже отклонён, откройте разрешения приложения.")
    .setPositiveButton("Разрешить",(d,i)->requestPermissions(new String[]{FINE,android.Manifest.permission.ACCESS_COARSE_LOCATION},41))
    .setNeutralButton("Разрешения",(d,i)->{
     try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName())));}
     catch(RuntimeException e){system(Settings.ACTION_SETTINGS);}
    }));
  }else{
   show(new AlertDialog.Builder(this).setTitle("Скорость по GPS")
    .setMessage("Нужен сигнал спутников и данные скорости от магнитолы. Через 3 секунды без свежих данных появится прочерк. Ориентируйтесь на штатный спидометр.")
    .setPositiveButton("Геолокация",(d,i)->system(Settings.ACTION_LOCATION_SOURCE_SETTINGS)));
  }
 }
 @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
  super.onRequestPermissionsResult(code,permissions,results);
  if(code==41&&resumed)startGps();if(code==42)bluetooth.start();
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==Updater.SETTINGS)updater.permissionResult();
 }
 @Override protected void onDestroy(){updater.stop();lighting.destroy();pager.destroy();bluetooth.stop();if(current!=null)current.dismiss();super.onDestroy();}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(current!=null)current.dismiss();pager.pause();pager.back();}
 @Override public void onBackPressed(){if(pager.back())return;if(!Intent.ACTION_MAIN.equals(getIntent().getAction())||!getIntent().hasCategory(Intent.CATEGORY_HOME))finish();}
 void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
 void show(AlertDialog.Builder b){
  if(current!=null)current.dismiss();
  current=b.setNegativeButton("Закрыть",null).show();
 }
 void menu(){
  LinkedHashMap<String,Runnable> items=new LinkedHashMap<>();
  items.put("Проверить обновления",updater::check);
  items.put("Уведомления штатной темы",this::themeNotifications);
  items.put(red()?"Тема  ·  Красная → Бирюзовая":"Тема  ·  Бирюзовая → Красная",()->{
   prefs.edit().putBoolean("red",!red()).apply();panel.theme();
  });
  items.put("Фары и пейзаж",this::landscape);
  items.put("Назначить приложения",()->show(new AlertDialog.Builder(this).setTitle("Выберите ярлык").setItems(names,(s,k)->pick(k))));
  items.put("Треки и исполнители",this::trackOptions);
  items.put("Настройки Android",()->system(Settings.ACTION_SETTINGS));
  items.put("Выбор главного экрана",()->system(Settings.ACTION_HOME_SETTINGS));
  items.put("Открыть штатный рабочий стол",()->pick(-2));
  items.put("О приложении",()->show(new AlertDialog.Builder(this).setTitle("Версия 1.16").setMessage("Проведите влево, чтобы открыть все приложения. Свайп вправо вернёт на главный экран. Удерживайте значок и перетащите на нужное место. Для прокрутки подведите его к верхнему или нижнему краю списка.\n\nУдерживайте «Яркость», чтобы настроить смену дня и ночи.\n\nНажмите на волну для проверки данных трека, на скорость для настройки GPS.\n\nЧтобы добавить приложение на главный экран, зажмите его в списке, подержите у левого края и отпустите над нижней кнопкой. Для возврата прежней кнопки удерживайте новый ярлык. «Кнопки руля» открывает штатное приложение обучения.\n\nДля возврата выберите прежний главный экран в настройках Android.")));
  items.put("Кнопки плеера",this::controlOptions);
  items.put("Отключение Bluetooth",this::btOptions);
  String[] rows=items.keySet().toArray(new String[0]);
  show(new AlertDialog.Builder(this).setTitle("Настройки").setItems(rows,(d,i)->items.get(rows[i]).run()));
 }
 void themeNotifications(){
  ThemeTargets targets=new ThemeTargets(getPackageName());
  for(int id:new int[]{-2,-1}){
   for(Entry entry:entries(id)){
    ApplicationInfo app=entry.info.activityInfo.applicationInfo;
    if(app==null)continue;
    boolean systemApp=(app.flags&(ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP))!=0;
    String label=null;
    try{label=app.loadLabel(getPackageManager()).toString();}catch(RuntimeException ignored){}
    targets.add(entry.cn.getPackageName(),entry.title,label,id==-2,systemApp);
   }
   if(id==-2&&targets.direct()!=null)break;
  }
  String target=targets.direct();
  if(target!=null){openThemeNotifications(target);return;}
  if(targets.labels.isEmpty()){findThemeManually();return;}
  String[] packages=targets.labels.keySet().toArray(new String[0]);
  String[] rows=new String[packages.length];
  for(int i=0;i<rows.length;i++)rows[i]=targets.labels.get(packages[i])+"\n"+packages[i];
  show(new AlertDialog.Builder(this).setTitle("Выберите штатную тему")
   .setItems(rows,(d,i)->openThemeNotifications(packages[i]))
   .setNeutralButton("Все приложения",(d,i)->findThemeManually()));
 }
 void openThemeNotifications(String pkg){
  if(Build.VERSION.SDK_INT>=26){
   try{
    startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,pkg));
    return;
   }catch(RuntimeException ignored){}
  }
  try{
   startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.fromParts("package",pkg,null)));
   toast("Откройте раздел «Уведомления»");
  }catch(RuntimeException e){findThemeManually();}
 }
 void findThemeManually(){
  system(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
  toast("Выберите «Тема» → «Уведомления»");
 }
 boolean red(){return prefs.getBoolean("red",true);}
 void btOptions(){
  boolean ok=bluetooth.permitted();
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Отключение Bluetooth")
   .setMessage(ok?"Отслеживание отключения телефона разрешено. Если трек остался на экране, можно скрыть его до следующего подключения.":"Чтобы очищать название трека при отключении телефона, приложению нужен доступ к устройствам поблизости. Поиска устройств и сопряжения нет. Можно пропустить.");
  if(ok&&sessions.disconnected())b.setNeutralButton("Проверить заново",(d,i)->sessions.bluetooth(true));
  if(!ok)b.setPositiveButton("Разрешить",(d,i)->requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"},42));
  else if(!sessions.disconnected())b.setPositiveButton("Скрыть трек",(d,i)->sessions.bluetooth(false));
  show(b);
 }
 void controlOptions(){
  String[] options={"Авто · подбор при повторном нажатии","Медиаклавиши плеера","Системные медиаклавиши","Прямые команды плеера","Раздельные команды пуска и паузы"};
  show(new AlertDialog.Builder(this).setTitle(sessions.commandInfo()+"\n"+lastCommand).setNeutralButton("Доступ к плеерам",(d,i)->trackOptions()).setSingleChoiceItems(options,prefs.getInt("keys",0),(d,i)->{
   resetRoute();prefs.edit().putInt("keys",i).apply();d.dismiss();
  }));
 }
 void trackOptions(){
  Track t=panel.track;
  String status=sessions.disconnected()&&!sessions.playing()?"Телефон отключён":sessions.hasTarget()&&!sessions.playing()?"Пауза":!panel.permitted?"Доступ к плеерам не получен.":t==null?"Android не сообщает об активном воспроизведении.":t.source+"\n"+(t.title.isEmpty()?"Название не передаётся":t.title)+"\n"+(t.artist.isEmpty()?"Исполнитель не передаётся":t.artist);
  show(new AlertDialog.Builder(this).setTitle("Треки и исполнители")
    .setNeutralButton("Кнопки плеера",(d,i)->controlOptions()).setMessage(status+(sessions.hasTarget()?"\n"+sessions.packageId():"")+"\n\nДля чтения данных плеера Android требует доступ к уведомлениям. Это широкое разрешение. «Drivee» использует только медиасеансы, не обрабатывает сообщения и не сохраняет историю.\n\nВ системном списке можно включить или отключить «Drivee». Bluetooth и FM могут не передавать сведения в Android.")
    .setPositiveButton("Доступ к уведомлениям",(d,i)->system(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 }
 void system(String action){
  try{startActivity(new Intent(action));}catch(RuntimeException e){
   if(!Settings.ACTION_SETTINGS.equals(action))system(Settings.ACTION_SETTINGS);
   else toast("Откройте настройки через список приложений");
  }
 }
 String hhmm(int minutes){return String.format(Locale.ROOT,"%02d:%02d",minutes/60,minutes%60);}
 void editTime(boolean morning){
  int old=morning?lighting.morning():lighting.evening();
  TimePickerDialog picker=new TimePickerDialog(this,(view,h,m)->{
   int minutes=60*h+m;
   if(minutes==(morning?lighting.evening():lighting.morning())){
    toast("Для дня и ночи выберите разное время");
   }else{
    prefs.edit().putInt(morning?"morning":"evening",minutes).apply();
    lighting.sync();
   }
   timetable();
  },old/60,old%60,true);
  picker.setTitle(morning?"Солнце с":"Луна с");
  picker.setOnCancelListener(d->timetable());
  current=picker;picker.show();
 }
 void timetable(){
  String[] rows={"Солнце с "+hhmm(lighting.morning()),"Луна с "+hhmm(lighting.evening()),"Вернуть 07:00 и 20:00"};
  show(new AlertDialog.Builder(this).setTitle("По часам магнитолы").setItems(rows,(d,i)->{
   if(i<2)editTime(i==0);
   else{
    prefs.edit().remove("morning").remove("evening").apply();
    lighting.sync();timetable();
   }
  }).setPositiveButton("К режимам",(d,i)->landscape()));
 }
 void lampStep(Map<String,Integer> off,Map<String,Integer> on,String result){
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Проверка фар");
  if(result==null){
   boolean first=off==null,back=on!=null;
   b.setMessage((first?"1 из 3. На стоянке выключите фары":back?"3 из 3. Верните дневной свет":"2 из 3. Включите ближний свет")+
    " и подождите пару секунд. Не меняйте яркость вручную.\n\n"+lighting.info())
    .setPositiveButton(first?"День":back?"Снова день":"Ближний свет",(d,i)->lighting.capture(off,on));
   if(first)b.setNeutralButton("Сбросить",(d,i)->{lighting.clear();landscape();});
  }else if(result.isEmpty()){
   b.setMessage("Не удалось подтвердить переключение в обе стороны. Если экран тускнеет, подсветкой может управлять сама магнитола. Попробуйте ещё раз или выберите смену по часам.")
    .setPositiveButton("Повторить",(d,i)->lampStep(null,null,null))
    .setNeutralButton("По часам",(d,i)->{prefs.edit().putInt("sky",SkySchedule.CLOCK).apply();lighting.sync();timetable();});
  }else b.setMessage("Оба переключения подтверждены.\n"+result+"\n\nСейчас показано солнце. Включите ближний свет для проверки луны.");
  show(b);
 }
 void landscape(){
  String[] choices={"Авто · фары, затемнение или часы","Всегда день","Всегда ночь",
   "Только по времени · день "+hhmm(lighting.morning())+" – "+hhmm(lighting.evening()),
   lighting.key().isEmpty()?"По яркости Android":"По фарам · "+lighting.key(),"По ночному режиму Android","Запомнить яркость как ночную"};
  show(new AlertDialog.Builder(this).setTitle(lighting.info())
   .setPositiveButton("Проверить фары",(d,i)->lampStep(null,null,null))
   .setNeutralButton("Расписание",(d,i)->timetable())
   .setSingleChoiceItems(choices,prefs.getInt("sky",0),(d,i)->{
    SharedPreferences.Editor e=prefs.edit();
    if(i==6){
     int current=lighting.level();
     if(current<0){toast("Яркость недоступна");return;}
     lighting.clear();
     e.putInt("cutoff",current).putInt("sky",SkySchedule.BRIGHTNESS).putInt("light",0);
    }else{
     e.putInt("sky",i);
     if(i==SkySchedule.AUTO){lighting.physical.reset();lighting.schedule.reset();e.remove("cutoff").remove("autoCut");}
     if(i==SkySchedule.BRIGHTNESS||i==SkySchedule.SYSTEM)e.putInt("light",0);
    }
    e.apply();light();lighting.sync();d.dismiss();
   }));
 }
 void brightness(){
  String[] options={"Как в системе","День   ·   100 %","Вечер   ·   55 %","Ночь   ·   20 %"};
  show(new AlertDialog.Builder(this).setTitle("Яркость окна").setNeutralButton("Пейзаж",(d,i)->landscape()).setSingleChoiceItems(options,prefs.getInt("light",0),(d,n)->{
   prefs.edit().putInt("light",n).apply();light();lighting.sync();d.dismiss();
  }));
 }
 void light(){
  WindowManager.LayoutParams lp=getWindow().getAttributes();
  lp.screenBrightness=new float[]{-1f,1f,.55f,.2f}[prefs.getInt("light",0)];
  getWindow().setAttributes(lp);
 }
 class Entry implements AppOrder.Item {
  public String orderKey(){return cn.flattenToString();}
  ComponentName cn;
  String title;
  ResolveInfo info;
  Drawable icon;
  boolean requested;
  int rank;
  Entry(ResolveInfo ri,int id){
   info=ri;
   cn=new ComponentName(ri.activityInfo.packageName,ri.activityInfo.name);
   title=ri.loadLabel(getPackageManager()).toString();
   if(id>=0&&(title+" "+cn.flattenToShortString()).toLowerCase(RU).matches(".*("+hints[id]+").*"))rank=-1;
  }
 }
 ArrayList<Entry> entries(int id){
  boolean home=id==-2;
  Intent q=new Intent(Intent.ACTION_MAIN).addCategory(home?Intent.CATEGORY_HOME:Intent.CATEGORY_LAUNCHER);
  ArrayList<Entry> entries=new ArrayList<>();
  try{
   for(ResolveInfo ri:getPackageManager().queryIntentActivities(q,0)){
    ActivityInfo a=ri.activityInfo;
    if(a==null||!a.exported||getPackageName().equals(a.packageName))continue;
    if(a.permission!=null&&checkSelfPermission(a.permission)!=PackageManager.PERMISSION_GRANTED)continue;
    try{entries.add(new Entry(ri,id));}catch(RuntimeException ignored){}
   }
  }catch(RuntimeException ignored){}
  Collections.sort(entries,(a,b)->a.rank!=b.rank?a.rank-b.rank:a.title.compareToIgnoreCase(b.title));
  return entries;
 }
 void pick(int id){
  boolean home=id==-2;
  ArrayList<Entry> entries=entries(id);
  if(entries.isEmpty()){
   if(home)system(Settings.ACTION_HOME_SETTINGS);else toast("Список приложений недоступен");
   return;
  }
  String title=home?"Рабочий стол":names[id]+"  ·  Выберите приложение";
  BaseAdapter adapter=new BaseAdapter(){
   public int getCount(){return entries.size();}
   public Object getItem(int i){return entries.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View view,ViewGroup parent){
    Entry e=entries.get(i);
    TextView tv=view instanceof TextView?(TextView)view:new TextView(Dashboard.this);
    int pad=(int)(getResources().getDisplayMetrics().density*12);
    tv.setPadding(2*pad,pad,2*pad,pad);tv.setGravity(Gravity.CENTER_VERTICAL);tv.setTextSize(18);
    tv.setTextColor(e.cn.flattenToString().equals(prefs.getString("app"+id,""))?0xff78ead6:0xfff0f5f7);
    String s=e.title+"\n"+e.cn.flattenToShortString();
    android.text.SpannableString span=new android.text.SpannableString(s);
    span.setSpan(new android.text.style.RelativeSizeSpan(.72f),e.title.length()+1,s.length(),0);
    span.setSpan(new android.text.style.ForegroundColorSpan(0xffafbfcc),e.title.length()+1,s.length(),0);
    tv.setText(span);tv.setCompoundDrawablePadding(pad);
    Drawable icon=null;
    try{icon=e.info.loadIcon(getPackageManager());icon.setBounds(0,0,pad*3,pad*3);}catch(RuntimeException ignored){}
    tv.setCompoundDrawables(icon,null,null,null);return tv;
   }
  };
  show(new AlertDialog.Builder(this).setTitle(title).setAdapter(adapter,(d,i)->{
   Entry e=entries.get(i);
   if(launch(e.cn,home)&&id>=0){
    SharedPreferences.Editor edit=prefs.edit().putString("app"+id,e.cn.flattenToString()).putString("label"+id,e.title);
    if(id>=2)edit.remove(Dock.key(id-2)).remove(Dock.label(id-2));
    edit.apply();
    if(id>=2)panel.loadDock(id-2);
    panel.update();
   }
  }));
 }
 boolean launch(ComponentName cn,boolean home){
  try{
   Intent it=new Intent(Intent.ACTION_MAIN).addCategory(home?Intent.CATEGORY_HOME:Intent.CATEGORY_LAUNCHER).setComponent(cn);
   startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));return true;
  }catch(RuntimeException e){toast("Не удалось открыть. Выберите другое приложение");return false;}
 }
 void open(int id){
  ComponentName cn=ComponentName.unflattenFromString(prefs.getString("app"+id,""));
  if(cn==null||!launch(cn,false))pick(id);
 }
 String lastCommand="Нажмите кнопку под треком для проверки";
 int route,attempt;
 static final int[] BT_KEYS={1,3,2,4},LOCAL_KEYS={3,1,2,4};
 int[] keyRoutes(){return sessions.wireless()?BT_KEYS:LOCAL_KEYS;}
 String routeApp="",beforeCommand="";
 void resetRoute(){panel.removeCallbacks(checkCommand);route=attempt=0;}
 String playback(){
  Track t=panel.track;
  return sessions.packageId()+"|"+sessions.playing()+"|"+(t==null?"":t.heading()+"|"+t.detail());
 }
 final Runnable checkCommand=()->{
  sessions.rescan();
  if(!beforeCommand.equals(playback())){
   lastCommand+=" · отклик есть";attempt=0;return;
  }
  lastCommand+=" · без изменения трека или паузы";
  if(prefs.getInt("keys",0)!=0)return;
  // Switch routes only for the next physical tap, never replay a delayed skip.
  if(!sessions.hasTarget()){
   toast(panel.permitted?"Нет медиасеанса. Проверьте штатный плеер":"Настройки → Треки и исполнители");
   return;
  }
  int[] routes=keyRoutes();
  route=(route+1)%routes.length;
  if(++attempt>=routes.length){toast("Нет отклика. Настройки → Кнопки плеера");attempt=0;}
  else toast("Нет отклика. Нажмите ещё раз для другого способа");
 };
 void media(int code){
  panel.removeCallbacks(checkCommand);
  sessions.rescan();
  if(!routeApp.equals(sessions.packageId())){resetRoute();routeApp=sessions.packageId();}
  int mode=prefs.getInt("keys",0);
  beforeCommand=playback();
  if(mode==0){
   int[] routes=keyRoutes();
   mode=routes[route];
  }
  if(sessions.command(code,mode)){
   lastCommand=mode==3?"Прямая команда":mode==4?"Раздельные клавиши":"Клавиши плеера";
  }else try{
   AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
   long t=SystemClock.uptimeMillis();
   am.dispatchMediaKeyEvent(new KeyEvent(t,t,KeyEvent.ACTION_DOWN,code,0));
   am.dispatchMediaKeyEvent(new KeyEvent(t,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,code,0));
   lastCommand="Системная клавиша";
  }catch(RuntimeException e){lastCommand="Команда недоступна";toast("Откройте плеер для управления звуком");return;}
  lastCommand+=" · "+code;
  panel.postDelayed(checkCommand,1800);
 }
 final class Ribbon extends View {
  final AudioManager audio=(AudioManager)getSystemService(AUDIO_SERVICE);
  final Wave wave=new Wave();
  final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path path=new Path();
  boolean watching,playing;
  final Motion.Pulse pulse=new Motion.Pulse();
  Ribbon(){
   super(Dashboard.this);
   brush.setStrokeWidth(1.35f);brush.setStyle(Paint.Style.STROKE);
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }
  final Runnable poll=new Runnable(){
   public void run(){
    if(!watching)return;
    boolean active=false;
    try{active=audio!=null&&audio.isMusicActive();}catch(RuntimeException ignored){}
    animateMusic(sessions.hasTarget()?sessions.playing():active&&!sessions.disconnected());
    postDelayed(this,550);
   }
  };
  void start(){removeCallbacks(poll);watching=true;poll.run();}
  void stop(){watching=false;removeCallbacks(poll);animateMusic(false);}
  void animateMusic(boolean active){
   if(playing==active)return;
   pulse.change(active,SystemClock.uptimeMillis());playing=active;
   panel.invalidate();invalidate();
  }
  @Override protected void onDraw(Canvas c){
   long now=SystemClock.uptimeMillis();
   float energy=pulse.advance(now);
   wave.frame((long)pulse.phase);
   boolean warm=red();
   c.save();c.scale(getWidth()/482f,getHeight()/124f);c.scale(1,.17f+.83f*energy,241,62);
   for(int i=0;i<Wave.COUNT;i++){
    path.rewind();path.moveTo(0,wave.y(0,i));
    path.cubicTo(80,wave.y(1,i),161,wave.y(2,i),241,wave.y(3,i));
    path.cubicTo(321,wave.y(4,i),402,wave.y(5,i),482,wave.y(6,i));
    brush.setColor(wave.color(i,warm));c.drawPath(path,brush);
   }
   c.restore();
   if(watching&&(playing||pulse.energy.active(now)))postInvalidateDelayed(33);
  }
 }
 final class LakeView extends View implements Starlight.Sink {
  final Starlight lights=new Starlight();
  final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
  final RadialGradient halo=new RadialGradient(0,0,15,new int[]{0xc2bbe0ff,0x5389bbff,0x00416ad8},
      new float[]{0,.32f,1},Shader.TileMode.CLAMP);
  final Path sparkle=new Path();
  LakeView(){
   super(Dashboard.this);
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
   brush.setStrokeCap(Paint.Cap.ROUND);
   sparkle.moveTo(-5,0);sparkle.lineTo(-.78f,-.78f);sparkle.lineTo(0,-6.5f);
   sparkle.lineTo(.78f,-.78f);sparkle.lineTo(5,0);sparkle.lineTo(.78f,.78f);
   sparkle.lineTo(0,6.5f);sparkle.lineTo(-.78f,.78f);sparkle.close();
  }
  private Canvas canvas;
  @Override protected void onVisibilityChanged(View v,int visibility){
   super.onVisibilityChanged(v,visibility);
   if(visibility==VISIBLE)invalidate();
  }
  @Override protected void onDraw(Canvas c){
   long now=SystemClock.uptimeMillis();
   c.save();c.scale(getWidth()/720f,getHeight()/388f);
   canvas=c;
   lights.frame(now,Math.max(0,panel.sky.value(now)),this);
   canvas=null;c.restore();
   if(resumed&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateDelayed(40);
  }
  public void star(float x,float y,float radius,float strength){
   if(radius<2){
    brush.setColor(0xffdeeeff);brush.setAlpha(Math.round(225*strength));
    canvas.drawCircle(x,y,radius*(.5f+.55f*strength),brush);
    return;
   }
   canvas.save();canvas.translate(x,y);
   float scale=radius*(.54f+.6f*strength)/5;
   canvas.scale(scale,scale);
   brush.setShader(halo);brush.setAlpha(Math.round(strength*255));canvas.drawCircle(0,0,15,brush);
   brush.setShader(null);brush.setColor(0xfff0faff);brush.setAlpha(Math.round(255*strength));
   canvas.drawPath(sparkle,brush);canvas.drawCircle(0,0,1.3f,brush);canvas.restore();
  }
  public void glint(float x,float y,float length,float width,int color,float strength){
   brush.setColor(color);
   if(strength>.35f){
    brush.setAlpha(Math.round(43*strength));brush.setStrokeWidth(width*3);
    canvas.drawLine(x,y,x+length,y,brush);
   }
   brush.setAlpha(Math.round(255*strength));brush.setStrokeWidth(width);
   canvas.drawLine(x,y,x+length,y,brush);
  }
 }
 class Panel extends FrameLayout{
  final LakeView lake=new LakeView();
  final Ribbon ribbon=new Ribbon();
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final Motion.Glide speed=new Motion.Glide(),sky=new Motion.Glide();
  final Rect full=new Rect(0,0,1280,660),land=new Rect(30,94,750,482);
  final Paint blend=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final Path shade=new Path(),playShape=new Path();
  final Paint face=new Paint(Paint.ANTI_ALIAS_FLAG);
  float lastPhase=-1;
  Bitmap image,night;
  String time="",date="",player="";
  Track track;
  final Transitions.Captions captions=new Transitions.Captions();
  boolean permitted;
  View musicTitle,sourceButton;
  void setTrack(boolean allowed,Track value){
   permitted=allowed;track=value;
   captions.set(value,SystemClock.uptimeMillis());
   if(ribbon.watching&&sessions.hasTarget())ribbon.animateMusic(sessions.playing());
   if(ribbon.watching&&value==null&&!sessions.playing())ribbon.animateMusic(false);
   musicTitle.setContentDescription(value==null?"Музыка. Открыть плеер":value.heading()+" "+value.detail()+". Открыть плеер");
   sourceButton.setContentDescription(value==null?"Треки и исполнители":value.source+". Подробнее о треке");
   invalidate();
  }
  String digits="—",signal="Включить GPS";
  View speedButton;
  int interval=600;
  void drawSpeed(Canvas c,long now){
   p.setTextSize(154);
   if(!speed.active(now)){c.drawText(digits,65,256,p);return;}
   float value=speed.value(now);
   int lower=(int)value;
   float fraction=value-lower;
   // Crossfade adjacent readings with a short vertical roll, including 9 → 10.
   p.setAlpha(Math.round(255*(1-fraction)));
   c.drawText(String.valueOf(lower),65,256-12*fraction,p);
   p.setAlpha(Math.round(255*fraction));
   c.drawText(String.valueOf(lower+1),65,268-12*fraction,p);
   p.setAlpha(255);
  }
  void reading(int value,String status){
   String text=value<0?"—":String.valueOf(value);
   if(digits.equals(text)&&signal.equals(status))return;
   speed.set(value,SystemClock.uptimeMillis(),interval);
   digits=text;signal=status;
   speedButton.setContentDescription(text+" км/ч. "+signal);invalidate();
  }
  Panel(){
   super(Dashboard.this);setWillNotDraw(false);light();theme();
   face.setShader(new RadialGradient(0,0,SkyPhase.R,new int[]{0xff233e6b,0xff304f84,0xff466ca0,0xff92b8e3},
      new float[]{0,.73f,.96f,1},Shader.TileMode.CLAMP));
   playShape.moveTo(998,376);playShape.lineTo(1029,396);playShape.lineTo(998,416);playShape.close();
   lake.setTag(land);addView(lake);
   ribbon.setTag(new Rect(768,146,1250,225));addView(ribbon);
   hit(875,4,190,84,"Яркость",()->brightness()).setOnLongClickListener(v->{landscape();return true;});
   hit(1076,4,200,84,"Настройки",()->menu());
   shortcut(0,30,343,720,139);
   speedButton=hit(30,94,720,249,"Скорость. Включить GPS",()->speedOptions());
   sourceButton=hit(768,94,482,131,"Треки и исполнители",()->trackOptions());
   musicTitle=hit(768,225,482,107,"Музыка",()->open(1));
   musicTitle.setOnLongClickListener(v->{pick(1);return true;});
   hit(778,333,158,138,"Предыдущий трек",()->media(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
   hit(938,333,142,138,"Пуск или пауза",()->media(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
   hit(1082,333,158,138,"Следующий трек",()->media(KeyEvent.KEYCODE_MEDIA_NEXT));
   for(int i=0;i<Dock.COUNT;i++)addDockButton(i);
  }
  void theme(){
   try(InputStream s=getAssets().open(red()?"rio.png":"panel.png")){
    image=BitmapFactory.decodeStream(s);
   }catch(IOException e){toast("Не удалось загрузить тему");}
   try(InputStream s=getAssets().open(red()?"night-red.png":"night.png")){
    night=BitmapFactory.decodeStream(s);
   }catch(IOException e){night=null;}
   setBackgroundColor(red()?0xff100f15:0xff091119);ribbon.invalidate();invalidate();
  }
  void update(){
   Date now=new Date();
   time=new SimpleDateFormat("HH:mm",RU).format(now);
   String d=new SimpleDateFormat("EEEE, d MMMM",RU).format(now);
   date=d.substring(0,1).toUpperCase(RU)+d.substring(1);
   player=prefs.getString("label1","Выбрать плеер").replace('\n',' ');
   setContentDescription(time+" "+date);invalidate();
  }
  final View[] dockButtons=new View[Dock.COUNT];
  final ComponentName[] pinned=new ComponentName[Dock.COUNT];
  final Drawable[] icons=new Drawable[Dock.COUNT];
  final String[] titles=new String[Dock.COUNT];
  final Paint dockPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
  String original(int slot){return slot==4?"Приложения":names[slot+2];}
  void addDockButton(int slot){
   View button=hit(Dock.left(slot),Dock.TOP,Dock.WIDTH,Dock.HEIGHT,original(slot),()->{
    if(pinned[slot]!=null){
     if(!launch(pinned[slot],false))dockMenu(slot);
    }else if(slot==4)pager.show(true);
    else open(slot+2);
   });
   dockButtons[slot]=button;
   button.setOnLongClickListener(v->{dockMenu(slot);return true;});
  }
  void dockMenu(int slot){
   if(pinned[slot]==null){
    if(slot==4)pager.show(true);else pick(slot+2);
    return;
   }
   show(new AlertDialog.Builder(Dashboard.this).setTitle(titles[slot])
     .setItems(new String[]{"Вернуть «"+original(slot)+"»","Выбрать другой ярлык из списка"},(d,i)->{
      if(i==0){
       prefs.edit().remove(Dock.key(slot)).remove(Dock.label(slot)).apply();
       loadDock(slot);
      }else pager.show(true);
     }));
  }
  void pin(int slot,Entry entry){
   // Store separately so restoring Bluetooth, radio or wheel controls retains the previous binding.
   prefs.edit().putString(Dock.key(slot),entry.orderKey()).putString(Dock.label(slot),entry.title).apply();
   loadDock(slot);
   if(slot==4)toast("Все приложения — свайп влево");
  }
  void refreshDock(){
   for(int slot=0;slot<Dock.COUNT;slot++)loadDock(slot);
  }
  void loadDock(int slot){
   ComponentName cn=ComponentName.unflattenFromString(prefs.getString(Dock.key(slot),""));
   pinned[slot]=cn;
   icons[slot]=null;
   titles[slot]=original(slot);
   if(cn!=null){
    titles[slot]=prefs.getString(Dock.label(slot),cn.getPackageName()).replace('\n',' ');
    PackageManager pm=getPackageManager();
    try{
     ActivityInfo info=pm.getActivityInfo(cn,0);
     icons[slot]=info.loadIcon(pm);
    }catch(PackageManager.NameNotFoundException|RuntimeException ignored){}
    if(icons[slot]==null)icons[slot]=pm.getDefaultActivityIcon();
   }
   dockButtons[slot].setContentDescription(titles[slot]);
   invalidate();
  }
  void updatePhase(float dim){
   if(lastPhase==dim)return;
   lastPhase=dim;
   float u=SkyPhase.cover(dim),d=SkyPhase.distance(u),angle=SkyPhase.halfAngle(d);
   shade.rewind();
   if(u>0){
    float r=SkyPhase.R;
    shade.arcTo(-r,-r,r,r,-angle,2*angle,true);
    shade.arcTo((d-1)*r,-r,(d+1)*r,r,180-angle,2*angle,false);
    shade.close();
   }
   face.setAlpha(Math.round(255*SkyPhase.shade(u)));
  }
  void renderSky(Canvas c,float dim){
   updatePhase(dim);
   if(night!=null&&dim>0){
    blend.setAlpha(Math.round(255*dim));c.drawBitmap(night,null,land,blend);blend.setAlpha(255);
    c.save();c.translate(land.left+SkyPhase.X,land.top+SkyPhase.Y);
    c.rotate(SkyPhase.TILT);c.drawPath(shade,face);c.restore();
   }
   int accent=red()?0xffff7469:0xff76e6d3;
   float rays=SkyPhase.rays(dim),size=10+7*dim;
   c.save();c.translate(918,47);
   blend.setColor(accent);blend.setAlpha(Math.round(255*rays));
   blend.setStyle(Paint.Style.STROKE);blend.setStrokeWidth(2.5f);blend.setStrokeCap(Paint.Cap.ROUND);
   c.save();c.rotate(45*dim);
   for(int i=0;i<8;i++){c.drawLine(0,-16,0,-16-3*rays,blend);c.rotate(45);}c.restore();
   blend.setStyle(Paint.Style.FILL);blend.setColor(SkyPhase.tint(accent,dim));c.drawCircle(0,0,size,blend);
   c.rotate(SkyPhase.TILT);c.scale(size/SkyPhase.R,size/SkyPhase.R);
   blend.setColor(red()?0xff100f15:0xff091119);c.drawPath(shade,blend);
   c.restore();
  }
  void drawDock(Canvas c){
   for(int slot=0;slot<Dock.COUNT;slot++){
    if(pinned[slot]==null)continue;
    int x=Dock.left(slot),mid=x+Dock.WIDTH/2;
    dockPaint.setColor(slot==4?(red()?0xff3b2831:0xff1c3440):(red()?0xff211f27:0xff15232e));
    c.drawRoundRect(x,Dock.TOP,x+Dock.WIDTH,Dock.TOP+Dock.HEIGHT,22,22,dockPaint);
    Drawable icon=icons[slot];
    if(icon!=null){
     icon.setBounds(mid-31,514,mid+31,576);icon.draw(c);
    }
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setColor(0xfff2f7fa);
    p.setTextAlign(Paint.Align.CENTER);
    fit(c,titles[slot],mid,610,25,19,206);
    p.setTextAlign(Paint.Align.LEFT);
   }
  }
  void shortcut(int id,int x,int y,int w,int h){
   hit(x,y,w,h,names[id],()->open(id)).setOnLongClickListener(v->{pick(id);return true;});
  }
  View hit(int x,int y,int w,int h,String title,Runnable action){
   View v=new View(getContext());v.setContentDescription(title);v.setFocusable(true);
   GradientDrawable mask=new GradientDrawable();mask.setCornerRadius(24);mask.setColor(Color.WHITE);
   v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55ffffff),null,mask));v.setOnClickListener(t->action.run());
   v.setTag(new Rect(x,y,x+w,y+h));addView(v);return v;
  }
  float sx,sy,dy;
  @Override protected void onMeasure(int ws,int hs){
   int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);setMeasuredDimension(w,h);
   sx=w/1280f;sy=Math.min(h/660f,sx);dy=(h-660*sy)/2;
   for(int i=0;i<getChildCount();i++){
    View v=getChildAt(i);Rect a=(Rect)v.getTag();
    v.measure(MeasureSpec.makeMeasureSpec(Math.round(a.width()*sx),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(a.height()*sy),MeasureSpec.EXACTLY));
   }
  }
  @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
   for(int i=0;i<getChildCount();i++){
    View v=getChildAt(i);Rect a=(Rect)v.getTag();int x=Math.round(a.left*sx),y=Math.round(a.top*sy+dy);
    v.layout(x,y,x+v.getMeasuredWidth(),y+v.getMeasuredHeight());
   }
  }
  void fit(Canvas c,String s,int x,int y,int size,int min,int width){
   p.setTextSize(size);
   float actual=p.measureText(s);
   if(actual>width)p.setTextSize(Math.max(min,size*width/actual));
   c.drawText(TextUtils.ellipsize(s,new android.text.TextPaint(p),width,TextUtils.TruncateAt.END).toString(),x,y,p);
  }
  @Override protected void onDraw(Canvas c){
   super.onDraw(c);c.save();c.translate(0,dy);c.scale(sx,sy);
   long now=SystemClock.uptimeMillis();
   float dim=Math.max(0,sky.value(now));
   if(image!=null)c.drawBitmap(image,null,full,p);
   renderSky(c,dim);
   blend.setColor(red()?0xff210d13:0xff0b232b);
   if(ribbon.playing){
    c.drawRoundRect(995,378,1005,414,3,3,blend);c.drawRoundRect(1013,378,1023,414,3,3,blend);
   }else c.drawPath(playShape,blend);
   if(speed.active(now)||sky.active(now))postInvalidateOnAnimation();
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(43);p.setColor(0xfff2f7fa);c.drawText(time,37,62,p);
   drawSpeed(c,now);
   p.setTextSize(34);c.drawText("км/ч",74,313,p);
   p.setTextSize(24);p.setColor(red()?0xffff7469:0xff76e6d3);c.drawCircle(195,303,6,p);
   if(digits.equals("—"))p.setColor(0xfff2f7fa);
   c.drawText(signal,212,311,p);
   p.setTypeface(Typeface.DEFAULT);p.setTextSize(24);p.setColor(0xffd9ebf2);c.drawText(date,195,56,p);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setColor(red()?0xffff8076:0xff76e6d3);
   c.drawCircle(813,129,5,p);
   fit(c,track!=null?track.source:sessions.disconnected()?"Bluetooth отключён":sessions.hasTarget()?"Пауза":permitted?"Ждём воспроизведения":"Включить названия треков",830,136,20,18,383);
   drawDock(c);
   Track visible=captions.visible(now);
   int alpha=Math.round(captions.opacity(now)*255);
   c.clipRect(795,225,1225,332);
   c.translate(0,captions.offset(now));
   p.setColor(0xfff2f7fa);p.setAlpha(alpha);
   fit(c,visible!=null?visible.heading():"Музыка",807,268,36,25,367);
   p.setTypeface(Typeface.DEFAULT);p.setColor(0xffc7d8e1);p.setAlpha(alpha);
   fit(c,visible!=null?visible.detail():player,809,310,25,21,402);
   p.setAlpha(255);
   if(captions.active(now))postInvalidateOnAnimation();
   c.restore();
  }
 }
}
