import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.Arrays;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;
import local.sever.rio.SkyPhase;

public class ScreenMovie {
 static final int W=1280,H=720,STEP=40,END=14400;
 static final String prefix="../../outputs/Drivee-1.11";
 static BufferedImage apps;
 static float ease(float t){return Preview.ease(t);}
 static BufferedImage scene(int t){
  float dim=ease((t-2150)/(float)SkyPhase.DURATION)-ease((t-10500)/(float)SkyPhase.DURATION);
  Preview.captions.step(0);
  BufferedImage home=Preview.render(dim,0,t,true,1).getSubimage(0,30,1280,660);
  return AppsDemo.frame(home,apps,0,W);
 }
 // One palette for the entire loop. Keep still parts of the picture stable across frames.
 static int[] samples=new int[262144],palette=new int[256],lookup=new int[262144];
 static int key(int rgb){return (rgb>>6&0x3f000)|(rgb>>4&0xfc0)|(rgb>>2&63);}
 static int color(int k){return ((k&0x3f000)<<6)|((k&0xfc0)<<4)|((k&63)<<2)|0x020202;}
 static int nearest(int c){
  int result=0,best=Integer.MAX_VALUE;
  for(int j=0;j<255;j++){
   int a=palette[j],r=(a>>16&255)-(c>>16&255),g=(a>>8&255)-(c>>8&255),b=(a&255)-(c&255);
   int dist=2*r*r+3*g*g+2*b*b;
   if(dist<best){best=dist;result=j;if(dist==0)break;}
  }
  return result;
 }
 static IndexColorModel palette() throws Exception{
  java.util.Random rand=new java.util.Random(24);
  for(int t:new int[]{0,1050,2500,3000,3500,4000,4850,6900}){
   BufferedImage b=scene(t);
   for(int c:((DataBufferInt)b.getRaster().getDataBuffer()).getData())samples[key(c)]++;
  }
  int n=0;for(int k=0;k<samples.length;k++)if(samples[k]>0)n++;
  int[] colors=new int[n];double[] weights=new double[n];
  n=0;for(int k=0;k<samples.length;k++)if(samples[k]>0){
   colors[n]=color(k);weights[n++]=Math.pow(samples[k],.57);
  }
  double[] ds=new double[n];Arrays.fill(ds,1e9);
  palette[0]=0x100f15;
  for(int j=1;j<255;j++){
   int a=palette[j-1];double total=0;
   for(int k=0;k<n;k++){
    int c=colors[k],r=(a>>16&255)-(c>>16&255),g=(a>>8&255)-(c>>8&255),b=(a&255)-(c&255);
    ds[k]=Math.min(ds[k],weights[k]*(2*r*r+3*g*g+2*b*b));total+=ds[k];
   }
   total*=rand.nextDouble();
   for(int k=0;k<n;k++)if((total-=ds[k])<=0){palette[j]=colors[k];break;}
  }
  for(int iter=0;iter<8;iter++){
   double[][] sums=new double[255][4];
   for(int k=0;k<n;k++){
    int c=colors[k];double[] s=sums[nearest(c)];double w=weights[k];
    s[0]+=w;s[1]+=w*(c>>16&255);s[2]+=w*(c>>8&255);s[3]+=w*(c&255);
   }
   for(int j=0;j<255;j++){
    double[] s=sums[j];
    if(s[0]>0)palette[j]=(int)Math.round(s[1]/s[0])*65536+(int)Math.round(s[2]/s[0])*256+(int)Math.round(s[3]/s[0]);
   }
  }
  Arrays.fill(lookup,-1);
  return new IndexColorModel(8,256,palette,0,false,255,DataBuffer.TYPE_BYTE);
 }
 static void render()throws Exception{
  IndexColorModel model=palette();

  ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
  byte[] prev=new byte[W*H],next=new byte[W*H];Arrays.fill(prev,(byte)255);
  try(ImageOutputStream out=ImageIO.createImageOutputStream(new File(prefix+"-screen.gif"))){
   writer.setOutput(out);writer.prepareWriteSequence(null);
   for(int t=0;t<END;t+=STEP){
    BufferedImage frame=scene(t);
    if(t==0||t==6000)ImageIO.write(frame,"png",new File(prefix+(t==0?"-day":"-night")+".png"));
    int[] rgb=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
    int left=W,top=H,right=-1,bottom=-1;
    for(int y=0,k=0;y<H;y++)for(int x=0;x<W;x++,k++){
     int idx=key(rgb[k]);
     if(lookup[idx]<0)lookup[idx]=nearest(color(idx));
     next[k]=(byte)lookup[idx];
     if(prev[k]!=next[k]){
      left=Math.min(x,left);right=Math.max(x,right);top=Math.min(top,y);bottom=y;
     }
    }
    if(right<0)left=top=right=bottom=0;
    int w=right-left+1,h=bottom-top+1;
    BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_BYTE_INDEXED,model);
    byte[] data=((DataBufferByte)img.getRaster().getDataBuffer()).getData();
    for(int y=top,l=0;y<=bottom;y++)for(int k=y*W+left;k<=y*W+right;k++)
     data[l++]=prev[k]==next[k]?(byte)255:next[k];
    byte[] temp=prev;prev=next;next=temp;
    IIOMetadata md=writer.getDefaultImageMetadata(new ImageTypeSpecifier(model,img.getSampleModel()),null);
    String fmt=md.getNativeMetadataFormatName();
    IIOMetadataNode root=(IIOMetadataNode)md.getAsTree(fmt);
    IIOMetadataNode desc=(IIOMetadataNode)root.getElementsByTagName("ImageDescriptor").item(0);
    desc.setAttribute("imageLeftPosition",""+left);desc.setAttribute("imageTopPosition",""+top);
    IIOMetadataNode ctl=(IIOMetadataNode)root.getElementsByTagName("GraphicControlExtension").item(0);
    ctl.setAttribute("delayTime","4");ctl.setAttribute("disposalMethod","doNotDispose");
    ctl.setAttribute("transparentColorFlag","TRUE");ctl.setAttribute("transparentColorIndex","255");
    if(t==0){
     IIOMetadataNode exts=new IIOMetadataNode("ApplicationExtensions"),loop=new IIOMetadataNode("ApplicationExtension");
     loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");
     loop.setUserObject(new byte[]{1,0,0});exts.appendChild(loop);root.appendChild(exts);
    }
    md.setFromTree(fmt,root);writer.writeToSequence(new IIOImage(img,null,md),null);
   }
   writer.endWriteSequence();
  }
  writer.dispose();
 }
 static void verify()throws Exception{
  ImageReader reader=ImageIO.getImageReadersByFormatName("gif").next();
  try(ImageInputStream src=ImageIO.createImageInputStream(new File(prefix+"-screen.gif"))){
   reader.setInput(src);
   if(reader.getNumImages(true)!=END/STEP)throw new AssertionError();
   BufferedImage check=new BufferedImage(W,H,1);Graphics2D g=check.createGraphics();
   for(int i=0;i<END/STEP;i++){
    IIOMetadata md=reader.getImageMetadata(i);
    IIOMetadataNode root=(IIOMetadataNode)md.getAsTree(md.getNativeMetadataFormatName());
    IIOMetadataNode desc=(IIOMetadataNode)root.getElementsByTagName("ImageDescriptor").item(0);
    g.drawImage(reader.read(i),Integer.parseInt(desc.getAttribute("imageLeftPosition")),Integer.parseInt(desc.getAttribute("imageTopPosition")),null);
    if(i==0||i==25||i==150||i==205||i==359)ImageIO.write(check,"png",new File("check"+i+".png"));
    if(i==0||i==150){
     BufferedImage reference=ImageIO.read(new File(prefix+(i==150?"-night":"-day")+".png"));
     long error=0;
     for(int y=0;y<H;y++)for(int x=0;x<W;x++){
      int a=reference.getRGB(x,y),b=check.getRGB(x,y);
      for(int s=0;s<24;s+=8)error+=Math.abs((a>>s&255)-(b>>s&255));
     }
     double mean=error/(3.0*W*H);
     System.out.println("Frame "+i+" mean absolute color error "+mean);
     if(mean>9)throw new AssertionError();
    }
   }
   g.dispose();System.out.println("Decoded "+END/STEP+" frames");
  }
  reader.dispose();
 }
 public static void main(String[] args)throws Exception{
  Preview.panel=ImageIO.read(new File("assets/rio.png"));Preview.night=ImageIO.read(new File("assets/night-red.png"));
  apps=AppsDemo.apps(false);render();verify();
 }
}
