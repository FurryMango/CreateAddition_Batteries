package com.ru0ling.createaddition.batteries;

import com.mrh0.createaddition.blocks.modular_accumulator.*;
import com.simibubi.create.foundation.block.connected.*;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

class Client {
    // Inherit the controller check, so adjacent banks never share an outline.
    private static final class DenseTextures extends ModularAccumulatorCTBehaviour {
        DenseTextures(String prefix) {
            layerShift = sheet(prefix + "case");
            topShift = sheet(prefix + "lid");
        }

        private static CTSpriteShiftEntry sheet(String name) {
            var base = ResourceLocation.fromNamespaceAndPath(Dense.ID, "block/" + name);
            return CTSpriteShifter.getCT(AllCTTypes.RECTANGLE, base, base.withSuffix("_connected"));
        }
    }

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, (RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.BLOCK)) {
                CreateRegistrate.connectedTextures(() -> new DenseTextures("")).accept(Dense.BLOCK.get());
                CreateRegistrate.connectedTextures(() -> new DenseTextures("flow_")).accept(Dense.FLOW_BLOCK.get());
            }
        });
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
        {
            e.registerBlockEntityRenderer(Dense.TYPE.get(), MeterRenderer::new);
            e.registerBlockEntityRenderer(Dense.FLOW_TYPE.get(), MeterRenderer::new);
        });
    }
}
