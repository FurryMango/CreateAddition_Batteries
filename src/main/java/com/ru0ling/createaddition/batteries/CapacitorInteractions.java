package com.ru0ling.createaddition.batteries;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.index.CASounds;
import com.mrh0.createaddition.item.CapacitorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;

final class CapacitorInteractions {
    private static final ResourceKey<DamageType> SHOCK = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(Dense.ID, "capacitor_shock"));
    private static final String LEGACY_ENERGY = "capshock_fe";

    private CapacitorInteractions() {}

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        // Old installations may still have CapShock's LOWEST handlers. Consume each use once.
        var priority = ModList.get().isLoaded("capshock") ? EventPriority.LOW : EventPriority.LOWEST;
        bus.addListener(CapacitorInteractions::migrateInventory);
        bus.addListener(priority, CapacitorInteractions::useBlock);
        bus.addListener(priority, (PlayerInteractEvent.EntityInteractSpecific event) -> {
            if (shock(event, event.getTarget())) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        });
        bus.addListener(priority, (PlayerInteractEvent.EntityInteract event) -> {
            if (shock(event, event.getTarget())) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        });
    }

    private static boolean usable(ServerPlayer player, ItemStack stack) {
        return !player.isSpectator() && !stack.isEmpty() && stack.is(CAItems.CAPACITOR.get());
    }

    private static void migrateInventory(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (stack.is(CAItems.CAPACITOR.get())) migrate(stack);
        }
    }

    // CapShock 1.0 stored FE and a display line separately from the native capacitor charge.
    private static void migrate(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(LEGACY_ENERGY)) return;
        int old = Math.clamp(data.copyTag().getInt(LEGACY_ENERGY), 0, 1000);
        String marker = "⚡ " + old + " / 1000 FE  (" + (old / 10) + "%)";
        var lines = new ArrayList<>(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines());
        if (lines.removeIf(line -> line.getString().equals(marker)))
            stack.set(DataComponents.LORE, new ItemLore(lines));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LEGACY_ENERGY));
        CapacitorItem.setEnergy(stack, Math.clamp((long) CapacitorItem.getEnergy(stack) + old,
                0, CommonConfig.CAPACITOR_CAPACITY.get()));
    }

    private static void useBlock(PlayerInteractEvent.RightClickBlock event) {
        var stack = event.getItemStack();
        if (!(event.getEntity() instanceof ServerPlayer player) || !usable(player, stack)
                || event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE) return;
        var level = player.serverLevel();
        var pos = event.getPos();
        if (!player.mayBuild() || !level.mayInteract(player, pos)) return;
        var port = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, event.getFace());
        if (port == null) port = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (port == null || port.getMaxEnergyStored() <= 0) return;

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        migrate(stack);
        boolean charging = player.isShiftKeyDown();
        long total = transfer(player, stack, port, charging);
        if (total > 0) {
            var blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) blockEntity.setChanged();
            player.containerMenu.broadcastChanges();
        }
        String key = charging ? "message.createaddition_batteries.charge" : "message.createaddition_batteries.discharge";
        player.displayClientMessage(Component.translatable(key, total), true);
    }

    private static int move(IEnergyStorage port, boolean charging, int amount, boolean simulate) {
        return charging ? port.extractEnergy(amount, simulate) : port.receiveEnergy(amount, simulate);
    }

    private static long transfer(ServerPlayer player, ItemStack stack, IEnergyStorage port, boolean charging) {
        int initial = CapacitorItem.getEnergy(stack);
        int target = charging ? CommonConfig.CAPACITOR_CAPACITY.get() : 0;
        int unit = charging ? target - initial : initial;
        if (unit <= 0) return 0;

        // Only split off fully transferred capacitors. A single item can take a partial charge.
        int count = stack.getCount(), completed = 0, partial = 0;
        while (completed < count) {
            int available = move(port, charging, unit, true);
            if (available <= 0 || (count > 1 && available < unit)) break;
            int moved = move(port, charging, Math.min(unit, available), false);
            if (moved <= 0) break;
            if (moved < unit) {
                partial = moved;
                break;
            }
            completed++;
        }

        // A machine can commit less than it simulated. Keep that item's actual charge.
        int remaining = count - completed - (partial > 0 ? 1 : 0);
        int partialCharge = initial + (charging ? partial : -partial);
        if (remaining > 0) {
            stack.setCount(remaining);
            if (completed > 0) give(player, stack, completed, target);
        } else if (completed > 0) {
            stack.setCount(completed);
            CapacitorItem.setEnergy(stack, target);
        } else {
            CapacitorItem.setEnergy(stack, partialCharge);
        }
        if (partial > 0 && count > 1) give(player, stack, 1, partialCharge);
        return (long) completed * unit + partial;
    }

    private static void give(ServerPlayer player, ItemStack template, int count, int charge) {
        var result = template.copyWithCount(count);
        CapacitorItem.setEnergy(result, charge);
        player.getInventory().placeItemBackInInventory(result);
    }

    private static boolean shock(PlayerInteractEvent event, Entity target) {
        var stack = event.getItemStack();
        if (!(event.getEntity() instanceof ServerPlayer player) || !usable(player, stack)
                || !(target instanceof LivingEntity living) || !living.isAlive() || living == player
                || living.isInvulnerable() || living.isSpectator()) return false;
        if (living instanceof ServerPlayer other && (other.isCreative() || !player.server.isPvpAllowed()
                || !player.canHarmPlayer(other))) return false;

        migrate(stack);
        int charge = CapacitorItem.getEnergy(stack);
        int capacity = CommonConfig.CAPACITOR_CAPACITY.get();
        if (charge <= 0 || capacity <= 0) return true;
        var level = player.serverLevel();
        int perItem = (int) Math.min(3L, 4L * charge / capacity);
        if (perItem > 0) {
            var source = level.damageSources().source(SHOCK, player);
            if (!living.hurt(source, perItem * stack.getCount())) return true;
        } else {
            level.broadcastEntityEvent(living, (byte) 2);
            living.knockback(0.4, player.getX() - living.getX(), player.getZ() - living.getZ());
            living.hurtMarked = true;
        }
        CapacitorItem.setEnergy(stack, 0);
        player.containerMenu.broadcastChanges();
        level.playSound(null, living.blockPosition(), CASounds.LOUD_ZAP.get(), SoundSource.PLAYERS, 1f, 1f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, living.getX(), living.getY(0.5), living.getZ(),
                15, 0.25, 0.35, 0.25, 0.08);
        return true;
    }
}
