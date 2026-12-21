package local.sever.rio;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.io.*;
import java.util.Arrays;
import java.util.concurrent.*;

final class Updater {
 static final int SETTINGS=817;
 private final Dashboard host;
 private final ExecutorService queue=Executors.newSingleThreadExecutor();
 private UpdateFeed waiting;
 private volatile int generation;
 Updater(Dashboard context){host=context;}
 void stop(){generation++;queue.shutdownNow();}
 private static int flags(){return Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;}
 private static Signature[] signers(PackageInfo p){
  if(Build.VERSION.SDK_INT>=28)return p.signingInfo==null?null:p.signingInfo.getApkContentsSigners();
  return p.signatures;
 }
 private static long code(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
 private PackageInfo installed()throws PackageManager.NameNotFoundException{
  return host.getPackageManager().getPackageInfo(host.getPackageName(),flags());
 }
 private void verify(UpdateFeed feed,File file)throws Exception{
  PackageManager pm=host.getPackageManager();
  PackageInfo local=installed();
  PackageInfo next=pm.getPackageArchiveInfo(file.getAbsolutePath(),flags());
  // Some vendor builds omit SigningInfo for an archive. Still require an exact
  // match to the installed, single signing certificate before offering install.
  if(Build.VERSION.SDK_INT>=28&&(next==null||signers(next)==null||signers(local)==null)){
   PackageInfo old=pm.getPackageInfo(host.getPackageName(),PackageManager.GET_SIGNATURES);
   PackageInfo archive=pm.getPackageArchiveInfo(file.getAbsolutePath(),PackageManager.GET_SIGNATURES);
   if(next==null)next=archive;
   if(next==null)throw unreadable();
   verifySigners(signers(local)==null?old.signatures:signers(local),
                 signers(next)==null?(archive==null?null:archive.signatures):signers(next));
  }else{
   if(next==null)throw unreadable();
   verifySigners(signers(local),signers(next));
  }
  if(!local.packageName.equals(next.packageName))throw new UpdateFeed.Invalid("В файле другое приложение. Установка отменена.");
  if(!feed.newer(code(local)))throw new UpdateFeed.Invalid("Эта или более новая версия уже установлена.");
  if(code(next)!=feed.code||!feed.name.equals(next.versionName))
   throw new UpdateFeed.Invalid("Версия внутри APK не совпадает с выпуском "+feed.name+".");
  if(Build.VERSION.SDK_INT>=24&&next.applicationInfo!=null&&next.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)
   throw new UpdateFeed.Invalid("Эта версия требует более нового Android.");
 }
 private UpdateFeed.Invalid unreadable(){
  return new UpdateFeed.Invalid("Android не смог прочитать сведения об APK. Откройте официальный выпуск через браузер.");
 }
 private void verifySigners(Signature[] local,Signature[] next)throws UpdateFeed.Invalid{
  if(local==null||next==null||local.length==0||next.length==0)
   throw new UpdateFeed.Invalid("Android не вернул сертификат подписи. Установка отменена.");
  if(local.length!=1||local[0]==null||!Arrays.equals(local,next))
   throw new UpdateFeed.Invalid("Подпись APK отличается от установленного Drivee. Установка отменена.");
 }
 private boolean visible(int ticket,AlertDialog d){
  return generation==ticket&&!host.isDestroyed()&&!host.isFinishing()&&host.current==d&&d.isShowing();
 }
 private AlertDialog.Builder dialog(String message){
  return new AlertDialog.Builder(host).setTitle("Обновление «Drivee»").setMessage(message);
 }
 private interface Work { Runnable run(UpdateFeed.Progress report)throws Exception; }
 private void task(String title,Work work){
  final int ticket=++generation;
  host.show(dialog(title));
  final AlertDialog progress=host.current;
  Future<?> job=queue.submit(()->{
   try{
    Runnable result=work.run(n->{
     if(ticket!=generation)throw new InterruptedIOException();
    host.runOnUiThread(()->{if(visible(ticket,progress))progress.setMessage("Загрузка с GitHub…  "+n+" %");});
    });
    host.runOnUiThread(()->{if(visible(ticket,progress))result.run();});
   }catch(Exception e){
    String error=e instanceof UpdateFeed.Invalid?e.getMessage():
     e instanceof javax.net.ssl.SSLException?"Ошибка защищённого соединения. Проверьте дату и время магнитолы.":
     e instanceof java.net.UnknownHostException||e instanceof java.net.SocketTimeoutException?"GitHub не отвечает. Проверьте интернет или попробуйте другую сеть.":
     e instanceof FileNotFoundException?"Файлы обновления пока недоступны на GitHub. Повторите позже.":
     "Не удалось получить обновление. Проверьте интернет, дату на магнитоле и свободное место.";
    host.runOnUiThread(()->{if(visible(ticket,progress))host.show(dialog(error).setPositiveButton("Повторить",(d,i)->check()));});
   }
  });
  progress.setOnDismissListener(d->{if(generation==ticket){generation++;job.cancel(true);}});
 }
 void check(){
  task("Проверяем версию в GitHub Releases…",report->{
   PackageInfo local=installed();
   UpdateFeed feed=UpdateFeed.latest();
   if(!feed.newer(code(local)))return ()->host.show(dialog("Установлен «Drivee» "+local.versionName+". Новых версий нет."));
   String amount=String.format(Dashboard.RU,"%.2f",feed.size/1048576.0);
   return ()->host.show(dialog("Установлена версия "+local.versionName+". Доступна "+feed.name+" ("+amount+" МБ).")
     .setPositiveButton("Скачать",(d,i)->fetch(feed,false)));
  });
 }
 private void fetch(UpdateFeed feed,boolean afterPermission){
  task("Проверяем файл…",report->{
   File apk=UpdateProvider.file(host);
   if(!feed.matches(apk)){
    if(afterPermission)throw new UpdateFeed.Invalid("Файл обновления изменился или удалён. Скачайте его заново.");
    File part=File.createTempFile("sever-", ".apk",host.getCacheDir());
    try{
     final int[] last={-1};
     feed.download(part,n->{int pct=(int)(100L*n/feed.size);if(pct!=last[0]){report.bytes(pct);last[0]=pct;}});
     verify(feed,part);
     if(!part.renameTo(apk))throw new IOException();
    }finally{if(part.exists())part.delete();}
   }else verify(feed,apk);
   return ()->host.show(dialog("«Drivee» "+feed.name+" готов к установке. Устанавливайте на стоянке. Android запросит подтверждение.")
     .setPositiveButton("Установить",(d,i)->install(feed)));
  });
 }
 private void install(UpdateFeed feed){
  try{
   if(Build.VERSION.SDK_INT>=26&&!host.getPackageManager().canRequestPackageInstalls()){
    host.show(dialog("Разрешите «Drivee» установку приложений в настройках Android и вернитесь сюда.")
      .setPositiveButton("Открыть настройки",(d,i)->{
       try{
        waiting=feed;
        host.startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:"+host.getPackageName())),SETTINGS);
       }catch(RuntimeException e){waiting=null;unavailable();}
      }));
    return;
   }
   host.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(UpdateProvider.APK,UpdateProvider.MIME)
     .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
  }catch(RuntimeException e){unavailable();}
 }
 private void unavailable(){host.show(dialog("Установщик недоступен. Скачайте APK со страницы проекта и откройте через файловый менеджер."));}
 void permissionResult(){
  UpdateFeed feed=waiting;waiting=null;
  if(feed==null)return;
  if(Build.VERSION.SDK_INT>=26&&!host.getPackageManager().canRequestPackageInstalls()){
   host.show(dialog("Установка не разрешена. Текущая версия сохранена."));return;
  }
  fetch(feed,true);
 }
}
