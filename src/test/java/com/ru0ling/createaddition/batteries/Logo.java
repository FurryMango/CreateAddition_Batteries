package com.ru0ling.createaddition.batteries;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import com.mojang.blaze3d.vertex.PoseStack;
public class Logo extends MeshCheck {
 static Color rgb(int c){return new Color(c);}
 static void render(int size,File output)throws Exception{
  var im=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
  var g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  g.scale(size/1024.,size/1024.);
  g.setColor(Color.WHITE);
  g.fill(new Ellipse2D.Double(8,8,1008,1008));
  g.setClip(new Ellipse2D.Double(32,32,960,960));
  g.setPaint(new RadialGradientPaint(500,462,560,new float[]{0,.63f,.86f,1},new Color[]{rgb(0x6ab6e8),rgb(0x519cd6),rgb(0x3477ad),rgb(0x225581)}));
  g.fillRect(0,0,1024,1024);
  g.setColor(new Color(173,225,254,59));
  var grid=new Area();
  for(int i=0;i<5;i++){
   grid.add(new Area(new Rectangle(i*256-21,0,42,1024)));
   grid.add(new Area(new Rectangle(0,i*256-21,1024,42)));
  }
  g.fill(grid);g.setClip(null);
  int s=376;
  double y=s/Math.sqrt(3);
  Path2D edge=new Path2D.Double();
  edge.moveTo(512,512-2*y);edge.lineTo(512+s,512-y);edge.lineTo(512+s,512+y);
  edge.lineTo(512,512+2*y);edge.lineTo(512-s,512+y);edge.lineTo(512-s,512-y);edge.closePath();
  g.translate(6,15);g.setColor(new Color(12,45,79,90));
  g.setStroke(new BasicStroke(42,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(edge);g.translate(-6,-15);
  g.setColor(Color.WHITE);g.draw(edge);g.fill(edge);
  atlas=read("meters");
  new Logo().draw(g,new PoseStack().last(),true,1,1,512,512,s,.72f);
  g.dispose();ImageIO.write(im,"png",output);
 }
 public static void main(String[] args)throws Exception{
  render(1024,new File("build/cover.png"));
  render(256,new File("src/main/resources/icon.png"));
 }
}
