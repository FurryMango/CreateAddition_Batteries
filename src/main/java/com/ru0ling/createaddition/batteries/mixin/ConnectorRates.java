package com.ru0ling.createaddition.batteries.mixin;

import com.mrh0.createaddition.blocks.connector.LargeConnectorBlockEntity;
import com.mrh0.createaddition.blocks.connector.SmallConnectorBlockEntity;
import com.mrh0.createaddition.blocks.connector.SmallLightConnectorBlockEntity;
import com.ru0ling.createaddition.batteries.WireConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Both active and passive IO use these rates. WireType.transfer() is unused in 1.7.2.
@Mixin(value = {SmallConnectorBlockEntity.class, SmallLightConnectorBlockEntity.class,
        LargeConnectorBlockEntity.class}, remap = false)
abstract class ConnectorRates {
    @Inject(method = {"getMaxIn()I", "getMaxOut()I"}, at = @At("RETURN"), cancellable = true, require = 2)
    private void batteries$scaleRate(CallbackInfoReturnable<Integer> result) {
        result.setReturnValue(WireConfig.scale(result.getReturnValueI()));
    }
}
