package com.ru0ling.createaddition.batteries;
import com.mojang.blaze3d.vertex.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.ArrayList;

public class MeshCheck implements VertexConsumer {
 record Pt(float x,float y,float z,float u,float v,float nx,float ny,float nz){}
 final ArrayList<Pt> pts=new ArrayList<>();
 float x,y,z,u,v;
 public VertexConsumer addVertex(float x,float y,float z){this.x=x;this.y=y;this.z=z;return this;}
 public VertexConsumer setUv(float u,float v){this.u=u*64;this.v=v*32;return this;}
 public VertexConsumer setUv1(int a,int b){return this;}
 public VertexConsumer setUv2(int a,int b){return this;}
 public VertexConsumer setColor(int a,int b,int c,int d){return this;}
 public VertexConsumer setNormal(float a,float b,float c){pts.add(new Pt(x,y,z,u,v,a,b,c));return this;}
 static final String dir="src/main/resources/assets/createaddition_batteries/textures/block/";
 static BufferedImage read(String key)throws Exception{return ImageIO.read(new File(dir+key+".png"));}
 static BufferedImage atlas;
 static void verify(boolean check){if(!check)throw new AssertionError();}
 static int tests=0;
 void test(PoseStack.Pose pose,boolean flow,int w,int h,float f){
  pts.clear();MeterMesh.draw(this,pose,0,0,flow,w,h,f);
  int count=5+(f==0?0:flow?2:1);
  verify(pts.size()==4*count*4);
  for(int i=0;i<pts.size();i+=4){
   var a=pts.get(i);var b=pts.get(i+1);var c=pts.get(i+2);
   float dx=b.x-a.x,dy=b.y-a.y,dz=b.z-a.z,ex=c.x-a.x,ey=c.y-a.y,ez=c.z-a.z;
   verify((dy*ez-dz*ey)*a.nx+(dz*ex-dx*ez)*a.ny+(dx*ey-dy*ex)*a.nz>0);
   if((i/4)%count==5){
    float span=flow?ey:Math.abs(dx)+Math.abs(dz);
    verify(Math.abs(span-f*(flow?.3125:.625))<.00001);
   }
   if((i/4)%count==0){
    verify(Math.abs((a.y+c.y)*.5-(h-.5))<.00001);
    verify(Math.abs((a.nx==0?a.x+c.x:a.z+c.z)-w)<.00001);
   }
  }tests++;
 }
 BufferedImage wall(boolean flow,boolean lid,int w,int h)throws Exception{
  var tile=read((flow?"flow_":"")+(lid?"lid":"case")+"_connected");int s=tile.getWidth()/4;
  var out=new BufferedImage(s*w,s*h,1);var g=out.createGraphics();
  for(int j=0;j<h;j++)for(int i=0;i<w;i++){
   int a=w==1?0:i==0?1:i==w-1?3:2,b=h==1?3:j==0?0:j==h-1?2:1;
   g.drawImage(tile.getSubimage(a*s,b*s,s,s),i*s,j*s,null);
  }
  g.dispose();return out;
 }
 void draw(Graphics2D g,PoseStack.Pose pose,boolean flow,int w,int h,int cx,int cy,int s,float f)throws Exception{
  var side=wall(flow,false,w,h);var lid=wall(flow,true,w,w);
  double d=(double)w*s/side.getWidth();int half=w*s;double rise=1/Math.sqrt(3),vertical=2*rise;
  g.drawImage(side,new AffineTransform(d,d*rise,0,d*vertical,cx-half,cy-half*rise),null);
  g.drawImage(side,new AffineTransform(d,-d*rise,0,d*vertical,cx,cy),null);
  g.drawImage(lid,new AffineTransform(d,d*rise,-d,d*rise,cx,cy-half*vertical),null);
  test(pose,flow,w,h,f);
  for(int i=0;i<pts.size();i+=4){
   var a=pts.get(i);var b=pts.get(i+1);var c=pts.get(i+2);var q=pts.get(i+3);
   if((i/4)%(5+(f==0?0:flow?2:1))==0 && (a.nx<0||a.nz<0)){i+=4*((f==0?5:flow?7:6)-1);continue;}
   if(a.nx+a.ny+a.nz<=0)continue;
   var path=new Path2D.Double();float[] px=new float[4],py=new float[4];
   for(int j=0;j<4;j++){
    var p=pts.get(i+j);
    px[j]=cx+(p.x-p.z)*s;py[j]=(float)(cy+(h-p.y+(p.x+p.z)*.5f-w)*s*vertical);
    if(j==0)path.moveTo(px[j],py[j]);else path.lineTo(px[j],py[j]);
   }
   path.closePath();
   if(a.u>55){g.setColor(new Color(a.ny>0?0x88765c:0x473932));g.fill(path);continue;}
   var clip=g.getClip();g.clip(path);
   var t=new AffineTransform((px[1]-px[0])/(b.u-a.u),(py[1]-py[0])/(b.u-a.u),(px[3]-px[0])/(q.v-a.v),(py[3]-py[0])/(q.v-a.v),px[0],py[0]);
   t.translate(-a.u,-a.v);g.drawImage(atlas,t,null);g.setClip(clip);
  }
  var prev=g.getComposite();g.setComposite(AlphaComposite.SrcAtop);
  int dy=(int)Math.round(half*rise),dh=(int)Math.round(h*s*vertical);
  g.setColor(new Color(25,12,14,57));g.fillPolygon(new int[]{cx,cx+half,cx+half,cx},new int[]{cy,cy-dy,cy+dh-dy,cy+dh},4);
  g.setColor(new Color(255,248,212,23));g.fillPolygon(new int[]{cx-half,cx,cx+half,cx},new int[]{cy-dy,cy-2*dy,cy-dy,cy},4);g.setComposite(prev);
 }
 public static void main(String[] args)throws Exception{
  var m=new MeshCheck();var pose=new PoseStack().last();atlas=read("meters");
  for(int w=1;w<=3;w++)for(int h=1;h<=5;h++)for(boolean flow:new boolean[]{true,false})
   for(int i=0;i<=100;i++)m.test(pose,flow,w,h,i/100f);
  System.out.println("Mesh checks passed: "+tests);
  var pic=new BufferedImage(1430,1056,1);var g=pic.createGraphics();
  g.setColor(new Color(0xedeae4));g.fillRect(0,0,1430,1056);
  for(int j=0;j<2;j++){
   int y=264+528*j;
   m.draw(g,pose,j==0,1,1,229,y,192,.25f);
   m.draw(g,pose,j==0,1,1,702,y,192,.75f);
   m.draw(g,pose,j==0,2,2,1188,y,104,.5f);
  }
  g.dispose();ImageIO.write(pic,"png",new File("build/meters.png"));
 }
}

