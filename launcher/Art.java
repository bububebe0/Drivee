import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.Random;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
import static local.sever.rio.SkyPhase.*;
public class Art{
 static Graphics2D g;
 static Random r=new Random(489);
 static boolean red,night;
 static Color c(String hex){
 if(night)switch(hex){
 case "102939":hex="080f25";break;case "34627a":hex="172b57";break;
 case "de9984":hex="49568b";break;case "ffd291":hex="9186ab";break;
 case "626079":hex="283456";break;case "ca897e":hex="65769e";break;
 case "906572":hex="455175";break;case "af7e73":hex="58749c";break;
 }
 if(red) switch(hex){
 case "76e6d3":case "73e5d4":hex="ff7469";break;
 case "15232e":hex="211f27";break;
 case "1c3440":case "243946":hex="3b2831";break;
 case "091119":hex="100f15";break;
 case "34627a":hex="754356";break;
 case "102939":hex="211c32";break;
 case "0b232b":hex="210d13";break;
 }
 return Color.decode("#"+hex);}
 static void col(String s){g.setColor(c(s));}
 static void pen(float w){g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));}
 static void box(int x,int y,int w,int h,int radius,String color){col(color);g.fillRoundRect(x,y,w,h,radius*2,radius*2);}
 static void circ(int x,int y,int d){g.fillOval(x-d,y-d,d*2,d*2);}
 static void ring(int x,int y,int d){g.drawOval(x-d,y-d,d*2,d*2);}
 static Path2D path(double... p){Path2D a=new Path2D.Double();a.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)a.lineTo(p[i],p[i+1]);return a;}
 static void line(double... p){g.draw(path(p));}
 static void fill(double... p){g.fill(path(p));}
 static void label(String s,int x,int y,int size,boolean bold,boolean center,String color){
 col(color);g.setFont(new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,size));g.drawString(s,x-(center?g.getFontMetrics().stringWidth(s)/2:0),y);}
 static void fade(int x,int y,int x2,int y2,Color a,Color b){g.setPaint(new GradientPaint(x,y,a,x2,y2,b));}
 static void edge(Path2D p,double x,double y,double X,double Y,double v){
 if(X-x<1.6){p.lineTo(X,Y);return;}
 double mid=(x+X)/2,h=(y+Y)/2+v*(r.nextDouble()-.5);
 edge(p,x,y,mid,h,v*.62);edge(p,mid,h,X,Y,v*.62);}
 static void mountains(String a,String b,int... pts){
 Path2D p=path(0,400,0,pts[1]);for(int i=2;i<pts.length;i+=2)edge(p,pts[i-2],pts[i-1],pts[i],pts[i+1],(pts[i]-pts[i-2])*.34);
 p.lineTo(720,400);p.closePath();fade(0,120,0,305,c(a),c(b));g.fill(p);}
 static void vista(){
 g.setClip(new RoundRectangle2D.Double(0,0,720,388,56,56));
 g.setPaint(new LinearGradientPaint(0,0,0,275,new float[]{0,.44f,.83f,1},new Color[]{c("102939"),c("34627a"),c("de9984"),c("ffd291")}));g.fillRect(0,0,720,388);
 for(int i=0;i<165;i++){int x=r.nextInt(720),y=r.nextInt(136);g.setColor(new Color(255,255,255,r.nextInt(160)+32));g.fillOval(x,y,i%9==0?2:1,1);}
 if(night){
 Random sky=new Random(416);
 for(int i=0;i<230;i++){int x=sky.nextInt(720),y=sky.nextInt(192);
 g.setColor(new Color(201,226,255,32+sky.nextInt(132)));g.fillOval(x,y,2,2);}
 // The bright stars are rendered by Starlight.
 g.setPaint(new RadialGradientPaint(X,Y,166,new float[]{0,.23f,.31f,.55f,1},new Color[]{
 new Color(161,208,255,225),new Color(141,197,255,176),new Color(105,175,255,118),new Color(83,133,239,61),new Color(77,102,231,0)}));
 g.fillRect(0,0,720,345);
 g.setPaint(new RadialGradientPaint(X-20,Y+12,68,new float[]{0,.52f,1},new Color[]{c("f7feff"),c("dfedff"),c("a9d2fa")}));
 circ(X,Y,R);
 for(int[] p:new int[][]{{-29,3,4},{-22,9,2},{-15,23,5},{-9,28,2},{6,31,3},{-30,-6,2},{-18,18,2}}){
  g.setColor(new Color(114,159,218,49));circ(X+p[0],Y+p[1],p[2]);
 }
 }else{
 g.setPaint(new RadialGradientPaint(X,Y,194,new float[]{0,.22f,.45f,1},new Color[]{c("ffdf98"),new Color(255,172,86,190),new Color(255,133,63,90),new Color(255,166,91,0)}));g.fillRect(0,0,720,375);
 fade(0,Y-R,0,Y+R,c("fffbe2"),c("ffe6a3"));circ(X,Y,R);
 }
 mountains("626079","ca897e",0,160,145,116,237,192,316,150,392,216,416,199,476,233,540,196,592,223,720,100);
 mountains("2b435a","906572",0,154,200,248,298,194,336,222,371,216,448,254,505,246,551,205,565,212,623,151,675,192,720,130);
 mountains("142e42","364b61",0,181,173,120,247,189,292,181,345,231,369,226,468,267,541,246,620,214,674,161,720,154);
 mountains("0c2231","203849",0,102,92,170,134,165,256,239,343,249,418,272,515,267,592,241,662,216,720,157);
 fade(0,271,0,386,c("af7e73"),c("122f40"));g.fillRect(0,271,720,118);
 for(int i=0;i<1600;i++){
 int x=r.nextInt(720),y=271+r.nextInt(120);int dist=abs(x-X);
 g.setColor(dist<r.nextInt(70)?new Color(night?174:255,209,night?255:139,r.nextInt(83)):new Color(23,51,70,r.nextInt(98)));int length=r.nextInt(40)+1;g.fillRect(x-length/2,y,length,1);}
 g.setPaint(new LinearGradientPaint(X-58,0,X+58,0,new float[]{0,.5f,1},
    new Color[]{new Color(235,235,255,0),night?new Color(151,204,255,55):new Color(255,199,89,58),new Color(235,235,255,0)}));
 g.fillRect(X-58,271,116,117);

 }
 static void trees(int start,int end,int from,int to,int height){
 for(int i=start;i<end;i+=2){double t=(double)(i-start)/(end-start);int y=(int)(from+t*(to-from));double h=(.12+r.nextDouble())*height*(abs(.5-t)+.3);fill(i-h*.17,y+3,i,y-h,i+h*.17,y+3);}}
 static void draw(BufferedImage b){
 g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);}
 static void mark(){
 col("73e5d4");fill(0,32,18,0,36,32,18,22);col("0b1922");fill(18,10,18,22,28,27);}
 public static void main(String[] args)throws Exception{
 red=args.length>0&&!args[0].equals("mint");night=args.length>1;
 BufferedImage img=new BufferedImage(2560,1320,BufferedImage.TYPE_INT_RGB);draw(img);g.scale(2,2);
 String white="f2f7fa",mint="76e6d3",card="15232e",bg="091119";
 box(0,0,1280,660,0,bg);
 label("Яркость",951,55,22,false,false,white);
 col("304251");line(1069,34,1069,60);col(mint);for(int i=0;i<3;i++){int x=1110+i*10,y=i==1?54:41;line(x,34,x,y-4);line(x,y+4,x,60);ring(x,y,3);}
 label("Настройки",1150,55,21,false,false,white);
 Graphics2D saved=g;g=(Graphics2D)g.create();g.translate(30,94);vista();
 col("0d2230");fill(0,192,282,260,409,317,507,362,611,388,0,388);trees(0,409,203,318,65);
 fill(487,388,569,340,671,304,720,264,720,388);trees(569,725,342,274,58);
 col("091c27");fill(540,388,665,336,720,312,720,388);trees(567,725,382,314,115);
 fade(40,0,490,0,new Color(5,19,29,234),new Color(5,19,29,0));g.fillRect(0,0,720,388);
 box(36,277,256,76,38,mint);col("0b232b");fill(68,329,82,299,96,329,82,323);label("Навигация",113,324,26,true,false,"0b232b");
 g.dispose();g=saved;
 box(768,94,482,388,28,card);
 col("91b7c1");pen(3);line(1193,246,1205,258,1193,270);
 col("243946");circ(866,396,39);circ(1152,396,39);col(mint);circ(1009,396,49);
 col(white);fill(875,383,875,409,856,396);fill(1143,383,1143,409,1162,396);pen(4);line(855,385,855,407);line(1163,385,1163,407);
 String[] names={"Bluetooth","Радио","Кнопки руля","Автомобиль","Приложения"};
 for(int i=0;i<5;i++){int x=30+248*i;box(x,500,228,132,22,i==4?"1c3440":card);g.translate(x+114,545);col(mint);pen(3.3f);
 switch(i){
 case 0:line(-13,-12,11,10,0,21,0,-21,11,-10,-13,12);break;
 case 1:g.drawRoundRect(-21,-10,42,28,9,9);line(-18,-10,11,-22);ring(8,4,7);line(-14,1,-7,1);line(-14,8,-9,8);break;
 case 2:ring(0,0,21);ring(0,0,5);line(-20,-4,-9,-4,-4,-2);line(20,-4,9,-4,4,-2);line(0,5,0,20);break;
 case 3:g.drawRoundRect(-22,-4,44,18,10,10);line(-17,-4,-12,-15,12,-15,17,-4);line(-16,14,-16,18);line(16,14,16,18);line(-15,4,-10,4);line(15,4,10,4);break;
 case 4:for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++)g.fillRoundRect(j*15-4,k*15-4,9,9,3,3);}
 g.translate(-x-114,-545);label(names[i],x+114,601,25,true,true,white);}
 g.dispose();
 BufferedImage base=new BufferedImage(1280,660,BufferedImage.TYPE_INT_RGB);draw(base);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(img,0,0,1280,660,null);g.dispose();
 new File("assets").mkdirs();if(night){ImageIO.write(base.getSubimage(30,94,720,388),"png",new File(red?"assets/night-red.png":"assets/night.png"));return;}ImageIO.write(base,"png",new File(red?"assets/rio.png":"assets/panel.png"));
 draw(base);label("22:11",37,62,43,true,false,white);label("Четверг, 17 декабря",195,56,24,false,false,"d9ebf2");
 label("68",65,256,154,true,false,white);label("км/ч",74,313,34,true,false,white);
 col(mint);circ(195,303,6);label("GPS",212,311,24,true,false,mint);
 col(mint);circ(813,129,5);label(red?"Яндекс Музыка":"Bluetooth",830,136,20,true,false,mint);
 label("Ночной маршрут",807,268,36,true,false,white);
 label("Полярный свет",809,310,25,false,false,"c7d8e1");g.dispose();
 BufferedImage out=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);draw(out);box(0,0,1280,720,0,bg);g.drawImage(base,0,30,null);g.dispose();ImageIO.write(out,"png",new File(red?"Rio.png":"Sever.png"));
 if(red)return;
 new File("res/drawable-nodpi").mkdirs();BufferedImage ic=new BufferedImage(192,192,BufferedImage.TYPE_INT_ARGB);draw(ic);box(0,0,192,192,48,card);g.translate(33,34);g.scale(3.5,3.5);mark();g.dispose();ImageIO.write(ic,"png",new File("res/drawable-nodpi/icon.png"));
 }
}
