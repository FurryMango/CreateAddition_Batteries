package com.ru0ling.createaddition.batteries.tools;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Art {
 static final File base=new File("src/main/resources/assets/createaddition_batteries/textures/block");
 static Graphics2D g;
 static void b(int x,int y,int w,int h,int c){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 static void rim(int x,int y,int w,int h,int lo,int hi,int mid){
  b(x,y,w,h,lo);b(x,y,w-1,h-1,hi);b(x+1,y+1,w-2,h-2,mid);
 }
 static BufferedImage bank(int w,int h,boolean top)throws Exception{
  if(w==16 && h==16)return ImageIO.read(new File(top?"tools/flow/top.png":"tools/flow/side.png"));
  BufferedImage im=new BufferedImage(w,h,1);g=im.createGraphics();
  b(0,0,w,h,0x54483e);rim(1,1,w-2,h-2,0x71482f,0xc18b5d,0x966442);
  if(top){
   rim(2,2,w-4,h-4,0x645f55,0x51483e,0xb0afa6);
   rim(3,3,w-6,h-6,0x8a8981,0xd9d8c9,0xb0afa6);
   for(int y:new int[]{5,h-9})for(int x:new int[]{5,w-9}){
    b(x,y,4,4,0x884a31);b(x,y,4,1,0xb7714d);b(x+1,y+1,2,2,0xd88c5f);b(x+1,y+1,2,1,0xf6b581);
   }
  }else{
   for(int y:new int[]{1,h-4}){
    rim(1,y,w-2,3,0x67503a,0xc18b5d,0x966442);
    for(int x=3;x<w;x+=16){b(x,y+1,4,1,0xa9754d);b(x+7,y+1,3,1,0x855938);}
   }
   b(0,4,w,h-8,0x4e4942);
   rim(1,5,w-2,h-10,0x73736c,0xd9d7c9,0xb1b0a7);b(2,h-7,w-4,1,0x9e9c94);
  }
  g.dispose();var r=new java.util.Random(top?7:23);
  int[] noise=new int[256];for(int i=0;i<256;i++)noise[i]=(r.nextInt(7)-3)*3;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)im.setRGB(x,y,im.getRGB(x,y)+noise[(y%16)*16+x%16]*0x10101);
  return im;
 }
 static void ct(boolean top)throws Exception{
  String key=top?"flow_lid":"flow_case";
  var atlas=new BufferedImage(64,64,1);var pen=atlas.createGraphics();
  for(int j=0;j<4;j++)for(int i=0;i<4;i++){
   var face=bank(i==0?16:48,j==3?16:48,top);
   pen.drawImage(face.getSubimage(Math.max(0,i-1)*16,(j%3)*16,16,16),i*16,j*16,null);
  }
  pen.dispose();
  ImageIO.write(bank(16,16,top),"png",new File(base,key+".png"));
  ImageIO.write(atlas,"png",new File(base,key+"_connected.png"));
 }
 public static void main(String[] args)throws Exception{
  ct(false);ct(true);
  var im=new BufferedImage(64,32,1);g=im.createGraphics();b(0,0,64,32,0x423831);
  // 16x16 brass and iron bezel, 10x10 glass
  rim(0,0,16,16,0x35291f,0x58402e,0xa16c41);
  rim(1,1,14,14,0x815130,0xe6b270,0xb37b46);
  rim(2,2,12,12,0xe8bd85,0x41352c,0x29414b);
  b(4,3,1,10,0x52727a);b(5,3,1,10,0x354f58);
  for(int y=4;y<13;y+=3)b(11,y,2,1,0x819599);
  // Horizontal meter with 20x6 amber fill
  rim(0,16,24,12,0x19191b,0x484440,0x75726a);
  rim(1,17,22,10,0x524d47,0xaaa69b,0x363434);
  b(2,19,20,6,0x232223);
  for(int i=0;i<20;i+=4)b(5+i,19,1,6,0x46423c);
  b(32,0,10,10,0x318a9b);b(33,0,1,10,0x6fcbd1);b(34,0,1,10,0x4cb2bd);
  b(32,9,10,1,0x24758a);for(int y=1;y<10;y+=3)b(40,y,2,1,0x91d9d8);
  b(32,12,10,1,0xa4f3ea);
  b(32,16,20,6,0xeca541);b(32,16,20,1,0xffda87);b(32,21,20,1,0xb66b2c);
  for(int i=0;i<20;i+=4)b(35+i,16,1,6,0x674630);
  g.dispose();ImageIO.write(im,"png",new File(base,"build/meters.png"));
 }
}
