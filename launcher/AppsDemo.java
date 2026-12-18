import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;
public class AppsDemo {
 static Graphics2D g;
 static final int white=0xf2f7fa, dark=0x100f15;
 static void col(int c){g.setColor(new Color(c));}
 static void pen(float s){g.setStroke(new BasicStroke(s,1,1));}
 static void line(int...a){Path2D p=new Path2D.Float();p.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)p.lineTo(a[i],a[i+1]);g.draw(p);}
 static void poly(int c,int...a){col(c);Polygon p=new Polygon();for(int i=0;i<a.length;i+=2)p.addPoint(a[i],a[i+1]);g.fill(p);}
 static void rect(int c,int x,int y,int w,int h,int r){col(c);g.fillRoundRect(x,y,w,h,2*r,2*r);}
 static void dot(int c,int x,int y,int r){col(c);g.fillOval(x-r,y-r,2*r,2*r);}
 static void tile(int c1,int c2){g.setPaint(new GradientPaint(24,1,new Color(c1),48,76,new Color(c2)));g.fillRoundRect(1,1,74,74,34,34);}
 static void text(String t,int x,int y,int size,boolean bold,boolean center,int c){
  col(c);g.setFont(new Font("Segoe UI",bold?1:0,size));
  g.drawString(t,center?x-g.getFontMetrics().stringWidth(t)/2:x,y);
 }
 static void gear(int x,int y,int r,int c,int bg){
  dot(c,x,y,r-4);
  for(int j=0;j<8;j++){rect(c,x-r/5,y-r,2*(r/5),r/2,2);g.rotate(Math.PI/4,x,y);}
  dot(bg,x,y,(int)(r*.38));
 }
 static void bluetooth(){line(23,23,53,52,37,66,37,10,53,24,23,53);}
 static void icon(int i){
  pen(4);col(0xffffff);
  switch(i){
   case 0:
    tile(0x9de947,0x3bb524);g.setClip(new RoundRectangle2D.Double(1,1,74,74,34,34));
    poly(0xffcb37,1,40,48,20,76,45,75,76,1,76);poly(0x4ab6f9,56,30,76,22,76,76,48,76);
    col(white);pen(6);line(0,43,47,24,80,40);line(48,24,44,77);
    dot(0xffffff,38,34,20);dot(0x202426,38,34,13);poly(0x202426,34,43,44,43,38,55);break;
   case 1:
    tile(0x53cafa,0x1452ed);col(0xffffff);pen(5);bluetooth();break;
   case 2:
    tile(0x3147df,0x0b1c8b);
    col(0x56fbff);pen(5);g.drawOval(14,10,48,48);line(26,35,30,23,38,39,46,23,50,35);line(28,57,38,67,48,57);break;
   case 3:
    dot(0xfbbc05,38,38,37);col(0x34a853);g.fillArc(1,1,74,74,150,119);col(0xea4335);g.fillArc(1,1,74,74,30,121);
    poly(0xea4335,9,15,68,17,71,22,36,22,25,42);poly(0x34a853,5,21,28,74,42,55,23,51);poly(0xfbbc05,52,28,71,22,38,74,33,74);
    dot(0xffffff,38,38,18);dot(0x1a73e8,38,38,14);break;
   case 4:
    dot(0x1ed760,38,38,37);col(0x101715);
    for(int k=0;k<3;k++){pen(6-k);g.draw(new QuadCurve2D.Float(15+3*k,27+k*11,38,19+k*11,61-3*k,30+k*11));}break;
   case 5:
    tile(0xffffff,0xdfebff);
    int[] bars={18,36,52,32,20},colors={0x2493fc,0x3455f9,0x16b8f5,0x04cdc1,0x4ed654};
    for(int k=0;k<5;k++)rect(colors[k],12+k*11,38-bars[k]/2,8,bars[k],4);break;
   case 6:
    tile(0x914bff,0x3037ee);dot(0xffffff,38,38,26);poly(0x7044f5,31,24,54,38,31,52);break;
   case 7:
    tile(0xff8551,0xe53c77);dot(0xffde90,50,23,8);poly(0xffffff,10,56,28,30,42,46,51,36,66,56);break;
   case 8:
    tile(0x506178,0x172636);col(white);pen(5);g.drawOval(11,11,54,54);line(12,33,26,33,38,40,51,33,64,33);line(38,42,38,64);dot(white,38,38,11);dot(0x334052,38,38,6);break;
   case 9:
    tile(0xff7989,0xdd1756);poly(0xffffff,27,21,57,14,57,51,52,51,52,24,32,29,32,56,27,56);dot(0xffffff,23,55,9);dot(0xffffff,48,49,9);break;
   case 10:
    tile(0xffffff,0xedf2fb);poly(0xe38600,12,26,67,10,47,66,37,38);poly(0xffc600,10,25,67,10,37,38);poly(0xffad00,37,38,67,10,46,63);break;
   case 11:
    tile(0x69beff,0x285ac7);gear(38,38,29,0xe2edff,0x3363ae);break;
   case 12:
    tile(0x4d83de,0x152875);gear(50,27,21,0xffbc47,0x324697);
    poly(0xffc44e,8,47,17,28,46,28,55,47);poly(0x24316c,17,42,21,33,42,33,46,42);
    rect(0xffbe43,8,43,48,19,5);rect(0x2a3056,13,48,10,4,2);rect(0x2a3056,41,48,10,4,2);rect(0xffbe43,11,57,8,9,3);rect(0xffbe43,45,57,8,9,3);break;
   case 13:
    tile(0x1397ff,0x4bbaff);dot(0xffdc61,49,28,16);dot(white,23,45,12);dot(white,36,38,16);dot(white,51,46,11);rect(white,21,43,30,14,5);break;
   case 14:
    tile(0xffac43,0xf14c29);col(white);line(13,27,53,11);rect(white,11,26,54,35,6);dot(0xf45c30,48,43,12);dot(white,48,43,7);rect(0xf45c30,17,38,12,4,2);rect(0xf45c30,17,46,9,4,2);break;
   case 15:
    rect(0xffaa18,3,11,33,27,6);rect(0xffaa18,3,18,70,47,7);rect(0xffebad,8,24,60,29,3);rect(0xffd05a,3,29,70,37,7);break;
   case 16:
    dot(0x4b8aff,38,38,37);dot(white,38,38,29);col(0x293562);pen(4);line(38,18,38,38,52,46);dot(0xe94e2e,38,38,3);break;
   case 17:
    tile(0x101010,0x020202);for(int k=0;k<13;k++){poly(0xffdc18,31,34,38,6+(k%3)*3,44,44,36,45);g.rotate(2*Math.PI/13,38,38);}dot(0xffdc18,38,38,13);break;
  }
 }

 static void start(BufferedImage b){
  g=b.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 }
 static void button(double press){
  Graphics2D parent=g;g=(Graphics2D)g.create();
  g.translate(1128,48.5);g.scale(1-.05*press,1-.05*press);g.translate(-124,-34.5);
  g.setPaint(new GradientPaint(0,0,new Color(0xffa096),248,0,new Color(0xff7469)));
  g.fillRoundRect(0,0,248,69,69,69);
  dot(0x30161b,34,34,25);
  poly(0xffa096,20,33,34,21,48,33,46,35,46,46,44,48,37,48,37,38,31,38,31,48,24,48,22,46,22,35);
  text("На главную",148,43,25,true,true,0x2a1118);
  if(press>0){
   g.setClip(new RoundRectangle2D.Double(0,0,248,69,69,69));
   g.setColor(new Color(255,255,255,(int)(68*press)));
   g.fillOval((int)(158-160*press),(int)(34-160*press),(int)(320*press),(int)(320*press));
  }
  g.dispose();g=parent;
 }
 static BufferedImage apps(boolean reordered){
  String[] names={"2ГИС","Bluetooth","CarMate","Chrome","Spotify","Voice","Видео","Галерея","Кнопки руля","Музыка","Навигатор","Настройки","Настройки авто","Погода","Радио","Файлы","Часы","Я.Музыка"};
  BufferedImage page=new BufferedImage(1280,660,1);start(page);
  rect(dark,0,0,1280,660,0);
  text("Все приложения",42,60,34,true,false,white);
  button(0);
  for(int slot=0;slot<18;slot++){
   int i=reordered?(slot+17)%18:slot;
   int left=28+(slot%6)*206,y=97+slot/6*188;
   rect(0x22202d,left,y,192,174,19);
   Graphics2D parent=g;g=(Graphics2D)g.create();g.translate(left+58,y+14);icon(i);g.dispose();g=parent;
   text(names[i],left+96,y+126,22,false,true,white);
  }
  g.dispose();return page;
 }
 static BufferedImage dragging(BufferedImage sheet,double p){
  BufferedImage b=new BufferedImage(1280,660,1);start(b);g.drawImage(sheet,0,0,null);
  rect(dark,32,14,930,70,0);
  text("←  К левому краю, чтобы добавить на главную",42,60,34,true,false,white);
  int x=(int)Math.round(1154-1112*p),y=(int)Math.round(560-194*p);
  int col=Math.max(0,Math.min(5,(x-21)/206)),row=Math.max(0,Math.min(2,(y-90)/188));
  g.setColor(new Color(0xbb101018,true));g.fillRoundRect(1058,473,192,174,30,30);
  rect(0xff857b,0,90,x<71?14:7,556,4);
  pen(4);col(0xff857b);if(x>=71)g.drawRoundRect(30+206*col,99+188*row,188,170,28,28);
  g.translate(Math.max(77,x),y-28);g.scale(.79,.79);g.setColor(new Color(0x66000000,true));
  g.fillRoundRect(-101,-89,202,186,46,46);
  g.setClip(new RoundRectangle2D.Double(-96,-87,192,174,38,38));
  g.drawImage(sheet,-96,-87,96,87,1058,473,1250,647,null);
  g.setClip(null);pen(3);col(0xff857b);g.drawRoundRect(-96,-87,192,174,38,38);
  g.dispose();return b;
 }
 static BufferedImage place(BufferedImage home,BufferedImage sheet,double p,boolean done){
  BufferedImage b=new BufferedImage(1280,660,1);start(b);g.drawImage(home,0,0,null);
  if(done){
   rect(0x211f27,278,500,228,132,22);
   Graphics2D parent=g;g=(Graphics2D)g.create();g.translate(361,514);g.scale(62./76,62./76);icon(17);g.dispose();g=parent;
   text("Я.Музыка",392,610,25,true,true,white);
  }else{
   g.setColor(new Color(0x9a080b11,true));g.fillRect(0,0,1280,494);
   rect(0x211f27,150,191,980,127,30);
   text("Отпустите на одной из пяти кнопок",640,244,34,true,true,white);
   text("Чтобы отменить, отпустите выше нижнего ряда",640,284,23,false,true,0xc7d8e1);
   int x=(int)Math.round(42+350*p),y=(int)Math.round(366+200*p);
   for(int i=0;i<5;i++){
    int left=30+248*i;
    boolean active=x>=left&&x<left+228&&y>=500;
    g.setColor(new Color(active?0xffff857b:0x78ff857b,true));pen(active?6:2);
    g.drawRoundRect(left,500,228,132,44,44);
   }
   g.translate(Math.max(77,x),y-143);g.scale(.75,.75);
   g.setClip(new RoundRectangle2D.Double(-96,-87,192,174,38,38));
   g.drawImage(sheet,-96,-87,96,87,1058,473,1250,647,null);
   g.setClip(null);pen(3);col(0xff857b);g.drawRoundRect(-96,-87,192,174,38,38);
  }
  g.dispose();return b;
 }
 static BufferedImage frame(BufferedImage home,BufferedImage sheet,double p,int w){
  BufferedImage b=new BufferedImage(w,w*9/16,1);
  start(b);g.scale(w/1280.,w/1280.);
  int x=-(int)Math.round(1280*p);
  g.drawImage(sheet,x+1280,60,null);
  g.drawImage(home,x,60,null);
  rect(0x09090f,0,0,1280,60,0);
  col(white);pen(3);line(42,44,42,26,56,14,70,26,70,44,42,44);line(50,37,62,37);
  g.drawRect(875,19,30,22);line(881,18,881,16);line(899,18,899,16);pen(2);line(880,30,886,30);line(894,30,900,30);line(897,27,897,33);
  text("14.3V",913,37,18,true,false,white);
  Graphics2D old=g;g=(Graphics2D)g.create();g.translate(965,8);g.scale(.57,.57);pen(5);bluetooth();g.dispose();g=old;
  pen(3);g.drawOval(1006,16,19,19);line(1008,32,1016,45,1023,32);dot(white,1016,25,3);
  text("22:11",1037,42,34,true,false,white);
  g.drawRect(1140,16,21,24);line(1147,46,1168,46,1168,22);
  line(1224,23,1240,23);line(1230,16,1223,23,1230,30);g.drawArc(1230,23,22,20,-90,180);line(1229,43,1241,43);
  g.dispose();return b;
 }
 public static void main(String[] args)throws Exception{
  BufferedImage home=ImageIO.read(new File("Moon.png")).getSubimage(0,30,1280,660),sheet=apps(false),after=place(home,sheet,1,true);
  String prefix="../../outputs/Drivee-1.11-dock";
  ImageIO.write(frame(after,sheet,0,1280),"png",new File(prefix+".png"));
  ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
  try(ImageOutputStream out=ImageIO.createImageOutputStream(new File(prefix+".gif"))){
   writer.setOutput(out);writer.prepareWriteSequence(null);
   for(int j=0;j<62;j++){
    double t=j<=18?j/18.0:j<44?1:Math.max(0,1-(j-43)/5.);
    double f=j<44?(j-19)/24.0:Math.max(0,(j-48)/12.);
    BufferedImage page=j<19?sheet:j<44?dragging(sheet,f*f*(3-2*f)):dragging(sheet,1);
    BufferedImage dashboard=j<44?home:j<61?place(home,sheet,f*f*(3-2*f),false):after;
    BufferedImage img=frame(dashboard,page,t*t*(3-2*t),800);
    IIOMetadata md=writer.getDefaultImageMetadata(new ImageTypeSpecifier(img),null);
    String format=md.getNativeMetadataFormatName();
    IIOMetadataNode root=(IIOMetadataNode)md.getAsTree(format);
    IIOMetadataNode control=(IIOMetadataNode)root.getElementsByTagName("GraphicControlExtension").item(0);
    control.setAttribute("delayTime",j==0?"90":j==18?"95":j==19?"40":j==43?"32":j==48?"45":j==60?"40":j==61?"200":"4");control.setAttribute("disposalMethod","none");
    if(j==0){
     IIOMetadataNode apps=new IIOMetadataNode("ApplicationExtensions"),loop=new IIOMetadataNode("ApplicationExtension");
     loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");
     loop.setUserObject(new byte[]{1,0,0});apps.appendChild(loop);root.appendChild(apps);
    }
    md.setFromTree(format,root);writer.writeToSequence(new IIOImage(img,null,md),null);
   }
   writer.endWriteSequence();
  }
  writer.dispose();
  ImageReader reader=ImageIO.getImageReadersByFormatName("gif").next();
  try(ImageInputStream src=ImageIO.createImageInputStream(new File(prefix+".gif"))){
   reader.setInput(src);
   if(reader.getNumImages(true)!=62)throw new AssertionError();
   ImageIO.write(reader.read(60),"png",new File("Moving.png"));
   ImageIO.write(reader.read(9),"png",new File("HalfSwipe.png"));
  }
  reader.dispose();
 }
}
