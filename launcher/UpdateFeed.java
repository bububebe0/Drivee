package local.sever.rio;

import java.io.*;
import java.util.Properties;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;

/** Only contact this repository. No server-controlled URLs or filesystem paths. */
public final class UpdateFeed {
 static final String BASE="https://raw.githubusercontent.com/bububebe0/Drivee/main/updates/";
 static final int LIMIT=24*1024*1024;
 final int code,size;
 final String name,hash;
 static final class Invalid extends IOException {}
 interface Progress {void bytes(int n) throws IOException;}
 UpdateFeed(Properties p) throws Invalid {
  try{
   name=p.getProperty("version","");
   code=Integer.parseInt(p.getProperty("code",""));
   size=Integer.parseInt(p.getProperty("size",""));
   hash=p.getProperty("sha256","");
   if(code<1||size<1||size>LIMIT||!name.matches("[0-9]{1,5}([.][0-9]{1,5}){1,2}")||!hash.matches("[a-f0-9]{64}"))throw new Invalid();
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
 boolean newer(long installed){return code>installed;}
 static HttpsURLConnection connect(String file)throws IOException{
  HttpsURLConnection c=(HttpsURLConnection)new URL(BASE+file).openConnection();
  c.setConnectTimeout(12000);c.setReadTimeout(18000);
  c.setInstanceFollowRedirects(false);c.setUseCaches(false);
  c.setRequestProperty("Accept-Encoding","identity");
  c.setRequestProperty("Cache-Control","no-cache");
  c.setRequestProperty("User-Agent","Drivee-Android");
  try{
   int status=c.getResponseCode();
   if(status==404)throw new FileNotFoundException();
   if(status!=200)throw new IOException("HTTP "+status);
   return c;
  }catch(IOException e){c.disconnect();throw e;}
 }
 static UpdateFeed latest()throws IOException{
  HttpsURLConnection c=connect("stable.properties");
  try(InputStream in=c.getInputStream()){return parse(in);}
  finally{c.disconnect();}
 }
 void download(File file,Progress progress)throws IOException{
  HttpsURLConnection c=connect(filename());
  try(InputStream in=c.getInputStream();OutputStream out=new BufferedOutputStream(new FileOutputStream(file))){
   String digest=copy(in,out,size,progress);
   if(!hash.equals(digest)||file.length()!=size)throw new Invalid();
  }finally{c.disconnect();}
 }
 static String copy(InputStream in,OutputStream out,int limit,Progress progress)throws IOException{
  MessageDigest md;
  try{md=MessageDigest.getInstance("SHA-256");}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
  byte[] buf=new byte[16384];int total=0;
  long start=System.nanoTime();
  for(int n;(n=in.read(buf))!=-1;){
   if(Thread.currentThread().isInterrupted()||System.nanoTime()-start>120000000000L)throw new InterruptedIOException();
   if(n>limit-total)throw new Invalid();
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
