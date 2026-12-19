package com.ru0ling.createaddition.batteries.mixin;

import com.ru0ling.createaddition.batteries.Cell;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.EnergyView;
import snownee.jade.api.view.ViewGroup;

import java.util.List;

/** Keep Jade's normal provider ID and renderer, replacing only its lossy int conversion. */
@Pseudo
@Mixin(targets = "snownee.jade.util.CommonProxy", remap = false)
abstract class JadeEnergy {
    @Inject(method = "wrapEnergyStorage(Lsnownee/jade/api/Accessor;)Ljava/util/List;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void batteries$readBank(Accessor<?> accessor,
                                            CallbackInfoReturnable<List<ViewGroup<CompoundTag>>> result) {
        if (!(accessor.getTarget() instanceof Cell cell)) return;
        Cell bank = cell.root();
        if (bank == null) return;
        var group = new ViewGroup<>(List.of(EnergyView.of(bank.storedEnergy(), bank.limit())));
        group.getExtraData().putString("Unit", "FE");
        result.setReturnValue(List.of(group));
    }
}
