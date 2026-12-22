package com.ru0ling.createaddition.batteries.mixin;

import com.mrh0.createaddition.item.CapacitorItem;
import com.ru0ling.createaddition.batteries.CapacitorPort;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Apply the cancellable return before the equivalent legacy CapShock server mixin. */
@Mixin(value = CapacitorItem.class, remap = false, priority = 1100)
abstract class CapacitorStack {
    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At("HEAD"), cancellable = true)
    private void batteries$stackSize(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(64);
    }

    @Inject(method = "lambda$registerCapabilities$0", at = @At("RETURN"), cancellable = true)
    private static void batteries$port(ItemStack stack, Void context, CallbackInfoReturnable<IEnergyStorage> result) {
        result.setReturnValue(new CapacitorPort(stack, result.getReturnValue()));
    }
}
