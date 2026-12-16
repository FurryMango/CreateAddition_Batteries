package com.ru0ling.createaddition.batteries.mixin;

import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlock;
import com.mrh0.createaddition.blocks.modular_accumulator.ModularAccumulatorBlockItem;
import com.ru0ling.createaddition.batteries.Dense;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value = ModularAccumulatorBlockItem.class, remap = false)
abstract class LayerPlacement {
    // Keep the upstream inventory, placement and sneak rules. It normally
    // locates the controller using a constant for the original accumulator.
    @ModifyArg(method = "tryMultiPlace", index = 0, at = @At(value = "INVOKE",
            target = "Lcom/mrh0/createaddition/blocks/modular_accumulator/CAConnectivityHandler;partAt(Lnet/minecraft/" +
                    "world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/" +
                    "core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntityType<?> batteries$controllerType(BlockEntityType<?> original) {
        var block = ((BlockItem) (Object) this).getBlock();
        return block instanceof Dense.Battery battery ? battery.getBlockEntityType() : original;
    }

    // A different battery in the target layer is an obstacle, not an existing cell.
    @Redirect(method = "tryMultiPlace", at = @At(value = "INVOKE",
            target = "Lcom/mrh0/createaddition/blocks/modular_accumulator/ModularAccumulatorBlock;isAccumulator(Lnet/" +
                    "minecraft/world/level/block/state/BlockState;)Z"))
    private boolean batteries$sameCell(BlockState state) {
        var block = ((BlockItem) (Object) this).getBlock();
        return block instanceof Dense.Battery ? state.is(block) : ModularAccumulatorBlock.isAccumulator(state);
    }
}
