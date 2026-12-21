package local.sever.rio;
import java.io.*;
import java.net.URL;
import java.util.*;

public class UpdateFeedTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static UpdateFeed parse(String s)throws IOException{
  return UpdateFeed.parse(new ByteArrayInputStream(s.getBytes("UTF-8")));
 }
 static void bad(String s)throws Exception{
  try{parse(s);throw new AssertionError("Invalid metadata accepted");}catch(UpdateFeed.Invalid expected){}
 }
 static void blocked(URL from,String location)throws Exception{
  try{UpdateFeed.redirect(from,location);throw new AssertionError("Unexpected redirect accepted");}
  catch(UpdateFeed.Invalid expected){}
 }
 static void redirects(UpdateFeed feed)throws Exception{
  URL latest=new URL(UpdateFeed.MANIFEST);
  URL apk=new URL(feed.apkUrl());
  String prefix="https://github.com/bububebe0/Drivee/releases/download/v"+feed.name+"/";
  check(apk.toString().equals(prefix+"Drivee-"+feed.name+".apk"));
  URL tagged=UpdateFeed.redirect(latest,prefix+"stable.properties");
  String asset="https://release-assets.githubusercontent.com/github-production-release-asset/1/2?sig=a%2Bb%3D&n=1";
  check(UpdateFeed.redirect(tagged,asset).toString().equals(asset));
  check(UpdateFeed.redirect(apk,asset).toString().equals(asset));
  blocked(apk,null);blocked(apk,"");blocked(apk,"http://release-assets.githubusercontent.com/file");
  blocked(apk,"https://release-assets.githubusercontent.com.example.org/file");
  blocked(apk,"https://release-assets.githubusercontent.com@other.example/file");
  blocked(apk,"https://release-assets.githubusercontent.com:8443/file");
  blocked(latest,"https://github.com/other/Drivee/releases/download/v1.14/stable.properties");
  blocked(apk,prefix+"stable.properties");
  blocked(apk,"https://raw.githubusercontent.com/bububebe0/Drivee/main/updates/"+feed.filename());
  blocked(latest,"/bububebe0/Drivee/releases/download/v1.14/unexpected.apk");
 }
 public static void main(String[] args)throws Exception{
  File directory=new File(args[0]);
  UpdateFeed feed;
  try(InputStream in=new FileInputStream(new File(directory,"stable.properties"))){feed=UpdateFeed.parse(in);}
  File apk=new File(directory,feed.filename());
  redirects(feed);
  check(feed.backupUrl().equals("https://raw.githubusercontent.com/bububebe0/Drivee/v"+feed.name+"/updates/"+feed.filename()));
  int[] calls={0};
  String fallback=UpdateFeed.withBackup("primary","secondary",url->{
   calls[0]++;
   if(url.equals("primary"))throw new IOException();
   return url;
  });
  check(fallback.equals("secondary")&&calls[0]==2);
  check(UpdateFeed.withBackup("primary","secondary",url->url).equals("primary"));
  File temp=File.createTempFile("drivee-test-",".apk");
  try{
   UpdateFeed.withBackup("primary","secondary",url->{
    try(InputStream in=url.equals("primary")?new ByteArrayInputStream(new byte[8]):new FileInputStream(apk)){
     feed.save(in,temp,null);
    }
    return true;
   });
   check(feed.matches(temp));
   try{feed.save(new ByteArrayInputStream(new byte[feed.size]),temp,null);throw new AssertionError();}
   catch(UpdateFeed.Invalid expected){check(expected.getMessage().contains("SHA-256"));}
  }finally{temp.delete();}
  Thread.currentThread().interrupt();
  try{UpdateFeed.withBackup("primary","secondary",url->{if(!url.equals("primary"))throw new AssertionError();throw new InterruptedIOException();});throw new AssertionError();}
  catch(InterruptedIOException expected){Thread.interrupted();}
  check(feed.matches(apk));
  check(feed.newer(feed.code-1)&&!feed.newer(feed.code)&&!feed.newer(feed.code+1));
  String raw="code="+feed.code+"\nsize="+feed.size+"\nsha256="+feed.hash+"\nversion="+feed.name;
  bad("");bad(raw.replace(feed.name,"../test"));bad(raw.replace(feed.hash,"123"));
  bad(raw.replace("size="+feed.size,"size=250000000"));bad(raw.replace("code="+feed.code,"code=-1"));
  char[] tooMuch=new char[4100];bad(new String(tooMuch));
  char first=feed.hash.charAt(0);
  check(!parse(raw.replace(feed.hash,(first=='0'?"1":"0")+feed.hash.substring(1))).matches(apk));
  try(InputStream in=new FileInputStream(apk)){
   try{UpdateFeed.copy(in,new ByteArrayOutputStream(),feed.size-1,null);throw new AssertionError();}
   catch(UpdateFeed.Invalid expected){}
  }
  System.out.println("OK: "+feed.filename()+" / "+feed.hash+" / newer, equal, older, malformed, oversized, mismatched digest");
 }
}
