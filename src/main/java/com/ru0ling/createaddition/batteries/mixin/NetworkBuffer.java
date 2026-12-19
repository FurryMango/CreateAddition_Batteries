package com.ru0ling.createaddition.batteries.mixin;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.energy.network.EnergyNetwork;
import com.ru0ling.createaddition.batteries.WireConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(value = EnergyNetwork.class, remap = false)
abstract class NetworkBuffer {
    @Shadow public abstract boolean isValid();

    // A connector may still hold the old network until its next tick after a merge.
    // Reject both simulated and committed IO after the buffers have been transferred.
    @Inject(method = {"push(IZ)I", "pull(IZ)I"}, at = @At("HEAD"), cancellable = true, require = 2)
    private void batteries$rejectStalePort(int amount, boolean simulate, CallbackInfoReturnable<Integer> result) {
        if (!isValid()) result.setReturnValue(0);
    }

    @Shadow private int inDemand;
    @Shadow private int outDemand;
    @Shadow Set<?> members;

    @Inject(method = "getMaxBuff", at = @At("HEAD"), cancellable = true)
    private void batteries$buffer(CallbackInfoReturnable<Integer> result) {
        // Demand already includes the multiplier. Only raise the ceiling, never scale demand twice.
        int original = CommonConfig.CONNECTOR_NETWORK_INTERNAL_BUFFER.get();
        int ceiling = Math.max(original, WireConfig.scale(original));
        long demand = outDemand + 2L * inDemand + 10L;
        result.setReturnValue(Math.clamp(demand * members.size(), 0, ceiling));
    }
}
