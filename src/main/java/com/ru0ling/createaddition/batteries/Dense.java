package com.ru0ling.createaddition.batteries;

import com.mrh0.createaddition.blocks.modular_accumulator.*;
import com.mrh0.createaddition.CreateAddition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.resources.ResourceLocation;

import java.util.*;
import java.util.function.Supplier;

@Mod(Dense.ID)
public class Dense {
    static final String ID = "createaddition_batteries", NAME = "dense_accumulator";
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    static final Supplier<Battery> BLOCK = BLOCKS.register(NAME, () -> new Battery(false));
    static final Supplier<BlockItem> ITEM = ITEMS.register(NAME, () -> new ModularAccumulatorBlockItem(BLOCK.get(),
            new Item.Properties()));
    static final Supplier<BlockEntityType<Cell>> TYPE = TYPES.register(NAME, () -> BlockEntityType.Builder.of(Cell::new,
            BLOCK.get()).build(null));
    static final String FLOW = "flow_battery";
    static final Supplier<Battery> FLOW_BLOCK = BLOCKS.register(FLOW, () -> new Battery(true));
    static final Supplier<BlockItem> FLOW_ITEM = ITEMS.register(FLOW, () -> new
            ModularAccumulatorBlockItem(FLOW_BLOCK.get(), new Item.Properties()));
    static final Supplier<BlockEntityType<Cell>> FLOW_TYPE = TYPES.register(FLOW, () ->
            BlockEntityType.Builder.of(Cell::new, FLOW_BLOCK.get()).build(null));
    static final Queue<Runnable> pending = new ArrayDeque<>();

    public Dense(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, WireConfig.SPEC);
        // Resolve 1.2.x save data without registering duplicate blocks or items.
        for (String path : List.of(NAME, FLOW)) {
            var before = ResourceLocation.fromNamespaceAndPath("yvni_dense", path);
            var after = ResourceLocation.fromNamespaceAndPath(ID, path);
            BLOCKS.addAlias(before, after);
            ITEMS.addAlias(before, after);
            TYPES.addAlias(before, after);
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        FlowRecipe.SERIALIZERS.register(bus);
        CapacitorInteractions.register();
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().equals(CreateAddition.MAIN_TAB.getKey())) {
                e.accept(FLOW_ITEM.get());
                e.accept(ITEM.get());
            }
        });
        bus.addListener((RegisterCapabilitiesEvent e) ->
                e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TYPE.get(), (cell, dir) -> cell.port));
        bus.addListener((RegisterCapabilitiesEvent e) ->
                e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FLOW_TYPE.get(), (cell, dir) -> cell.port));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            for (int i = Math.min(64, pending.size()); i > 0; i--) pending.remove().run();
        });
        if (FMLEnvironment.dist.isClient()) Client.register(bus);
    }

    public static class Battery extends ModularAccumulatorBlock {
        final boolean flow;

        Battery(boolean flow) {
            super(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3, 3).noOcclusion());
            this.flow = flow;
        }

        @Override
        public BlockEntityType<Cell> getBlockEntityType() {
            return flow ? FLOW_TYPE.get() : TYPE.get();
        }

        @Override
        public Cell newBlockEntity(BlockPos p, BlockState s) {
            return new Cell(p, s);
        }

        @Override
        public boolean onDestroyedByPlayer
                (BlockState s, Level l, BlockPos p, Player player, boolean harvest, FluidState fluid) {
            Cell c = l.getBlockEntity(p) instanceof Cell x ? x : null;
            if (c != null) c.mining = true;
            try {
                return super.onDestroyedByPlayer(s, l, p, player, harvest, fluid);
            } finally {
                if (c != null) c.mining = false;
            }
        }

        @Override
        public void onRemove(BlockState s, Level l, BlockPos p, BlockState next, boolean moved) {
            if (!flow && l instanceof ServerLevel server && !next.is(this) && !moved && l.getBlockEntity(p)
                    instanceof Cell c && !c.mining) {
                float power = 4 * c.getFillState();
                var center = p.getCenter();
                if (power > 0)
                    pending.add(() -> server.explode
                            (null, center.x, center.y, center.z, power, Level.ExplosionInteraction.TNT));
            }
            super.onRemove(s, l, p, next, moved);
        }
    }
}
