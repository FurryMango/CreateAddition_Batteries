package com.ru0ling.createaddition.batteries.mixin;

import com.mrh0.createaddition.blocks.modular_accumulator.*;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.ru0ling.createaddition.batteries.Cell;

@Mixin(value = ModularAccumulatorBlockEntity.class, remap = false)
abstract class Capacity {
    @Unique
    private static final int BATTERIES_NORMAL_FE = 4_000_000;

    @Inject(method = "getCapacityMultiplier", at = @At("HEAD"), cancellable = true)
    private static void dense$normal(CallbackInfoReturnable<Integer> c) {
        c.setReturnValue(BATTERIES_NORMAL_FE);
    }

    // Create Addition restores the saved FE without checking the new bank capacity.
    @Inject(method = "read", at = @At(value = "INVOKE",
            target = "Lcom/mrh0/createaddition/energy/InternalEnergyStorage;read(Lnet/minecraft/nbt/CompoundTag;)V",
            shift = At.Shift.AFTER))
    private void batteries$limitSavedCharge(CallbackInfo ci) {
        var bank = (ModularAccumulatorBlockEntity) (Object) this;
        if (bank instanceof Cell) return; // Cell.read handles its own 64-bit charge.
        var storage = bank.getEnergy();
        if (storage.getEnergyStored() > storage.getMaxEnergyStored())
            storage.setEnergy(storage.getMaxEnergyStored());
    }
}

@Mixin(value = CAConnectivityHandler.class, remap = false)
abstract class Links {
    // Dense cells transfer long balances in setController and setSize.
    @Redirect(method = {"tryToFormNewMultiOfWidth", "splitMultiAndInvalidate"}, at = @At(value = "INVOKE",
            target = "Lcom/mrh0/createaddition/blocks/modular_accumulator/ModularAccumulatorBlockEntity;getEnergy()" +
                    "" +
                    "Lcom/mrh0/createaddition/energy/InternalEnergyStorage;"))
    private static InternalEnergyStorage dense$skipIntTransfer(ModularAccumulatorBlockEntity be) {
        return be instanceof Cell ? new InternalEnergyStorage(0) : be.getEnergy();
    }
}
