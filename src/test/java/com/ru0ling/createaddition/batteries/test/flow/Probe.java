package com.ru0ling.createaddition.batteries.test.flow;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
@Mod("flow_probe")
public class Probe {
 public Probe(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{
  var level=e.getServer().overworld();
  var stacks=new ArrayList<ItemStack>();
  for(String s:new String[]{"","createaddition:copper_wire","","createaddition:zinc_sheet","create:andesite_casing","create:copper_sheet","","minecraft:water_bucket",""})
   stacks.add(s.isEmpty()?ItemStack.EMPTY:new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(s))));
  var in=CraftingInput.of(3,3,stacks);
  var recipe=e.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,in,level);
  System.out.println("FLOW_PROBE_RESULT "+recipe.map(h->h.id()+" produces "+h.value().assemble(in,level.registryAccess())+" noRemainder="+h.value().getRemainingItems(in).stream().allMatch(ItemStack::isEmpty)));
 });}
}
