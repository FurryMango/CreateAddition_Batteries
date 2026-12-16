package com.ru0ling.createaddition.batteries.test.layer;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlockEntity;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
@Mod("layer_probe")
public class LayerProbe {
 static Block load(String id){return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));}
 record Test(Block block,int w,Direction dir,String mode) {}
 int tick=0;
 List<Test> all=new ArrayList<>();
 public LayerProbe(){NeoForge.EVENT_BUS.addListener(this::run);}
 void run(ServerTickEvent.Post e){
  int t=++tick;
  if(t!=10&&t!=35&&t!=65)return;
  var l=e.getServer().overworld();
  if(t==10){
   l.setChunkForced(3,0,true); l.getChunk(3,0);
   for(var b:List.of(load("createaddition_batteries:flow_battery"),load("createaddition_batteries:dense_accumulator"))){
    for(int w=2;w<=3;w++)for(var d:List.of(Direction.UP,Direction.DOWN))all.add(new Test(b,w,d,"exact"));
    for(String mode:List.of("short","sneak","creative","stone","mixed","existing","side","wrong","extra"))
     all.add(new Test(b,3,Direction.UP,mode));
   }
   all.addAll(List.copyOf(all));
  }
  for(int i=0;i<all.size();i++)try{check(l,t,i,all.get(i));}
  catch(Throwable ex){System.out.println("LAYER_FAIL "+t+" "+i+" "+ex);ex.printStackTrace();}
  if(t==65)System.out.println("LAYER_FINISHED");
 }
 void check(ServerLevel l,int t,int i,Test q){
  int w=q.w,n=w*w;
  var b=q.block;var d=q.dir;String mode=q.mode;
  var other=load("createaddition_batteries:"+(b==load("createaddition_batteries:flow_battery")?"dense_accumulator":"flow_battery"));
  int h=i<26?1:2;
  var base=new BlockPos(49+i%3*5,248+i/9*6,1+i/3%3*5);
  var start=base.relative(d,d==Direction.UP?h:1);
  var click=base.offset(w-1,d==Direction.UP?h-1:0,w-1);
  if(t==10){
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)for(int z=0;z<w;z++)l.setBlockAndUpdate(base.offset(x,y,z),b.defaultBlockState());
   if(Set.of("existing","stone","mixed").contains(mode))l.setBlockAndUpdate(start,(mode.equals("existing")?b:mode.equals("stone")?Blocks.STONE:other).defaultBlockState());
   return;
  }
  var be=(ModularAccumulatorBlockEntity)l.getBlockEntity(base);
  var c=be.getControllerBE();
  var port=l.getCapability(Capabilities.EnergyStorage.BLOCK,base,Direction.DOWN);
  boolean full=Set.of("exact","extra","creative","existing").contains(mode);
  int expect=full?n:mode.equals("side")||mode.equals("wrong")?0:1;
  if(t==35){
   if(c.getWidth()!=w||c.getHeight()!=h)throw new Error("base "+c.getWidth()+"x"+c.getHeight());
   if(port==null||port.receiveEnergy(500,false)!=500)throw new Error("input rejected");
   var p=FakePlayerFactory.getMinecraft(l);
   p.setPos(0,300,0);
   int num=switch(mode){case "short","existing"->n-1;case "creative"->1;case "extra"->n+5;default->n;};
   var stack=new ItemStack(mode.equals("wrong")?other:b,num);
   p.setItemInHand(InteractionHand.MAIN_HAND,stack);
   p.setShiftKeyDown(mode.equals("sneak"));
   p.getAbilities().instabuild=mode.equals("creative");
   p.setGameMode(mode.equals("creative")?net.minecraft.world.level.GameType.CREATIVE:net.minecraft.world.level.GameType.SURVIVAL);
   var face=mode.equals("side")?Direction.EAST:d;
   var hit=new BlockHitResult(click.getCenter().add(Vec3.atLowerCornerOf(face.getNormal()).scale(.5)),face,click,false);
   var ctx=new UseOnContext(p,InteractionHand.MAIN_HAND,hit);
   var result=stack.getItem().useOn(ctx);
   int left=num-(mode.equals("creative")?0:full?(mode.equals("existing")?n-1:n):1);
   if(stack.getCount()!=left||!result.consumesAction())System.out.println("LAYER_FAIL "+i+" result="+result+" inventory="+stack.getCount()+" expected="+left);
  }
  int count=0;
  for(int x=0;x<w;x++)for(int z=0;z<w;z++)if(l.getBlockState(start.offset(x,0,z)).is(b))count++;
  if(count!=expect)System.out.println("LAYER_FAIL "+i+" count="+count+" expected="+expect);
  if(t==65){
   var tag=c.saveWithoutMetadata(l.registryAccess());
   long energy=tag.getCompound("EnergyContent").getLong("energy");
   System.out.println("LAYER_CHECK "+i+" "+w+" "+d+" "+mode+" cells="+count+" bank="+c.getWidth()+"x"+c.getHeight()+" FE="+energy);
   if(c.getWidth()!=w||c.getHeight()!=(full?h+1:h)||energy!=500)System.out.println("LAYER_FAIL "+i+" final bank");
  }
 }
}



