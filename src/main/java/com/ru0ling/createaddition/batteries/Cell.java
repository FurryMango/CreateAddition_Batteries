package com.ru0ling.createaddition.batteries;

import com.mrh0.createaddition.blocks.modular_accumulator.*;
import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.InternalEnergyStorage;
import com.mrh0.createaddition.index.CALang;
import com.mrh0.createaddition.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class Cell extends ModularAccumulatorBlockEntity {
    private static final int FLOW_FE = 2_000_000;
    private static final int DENSE_FE = 32_000_000;

    final boolean flow;
    final Port port;
    long charge;
    boolean mining;

    Cell(BlockPos p, BlockState s) {
        super(((Dense.Battery) s.getBlock()).getBlockEntityType(), p, s);
        flow = ((Dense.Battery) s.getBlock()).flow;
        port = (Port) energyCapability;
    }

    int unit() {
        return flow ? FLOW_FE : DENSE_FE;
    }

    public Cell root() {
        return getControllerBE() instanceof Cell c ? c : null;
    }

    public long storedEnergy() {
        return charge;
    }

    public long limit() {
        return (long) unit() * Math.max(1, getTotalAccumulatorSize());
    }

    @Override
    public int getSize(int i) {
        return unit();
    }

    @Override
    public void applySize(int count) {
    }

    @Override
    public void setSize(int index, int count) {
        if (count != 1 || !isController() || getTotalAccumulatorSize() <= 1) return;
        int n = getTotalAccumulatorSize();
        long base = charge / n, rest = charge % n;
        for (int y = 0; y < getHeight(); y++)
            for (int x = 0; x < getWidth(); x++)
                for (int z = 0; z < getWidth(); z++) {
                    var pos = getBlockPos().offset(x, y, z);
                    long amount = base + (rest-- > 0 ? 1 : 0);
                    if (level.getBlockEntity(pos) instanceof Cell c && c.getController().equals(getBlockPos())) {
                        c.charge = amount;
                        c.setChanged();
                    }
                }
    }

    @Override
    public void setController(BlockPos pos) {
        if (isController() && !pos.equals(getBlockPos()) && !level.isClientSide && level.getBlockEntity(pos)
                instanceof Cell c) {
            c.charge += charge;
            charge = 0;
            c.setChanged();
        }
        super.setController(pos);
    }

    @Override
    public void removeController(boolean keep) {
        energyCapability = port;
        super.removeController(keep);
    }

    @Override
    protected InternalEnergyStorage createEnergyStorage() {
        return new Port();
    }

    @Override
    public float getFillState() {
        Cell c = root();
        return c == null ? 0 : Math.clamp((float) c.charge / c.limit(), 0f, 1f);
    }

    @Override
    public int getCurrentValue() {
        return (int) (100 * getFillState());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> list, boolean sneak) {
        Cell c = root();
        if (c == null) return false;
        appendBatteryInfo(list, c.charge, c.limit());
        return true;
    }

    static void appendBatteryInfo(List<Component> list, long stored, long capacity) {
        CALang.builder().add(Component.translatable("createaddition.tooltip.accumulator.info")
                .withStyle(ChatFormatting.WHITE)).forGoggles(list);
        appendEnergy(list, "createaddition.tooltip.energy.stored", stored);
        appendEnergy(list, "createaddition.tooltip.energy.capacity", capacity);
    }

    private static void appendEnergy(List<Component> list, String label, long amount) {
        CALang.builder().add(Component.translatable(label).withStyle(ChatFormatting.GRAY)).forGoggles(list);
        // The original formatter only accepts int. Large banks need the same rounding in G.
        String value = amount <= Integer.MAX_VALUE ? Util.format((int) amount)
                : Math.round(amount / 100_000_000d) / 10d + "G";
        CALang.builder().add(Component.literal(" " + value + "⚡")
                .withStyle(ChatFormatting.AQUA)).forGoggles(list);
    }

    @Override
    public void write(CompoundTag t, HolderLookup.Provider r, boolean packet) {
        super.write(t, r, packet);
        if (isController()) {
            var data = new CompoundTag();
            data.putLong("energy", charge);
            t.put("EnergyContent", data);
            t.putLong("EnergyCapacity", limit());
        }
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean packet) {
        // The original read() chases getFillState() after reading the bank dimensions.
        // Load our long balance first so its gauge sees the incoming value.
        charge = t.getCompound("EnergyContent").getLong("energy");
        super.read(t, r, packet);
        charge = isController() ? Math.clamp(charge, 0L, limit()) : 0L;
    }

    class Port extends InternalEnergyStorage {
        Port() {
            super(DENSE_FE, CommonConfig.ACCUMULATOR_MAX_INPUT.get(), CommonConfig.ACCUMULATOR_MAX_OUTPUT.get());
        }

        @Override
        public int getMaxEnergyStored() {
            Cell c = root();
            return c == null ? 0 : (int) Math.min(Integer.MAX_VALUE, c.limit());
        }

        @Override
        public int getEnergyStored() {
            Cell c = root();
            if (c == null) return 0;
            return c.limit() <= Integer.MAX_VALUE ? (int) c.charge : (int) ((double) c.charge / c.limit() *
                    Integer.MAX_VALUE);
        }

        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            Cell c = root();
            if (c == null) return 0;
            int a = (int) Math.max(0, Math.min(c.limit() - c.charge, Math.min(maxReceive, amount)));
            if (!simulate && a > 0) {
                c.charge += a;
                c.setChanged();
                c.sendData();
            }
            return a;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            Cell c = root();
            if (c == null) return 0;
            int a = (int) Math.max(0, Math.min(c.charge, Math.min(maxExtract, amount)));
            if (!simulate && a > 0) {
                c.charge -= a;
                c.setChanged();
                c.sendData();
            }
            return a;
        }
    }
}
