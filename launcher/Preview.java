import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;
import local.sever.rio.Wave;
import local.sever.rio.SkyPhase;
import local.sever.rio.Starlight;
public class Preview {
 static final Starlight lights=new Starlight();
 static final class Lake implements Starlight.Sink {
  final Graphics2D g;
  Lake(Graphics2D parent){
   g=(Graphics2D)parent.create();g.translate(30,94);
  }
  public void star(float x,float y,float radius,float strength){
   if(radius<2){
    g.setColor(new Color(222,238,255,Math.round(225*strength)));
    float r=radius*(.5f+.55f*strength);
    g.fill(new Ellipse2D.Float(x-r,y-r,2*r,2*r));return;
   }
   Graphics2D s=(Graphics2D)g.create();s.translate(x,y);
   double k=radius*(.54+.6*strength)/5;s.scale(k,k);
   s.setComposite(AlphaComposite.SrcOver.derive(strength));
   s.setPaint(new RadialGradientPaint(0,0,15,new float[]{0,.32f,1},new Color[]{new Color(0xc2bbe0ff,true),new Color(0x5389bbff,true),new Color(0x00416ad8,true)}));
   s.fillOval(-15,-15,30,30);s.setColor(new Color(0xf0faff));
   s.fill(Art.path(-5,0,-.78,-.78,0,-6.5,.78,-.78,5,0,.78,.78,0,6.5,-.78,.78));
   s.fill(new Ellipse2D.Float(-1.3f,-1.3f,2.6f,2.6f));s.dispose();
  }
  public void glint(float x,float y,float len,float thick,int color,float strength){
   Line2D.Float line=new Line2D.Float(x,y,x+len,y);
   g.setColor(new Color(color));
   if(strength>.35f){
    g.setComposite(AlphaComposite.SrcOver.derive(strength*43/255));
    g.setStroke(new BasicStroke(thick*3,1,1));g.draw(line);
   }
   g.setComposite(AlphaComposite.SrcOver.derive(strength));
   g.setStroke(new BasicStroke(thick,1,1));g.draw(line);
  }
 }

 static final local.sever.rio.PreviewCaptions captions=new local.sever.rio.PreviewCaptions();
 static final Wave w=new Wave();
 static void draw(Graphics2D g,int ms,boolean red){
  w.frame(ms);
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setStroke(new BasicStroke(1.35f));
  for(int i=0;i<Wave.COUNT;i++){
   Path2D p=new Path2D.Float();
   p.moveTo(0,w.y(0,i));p.curveTo(80,w.y(1,i),161,w.y(2,i),241,w.y(3,i));
   p.curveTo(321,w.y(4,i),402,w.y(5,i),482,w.y(6,i));
   g.setColor(new Color(w.color(i,red),true));g.draw(p);
  }
 }

 static BufferedImage panel,night;
 static BufferedImage render(float dim,int speed,int ms,boolean playing,float energy){
  BufferedImage out=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);
  Art.red=true;Art.draw(out);
  Graphics2D g=Art.g;
  Art.box(0,0,1280,720,0,"091119");g.translate(0,30);g.drawImage(panel,0,0,null);
  g.setComposite(AlphaComposite.SrcOver.derive(dim));g.drawImage(night,30,94,null);
  g.setComposite(AlphaComposite.SrcOver);
  float cover=SkyPhase.cover(dim),d=SkyPhase.distance(cover),half=SkyPhase.halfAngle(d);
  Path2D shadow=new Path2D.Float();
  if(cover>0){
   shadow.append(new Arc2D.Float(-1,-1,2,2,half,-2*half,Arc2D.OPEN),false);
   shadow.append(new Arc2D.Float(d-1,-1,2,2,half-180,-2*half,Arc2D.OPEN),true);
   shadow.closePath();
  }
  Graphics2D layer=(Graphics2D)g.create();
  layer.translate(30+SkyPhase.X,94+SkyPhase.Y);
  layer.rotate(Math.toRadians(SkyPhase.TILT));layer.scale(SkyPhase.R,SkyPhase.R);
  layer.setComposite(AlphaComposite.SrcOver.derive(SkyPhase.shade(cover)));
  layer.setPaint(new RadialGradientPaint(0,0,1,new float[]{0,.73f,.96f,1},new Color[]{new Color(0x233e6b),new Color(0x304f84),new Color(0x466ca0),new Color(0x92b8e3)}));
  layer.fill(shadow);layer.dispose();
  layer=(Graphics2D)g.create();layer.translate(918,47);
  float rays=SkyPhase.rays(dim),size=10+7*dim;
  layer.setColor(new Color(0xff7469));layer.setStroke(new BasicStroke(2.5f,1,1));
  layer.setComposite(AlphaComposite.SrcOver.derive(rays));
  layer.rotate(Math.PI/4*dim);
  for(int i=0;i<8;i++){layer.draw(new Line2D.Float(0,-16,0,-16-3*rays));layer.rotate(Math.PI/4);}
  layer.rotate(-Math.PI/4*dim);layer.setComposite(AlphaComposite.SrcOver);
  layer.setColor(new Color(SkyPhase.tint(0xffff7469,dim)));layer.fill(new Ellipse2D.Float(-size,-size,2*size,2*size));
  layer.rotate(Math.toRadians(SkyPhase.TILT));layer.scale(size,size);
  layer.setColor(new Color(0x100f15));layer.fill(shadow);layer.dispose();
  Lake lake=new Lake(g);lights.frame(ms,dim,lake);lake.g.dispose();
  String white="f2f7fa",mint="76e6d3";
  Art.label("22:11",37,62,43,true,false,white);Art.label("Четверг, 17 декабря",195,56,24,false,false,"d9ebf2");
  Art.label(Integer.toString(speed),65,256,154,true,false,white);Art.label("км/ч",74,313,34,true,false,white);
  Art.col(mint);Art.circ(195,303,6);Art.label("GPS",212,311,24,true,false,mint);
  Art.col(mint);Art.circ(813,129,5);Art.label(playing?"Bluetooth":"Пауза",830,136,20,true,false,mint);
  g.setComposite(AlphaComposite.SrcOver.derive(captions.alpha()));
  g.translate(0,captions.dy());
  Art.label(captions.heading(),807,268,36,true,false,white);
  Art.label(captions.detail(),809,310,25,false,false,"c7d8e1");
  g.translate(0,-captions.dy());
  g.setComposite(AlphaComposite.SrcOver);
  if(playing){Art.box(995,378,10,36,3,"0b232b");Art.box(1013,378,10,36,3,"0b232b");}
  else {Art.col("0b232b");Art.fill(998,376,1029,396,998,416);}
  g.translate(768,146);g.scale(1,79.0/124);g.translate(0,62);g.scale(1,.17+.83*energy);g.translate(0,-62);draw(g,ms,true);g.dispose();
  return out;
 }
 static float ease(float x){x=Math.max(0,Math.min(x,1));return x*x*(3-2*x);}
 public static void main(String[] args)throws Exception{
  panel=ImageIO.read(new File("assets/rio.png"));night=ImageIO.read(new File("assets/night-red.png"));
  captions.step(0);
  ImageIO.write(render(1,0,500,true,1),"png",new File("Moon.png"));
  ImageIO.write(render(0,0,500,true,1),"png",new File("Sun.png"));
  ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
  try(ImageOutputStream out=ImageIO.createImageOutputStream(new File("Music.gif"))){
   writer.setOutput(out);writer.prepareWriteSequence(null);
   for(int j=0;j<100;j++){
    captions.step(j*50);
    BufferedImage frame=render(1,0,j*50,true,1);
    BufferedImage img=frame.getSubimage(760,116,500,404);
    IIOMetadata md=writer.getDefaultImageMetadata(new ImageTypeSpecifier(img),null);
    String format=md.getNativeMetadataFormatName();
    IIOMetadataNode root=(IIOMetadataNode)md.getAsTree(format);
    IIOMetadataNode control=(IIOMetadataNode)root.getElementsByTagName("GraphicControlExtension").item(0);
    control.setAttribute("delayTime","5");control.setAttribute("disposalMethod","none");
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
  try(ImageInputStream src=ImageIO.createImageInputStream(new File("Music.gif"))){
   reader.setInput(src);
   if(reader.getNumImages(true)!=100)throw new AssertionError();
   BufferedImage a=reader.read(0),b=reader.read(40);
   int diff=0;
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(a.getRGB(x,y)!=b.getRGB(x,y))diff++;
   if(diff<2000)throw new AssertionError();
   System.out.println("100 frames, changed pixels: "+diff);
   ImageIO.write(a,"png",new File("first.png"));ImageIO.write(b,"png",new File("second.png"));
  }
  reader.dispose();
 }
}
