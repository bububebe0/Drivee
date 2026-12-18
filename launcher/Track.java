package local.sever.rio;

final class Track {
 final String title,artist,source;
 static String clean(String value){
  if(value==null)return "";
  String s=value.replace('\n',' ').replace('\r',' ').replace('\t',' ').trim();
  return s.equalsIgnoreCase("<unknown>")||s.equalsIgnoreCase("unknown")||s.equalsIgnoreCase("null")?"":s;
 }
 static String first(String... values){
  for(String value:values){
   String s=clean(value);
   if(!s.isEmpty())return s;
  }
  return "";
 }
 Track(String app,String name,String displayName,String performer,String displayArtist,String albumArtist){
  source=first(app,"Медиаплеер");
  title=first(name,displayName);
  String a=first(performer,displayArtist,albumArtist);
  artist=title.equalsIgnoreCase(a)?"":a;
 }
 String heading(){return title.isEmpty()?source:title;}
 String detail(){
  if(!artist.isEmpty())return artist;
  if(title.isEmpty())return "Нет данных о треке";
  return "";
 }
}
