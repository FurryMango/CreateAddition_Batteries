package com.ru0ling.createaddition.batteries;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Native storage holds one item's charge. Machines transfer equal amounts to every item. */
public record CapacitorPort(ItemStack stack, IEnergyStorage single) implements IEnergyStorage {
    private int count() {
        return Math.max(1, stack.getCount());
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        int n = count();
        return single.receiveEnergy(amount / n, simulate) * n;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        int n = count();
        return single.extractEnergy(amount / n, simulate) * n;
    }

    @Override
    public int getEnergyStored() {
        return Math.clamp((long) single.getEnergyStored() * count(), 0, Integer.MAX_VALUE);
    }

    @Override
    public int getMaxEnergyStored() {
        return Math.clamp((long) single.getMaxEnergyStored() * count(), 0, Integer.MAX_VALUE);
    }

    @Override
    public boolean canReceive() {
        return single.canReceive();
    }

    @Override
    public boolean canExtract() {
        return single.canExtract();
    }
}
