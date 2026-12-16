package com.ru0ling.createaddition.batteries;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlockEntity;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

// Inherit Create Addition's controller selection, visibility, animation and observation.
final class MeterRenderer extends ModularAccumulatorRenderer {
    private static final RenderType LAYER = RenderType.entitySolid(
            ResourceLocation.fromNamespaceAndPath(Dense.ID, "textures/block/meters.png"));

    MeterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderDial(ModularAccumulatorBlockEntity be, float partialTicks, PoseStack pose,
                              MultiBufferSource buffers, int light, int overlay) {
        Cell cell = (Cell) be;
        float fill = Math.clamp(cell.gauge.getValue(partialTicks), 0f, 1f);
        MeterMesh.draw(buffers.getBuffer(LAYER), pose.last(), light, overlay,
                cell.flow, cell.getWidth(), cell.getHeight(), fill);
    }
}
