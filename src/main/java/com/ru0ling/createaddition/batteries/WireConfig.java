package com.ru0ling.createaddition.batteries;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WireConfig {
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue MULTIPLIER;

    static {
        var builder = new ModConfigSpec.Builder();
        MULTIPLIER = builder.comment("Multiplier for Crafts & Additions connector input/output in FE/t.",
                        "1.0 keeps the original rates. Machine transfer limits still apply.")
                .defineInRange("wireTransferMultiplier", 4.0, 0.01, 256.0);
        SPEC = builder.build();
    }

    private WireConfig() {}

    public static int scale(int rate) {
        if (rate <= 0) return 0;
        double factor = SPEC.isLoaded() ? MULTIPLIER.get() : 4.0;
        return Math.clamp(Math.round(rate * factor), 1, Integer.MAX_VALUE);
    }
}
