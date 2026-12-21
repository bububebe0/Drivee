package local.sever.rio;

import java.io.*;
import java.util.Properties;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;

/** Read the latest published manifest, then pin the APK request to that tag. */
public final class UpdateFeed {
 static final String RELEASES="/bububebe0/Drivee/releases/";
 static final String BASE="https://github.com"+RELEASES;
 static final String MANIFEST=BASE+"latest/download/stable.properties";
 static final String RAW="https://raw.githubusercontent.com/bububebe0/Drivee/";
 static final String BACKUP=RAW+"main/updates/stable.properties";
 static final String VERSION="[0-9]{1,5}([.][0-9]{1,5}){1,2}";
 static final int MAX_REDIRECTS=4;
 static final int LIMIT=24*1024*1024;
 final int code,size;
 final String name,hash;
 static final class Invalid extends IOException {
  Invalid(){this("Не удалось прочитать описание версии на GitHub.");}
  Invalid(String reason){super(reason);}
 }
 interface Progress {void bytes(int n) throws IOException;}
 UpdateFeed(Properties p) throws Invalid {
  try{
   name=p.getProperty("version","");
   code=Integer.parseInt(p.getProperty("code",""));
   size=Integer.parseInt(p.getProperty("size",""));
   hash=p.getProperty("sha256","");
   if(code<1||size<1||size>LIMIT||!name.matches(VERSION)||!hash.matches("[a-f0-9]{64}"))throw new Invalid();
  }catch(NumberFormatException e){throw new Invalid();}
 }
 static UpdateFeed parse(InputStream input) throws IOException{
  ByteArrayOutputStream data=new ByteArrayOutputStream();
  copy(input,data,4096,null);
  Properties p=new Properties();
  try{p.load(new ByteArrayInputStream(data.toByteArray()));}
  catch(IllegalArgumentException ex){throw new Invalid();}
  return new UpdateFeed(p);
 }
 String filename(){return "Drivee-"+name+".apk";}
 String apkUrl(){return BASE+"download/v"+name+"/"+filename();}
 String backupUrl(){return RAW+"v"+name+"/updates/"+filename();}
 boolean newer(long installed){return code>installed;}
 static URL redirect(URL from,String location)throws Invalid{
  if(location==null||location.isEmpty())throw new Invalid("GitHub перенаправил запрос на неожиданный адрес.");
  try{
   URI next=from.toURI().resolve(new URI(location));
   if(!"https".equalsIgnoreCase(next.getScheme())||next.getRawFragment()!=null)throw new Invalid("GitHub перенаправил запрос на неожиданный адрес.");
   String host=next.getRawAuthority();
   // /latest/download resolves to a versioned manifest before the signed asset URL.
   boolean manifest=MANIFEST.equals(from.toExternalForm())&&"github.com".equalsIgnoreCase(host)
     &&next.getRawPath().matches(RELEASES+"download/v"+VERSION+"/stable[.]properties");
   if(!manifest&&!"release-assets.githubusercontent.com".equalsIgnoreCase(host))throw new Invalid("GitHub перенаправил запрос на неожиданный адрес.");
   return next.toURL();
  }catch(URISyntaxException|MalformedURLException|IllegalArgumentException ex){throw new Invalid("GitHub перенаправил запрос на неожиданный адрес.");}
 }
 private static HttpsURLConnection connect(String address)throws IOException{
  URL url=new URL(address);
  for(int hops=0;hops<=MAX_REDIRECTS;hops++){
   if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
   HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
   c.setConnectTimeout(12000);c.setReadTimeout(18000);
   c.setInstanceFollowRedirects(false);c.setUseCaches(false);
   c.setRequestProperty("Accept-Encoding","identity");
   c.setRequestProperty("Cache-Control","no-cache");
   c.setRequestProperty("User-Agent","Drivee-Android");
   boolean keep=false;
   try{
    int status=c.getResponseCode();
    if(status==200){keep=true;return c;}
    if(status==404)throw new FileNotFoundException();
    if(status!=301&&status!=302&&status!=303&&status!=307&&status!=308)throw new IOException("HTTP "+status);
    if("raw.githubusercontent.com".equalsIgnoreCase(url.getHost()))throw new Invalid("Неожиданный переход с резервного адреса.");
    url=redirect(url,c.getHeaderField("Location"));
   }finally{if(!keep)c.disconnect();}
  }
  throw new Invalid("GitHub перенаправил запрос на неожиданный адрес.");
 }
 interface Source<T>{T read(String address)throws IOException;}
 static <T> T withBackup(String primary,String backup,Source<T> source)throws IOException{
  try{return source.read(primary);}
  catch(IOException first){
   if(Thread.currentThread().isInterrupted())throw first;
   try{return source.read(backup);}
   catch(IOException second){
    if(first instanceof Invalid&&!(second instanceof Invalid))throw first;
    throw second;
   }
  }
 }
 static UpdateFeed latest()throws IOException{
  return withBackup(MANIFEST,BACKUP,address->{
   HttpsURLConnection c=connect(address);
   try(InputStream in=c.getInputStream()){return parse(in);}
   finally{c.disconnect();}
  });
 }
 void download(File file,Progress progress)throws IOException{
  withBackup(apkUrl(),backupUrl(),address->{
   if(progress!=null&&!address.equals(apkUrl()))progress.bytes(0);
   HttpsURLConnection c=connect(address);
   try(InputStream in=c.getInputStream()){save(in,file,progress);}
   finally{c.disconnect();}
   return true;
  });
 }
 void save(InputStream in,File file,Progress progress)throws IOException{
  String digest;
  try(OutputStream out=new BufferedOutputStream(new FileOutputStream(file))){
   digest=copy(in,out,size,progress);
  }
  if(file.length()!=size)throw new Invalid("APK скачан не полностью. Проверьте соединение и повторите загрузку.");
  if(!hash.equals(digest))throw new Invalid("Контрольная сумма APK не совпала с SHA-256 выпуска. Установка отменена.");
 }
 static String copy(InputStream in,OutputStream out,int limit,Progress progress)throws IOException{
  MessageDigest md;
  try{md=MessageDigest.getInstance("SHA-256");}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
  byte[] buf=new byte[16384];int total=0;
  long start=System.nanoTime();
  for(int n;(n=in.read(buf))!=-1;){
   if(Thread.currentThread().isInterrupted()||System.nanoTime()-start>120000000000L)throw new InterruptedIOException();
   if(n>limit-total)throw new Invalid("Полученный файл больше ожидаемого. Загрузка отменена.");
   md.update(buf,0,n);out.write(buf,0,n);total+=n;
   if(progress!=null)progress.bytes(total);
  }
  out.flush();
  StringBuilder s=new StringBuilder();
  for(byte b:md.digest())s.append(Integer.toHexString((b&255)|256).substring(1));
  return s.toString();
 }
 boolean matches(File f)throws IOException{
  if(!f.isFile()||f.length()!=size)return false;
  try(InputStream in=new FileInputStream(f)){
   return hash.equals(copy(in,new OutputStream(){
    public void write(int b){}
    public void write(byte[] b,int off,int len){}
   },size,null));
  }
 }
}
